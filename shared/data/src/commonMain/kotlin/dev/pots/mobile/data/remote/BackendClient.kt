package dev.pots.mobile.data.remote

import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.IdempotencyKey
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal const val IDEMPOTENCY_KEY_HEADER = "Idempotency-Key"
internal const val ISA_ALLOWANCE_EXCEEDED_TYPE = "urn:pots:problem:isa-allowance-exceeded"

private const val MAX_RETRIES = 2
private val RequestTimeout = 15.seconds
private val ConnectTimeout = 5.seconds
private val RetryableStatuses =
    setOf(HttpStatusCode.BadGateway, HttpStatusCode.ServiceUnavailable, HttpStatusCode.GatewayTimeout)

internal val BackendJson =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

/** The HTTP engine of the platform: OkHttp on Android, the system's URL loading on iOS. */
internal expect fun platformEngine(): HttpClientEngine

/** Creates the HTTP client every repository shares. See the other overload for [baseUrl]. */
internal fun createBackendClient(baseUrl: suspend () -> String): HttpClient =
    createBackendClient(baseUrl, platformEngine(), retryDelay = 500.milliseconds)

/**
 * Builds the client on a given engine, so tests can use a fake one.
 *
 * - [baseUrl] is asked before every request, so the user can point the app at another backend
 *   without restarting it.
 * - Answers outside 2xx become a [BackendException] built from the backend's problem details.
 * - A request that failed without an answer, or with a gateway error, is sent again up to
 *   [MAX_RETRIES] times. That is safe because it is only done for reads and for writes that
 *   carry an idempotency key.
 */
internal fun createBackendClient(
    baseUrl: suspend () -> String,
    engine: HttpClientEngine,
    retryDelay: Duration,
): HttpClient =
    HttpClient(engine) {
        expectSuccess = false
        install(ContentNegotiation) { json(BackendJson) }
        install(HttpTimeout) {
            requestTimeoutMillis = RequestTimeout.inWholeMilliseconds
            connectTimeoutMillis = ConnectTimeout.inWholeMilliseconds
        }
        install(HttpRequestRetry) {
            maxRetries = MAX_RETRIES
            retryIf { request, response ->
                isSafeToRepeat(request.method, request.headers) && response.status in RetryableStatuses
            }
            retryOnExceptionIf { request, cause ->
                isSafeToRepeat(request.method, request.headers.build()) && cause is IOException
            }
            delayMillis { attempt -> retryDelay.inWholeMilliseconds * attempt }
        }
        install(backendAddress(baseUrl))
        defaultRequest {
            contentType(ContentType.Application.Json)
        }
        HttpResponseValidator {
            validateResponse { response ->
                if (!response.status.isSuccess()) throw response.toBackendException()
            }
        }
    }

/**
 * Sends every request to the gateway at [baseUrl]. Repositories only say the path, such as
 * `v1/accounts`.
 */
private fun backendAddress(baseUrl: suspend () -> String) =
    createClientPlugin("BackendAddress") {
        onRequest { request, _ ->
            val gateway = Url(baseUrl())
            request.url.protocol = gateway.protocol
            request.url.host = gateway.host
            request.url.port = gateway.port
        }
    }

/** Marks a request that creates something, so the backend can recognise a repeat of it. */
internal fun HttpRequestBuilder.idempotencyKey(key: IdempotencyKey) {
    header(IDEMPOTENCY_KEY_HEADER, key.value)
}

/**
 * Runs a call to the backend and turns every failure into a [BackendException], so nothing from
 * the HTTP library reaches the rest of the app.
 */
internal suspend fun <T> backendCall(call: suspend () -> T): T =
    try {
        call()
    } catch (e: CancellationException) {
        throw e
    } catch (e: BackendException) {
        throw e
    } catch (e: IOException) {
        throw BackendException.Unreachable(e)
    } catch (e: SerializationException) {
        throw unreadable(e)
    } catch (e: ContentConvertException) {
        throw unreadable(e)
    } catch (e: NoTransformationFoundException) {
        throw unreadable(e)
    }

private fun unreadable(cause: Throwable) = BackendException.Unexpected("The backend's answer could not be read", cause)

private fun isSafeToRepeat(
    method: HttpMethod,
    headers: Headers,
): Boolean = method == HttpMethod.Get || IDEMPOTENCY_KEY_HEADER in headers

private suspend fun HttpResponse.toBackendException(): BackendException {
    val problem = runCatching { BackendJson.decodeFromString<ProblemDto>(bodyAsText()) }.getOrNull()
    val message = problem?.detail ?: problem?.title ?: "HTTP ${status.value}"
    return when {
        problem?.type == ISA_ALLOWANCE_EXCEEDED_TYPE -> BackendException.IsaAllowanceExceeded(message)
        status == HttpStatusCode.NotFound -> BackendException.NotFound(message)
        status in RetryableStatuses -> BackendException.Unavailable(message)
        status.value in CLIENT_ERRORS -> BackendException.Rejected(message)
        else -> BackendException.Unexpected(message)
    }
}

private val CLIENT_ERRORS = 400..499

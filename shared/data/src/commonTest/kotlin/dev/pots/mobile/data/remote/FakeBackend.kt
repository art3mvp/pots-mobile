package dev.pots.mobile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.time.Duration

/** One request as the backend received it. */
internal data class Received(
    val method: String,
    val url: String,
    val idempotencyKey: String?,
    val body: String,
)

/**
 * Stands in for the backend in tests: answers every request with [handler] and records what it
 * received. The client under test is the real one, on a fake engine.
 */
internal class FakeBackend(
    private val handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
) {
    val received = mutableListOf<Received>()

    /** Where the client is told the backend is; a test may change it between requests. */
    var baseUrl = "http://backend.test"

    val client: HttpClient =
        createBackendClient(
            baseUrl = { baseUrl },
            engine =
                MockEngine { request ->
                    received +=
                        Received(
                            method = request.method.value,
                            url = request.url.toString(),
                            idempotencyKey = request.headers[IDEMPOTENCY_KEY_HEADER],
                            body = request.body.toByteArray().decodeToString(),
                        )
                    handler(request)
                },
            retryDelay = Duration.ZERO,
        )

    val last: Received get() = received.last()

    companion object {
        /** A backend that always answers with the same JSON body. */
        fun answering(
            json: String,
            status: HttpStatusCode = HttpStatusCode.OK,
        ): FakeBackend = FakeBackend { json(json, status) }
    }
}

internal fun MockRequestHandleScope.json(
    body: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

internal fun MockRequestHandleScope.problem(
    status: HttpStatusCode,
    detail: String,
    type: String = "about:blank",
): HttpResponseData =
    respond(
        content = """{"type":"$type","title":"${status.description}","status":${status.value},"detail":"$detail"}""",
        status = status,
        headers = headersOf(HttpHeaders.ContentType, "application/problem+json"),
    )

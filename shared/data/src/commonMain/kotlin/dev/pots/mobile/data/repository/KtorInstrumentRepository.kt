package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.InstrumentDto
import dev.pots.mobile.data.remote.backendCall
import dev.pots.mobile.data.remote.toDomain
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.repository.InstrumentRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

/** [InstrumentRepository] backed by the dealing service's catalogue. */
class KtorInstrumentRepository(
    private val client: HttpClient,
) : InstrumentRepository {
    override suspend fun instruments(): List<Instrument> =
        backendCall {
            client.get("v1/instruments").body<List<InstrumentDto>>().map { it.toDomain() }
        }
}

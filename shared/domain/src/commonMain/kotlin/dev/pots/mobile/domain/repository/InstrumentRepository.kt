package dev.pots.mobile.domain.repository

import dev.pots.mobile.domain.model.Instrument

/** What can be traded. Every function throws a `BackendException` on failure. */
interface InstrumentRepository {
    /** The instruments on offer, in the order the backend lists them. */
    suspend fun instruments(): List<Instrument>
}

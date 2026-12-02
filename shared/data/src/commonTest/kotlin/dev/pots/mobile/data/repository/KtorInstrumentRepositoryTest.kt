package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.FakeBackend
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.money.Money
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KtorInstrumentRepositoryTest {
    @Test
    fun listsTheInstrumentsOnOffer() =
        runTest {
            val backend =
                FakeBackend.answering(
                    """[{"isin":"IE00B4L5Y983","name":"Global Equity ETF",""" +
                        """"indicativePrice":{"amount":"82.14","currency":"GBP"}}]""",
                )

            val instruments = KtorInstrumentRepository(backend.client).instruments()

            assertEquals(
                listOf(Instrument("IE00B4L5Y983", "Global Equity ETF", Money.parse("82.14", "GBP"))),
                instruments,
            )
            assertEquals("http://backend.test/v1/instruments", backend.last.url)
        }
}

package dev.pots.mobile.feature.invest

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Holding
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.OrderStatus
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.fake.FakeInstrumentRepository
import dev.pots.mobile.fake.FakeOrderRepository
import dev.pots.mobile.fake.FakePortfolioRepository
import dev.pots.mobile.fake.PlaceOrderCall
import dev.pots.mobile.ui.Failure
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class InvestViewModelTest : MainDispatcherTest() {
    private val potId = PotId("p1")
    private val equity = Instrument("IE00B4L5Y983", "Global Equity ETF", gbp("82.14"))
    private val gilts = Instrument("IE00B1FZS798", "UK Gilts ETF", gbp("131.07"))

    private val portfolios =
        FakePortfolioRepository().apply {
            portfolios[potId] =
                Portfolio(
                    potId = potId,
                    cash = listOf(gbp("1000.00")),
                    holdings =
                        listOf(
                            Holding(gilts.isin, Decimal.parse("3.5"), Decimal.parse("131.07"), gbp("458.75")),
                        ),
                )
        }
    private val instruments = FakeInstrumentRepository(listOf(equity, gilts))
    private val orders = FakeOrderRepository()

    /** Wednesday 2 December 2026 at 10:00 in London: before the cut-off. */
    private val clock =
        object : Clock {
            override fun now(): Instant = Instant.parse("2026-12-02T10:00:00Z")
        }

    private fun viewModel() = InvestViewModel(potId, portfolios, instruments, orders, clock)

    @Test
    fun theFormOffersTheCatalogueWithWhatThePotHoldsAndWhenAnOrderWouldDeal() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            assertEquals(InvestUiState.Loading, viewModel.state.value)
            advanceUntilIdle()

            val form = form(viewModel)
            assertEquals(gbp("1000.00"), form.cash)
            assertEquals(
                listOf(InstrumentChoice(equity, Decimal.Zero), InstrumentChoice(gilts, Decimal.parse("3.5"))),
                form.choices,
            )
            assertEquals(equity, form.selected.instrument)
            assertEquals(OrderSide.BUY, form.side)
            assertEquals(LocalDate(2026, 12, 2), form.dealingDate)
        }

    @Test
    fun aBuyIsPlacedAndConfirmedWithTheDateTheBackendGaveIt() =
        runTest(dispatcher) {
            val viewModel = loaded()
            viewModel.onQuantityChange("10")
            assertEquals(gbp("821.40"), form(viewModel).estimate)

            viewModel.submit()
            advanceUntilIdle()

            val placed = assertIs<InvestUiState.Placed>(viewModel.state.value)
            assertEquals("Global Equity ETF", placed.instrumentName)
            assertEquals(OrderStatus.ACCEPTED, placed.order.status)
            assertEquals(LocalDate(2026, 12, 3), placed.order.dealingDate)
            val call = orders.placeCalls.single()
            assertEquals(PlaceOrderCall(equity.isin, OrderSide.BUY, Decimal.parse("10"), call.key), call)
        }

    @Test
    fun aSellOfUnitsThePotHoldsIsPlaced() =
        runTest(dispatcher) {
            val viewModel = loaded()
            viewModel.onInstrumentChange(gilts.isin)
            viewModel.onSideChange(OrderSide.SELL)
            viewModel.onQuantityChange("3.5")

            viewModel.submit()
            advanceUntilIdle()

            assertIs<InvestUiState.Placed>(viewModel.state.value)
            assertEquals(OrderSide.SELL, orders.placeCalls.single().side)
        }

    @Test
    fun aBuyThatCostsMoreThanTheCashIsNotSent() =
        runTest(dispatcher) {
            val viewModel = loaded()
            // 12.1745 units cost £1,000.01 at the indicative price.
            viewModel.onQuantityChange("12.1745")

            viewModel.submit()
            advanceUntilIdle()

            assertEquals(QuantityError.NOT_ENOUGH_CASH, form(viewModel).error)
            assertTrue(orders.placeCalls.isEmpty())
        }

    @Test
    fun aSellOfMoreThanThePotHoldsIsNotSent() =
        runTest(dispatcher) {
            val viewModel = loaded()
            viewModel.onSideChange(OrderSide.SELL)
            viewModel.onQuantityChange("1")
            viewModel.submit()
            assertEquals(QuantityError.NOT_ENOUGH_UNITS, form(viewModel).error)

            viewModel.onInstrumentChange(gilts.isin)
            assertNull(form(viewModel).error)
            viewModel.onQuantityChange("3.5001")
            viewModel.submit()
            advanceUntilIdle()

            assertEquals(QuantityError.NOT_ENOUGH_UNITS, form(viewModel).error)
            assertTrue(orders.placeCalls.isEmpty())
        }

    @Test
    fun aQuantityTheBackendWouldNotTakeIsNotSent() =
        runTest(dispatcher) {
            val viewModel = loaded()

            listOf("", "0", "0.00001", "1.2.3").forEach { quantity ->
                viewModel.onQuantityChange(quantity)
                viewModel.submit()
                advanceUntilIdle()

                assertEquals(QuantityError.INVALID, form(viewModel).error, "for \"$quantity\"")
                assertNull(form(viewModel).estimate)
            }
            assertTrue(orders.placeCalls.isEmpty())
        }

    @Test
    fun aRetryOfTheSameOrderReusesTheKeyAndAnEditedOrderGetsANewOne() =
        runTest(dispatcher) {
            val viewModel = loaded()
            viewModel.onQuantityChange("1")
            orders.failure = BackendException.Unreachable()

            viewModel.submit()
            advanceUntilIdle()
            assertEquals(Failure.Offline, form(viewModel).failure)
            viewModel.submit()
            advanceUntilIdle()
            viewModel.onSideChange(OrderSide.BUY)
            viewModel.submit()
            advanceUntilIdle()

            val keys = orders.placeCalls.map { it.key }
            assertEquals(keys[0], keys[1])
            assertNotEquals(keys[1], keys[2])
        }

    @Test
    fun aSecondTapWhileSendingDoesNotPlaceTwoOrders() =
        runTest(dispatcher) {
            val viewModel = loaded()
            viewModel.onQuantityChange("1")

            viewModel.submit()
            viewModel.submit()
            advanceUntilIdle()

            assertEquals(1, orders.placeCalls.size)
        }

    @Test
    fun aFailedLoadCanBeTriedAgain() =
        runTest(dispatcher) {
            instruments.failure = BackendException.Unavailable("Busy")
            val viewModel = viewModel()
            advanceUntilIdle()
            assertEquals(InvestUiState.Error(Failure.Unavailable), viewModel.state.value)

            instruments.failure = null
            viewModel.load()
            advanceUntilIdle()

            assertIs<InvestUiState.Form>(viewModel.state.value)
        }

    @Test
    fun afterTheCutOffTheFormSaysTheNextWorkingDay() =
        runTest(dispatcher) {
            val friday =
                object : Clock {
                    override fun now(): Instant = Instant.parse("2026-12-04T14:00:00Z")
                }
            val viewModel = InvestViewModel(potId, portfolios, instruments, orders, friday)
            advanceUntilIdle()

            assertEquals(LocalDate(2026, 12, 7), form(viewModel).dealingDate)
        }

    private fun TestScope.loaded(): InvestViewModel = viewModel().also { advanceUntilIdle() }

    private fun form(viewModel: InvestViewModel): InvestUiState.Form = assertIs(viewModel.state.value)

    private fun gbp(amount: String): Money = Money.parse(amount, "GBP")
}

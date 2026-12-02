package dev.pots.mobile.feature.potdetail

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.Holding
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.domain.model.OrderStatus
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.fake.FakeAccountRepository
import dev.pots.mobile.fake.FakeDepositRepository
import dev.pots.mobile.fake.FakeInstrumentRepository
import dev.pots.mobile.fake.FakeOrderRepository
import dev.pots.mobile.fake.FakePortfolioRepository
import dev.pots.mobile.fake.FakeSessionRepository
import dev.pots.mobile.ui.Failure
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class PotDetailViewModelTest : MainDispatcherTest() {
    private val accountId = AccountId("a1")
    private val pot = Pot(PotId("p1"), accountId, "House deposit", gbp("4000.00"), InvestmentStyle.BALANCED)
    private val equity = "IE00B4L5Y983"

    private val accounts = FakeAccountRepository().apply { pots += pot }
    private val portfolios = FakePortfolioRepository()
    private val deposits = FakeDepositRepository()
    private val orders = FakeOrderRepository()
    private val instruments = FakeInstrumentRepository(listOf(Instrument(equity, "Global Equity ETF", gbp("82.14"))))
    private val viewModel =
        PotDetailViewModel(
            potId = pot.id,
            sessions = FakeSessionRepository(Session(CustomerId("c1"), accountId)),
            accounts = accounts,
            portfolios = portfolios,
            deposits = deposits,
            orders = orders,
            instruments = instruments,
        )

    @Test
    fun aNewPotIsEmpty() =
        runTest(dispatcher) {
            viewModel.refresh()
            advanceUntilIdle()

            val expected =
                PotDetailUiState.Content(
                    pot = pot,
                    value = gbp("0.00"),
                    cash = gbp("0.00"),
                    holdings = emptyList(),
                    deposits = emptyList(),
                    orders = emptyList(),
                )
            assertEquals(expected, viewModel.state.value)
        }

    @Test
    fun showsCashInvestmentsByNameAndWhatHappenedInThePot() =
        runTest(dispatcher) {
            val deposit = Deposit(DepositId("d1"), accountId, pot.id, gbp("1000.00"), "2026/27", DepositStatus.SETTLED)
            val order =
                Order(
                    id = OrderId("o1"),
                    potId = pot.id,
                    isin = equity,
                    side = OrderSide.BUY,
                    quantity = Decimal.parse("2.5"),
                    dealingDate = LocalDate(2026, 12, 3),
                    status = OrderStatus.FILLED,
                )
            val unlisted = order.copy(id = OrderId("o2"), isin = "GB00TEST0011")
            portfolios.portfolios[pot.id] =
                Portfolio(
                    potId = pot.id,
                    cash = listOf(gbp("794.65")),
                    holdings = listOf(Holding(equity, Decimal.parse("2.5"), Decimal.parse("82.14"), gbp("205.35"))),
                )
            deposits.deposits += deposit
            orders.orders += listOf(order, unlisted)

            viewModel.refresh()
            advanceUntilIdle()

            val content = assertIs<PotDetailUiState.Content>(viewModel.state.value)
            assertEquals(gbp("1000.00"), content.value)
            assertEquals(gbp("794.65"), content.cash)
            assertEquals(0.25f, content.progress)
            assertEquals(
                listOf(HoldingLine("Global Equity ETF", Decimal.parse("2.5"), gbp("205.35"))),
                content.holdings,
            )
            assertEquals(listOf(deposit), content.deposits)
            assertEquals(
                listOf(OrderLine(order, "Global Equity ETF"), OrderLine(unlisted, "GB00TEST0011")),
                content.orders,
            )
        }

    @Test
    fun aPotThatIsNotInTheAccountIsAFailure() =
        runTest(dispatcher) {
            accounts.pots.clear()

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(PotDetailUiState.Error(Failure.Unexpected), viewModel.state.value)
        }

    @Test
    fun aFailureInAnyPartFailsTheFirstLoad() =
        runTest(dispatcher) {
            orders.failure = BackendException.Unreachable()

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(PotDetailUiState.Error(Failure.Offline), viewModel.state.value)
        }

    @Test
    fun aFailedRefreshKeepsWhatIsAlreadyOnScreen() =
        runTest(dispatcher) {
            viewModel.refresh()
            advanceUntilIdle()
            val shown = viewModel.state.value
            portfolios.failure = BackendException.Unavailable("busy")

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(shown, viewModel.state.value)
        }

    @Test
    fun whileADepositIsOnItsWayTheScreenKeepsItselfCurrent() =
        runTest(dispatcher) {
            val key = IdempotencyKey.random()
            val requested = deposits.requestDeposit(pot.id, gbp("250.00"), key)
            viewModel.refresh()
            runCurrent()
            assertEquals(DepositStatus.REQUESTED, content().deposits.single().status)

            deposits.complete(requested.id, DepositStatus.SETTLED)
            portfolios.portfolios[pot.id] = Portfolio(pot.id, cash = listOf(gbp("250.00")), holdings = emptyList())
            advanceTimeBy(3.seconds)

            assertEquals(DepositStatus.SETTLED, content().deposits.single().status)
            assertEquals(gbp("250.00"), content().cash)
            // Nothing is unfinished any more, so nothing is left running.
            advanceUntilIdle()
        }

    @Test
    fun anOrderWaitingForItsWindowIsAskedAboutLessAndLessOften() =
        runTest(dispatcher) {
            orders.placeOrder(pot.id, equity, OrderSide.BUY, Decimal.parse("1"), IdempotencyKey.random())
            viewModel.refresh()
            runCurrent()
            val before = portfolios.calls

            advanceTimeBy(60.seconds)

            // 2 s, 4 s, 8 s, then every 15 s: at 2, 6, 14, 29, 44 and 59 seconds.
            assertEquals(6, portfolios.calls - before)
            viewModel.pause()
        }

    @Test
    fun nothingIsAskedOnceTheScreenIsOutOfView() =
        runTest(dispatcher) {
            orders.placeOrder(pot.id, equity, OrderSide.BUY, Decimal.parse("1"), IdempotencyKey.random())
            viewModel.refresh()
            runCurrent()

            viewModel.pause()
            val before = portfolios.calls
            advanceTimeBy(60.seconds)

            assertEquals(before, portfolios.calls)
        }

    private fun content() = assertIs<PotDetailUiState.Content>(viewModel.state.value)

    private fun gbp(amount: String) = Money.parse(amount, "GBP")
}

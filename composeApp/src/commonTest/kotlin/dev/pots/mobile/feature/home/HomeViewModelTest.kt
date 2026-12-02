package dev.pots.mobile.feature.home

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Holding
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.fake.FakeAccountRepository
import dev.pots.mobile.fake.FakePortfolioRepository
import dev.pots.mobile.fake.FakeSessionRepository
import dev.pots.mobile.ui.Failure
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class HomeViewModelTest : MainDispatcherTest() {
    private val accountId = AccountId("a1")
    private val house = Pot(PotId("p1"), accountId, "House deposit", gbp("25000.00"), InvestmentStyle.BALANCED)
    private val trip = Pot(PotId("p2"), accountId, "Japan trip", gbp("4000.00"), InvestmentStyle.CAUTIOUS)

    private val sessions = FakeSessionRepository(Session(CustomerId("c1"), accountId))
    private val accounts =
        FakeAccountRepository().apply { accounts += Account(accountId, CustomerId("c1"), AccountType.ISA, "GBP") }
    private val portfolios = FakePortfolioRepository()
    private val viewModel = HomeViewModel(sessions, accounts, portfolios)

    @Test
    fun startsLoading() {
        assertEquals(HomeUiState.Loading, viewModel.state.value)
    }

    @Test
    fun anAccountWithoutPotsIsEmptyAndWorthNothing() =
        runTest(dispatcher) {
            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(HomeUiState.Content(AccountType.ISA, gbp("0.00"), emptyList()), viewModel.state.value)
        }

    @Test
    fun everyPotShowsItsCashPlusHoldingsAndTheTotalAddsThemUp() =
        runTest(dispatcher) {
            accounts.pots += listOf(house, trip)
            portfolios.portfolios[house.id] =
                Portfolio(
                    potId = house.id,
                    cash = listOf(gbp("794.65")),
                    holdings =
                        listOf(Holding("IE00B4L5Y983", Decimal.parse("2.5"), Decimal.parse("82.14"), gbp("205.35"))),
                )
            portfolios.portfolios[trip.id] = Portfolio(trip.id, cash = listOf(gbp("1000.00")), holdings = emptyList())

            viewModel.refresh()
            advanceUntilIdle()

            val content = assertIs<HomeUiState.Content>(viewModel.state.value)
            assertEquals(listOf(PotSummary(house, gbp("1000.00")), PotSummary(trip, gbp("1000.00"))), content.pots)
            assertEquals(gbp("2000.00"), content.total)
            assertEquals(0.25f, content.pots[1].progress)
        }

    @Test
    fun aFailureOnTheFirstLoadIsShown() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unreachable()

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(HomeUiState.Error(Failure.Offline), viewModel.state.value)
        }

    @Test
    fun aFailureInOnePortfolioFailsTheWholeLoad() =
        runTest(dispatcher) {
            accounts.pots += house
            portfolios.failure = BackendException.Unavailable("busy")

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(HomeUiState.Error(Failure.Unavailable), viewModel.state.value)
        }

    @Test
    fun tryingAgainAfterAFailureLoadsTheContent() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unreachable()
            viewModel.refresh()
            advanceUntilIdle()
            accounts.failure = null

            viewModel.refresh()
            assertEquals(HomeUiState.Loading, viewModel.state.value)
            advanceUntilIdle()

            assertIs<HomeUiState.Content>(viewModel.state.value)
        }

    @Test
    fun aFailedRefreshKeepsWhatIsAlreadyOnScreen() =
        runTest(dispatcher) {
            accounts.pots += house
            viewModel.refresh()
            advanceUntilIdle()
            val shown = viewModel.state.value
            accounts.failure = BackendException.Unreachable()

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(shown, viewModel.state.value)
        }

    @Test
    fun aRefreshPicksUpANewPot() =
        runTest(dispatcher) {
            viewModel.refresh()
            advanceUntilIdle()
            accounts.pots += house

            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(listOf(house), assertIs<HomeUiState.Content>(viewModel.state.value).pots.map { it.pot })
        }

    private fun gbp(amount: String) = Money.parse(amount, "GBP")
}

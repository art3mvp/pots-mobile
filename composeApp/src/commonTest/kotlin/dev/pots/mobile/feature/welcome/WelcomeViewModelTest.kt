package dev.pots.mobile.feature.welcome

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.fake.FakeAccountRepository
import dev.pots.mobile.fake.FakeSessionRepository
import dev.pots.mobile.ui.Failure
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WelcomeViewModelTest : MainDispatcherTest() {
    private val accounts = FakeAccountRepository()
    private val sessions = FakeSessionRepository()
    private val viewModel = WelcomeViewModel(accounts, sessions, CustomerId("customer-1"))

    @Test
    fun startsWithTheIsaSelected() {
        assertEquals(WelcomeUiState(selectedType = AccountType.ISA), viewModel.state.value)
    }

    @Test
    fun openingTheAccountStartsTheSession() =
        runTest(dispatcher) {
            viewModel.select(AccountType.GIA)

            viewModel.openAccount()
            assertTrue(viewModel.state.value.opening)
            advanceUntilIdle()

            val call = accounts.openAccountCalls.single()
            assertEquals(AccountType.GIA, call.type)
            assertEquals("GBP", call.currency)
            assertEquals(Session(CustomerId("customer-1"), AccountId("account-1")), sessions.session.value)
        }

    @Test
    fun aFailureIsShownAndNoSessionStarts() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unreachable()

            viewModel.openAccount()
            advanceUntilIdle()

            assertEquals(Failure.Offline, viewModel.state.value.failure)
            assertFalse(viewModel.state.value.opening)
            assertNull(sessions.session.value)
        }

    @Test
    fun tryingAgainRepeatsTheSameRequestSoNoSecondAccountIsOpened() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unreachable()
            viewModel.openAccount()
            advanceUntilIdle()
            accounts.failure = null

            viewModel.openAccount()
            advanceUntilIdle()

            val (first, second) = accounts.openAccountCalls
            assertEquals(first, second)
            assertNull(viewModel.state.value.failure)
        }

    @Test
    fun aDifferentAccountTypeIsADifferentRequest() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unreachable()
            viewModel.openAccount()
            advanceUntilIdle()

            viewModel.select(AccountType.GIA)
            viewModel.openAccount()
            advanceUntilIdle()

            val (first, second) = accounts.openAccountCalls
            assertNotEquals(first.key, second.key)
            assertEquals(first.customerId, second.customerId)
        }

    @Test
    fun aSecondTapWhileOpeningIsIgnored() =
        runTest(dispatcher) {
            viewModel.openAccount()
            viewModel.openAccount()
            advanceUntilIdle()

            assertEquals(1, accounts.openAccountCalls.size)
        }

    @Test
    fun choosingAnotherTypeClearsTheFailure() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unavailable("busy")
            viewModel.openAccount()
            advanceUntilIdle()

            viewModel.select(AccountType.GIA)

            assertEquals(WelcomeUiState(selectedType = AccountType.GIA), viewModel.state.value)
        }
}

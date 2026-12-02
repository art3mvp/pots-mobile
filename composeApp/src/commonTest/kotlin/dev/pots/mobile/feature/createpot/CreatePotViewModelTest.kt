package dev.pots.mobile.feature.createpot

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.money.Money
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

class CreatePotViewModelTest : MainDispatcherTest() {
    private val accountId = AccountId("a1")
    private val accounts =
        FakeAccountRepository().apply { accounts += Account(accountId, CustomerId("c1"), AccountType.ISA, "GBP") }
    private val viewModel = CreatePotViewModel(FakeSessionRepository(Session(CustomerId("c1"), accountId)), accounts)

    @Test
    fun createsThePotInTheAccountOfTheSession() =
        runTest(dispatcher) {
            viewModel.onNameChange("  House deposit ")
            viewModel.onGoalChange("25000")
            viewModel.onStyleChange(InvestmentStyle.ADVENTUROUS)

            viewModel.submit()
            advanceUntilIdle()

            val expected =
                Pot(
                    PotId("pot-1"),
                    accountId,
                    "House deposit",
                    Money.parse("25000.00", "GBP"),
                    InvestmentStyle.ADVENTUROUS,
                )
            assertEquals(listOf(expected), accounts.pots)
            assertEquals(PotId("pot-1"), viewModel.state.value.createdPotId)
            assertFalse(viewModel.state.value.saving)
        }

    @Test
    fun anEmptyFormSaysWhatIsMissingAndSendsNothing() =
        runTest(dispatcher) {
            viewModel.onNameChange("   ")

            viewModel.submit()
            advanceUntilIdle()

            assertTrue(viewModel.state.value.nameMissing)
            assertTrue(viewModel.state.value.goalInvalid)
            assertTrue(accounts.createPotKeys.isEmpty())
        }

    @Test
    fun aGoalOfZeroOrWithTooManyDecimalsIsNotAccepted() =
        runTest(dispatcher) {
            viewModel.onNameChange("Trip")
            for (goal in listOf("0", "0.00", "10.999", "1.2.3", ".")) {
                viewModel.onGoalChange(goal)
                viewModel.submit()
                advanceUntilIdle()
                assertTrue(viewModel.state.value.goalInvalid, "goal $goal")
            }
            assertTrue(accounts.createPotKeys.isEmpty())
        }

    @Test
    fun typingKeepsOnlyWhatAnAmountCanContainAndClearsTheError() =
        runTest(dispatcher) {
            viewModel.submit()
            advanceUntilIdle()

            viewModel.onGoalChange("£2,500.50 ")
            viewModel.onNameChange("x".repeat(80))

            assertEquals("2500.50", viewModel.state.value.goal)
            assertEquals(Pot.MAX_NAME_LENGTH, viewModel.state.value.name.length)
            assertFalse(viewModel.state.value.goalInvalid)
            assertFalse(viewModel.state.value.nameMissing)
        }

    @Test
    fun aFailureIsShownAndTryingAgainRepeatsTheSameRequest() =
        runTest(dispatcher) {
            fillIn()
            accounts.createPotFailure = BackendException.Unreachable()
            viewModel.submit()
            advanceUntilIdle()
            assertEquals(Failure.Offline, viewModel.state.value.failure)
            assertNull(viewModel.state.value.createdPotId)
            accounts.createPotFailure = null

            viewModel.submit()
            advanceUntilIdle()

            val (first, second) = accounts.createPotKeys
            assertEquals(first, second)
            assertEquals(PotId("pot-1"), viewModel.state.value.createdPotId)
        }

    @Test
    fun anEditedFormIsANewRequest() =
        runTest(dispatcher) {
            fillIn()
            accounts.createPotFailure = BackendException.Rejected("Goal must be in the account currency")
            viewModel.submit()
            advanceUntilIdle()
            assertEquals(Failure.Refused("Goal must be in the account currency"), viewModel.state.value.failure)
            accounts.createPotFailure = null

            viewModel.onGoalChange("300")
            assertNull(viewModel.state.value.failure)
            viewModel.submit()
            advanceUntilIdle()

            val (first, second) = accounts.createPotKeys
            assertNotEquals(first, second)
        }

    @Test
    fun aSecondTapWhileSavingIsIgnored() =
        runTest(dispatcher) {
            fillIn()

            viewModel.submit()
            viewModel.submit()
            advanceUntilIdle()

            assertEquals(1, accounts.pots.size)
        }

    private fun fillIn() {
        viewModel.onNameChange("Trip")
        viewModel.onGoalChange("4000")
    }
}

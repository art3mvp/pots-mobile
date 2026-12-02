package dev.pots.mobile.feature.deposit

import dev.pots.mobile.MainDispatcherTest
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.PaymentStatus
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.fake.FakeAccountRepository
import dev.pots.mobile.fake.FakeBankSandbox
import dev.pots.mobile.fake.FakeDepositRepository
import dev.pots.mobile.fake.FakeSessionRepository
import dev.pots.mobile.ui.Failure
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class DepositViewModelTest : MainDispatcherTest() {
    private val accountId = AccountId("a1")
    private val potId = PotId("p1")
    private val depositId = DepositId("deposit-1")
    private val accounts = FakeAccountRepository()
    private val deposits = FakeDepositRepository()
    private val bank = FakeBankSandbox()

    @Test
    fun aDepositGoesFromTheAmountToTheMoneyInThePot() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            viewModel.onAmountChange("250")

            viewModel.submit()
            runCurrent()
            assertEquals(DepositUiState.Connecting(gbp("250.00")), viewModel.state.value)

            bankAsksForApproval()
            advanceTimeBy(2.seconds)
            assertEquals(DepositUiState.Bank(gbp("250.00")), viewModel.state.value)

            viewModel.approve()
            runCurrent()
            assertEquals(listOf("consent-1"), bank.authorised)
            assertEquals(DepositUiState.Tracking(gbp("250.00")), viewModel.state.value)

            deposits.complete(depositId, DepositStatus.SETTLED)
            advanceTimeBy(2.seconds)
            assertEquals(DepositUiState.Finished(gbp("250.00"), DepositOutcome.SETTLED), viewModel.state.value)
        }

    @Test
    fun decliningAtTheBankEndsWithoutMoneyMoving() =
        runTest(dispatcher) {
            val viewModel = viewModelAtTheBank()

            viewModel.decline()
            runCurrent()
            deposits.complete(depositId, DepositStatus.FAILED)
            advanceTimeBy(2.seconds)

            assertEquals(listOf("consent-1"), bank.rejected)
            assertTrue(bank.authorised.isEmpty())
            assertEquals(DepositUiState.Finished(gbp("250.00"), DepositOutcome.FAILED), viewModel.state.value)
        }

    @Test
    fun aPaymentTheBankRefusesOutrightNeverAsksForApproval() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            viewModel.onAmountChange("250")
            viewModel.submit()
            runCurrent()

            deposits.payments[depositId] = Payment(depositId, PaymentStatus.FAILED, consentId = null)
            advanceTimeBy(2.seconds)

            assertEquals(DepositUiState.Finished(gbp("250.00"), DepositOutcome.FAILED), viewModel.state.value)
        }

    @Test
    fun anAmountThatIsNotMoneyIsNotSent() =
        runTest(dispatcher) {
            val viewModel = viewModel()

            listOf("", "0", "12.345", "1.2.3").forEach { amount ->
                viewModel.onAmountChange(amount)
                viewModel.submit()
                advanceUntilIdle()

                assertEquals(AmountError.INVALID, form(viewModel).error, "for \"$amount\"")
            }
            assertTrue(deposits.requestCalls.isEmpty())
        }

    @Test
    fun typingKeepsOnlyWhatAnAmountCanContain() =
        runTest(dispatcher) {
            val viewModel = viewModel()

            viewModel.onAmountChange("£1,250.50 ")

            assertEquals("1250.50", form(viewModel).amount)
        }

    @Test
    fun anIsaShowsWhatIsLeftAndStopsADepositOverIt() =
        runTest(dispatcher) {
            accounts.allowance = allowance(remaining = "200.00")
            val viewModel = viewModel()
            runCurrent()
            assertEquals(accounts.allowance, form(viewModel).allowance)

            viewModel.onAmountChange("200.01")
            viewModel.submit()
            advanceUntilIdle()

            assertEquals(AmountError.OVER_ALLOWANCE, form(viewModel).error)
            assertTrue(deposits.requestCalls.isEmpty())
        }

    @Test
    fun anAccountWithoutALimitShowsNoAllowance() =
        runTest(dispatcher) {
            val viewModel = viewModel(AccountType.GIA)
            runCurrent()

            assertNull(form(viewModel).allowance)
        }

    @Test
    fun theAllowanceIsOnlyAHelpSoFailingToLoadItDoesNotBlockTheForm() =
        runTest(dispatcher) {
            accounts.failure = BackendException.Unreachable()
            val viewModel = viewModel()
            runCurrent()
            accounts.failure = null

            viewModel.onAmountChange("250")
            viewModel.submit()
            runCurrent()

            assertIs<DepositUiState.Connecting>(viewModel.state.value)
        }

    @Test
    fun whenTheBackendSaysTheAllowanceIsUsedUpTheFreshFigureIsShown() =
        runTest(dispatcher) {
            accounts.allowance = allowance(remaining = "500.00")
            val viewModel = viewModel()
            runCurrent()
            viewModel.onAmountChange("250")
            deposits.requestFailure = BackendException.IsaAllowanceExceeded("Over the allowance")
            accounts.allowance = allowance(remaining = "100.00")

            viewModel.submit()
            advanceUntilIdle()

            assertEquals(AmountError.OVER_ALLOWANCE, form(viewModel).error)
            assertEquals(gbp("100.00"), form(viewModel).allowance?.remaining)
        }

    @Test
    fun aRetryOfTheSameAmountReusesTheKeyAndAnEditedAmountGetsANewOne() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            viewModel.onAmountChange("250")
            deposits.requestFailure = BackendException.Unreachable()

            viewModel.submit()
            runCurrent()
            assertEquals(Failure.Offline, form(viewModel).failure)
            viewModel.submit()
            runCurrent()
            viewModel.onAmountChange("300")
            assertNull(form(viewModel).failure)
            viewModel.submit()
            runCurrent()

            val keys = deposits.requestCalls.map { it.key }
            assertEquals(keys[0], keys[1])
            assertNotEquals(keys[1], keys[2])
        }

    @Test
    fun aSecondTapWhileSendingDoesNotAskTwice() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            viewModel.onAmountChange("250")

            viewModel.submit()
            viewModel.submit()
            runCurrent()

            assertEquals(1, deposits.requestCalls.size)
        }

    @Test
    fun anAnswerTheBankDidNotGetCanBeSentAgain() =
        runTest(dispatcher) {
            val viewModel = viewModelAtTheBank()
            bank.failure = BackendException.Unavailable("Busy")

            viewModel.approve()
            runCurrent()
            assertEquals(DepositUiState.Bank(gbp("250.00"), failure = Failure.Unavailable), viewModel.state.value)

            bank.failure = null
            viewModel.approve()
            runCurrent()
            assertEquals(DepositUiState.Tracking(gbp("250.00")), viewModel.state.value)
        }

    @Test
    fun aDepositThatTakesTooLongIsLeftToFinishOnItsOwn() =
        runTest(dispatcher) {
            val viewModel = viewModelAtTheBank()
            viewModel.approve()

            advanceTimeBy(61.seconds)

            assertEquals(
                DepositUiState.Finished(gbp("250.00"), DepositOutcome.STILL_PENDING),
                viewModel.state.value,
            )
        }

    @Test
    fun losingTheConnectionWhileWaitingIsNotReportedAsAFailedDeposit() =
        runTest(dispatcher) {
            val viewModel = viewModelAtTheBank()
            viewModel.approve()
            runCurrent()

            deposits.failure = BackendException.Unreachable()
            advanceTimeBy(2.seconds)

            assertEquals(
                DepositUiState.Finished(gbp("250.00"), DepositOutcome.STILL_PENDING),
                viewModel.state.value,
            )
        }

    private fun viewModel(type: AccountType = AccountType.ISA): DepositViewModel {
        accounts.accounts += Account(accountId, CustomerId("c1"), type, "GBP")
        return DepositViewModel(
            potId = potId,
            sessions = FakeSessionRepository(Session(CustomerId("c1"), accountId)),
            accounts = accounts,
            deposits = deposits,
            bank = bank,
        )
    }

    private fun TestScope.viewModelAtTheBank(): DepositViewModel {
        val viewModel = viewModel()
        viewModel.onAmountChange("250")
        viewModel.submit()
        runCurrent()
        bankAsksForApproval()
        advanceTimeBy(2.seconds)
        assertIs<DepositUiState.Bank>(viewModel.state.value)
        return viewModel
    }

    private fun bankAsksForApproval() {
        deposits.payments[depositId] = Payment(depositId, PaymentStatus.AWAITING_AUTHORISATION, "consent-1")
    }

    private fun form(viewModel: DepositViewModel): DepositUiState.Form = assertIs(viewModel.state.value)

    private fun allowance(remaining: String) =
        IsaAllowance("2026/27", gbp("20000.00"), gbp("20000.00") - gbp(remaining), gbp(remaining))

    private fun gbp(amount: String): Money = Money.parse(amount, "GBP")
}

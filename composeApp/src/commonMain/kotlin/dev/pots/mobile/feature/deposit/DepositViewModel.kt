package dev.pots.mobile.feature.deposit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.PaymentStatus
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.polling.PollingSchedule
import dev.pots.mobile.domain.polling.pollUntil
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.BankSandbox
import dev.pots.mobile.domain.repository.DepositRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.toFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** What is wrong with the amount in the form. */
enum class AmountError {
    /** Not a positive amount of money. */
    INVALID,

    /** More than the ISA allowance has left. */
    OVER_ALLOWANCE,
}

/** How a deposit ended, as far as the app could follow it. */
enum class DepositOutcome {
    /** The money is in the pot. */
    SETTLED,

    /** The payment was declined or failed; no money moved. */
    FAILED,

    /** Not finished when the app stopped waiting. It completes on the backend either way. */
    STILL_PENDING,
}

/** The steps of paying money into a pot, in the order the user goes through them. */
sealed interface DepositUiState {
    /**
     * Step 1: how much.
     *
     * @property amount what the user typed, kept as text until the form is sent.
     * @property allowance what the ISA has left this tax year; null for an account without a limit.
     */
    data class Form(
        val amount: String = "",
        val allowance: IsaAllowance? = null,
        val error: AmountError? = null,
        val submitting: Boolean = false,
        val failure: Failure? = null,
    ) : DepositUiState

    /** Step 2: the deposit is taken and the bank is preparing the payment to approve. */
    data class Connecting(
        val amount: Money,
    ) : DepositUiState

    /**
     * Step 3: the user approves or declines at the bank. With a real bank this is the bank's own
     * app; here it is a stand-in.
     *
     * @property working true while the answer is being sent.
     */
    data class Bank(
        val amount: Money,
        val working: Boolean = false,
        val failure: Failure? = null,
    ) : DepositUiState

    /** Step 4: the bank has the answer and the money is on its way. */
    data class Tracking(
        val amount: Money,
    ) : DepositUiState

    /** Step 5: how it ended. */
    data class Finished(
        val amount: Money,
        val outcome: DepositOutcome,
    ) : DepositUiState
}

/**
 * Takes a deposit from the amount to the money arriving in the pot.
 *
 * The backend completes a deposit in the background: it asks the bank for a payment, the customer
 * approves it at the bank, and the bank reports the result. The app follows that by polling.
 *
 * @param schedule how often to ask the backend while waiting.
 * @param patience how long to wait for each background step before giving up watching.
 */
class DepositViewModel(
    private val potId: PotId,
    private val sessions: SessionRepository,
    private val accounts: AccountRepository,
    private val deposits: DepositRepository,
    private val bank: BankSandbox,
    private val schedule: PollingSchedule = PollingSchedule(),
    private val patience: Duration = 60.seconds,
) : ViewModel() {
    private val _state = MutableStateFlow<DepositUiState>(DepositUiState.Form())
    val state: StateFlow<DepositUiState> = _state.asStateFlow()

    /** A retry of the same amount reuses the key, so a timeout cannot take the money twice. */
    private var key = IdempotencyKey.random()
    private var currency = DEFAULT_CURRENCY
    private var deposit: Deposit? = null
    private var consentId: String? = null

    init {
        viewModelScope.launch { loadAllowance() }
    }

    fun onAmountChange(amount: String) {
        val form = _state.value as? DepositUiState.Form ?: return
        if (form.submitting) return
        key = IdempotencyKey.random()
        _state.value =
            form.copy(
                amount = amount.filter { it.isDigit() || it == '.' }.take(MAX_AMOUNT_LENGTH),
                error = null,
                failure = null,
            )
    }

    fun submit() {
        val form = _state.value as? DepositUiState.Form ?: return
        if (form.submitting) return
        val amount = Money.parseOrNull(form.amount, currency)?.takeIf { it.isPositive }
        val error =
            when {
                amount == null -> AmountError.INVALID
                form.allowance?.allows(amount) == false -> AmountError.OVER_ALLOWANCE
                else -> null
            }
        if (amount == null || error != null) {
            _state.value = form.copy(error = error)
            return
        }
        _state.value = form.copy(submitting = true, failure = null)
        viewModelScope.launch {
            try {
                val requested = deposits.requestDeposit(potId, amount, key)
                deposit = requested
                _state.value = DepositUiState.Connecting(amount)
                awaitConsent(requested)
            } catch (_: BackendException.IsaAllowanceExceeded) {
                // Someone else used the allowance in the meantime: show the fresh figure.
                _state.value = form.copy(error = AmountError.OVER_ALLOWANCE)
                loadAllowance()
            } catch (exception: BackendException) {
                _state.value = form.copy(failure = exception.toFailure())
            }
        }
    }

    /** The user approved the payment at the bank. */
    fun approve() = answerBank { bank.authorise(it) }

    /** The user declined the payment at the bank. */
    fun decline() = answerBank { bank.reject(it) }

    private fun answerBank(send: suspend (String) -> Unit) {
        val atBank = _state.value as? DepositUiState.Bank ?: return
        val consent = consentId ?: return
        val requested = deposit ?: return
        if (atBank.working) return
        _state.value = atBank.copy(working = true, failure = null)
        viewModelScope.launch {
            try {
                send(consent)
            } catch (exception: BackendException) {
                _state.value = atBank.copy(working = false, failure = exception.toFailure())
                return@launch
            }
            _state.value = DepositUiState.Tracking(requested.amount)
            awaitOutcome(requested)
        }
    }

    /** Waits until the bank has a payment to approve, or the payment has already ended. */
    private suspend fun awaitConsent(requested: Deposit) {
        val payment =
            watch {
                pollUntil<Payment?>(
                    isFinal = { it != null && (it.consentToAuthorise != null || it.status.isOver) },
                    schedule = schedule,
                ) { deposits.payment(requested.id) }.last()
            }
        val consent = payment?.consentToAuthorise
        if (consent != null) {
            consentId = consent
            _state.value = DepositUiState.Bank(requested.amount)
        } else {
            _state.value = DepositUiState.Finished(requested.amount, payment?.status.toOutcome())
        }
    }

    /** Waits until the deposit has settled or failed. */
    private suspend fun awaitOutcome(requested: Deposit) {
        val final =
            watch {
                pollUntil(isFinal = { it.status.isFinal }, schedule = schedule) {
                    deposits.deposit(potId, requested.id)
                }.last()
            }
        val outcome =
            when (final?.status) {
                DepositStatus.SETTLED -> DepositOutcome.SETTLED
                DepositStatus.FAILED -> DepositOutcome.FAILED
                else -> DepositOutcome.STILL_PENDING
            }
        _state.value = DepositUiState.Finished(requested.amount, outcome)
    }

    /**
     * Runs [poll] for at most [patience]. Running out of time or losing the connection only means
     * the app stops watching: the deposit is safe on the backend, so the answer is "not known yet".
     */
    private suspend fun <T> watch(poll: suspend () -> T): T? =
        try {
            withTimeoutOrNull(patience) { poll() }
        } catch (_: BackendException) {
            null
        }

    private suspend fun loadAllowance() {
        try {
            val account =
                accounts.account(
                    sessions.session
                        .filterNotNull()
                        .first()
                        .accountId,
                )
            currency = account.currency
            if (!account.type.hasContributionLimit) return
            val allowance = accounts.isaAllowance(account.id)
            _state.update { if (it is DepositUiState.Form) it.copy(allowance = allowance) else it }
        } catch (_: BackendException) {
            // The figure is a help, not a gate: the backend checks the allowance on every deposit.
        }
    }

    private val PaymentStatus.isOver: Boolean get() = this == PaymentStatus.SETTLED || this == PaymentStatus.FAILED

    private fun PaymentStatus?.toOutcome(): DepositOutcome =
        when (this) {
            PaymentStatus.SETTLED -> DepositOutcome.SETTLED
            PaymentStatus.FAILED -> DepositOutcome.FAILED
            else -> DepositOutcome.STILL_PENDING
        }

    private companion object {
        const val DEFAULT_CURRENCY = "GBP"
        const val MAX_AMOUNT_LENGTH = 12
    }
}

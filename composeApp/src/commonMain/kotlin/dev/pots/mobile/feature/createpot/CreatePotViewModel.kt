package dev.pots.mobile.feature.createpot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.toFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The create-pot form.
 *
 * @property goal what the user typed, kept as text until the form is sent.
 * @property nameMissing true after an attempt to send the form without a name.
 * @property goalInvalid true after an attempt to send the form without a usable amount.
 * @property createdPotId set once the pot exists; the screen then moves on.
 */
data class CreatePotUiState(
    val name: String = "",
    val goal: String = "",
    val style: InvestmentStyle = InvestmentStyle.BALANCED,
    val nameMissing: Boolean = false,
    val goalInvalid: Boolean = false,
    val saving: Boolean = false,
    val failure: Failure? = null,
    val createdPotId: PotId? = null,
)

/** Validates the form and creates the pot in the account of the current session. */
class CreatePotViewModel(
    private val sessions: SessionRepository,
    private val accounts: AccountRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CreatePotUiState())
    val state: StateFlow<CreatePotUiState> = _state.asStateFlow()

    /**
     * Sending the same key again returns the pot created the first time, whatever the form says
     * by then. So a retry of the same form reuses the key, and any edit gets a new one.
     */
    private var key = IdempotencyKey.random()

    fun onNameChange(name: String) = edit { it.copy(name = name.take(Pot.MAX_NAME_LENGTH), nameMissing = false) }

    fun onGoalChange(goal: String) =
        edit {
            it.copy(
                goal =
                    goal
                        .filter { char ->
                            char.isDigit() || char == '.'
                        }.take(MAX_GOAL_LENGTH),
                goalInvalid = false,
            )
        }

    fun onStyleChange(style: InvestmentStyle) = edit { it.copy(style = style) }

    fun submit() {
        val form = _state.value
        if (form.saving) return
        val name = form.name.trim()
        _state.update { it.copy(saving = true, failure = null) }
        viewModelScope.launch {
            try {
                val account =
                    accounts.account(
                        sessions.session
                            .filterNotNull()
                            .first()
                            .accountId,
                    )
                val goal = Money.parseOrNull(form.goal, account.currency)?.takeIf { it.isPositive }
                if (name.isEmpty() || goal == null) {
                    _state.update { it.copy(saving = false, nameMissing = name.isEmpty(), goalInvalid = goal == null) }
                    return@launch
                }
                val pot = accounts.createPot(account.id, name, goal, form.style, key)
                _state.update { it.copy(saving = false, createdPotId = pot.id) }
            } catch (exception: BackendException) {
                _state.update { it.copy(saving = false, failure = exception.toFailure()) }
            }
        }
    }

    private fun edit(change: (CreatePotUiState) -> CreatePotUiState) {
        if (_state.value.saving) return
        key = IdempotencyKey.random()
        _state.update { change(it).copy(failure = null) }
    }

    private companion object {
        /** Nine digits, a point and two decimals: far more than any goal, and safe to parse. */
        const val MAX_GOAL_LENGTH = 12
    }
}

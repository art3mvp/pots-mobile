package dev.pots.mobile.feature.deposit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.component.PotsCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsSecondaryButton
import dev.pots.mobile.designsystem.component.PotsTextField
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_back_to_pot
import dev.pots.mobile.resources.bank_approve
import dev.pots.mobile.resources.bank_decline
import dev.pots.mobile.resources.bank_name
import dev.pots.mobile.resources.bank_request
import dev.pots.mobile.resources.bank_stand_in
import dev.pots.mobile.resources.deposit_allowance_remaining
import dev.pots.mobile.resources.deposit_amount_invalid
import dev.pots.mobile.resources.deposit_amount_label
import dev.pots.mobile.resources.deposit_amount_over_allowance
import dev.pots.mobile.resources.deposit_bank_note
import dev.pots.mobile.resources.deposit_connecting_body
import dev.pots.mobile.resources.deposit_connecting_title
import dev.pots.mobile.resources.deposit_continue
import dev.pots.mobile.resources.deposit_failed_body
import dev.pots.mobile.resources.deposit_failed_title
import dev.pots.mobile.resources.deposit_pending_body
import dev.pots.mobile.resources.deposit_pending_title
import dev.pots.mobile.resources.deposit_settled_body
import dev.pots.mobile.resources.deposit_settled_title
import dev.pots.mobile.resources.deposit_title
import dev.pots.mobile.resources.deposit_tracking_body
import dev.pots.mobile.resources.deposit_tracking_title
import dev.pots.mobile.ui.BackBar
import dev.pots.mobile.ui.Failure
import dev.pots.mobile.ui.TestTags
import dev.pots.mobile.ui.message
import org.jetbrains.compose.resources.stringResource

/** The deposit screen connected to its view model. [onClose] leads back to the pot. */
@Composable
fun DepositRoute(
    viewModel: DepositViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DepositScreen(
        state = state,
        onAmountChange = viewModel::onAmountChange,
        onSubmit = viewModel::submit,
        onApprove = viewModel::approve,
        onDecline = viewModel::decline,
        onClose = onClose,
    )
}

/** Paying money into a pot, one step at a time: amount, bank approval, waiting, result. */
@Composable
fun DepositScreen(
    state: DepositUiState,
    onAmountChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        when (state) {
            is DepositUiState.Form -> AmountForm(state, onAmountChange, onSubmit, onClose)
            is DepositUiState.Connecting ->
                Waiting(
                    title = stringResource(Res.string.deposit_connecting_title),
                    body = stringResource(Res.string.deposit_connecting_body, state.amount.format()),
                )
            is DepositUiState.Bank -> BankApproval(state, onApprove, onDecline)
            is DepositUiState.Tracking ->
                Waiting(
                    title = stringResource(Res.string.deposit_tracking_title),
                    body = stringResource(Res.string.deposit_tracking_body, state.amount.format()),
                )
            is DepositUiState.Finished -> Result(state, onClose)
        }
    }
}

@Composable
private fun AmountForm(
    state: DepositUiState.Form,
    onAmountChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    BackBar(onBack, Modifier.padding(horizontal = 12.dp))
    Column(
        modifier =
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Title(stringResource(Res.string.deposit_title))
        PotsTextField(
            value = state.amount,
            onValueChange = onAmountChange,
            label = stringResource(Res.string.deposit_amount_label),
            testTag = TestTags.DEPOSIT_AMOUNT,
            error =
                when (state.error) {
                    AmountError.INVALID -> stringResource(Res.string.deposit_amount_invalid)
                    AmountError.OVER_ALLOWANCE -> stringResource(Res.string.deposit_amount_over_allowance)
                    null -> null
                },
            prefix = "£",
            enabled = !state.submitting,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        )
        state.allowance?.let { allowance ->
            Text(
                text =
                    stringResource(
                        Res.string.deposit_allowance_remaining,
                        allowance.remaining.format(),
                        allowance.taxYear,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.failure?.let { FailureText(it) }
        PotsPrimaryButton(
            text = stringResource(Res.string.deposit_continue),
            onClick = onSubmit,
            loading = state.submitting,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(Res.string.deposit_bank_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The stand-in for the bank's own app, drawn as a card so it reads as someone else's screen. */
@Composable
private fun BankApproval(
    state: DepositUiState.Bank,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        PotsCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Title(stringResource(Res.string.bank_name))
                Text(
                    text = stringResource(Res.string.bank_request, state.amount.format()),
                    style = MaterialTheme.typography.bodyLarge,
                )
                state.failure?.let { FailureText(it) }
                PotsPrimaryButton(
                    text = stringResource(Res.string.bank_approve),
                    onClick = onApprove,
                    loading = state.working,
                    modifier = Modifier.fillMaxWidth(),
                )
                PotsSecondaryButton(
                    text = stringResource(Res.string.bank_decline),
                    onClick = onDecline,
                    enabled = !state.working,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Text(
            text = stringResource(Res.string.bank_stand_in),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** A step the user can only wait for. Announced by screen readers when it appears. */
@Composable
private fun Waiting(
    title: String,
    body: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        Title(title)
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Result(
    state: DepositUiState.Finished,
    onClose: () -> Unit,
) {
    val (title, body) =
        when (state.outcome) {
            DepositOutcome.SETTLED -> Res.string.deposit_settled_title to Res.string.deposit_settled_body
            DepositOutcome.FAILED -> Res.string.deposit_failed_title to Res.string.deposit_failed_body
            DepositOutcome.STILL_PENDING -> Res.string.deposit_pending_title to Res.string.deposit_pending_body
        }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Title(stringResource(title))
            Text(
                text = stringResource(body, state.amount.format()),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        PotsPrimaryButton(
            text = stringResource(Res.string.action_back_to_pot),
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Title(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun FailureText(failure: Failure) {
    Text(
        text = failure.message(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

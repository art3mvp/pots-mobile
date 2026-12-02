package dev.pots.mobile.feature.invest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import dev.pots.mobile.designsystem.component.PotsChoiceCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsTextField
import dev.pots.mobile.designsystem.component.RiskNotice
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_back_to_pot
import dev.pots.mobile.resources.invest_dealing
import dev.pots.mobile.resources.invest_estimate
import dev.pots.mobile.resources.invest_fund_label
import dev.pots.mobile.resources.invest_fund_price
import dev.pots.mobile.resources.invest_fund_price_held
import dev.pots.mobile.resources.invest_not_enough_cash
import dev.pots.mobile.resources.invest_not_enough_units
import dev.pots.mobile.resources.invest_placed_buy
import dev.pots.mobile.resources.invest_placed_note
import dev.pots.mobile.resources.invest_placed_sell
import dev.pots.mobile.resources.invest_placed_title
import dev.pots.mobile.resources.invest_quantity_invalid
import dev.pots.mobile.resources.invest_quantity_label
import dev.pots.mobile.resources.invest_side_label
import dev.pots.mobile.resources.invest_submit
import dev.pots.mobile.resources.invest_title
import dev.pots.mobile.resources.order_side_buy
import dev.pots.mobile.resources.order_side_buy_description
import dev.pots.mobile.resources.order_side_sell
import dev.pots.mobile.resources.order_side_sell_description
import dev.pots.mobile.resources.pot_cash_label
import dev.pots.mobile.resources.pot_holding_units
import dev.pots.mobile.ui.BackBar
import dev.pots.mobile.ui.FailurePanel
import dev.pots.mobile.ui.LoadingPanel
import dev.pots.mobile.ui.TestTags
import dev.pots.mobile.ui.display
import dev.pots.mobile.ui.message
import org.jetbrains.compose.resources.stringResource

/** The invest screen connected to its view model. [onClose] leads back to the pot. */
@Composable
fun InvestRoute(
    viewModel: InvestViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    InvestScreen(
        state = state,
        onSideChange = viewModel::onSideChange,
        onInstrumentChange = viewModel::onInstrumentChange,
        onQuantityChange = viewModel::onQuantityChange,
        onSubmit = viewModel::submit,
        onRetry = viewModel::load,
        onClose = onClose,
    )
}

/** Buying or selling units of a fund for a pot: one order, then its confirmation. */
@Composable
fun InvestScreen(
    state: InvestUiState,
    onSideChange: (OrderSide) -> Unit,
    onInstrumentChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        if (state !is InvestUiState.Placed) BackBar(onClose, Modifier.padding(horizontal = 12.dp))
        when (state) {
            InvestUiState.Loading -> LoadingPanel()
            is InvestUiState.Error -> FailurePanel(state.failure, onRetry)
            is InvestUiState.Form ->
                Column(
                    modifier =
                        Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    OrderForm(state, onSideChange, onInstrumentChange, onQuantityChange, onSubmit)
                }
            is InvestUiState.Placed -> Confirmation(state, onClose)
        }
    }
}

@Composable
private fun OrderForm(
    state: InvestUiState.Form,
    onSideChange: (OrderSide) -> Unit,
    onInstrumentChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(Res.string.invest_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.pot_cash_label) + ": " + state.cash.format(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    SideChoice(state, onSideChange)
    FundChoice(state, onInstrumentChange)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PotsTextField(
            value = state.quantity,
            onValueChange = onQuantityChange,
            label = stringResource(Res.string.invest_quantity_label),
            testTag = TestTags.ORDER_QUANTITY,
            error = state.errorMessage(),
            enabled = !state.placing,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        )
        state.estimate?.let { estimate ->
            Note(
                text = stringResource(Res.string.invest_estimate, estimate.format()),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Note(stringResource(Res.string.invest_dealing, state.dealingDate.display()))
    }
    state.failure?.let { failure ->
        Text(
            text = failure.message(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    PotsPrimaryButton(
        text = stringResource(Res.string.invest_submit),
        onClick = onSubmit,
        loading = state.placing,
        modifier = Modifier.fillMaxWidth(),
    )
    RiskNotice()
}

@Composable
private fun InvestUiState.Form.errorMessage(): String? =
    when (error) {
        QuantityError.INVALID -> stringResource(Res.string.invest_quantity_invalid)
        QuantityError.NOT_ENOUGH_CASH -> stringResource(Res.string.invest_not_enough_cash, estimate?.format().orEmpty())
        QuantityError.NOT_ENOUGH_UNITS -> stringResource(Res.string.invest_not_enough_units, selected.held.toString())
        null -> null
    }

@Composable
private fun SideChoice(
    state: InvestUiState.Form,
    onSideChange: (OrderSide) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label(stringResource(Res.string.invest_side_label))
        Row(modifier = Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OrderSide.entries.forEach { side ->
                val buy = side == OrderSide.BUY
                PotsChoiceCard(
                    title = stringResource(if (buy) Res.string.order_side_buy else Res.string.order_side_sell),
                    description =
                        stringResource(
                            if (buy) Res.string.order_side_buy_description else Res.string.order_side_sell_description,
                        ),
                    selected = side == state.side,
                    onSelect = { onSideChange(side) },
                    modifier = Modifier.weight(1f),
                    enabled = !state.placing,
                )
            }
        }
    }
}

@Composable
private fun FundChoice(
    state: InvestUiState.Form,
    onInstrumentChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label(stringResource(Res.string.invest_fund_label))
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.choices.forEach { choice ->
                val price = choice.instrument.indicativePrice.format()
                PotsChoiceCard(
                    title = choice.instrument.name,
                    description =
                        if (choice.held.isZero) {
                            stringResource(Res.string.invest_fund_price, price)
                        } else {
                            val held = stringResource(Res.string.pot_holding_units, choice.held.toString())
                            stringResource(Res.string.invest_fund_price_held, price, held)
                        },
                    selected = choice == state.selected,
                    onSelect = { onInstrumentChange(choice.instrument.isin) },
                    enabled = !state.placing,
                )
            }
        }
    }
}

@Composable
private fun Confirmation(
    state: InvestUiState.Placed,
    onClose: () -> Unit,
) {
    val sentence =
        if (state.order.side ==
            OrderSide.BUY
        ) {
            Res.string.invest_placed_buy
        } else {
            Res.string.invest_placed_sell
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
            Text(
                text = stringResource(Res.string.invest_placed_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text =
                    stringResource(
                        sentence,
                        state.order.quantity.toString(),
                        state.instrumentName,
                        state.order.dealingDate.display(),
                    ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Note(stringResource(Res.string.invest_placed_note))
        }
        PotsPrimaryButton(
            text = stringResource(Res.string.action_back_to_pot),
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
}

@Composable
private fun Note(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

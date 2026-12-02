package dev.pots.mobile.feature.potdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.component.PotsCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsProgressBar
import dev.pots.mobile.designsystem.component.PotsSecondaryButton
import dev.pots.mobile.designsystem.component.RiskNotice
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.OrderSide
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.order_buy
import dev.pots.mobile.resources.order_deals_on
import dev.pots.mobile.resources.order_sell
import dev.pots.mobile.resources.pot_add_money
import dev.pots.mobile.resources.pot_cash_label
import dev.pots.mobile.resources.pot_deposits_title
import dev.pots.mobile.resources.pot_goal_progress
import dev.pots.mobile.resources.pot_holding_units
import dev.pots.mobile.resources.pot_holdings_empty
import dev.pots.mobile.resources.pot_holdings_title
import dev.pots.mobile.resources.pot_invest
import dev.pots.mobile.resources.pot_orders_title
import dev.pots.mobile.resources.pot_value_label
import dev.pots.mobile.ui.BackBar
import dev.pots.mobile.ui.FailurePanel
import dev.pots.mobile.ui.LoadingPanel
import dev.pots.mobile.ui.display
import dev.pots.mobile.ui.label
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val PERCENT = 100

/**
 * The pot screen connected to its view model. It reloads every time it comes back into view and
 * stays current for as long as it is.
 */
@Composable
fun PotDetailRoute(
    viewModel: PotDetailViewModel,
    onBack: () -> Unit,
    onAddMoney: () -> Unit,
    onInvest: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { viewModel.pause() }
    }
    PotDetailScreen(
        state = state,
        onRetry = viewModel::refresh,
        onBack = onBack,
        onAddMoney = onAddMoney,
        onInvest = onInvest,
    )
}

/** One pot: its value and progress, what it holds, and what has been paid in and ordered. */
@Composable
fun PotDetailScreen(
    state: PotDetailUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onAddMoney: () -> Unit,
    onInvest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        BackBar(onBack, Modifier.padding(horizontal = 12.dp))
        when (state) {
            PotDetailUiState.Loading -> LoadingPanel()
            is PotDetailUiState.Error -> FailurePanel(state.failure, onRetry)
            is PotDetailUiState.Content -> PotContent(state, onAddMoney, onInvest)
        }
    }
}

@Composable
private fun PotContent(
    state: PotDetailUiState.Content,
    onAddMoney: () -> Unit,
    onInvest: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "summary") { PotSummary(state) }
        item(key = "actions") {
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PotsPrimaryButton(
                    text = stringResource(Res.string.pot_add_money),
                    onClick = onAddMoney,
                    modifier = Modifier.weight(1f),
                )
                PotsSecondaryButton(
                    text = stringResource(Res.string.pot_invest),
                    onClick = onInvest,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item(key = "holdings") { Holdings(state) }
        if (state.orders.isNotEmpty()) {
            item(key = "orders-title") { SectionTitle(stringResource(Res.string.pot_orders_title)) }
            items(state.orders, key = { "order-${it.order.id.value}" }) { OrderRow(it) }
        }
        if (state.deposits.isNotEmpty()) {
            item(key = "deposits-title") { SectionTitle(stringResource(Res.string.pot_deposits_title)) }
            items(state.deposits, key = { "deposit-${it.id.value}" }) { DepositRow(it) }
        }
        item(key = "risk") { RiskNotice(Modifier.padding(top = 8.dp)) }
    }
}

@Composable
private fun PotSummary(state: PotDetailUiState.Content) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = state.pot.style.label(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = state.pot.name,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(12.dp))
        Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Text(
                text = stringResource(Res.string.pot_value_label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = state.value.format(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(8.dp))
        PotsProgressBar(progress = state.progress)
        Text(
            text =
                stringResource(
                    Res.string.pot_goal_progress,
                    (state.progress * PERCENT).roundToInt(),
                    state.pot.goal.format(),
                ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Holdings(state: PotDetailUiState.Content) {
    PotsCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Line(
                title = stringResource(Res.string.pot_cash_label),
                detail = null,
                amount = state.cash.format(),
            )
            Text(
                text = stringResource(Res.string.pot_holdings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            if (state.holdings.isEmpty()) {
                Text(
                    text = stringResource(Res.string.pot_holdings_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.holdings.forEach { holding ->
                Line(
                    title = holding.name,
                    detail = stringResource(Res.string.pot_holding_units, holding.quantity.toString()),
                    amount = holding.value.format(),
                )
            }
        }
    }
}

@Composable
private fun OrderRow(line: OrderLine) {
    val order = line.order
    val what =
        stringResource(
            if (order.side == OrderSide.BUY) Res.string.order_buy else Res.string.order_sell,
            order.quantity.toString(),
            line.instrumentName,
        )
    val status =
        if (order.status.isFinal) {
            order.status.label()
        } else {
            order.status.label() + ". " + stringResource(Res.string.order_deals_on, order.dealingDate.display())
        }
    Line(title = what, detail = status, amount = null)
}

@Composable
private fun DepositRow(deposit: Deposit) {
    Line(title = deposit.status.label(), detail = deposit.taxYear, amount = deposit.amount.format())
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 12.dp).semantics { heading() },
    )
}

/** A title with an optional second line on the left and an optional amount on the right. */
@Composable
private fun Line(
    title: String,
    detail: String?,
    amount: String?,
) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (detail != null) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (amount != null) {
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

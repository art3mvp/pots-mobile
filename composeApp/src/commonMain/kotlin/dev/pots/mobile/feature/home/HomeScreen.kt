package dev.pots.mobile.feature.home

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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.component.PotsCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsProgressBar
import dev.pots.mobile.designsystem.component.PotsTextButton
import dev.pots.mobile.designsystem.component.RiskNotice
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_settings
import dev.pots.mobile.resources.home_create_first_pot
import dev.pots.mobile.resources.home_create_pot
import dev.pots.mobile.resources.home_empty_body
import dev.pots.mobile.resources.home_empty_title
import dev.pots.mobile.resources.home_pot_description
import dev.pots.mobile.resources.home_pot_goal
import dev.pots.mobile.resources.home_title
import dev.pots.mobile.resources.home_total_label
import dev.pots.mobile.ui.FailurePanel
import dev.pots.mobile.ui.LoadingPanel
import dev.pots.mobile.ui.label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** From this text size on, a pot's name and its value no longer fit next to each other. */
private const val LARGE_TEXT_SCALE = 1.3f

/** The home screen connected to its view model. It reloads every time it comes back into view. */
@Composable
fun HomeRoute(
    onCreatePot: () -> Unit,
    onOpenPot: (PotId) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    HomeScreen(
        state = state,
        onRetry = viewModel::refresh,
        onCreatePot = onCreatePot,
        onOpenPot = onOpenPot,
        onOpenSettings = onOpenSettings,
    )
}

/** The account at a glance: what it is worth in total, and every pot with its progress. */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onRetry: () -> Unit,
    onCreatePot: () -> Unit,
    onOpenPot: (PotId) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        // Above every state, so a backend that cannot be reached can still be changed.
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.End) {
            PotsTextButton(text = stringResource(Res.string.action_settings), onClick = onOpenSettings)
        }
        when (state) {
            HomeUiState.Loading -> LoadingPanel()
            is HomeUiState.Error -> FailurePanel(state.failure, onRetry)
            is HomeUiState.Content -> HomeContent(state, onCreatePot, onOpenPot)
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState.Content,
    onCreatePot: () -> Unit,
    onOpenPot: (PotId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") { HomeHeader(state) }
        if (state.pots.isEmpty()) {
            item(key = "empty") { EmptyPots() }
        } else {
            items(state.pots, key = { it.pot.id.value }) { summary ->
                PotRow(summary = summary, onClick = { onOpenPot(summary.pot.id) })
            }
        }
        item(key = "create") {
            PotsPrimaryButton(
                text =
                    stringResource(
                        if (state.pots.isEmpty()) Res.string.home_create_first_pot else Res.string.home_create_pot,
                    ),
                onClick = onCreatePot,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
        item(key = "risk") { RiskNotice() }
    }
}

@Composable
private fun HomeHeader(state: HomeUiState.Content) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = state.accountType.label(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.home_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(16.dp))
        // Read as one phrase by a screen reader: "Total value, £12,480.00".
        Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Text(
                text = stringResource(Res.string.home_total_label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = state.total.format(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun EmptyPots() {
    PotsCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.home_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PotRow(
    summary: PotSummary,
    onClick: () -> Unit,
) {
    val pot = summary.pot
    val description =
        stringResource(
            Res.string.home_pot_description,
            pot.name,
            pot.style.label(),
            summary.value.format(),
            pot.goal.format(),
        )
    PotsCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        // The card is one button for a screen reader, described in a single sentence.
        Column(
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Side by side there is no room for both once the text is large, so they stack.
            if (LocalDensity.current.fontScale > LARGE_TEXT_SCALE) {
                PotName(pot)
                PotValue(summary, Alignment.Start)
            } else {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PotName(pot, Modifier.weight(1f))
                    PotValue(summary, Alignment.End)
                }
            }
            PotsProgressBar(progress = summary.progress)
        }
    }
}

@Composable
private fun PotName(
    pot: Pot,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = pot.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = pot.style.label(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PotValue(
    summary: PotSummary,
    alignment: Alignment.Horizontal,
) {
    Column(horizontalAlignment = alignment) {
        Text(
            text = summary.value.format(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(Res.string.home_pot_goal, summary.pot.goal.format()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

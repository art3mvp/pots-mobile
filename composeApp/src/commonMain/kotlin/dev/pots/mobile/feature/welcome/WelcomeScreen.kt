package dev.pots.mobile.feature.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.component.PotsChoiceCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsTextButton
import dev.pots.mobile.designsystem.component.RiskNotice
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.account_type_gia_description
import dev.pots.mobile.resources.account_type_isa_description
import dev.pots.mobile.resources.action_settings
import dev.pots.mobile.resources.app_name
import dev.pots.mobile.resources.welcome_body
import dev.pots.mobile.resources.welcome_choose_account
import dev.pots.mobile.resources.welcome_demo_note
import dev.pots.mobile.resources.welcome_open_account
import dev.pots.mobile.resources.welcome_title
import dev.pots.mobile.ui.label
import dev.pots.mobile.ui.message
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The welcome screen connected to its view model. */
@Composable
fun WelcomeRoute(
    onOpenSettings: () -> Unit,
    viewModel: WelcomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WelcomeScreen(
        state = state,
        onSelect = viewModel::select,
        onOpenAccount = viewModel::openAccount,
        onOpenSettings = onOpenSettings,
    )
}

/** First screen of the app: says what it does and opens the demo account. */
@Composable
fun WelcomeScreen(
    state: WelcomeUiState,
    onSelect: (AccountType) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WelcomeIntro()
        Text(
            text = stringResource(Res.string.welcome_choose_account),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AccountType.entries.forEach { type ->
                PotsChoiceCard(
                    title = type.label(),
                    description =
                        stringResource(
                            when (type) {
                                AccountType.ISA -> Res.string.account_type_isa_description
                                AccountType.GIA -> Res.string.account_type_gia_description
                            },
                        ),
                    selected = state.selectedType == type,
                    onSelect = { onSelect(type) },
                    enabled = !state.opening,
                )
            }
        }
        state.failure?.let { failure ->
            Text(
                text = failure.message(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(8.dp))
        PotsPrimaryButton(
            text = stringResource(Res.string.welcome_open_account),
            onClick = onOpenAccount,
            loading = state.opening,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(Res.string.welcome_demo_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RiskNotice()
        PotsTextButton(text = stringResource(Res.string.action_settings), onClick = onOpenSettings)
    }
}

/** Name of the app and what it is for. */
@Composable
private fun WelcomeIntro() {
    Text(
        text = stringResource(Res.string.app_name),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(24.dp))
    Text(
        text = stringResource(Res.string.welcome_title),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() },
    )
    Text(
        text = stringResource(Res.string.welcome_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(8.dp))
}

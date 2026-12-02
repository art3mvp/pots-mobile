package dev.pots.mobile.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.component.PotsChoiceCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsSecondaryButton
import dev.pots.mobile.designsystem.component.PotsTextButton
import dev.pots.mobile.designsystem.component.PotsTextField
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_cancel
import dev.pots.mobile.resources.settings_backend_in_use
import dev.pots.mobile.resources.settings_backend_label
import dev.pots.mobile.resources.settings_backend_local
import dev.pots.mobile.resources.settings_backend_local_description
import dev.pots.mobile.resources.settings_backend_note
import dev.pots.mobile.resources.settings_backend_other
import dev.pots.mobile.resources.settings_backend_other_description
import dev.pots.mobile.resources.settings_backend_url_invalid
import dev.pots.mobile.resources.settings_backend_url_label
import dev.pots.mobile.resources.settings_backend_use
import dev.pots.mobile.resources.settings_start_over
import dev.pots.mobile.resources.settings_start_over_body
import dev.pots.mobile.resources.settings_start_over_confirm
import dev.pots.mobile.resources.settings_start_over_title
import dev.pots.mobile.resources.settings_theme_label
import dev.pots.mobile.resources.settings_title
import dev.pots.mobile.resources.theme_dark
import dev.pots.mobile.resources.theme_light
import dev.pots.mobile.resources.theme_system
import dev.pots.mobile.ui.BackBar
import dev.pots.mobile.ui.TestTags
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The settings screen connected to its view model. */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onThemeChange = viewModel::onThemeChange,
        onUseLocalBackend = viewModel::useLocalBackend,
        onUseAnotherBackend = viewModel::useAnotherBackend,
        onBackendUrlChange = viewModel::onBackendUrlChange,
        onSaveBackendUrl = viewModel::saveBackendUrl,
        onAskToStartOver = viewModel::askToStartOver,
        onCancelStartOver = viewModel::cancelStartOver,
        onStartOver = viewModel::startOver,
        onBack = onBack,
    )
}

/** How the app looks, which backend it talks to, and a way to start over. */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onThemeChange: (ThemeChoice) -> Unit,
    onUseLocalBackend: () -> Unit,
    onUseAnotherBackend: () -> Unit,
    onBackendUrlChange: (String) -> Unit,
    onSaveBackendUrl: () -> Unit,
    onAskToStartOver: () -> Unit,
    onCancelStartOver: () -> Unit,
    onStartOver: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        BackBar(onBack, Modifier.padding(horizontal = 12.dp))
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            ThemeSection(state.theme, onThemeChange)
            BackendSection(state, onUseLocalBackend, onUseAnotherBackend, onBackendUrlChange, onSaveBackendUrl)
            if (state.hasAccount) {
                StartOverSection(state.confirmingStartOver, onAskToStartOver, onCancelStartOver, onStartOver)
            }
        }
    }
}

@Composable
private fun ThemeSection(
    selected: ThemeChoice,
    onThemeChange: (ThemeChoice) -> Unit,
) {
    Section(stringResource(Res.string.settings_theme_label)) {
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeChoice.entries.forEach { theme ->
                PotsChoiceCard(
                    title =
                        stringResource(
                            when (theme) {
                                ThemeChoice.SYSTEM -> Res.string.theme_system
                                ThemeChoice.LIGHT -> Res.string.theme_light
                                ThemeChoice.DARK -> Res.string.theme_dark
                            },
                        ),
                    description = null,
                    selected = theme == selected,
                    onSelect = { onThemeChange(theme) },
                )
            }
        }
    }
}

@Composable
private fun BackendSection(
    state: SettingsUiState,
    onUseLocalBackend: () -> Unit,
    onUseAnotherBackend: () -> Unit,
    onBackendUrlChange: (String) -> Unit,
    onSaveBackendUrl: () -> Unit,
) {
    Section(stringResource(Res.string.settings_backend_label)) {
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PotsChoiceCard(
                title = stringResource(Res.string.settings_backend_local),
                description = stringResource(Res.string.settings_backend_local_description, state.localBackendUrl),
                selected = !state.usesAnotherBackend,
                onSelect = onUseLocalBackend,
            )
            PotsChoiceCard(
                title = stringResource(Res.string.settings_backend_other),
                description = stringResource(Res.string.settings_backend_other_description),
                selected = state.usesAnotherBackend,
                onSelect = onUseAnotherBackend,
            )
        }
        if (state.usesAnotherBackend) {
            PotsTextField(
                value = state.backendUrl,
                onValueChange = onBackendUrlChange,
                label = stringResource(Res.string.settings_backend_url_label),
                testTag = TestTags.BACKEND_URL,
                error =
                    if (state.backendUrlInvalid) stringResource(Res.string.settings_backend_url_invalid) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            )
            if (state.backendUrlInUse) {
                Note(
                    text = stringResource(Res.string.settings_backend_in_use),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            } else {
                PotsSecondaryButton(
                    text = stringResource(Res.string.settings_backend_use),
                    onClick = onSaveBackendUrl,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (state.hasAccount) Note(stringResource(Res.string.settings_backend_note))
    }
}

@Composable
private fun StartOverSection(
    confirming: Boolean,
    onAskToStartOver: () -> Unit,
    onCancelStartOver: () -> Unit,
    onStartOver: () -> Unit,
) {
    Section(stringResource(Res.string.settings_start_over_title)) {
        Note(stringResource(Res.string.settings_start_over_body))
        if (confirming) {
            PotsPrimaryButton(
                text = stringResource(Res.string.settings_start_over_confirm),
                onClick = onStartOver,
                modifier = Modifier.fillMaxWidth(),
            )
            PotsTextButton(text = stringResource(Res.string.action_cancel), onClick = onCancelStartOver)
        } else {
            PotsSecondaryButton(
                text = stringResource(Res.string.settings_start_over),
                onClick = onAskToStartOver,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun Note(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

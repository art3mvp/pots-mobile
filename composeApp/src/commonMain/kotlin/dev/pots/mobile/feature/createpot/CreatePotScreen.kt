package dev.pots.mobile.feature.createpot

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.component.PotsChoiceCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsTextField
import dev.pots.mobile.designsystem.component.RiskNotice
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.create_pot_goal_invalid
import dev.pots.mobile.resources.create_pot_goal_label
import dev.pots.mobile.resources.create_pot_name_blank
import dev.pots.mobile.resources.create_pot_name_label
import dev.pots.mobile.resources.create_pot_style_label
import dev.pots.mobile.resources.create_pot_submit
import dev.pots.mobile.resources.create_pot_title
import dev.pots.mobile.resources.style_adventurous_description
import dev.pots.mobile.resources.style_balanced_description
import dev.pots.mobile.resources.style_cautious_description
import dev.pots.mobile.ui.BackBar
import dev.pots.mobile.ui.TestTags
import dev.pots.mobile.ui.label
import dev.pots.mobile.ui.message
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The create-pot screen connected to its view model. Calls [onCreated] once the pot exists. */
@Composable
fun CreatePotRoute(
    onBack: () -> Unit,
    onCreated: (PotId) -> Unit,
    viewModel: CreatePotViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.createdPotId) { state.createdPotId?.let(onCreated) }
    CreatePotScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onGoalChange = viewModel::onGoalChange,
        onStyleChange = viewModel::onStyleChange,
        onSubmit = viewModel::submit,
        onBack = onBack,
    )
}

/** A short form: what the pot is for, how much it should reach and how it is invested. */
@Composable
fun CreatePotScreen(
    state: CreatePotUiState,
    onNameChange: (String) -> Unit,
    onGoalChange: (String) -> Unit,
    onStyleChange: (InvestmentStyle) -> Unit,
    onSubmit: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CreatePotForm(state, onNameChange, onGoalChange, onStyleChange, onSubmit)
        }
    }
}

@Composable
private fun CreatePotForm(
    state: CreatePotUiState,
    onNameChange: (String) -> Unit,
    onGoalChange: (String) -> Unit,
    onStyleChange: (InvestmentStyle) -> Unit,
    onSubmit: () -> Unit,
) {
    Text(
        text = stringResource(Res.string.create_pot_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() },
    )
    PotsTextField(
        value = state.name,
        onValueChange = onNameChange,
        label = stringResource(Res.string.create_pot_name_label),
        testTag = TestTags.POT_NAME,
        error = if (state.nameMissing) stringResource(Res.string.create_pot_name_blank) else null,
        enabled = !state.saving,
        keyboardOptions =
            KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
    )
    PotsTextField(
        value = state.goal,
        onValueChange = onGoalChange,
        label = stringResource(Res.string.create_pot_goal_label),
        testTag = TestTags.POT_GOAL,
        error = if (state.goalInvalid) stringResource(Res.string.create_pot_goal_invalid) else null,
        prefix = "£",
        enabled = !state.saving,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
    )
    StyleChoice(selected = state.style, enabled = !state.saving, onSelect = onStyleChange)
    state.failure?.let { failure ->
        Text(
            text = failure.message(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    PotsPrimaryButton(
        text = stringResource(Res.string.create_pot_submit),
        onClick = onSubmit,
        loading = state.saving,
        modifier = Modifier.fillMaxWidth(),
    )
    RiskNotice()
}

@Composable
private fun StyleChoice(
    selected: InvestmentStyle,
    enabled: Boolean,
    onSelect: (InvestmentStyle) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.create_pot_style_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InvestmentStyle.entries.forEach { style ->
                PotsChoiceCard(
                    title = style.label(),
                    description =
                        stringResource(
                            when (style) {
                                InvestmentStyle.CAUTIOUS -> Res.string.style_cautious_description
                                InvestmentStyle.BALANCED -> Res.string.style_balanced_description
                                InvestmentStyle.ADVENTUROUS -> Res.string.style_adventurous_description
                            },
                        ),
                    selected = style == selected,
                    onSelect = { onSelect(style) },
                    enabled = enabled,
                )
            }
        }
    }
}

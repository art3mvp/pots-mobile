package dev.pots.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.pots.mobile.designsystem.component.PotsSecondaryButton
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_back
import dev.pots.mobile.resources.coming_soon_body
import dev.pots.mobile.resources.coming_soon_title
import org.jetbrains.compose.resources.stringResource

/** Stands in for a screen that is not built yet, so navigation can be wired and tried. */
@Composable
fun ComingSoonScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.coming_soon_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(Res.string.coming_soon_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PotsSecondaryButton(text = stringResource(Res.string.action_back), onClick = onBack)
    }
}

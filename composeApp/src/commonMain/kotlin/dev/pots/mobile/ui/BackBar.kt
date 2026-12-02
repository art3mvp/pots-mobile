package dev.pots.mobile.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.pots.mobile.designsystem.component.PotsTextButton
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_back
import org.jetbrains.compose.resources.stringResource

/** The way back to the previous screen, at the top of every screen that has one. */
@Composable
fun BackBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        PotsTextButton(text = stringResource(Res.string.action_back), onClick = onBack)
    }
}

package dev.pots.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.pots.mobile.designsystem.component.PotsSecondaryButton
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.action_try_again
import dev.pots.mobile.resources.state_loading
import org.jetbrains.compose.resources.stringResource

/** Fills the screen while its content is being fetched. */
@Composable
fun LoadingPanel(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.state_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.semantics { contentDescription = description },
        )
    }
}

/** Fills the screen when its content could not be fetched, with a way to try again. */
@Composable
fun FailurePanel(
    failure: Failure,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = failure.message(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        PotsSecondaryButton(text = stringResource(Res.string.action_try_again), onClick = onRetry)
    }
}

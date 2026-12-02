package dev.pots.mobile.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

private val BarHeight = 8.dp
private const val TRACK_ALPHA = 0.12f

/**
 * Shows how far a pot is towards its goal.
 *
 * @param progress fraction reached; values outside 0 to 1 are drawn as empty or full.
 */
@Composable
fun PotsProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier.fillMaxWidth().height(BarHeight),
        color = MaterialTheme.colorScheme.secondary,
        // Translucent, so the track shows on the page background and on a card alike.
        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = TRACK_ALPHA),
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

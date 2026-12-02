package dev.pots.mobile.feature

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import dev.pots.mobile.designsystem.theme.PotsTheme

/** Tolerates the small anti-aliasing differences between machines. */
private val Options =
    RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f),
    )

/**
 * Renders a screen on the app's background. `verifyRoborazziAndroidHostTest` compares the result
 * with the reference image `src/androidHostTest/screenshots/<name>.png`, and
 * `recordRoborazziAndroidHostTest` replaces it.
 */
internal fun capture(
    name: String,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    captureRoboImage(
        filePath = "src/androidHostTest/screenshots/$name.png",
        roborazziOptions = Options,
    ) {
        PotsTheme(darkTheme = darkTheme) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                content()
            }
        }
    }
}

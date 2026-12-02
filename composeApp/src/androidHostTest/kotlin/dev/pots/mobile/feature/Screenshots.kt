package dev.pots.mobile.feature

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
 *
 * @param fontScale the text size the user chose on the device; 2 is the largest Android offers.
 */
internal fun capture(
    name: String,
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    captureRoboImage(
        filePath = "src/androidHostTest/screenshots/$name.png",
        roborazziOptions = Options,
    ) {
        PotsTheme(darkTheme = darkTheme) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                    content()
                }
            }
        }
    }
}

package dev.pots.mobile.designsystem

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import dev.pots.mobile.designsystem.gallery.ComponentGallery
import dev.pots.mobile.designsystem.theme.PotsTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the component gallery in both themes. `verifyRoborazziAndroidHostTest` compares the result
 * with the reference images under `src/androidHostTest/screenshots`, and
 * `recordRoborazziAndroidHostTest` replaces them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h1000dp-xhdpi")
class ComponentGalleryScreenshotTest {
    @Test
    fun lightTheme() = capture(name = "gallery_light", darkTheme = false)

    @Test
    fun darkTheme() = capture(name = "gallery_dark", darkTheme = true)

    private fun capture(
        name: String,
        darkTheme: Boolean,
    ) {
        captureRoboImage(
            filePath = "src/androidHostTest/screenshots/$name.png",
            roborazziOptions = Options,
        ) {
            PotsTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ComponentGallery()
                }
            }
        }
    }

    private companion object {
        /** Tolerates the small anti-aliasing differences between machines. */
        val Options =
            RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f),
            )
    }
}

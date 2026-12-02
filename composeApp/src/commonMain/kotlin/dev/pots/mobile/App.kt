package dev.pots.mobile

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.pots.mobile.designsystem.gallery.ComponentGallery
import dev.pots.mobile.designsystem.theme.PotsTheme

/**
 * Root of the user interface shared by Android and iOS. Until the first screens exist it shows the
 * component gallery, so the design system can be reviewed on both platforms.
 */
@Composable
fun App() {
    PotsTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            ComponentGallery(
                modifier = Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()),
            )
        }
    }
}

package dev.pots.mobile.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Cream = Color(0xFFFAF8F3)
private val DarkBrown = Color(0xFF33210F)
private val SoftGreen = Color(0xFFBFDDA6)

private val LightColors =
    lightColorScheme(
        primary = SoftGreen,
        onPrimary = DarkBrown,
        background = Cream,
        onBackground = DarkBrown,
        surface = Cream,
        onSurface = DarkBrown,
    )

/** Applies the Pots look to [content]. */
@Composable
fun PotsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}

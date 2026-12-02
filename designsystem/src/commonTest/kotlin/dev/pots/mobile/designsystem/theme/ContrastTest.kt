package dev.pots.mobile.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContrastTest {
    @Test
    fun blackOnWhiteHasTheMaximumRatio() {
        assertEquals(21.0, contrastRatio(Color.Black, Color.White), absoluteTolerance = 0.01)
    }

    @Test
    fun aColourAgainstItselfHasTheMinimumRatio() {
        assertEquals(1.0, contrastRatio(PotsPalette.Cream, PotsPalette.Cream), absoluteTolerance = 0.01)
    }

    @Test
    fun lightSchemeTextMeetsLevelAA() = assertTextPairsMeetLevelAA(LightColors)

    @Test
    fun darkSchemeTextMeetsLevelAA() = assertTextPairsMeetLevelAA(DarkColors)

    private fun assertTextPairsMeetLevelAA(scheme: ColorScheme) {
        val pairs =
            with(scheme) {
                mapOf(
                    "onBackground on background" to (onBackground to background),
                    "onSurface on surface" to (onSurface to surface),
                    "onSurface on surfaceVariant" to (onSurface to surfaceVariant),
                    "onSurfaceVariant on surface" to (onSurfaceVariant to surface),
                    "onSurfaceVariant on surfaceVariant" to (onSurfaceVariant to surfaceVariant),
                    "onPrimary on primary" to (onPrimary to primary),
                    "onSecondary on secondary" to (onSecondary to secondary),
                    "tertiary on background" to (tertiary to background),
                    "onTertiary on tertiary" to (onTertiary to tertiary),
                    "error on background" to (error to background),
                    "onError on error" to (onError to error),
                    "onErrorContainer on errorContainer" to (onErrorContainer to errorContainer),
                )
            }

        pairs.forEach { (name, colours) ->
            val ratio = contrastRatio(colours.first, colours.second)
            assertTrue(ratio >= MIN_TEXT_CONTRAST, "$name has contrast $ratio, below $MIN_TEXT_CONTRAST")
        }
    }
}

package dev.pots.mobile.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.pots.mobile.designsystem.resources.Res
import dev.pots.mobile.designsystem.resources.open_sans_bold
import dev.pots.mobile.designsystem.resources.open_sans_regular
import dev.pots.mobile.designsystem.resources.open_sans_semibold
import dev.pots.mobile.designsystem.resources.source_serif_4_regular
import dev.pots.mobile.designsystem.resources.source_serif_4_semibold
import org.jetbrains.compose.resources.Font

/** Serif family for headings and large amounts. */
@Composable
private fun serifFamily(): FontFamily =
    FontFamily(
        Font(Res.font.source_serif_4_regular, FontWeight.Normal),
        Font(Res.font.source_serif_4_semibold, FontWeight.SemiBold),
    )

/** Sans-serif family for everything else. */
@Composable
private fun sansFamily(): FontFamily =
    FontFamily(
        Font(Res.font.open_sans_regular, FontWeight.Normal),
        Font(Res.font.open_sans_semibold, FontWeight.SemiBold),
        Font(Res.font.open_sans_bold, FontWeight.Bold),
    )

/** Builds the type scale: serif for display, headline and large titles, sans-serif for the rest. */
@Composable
internal fun potsTypography(): Typography {
    val serif = serifFamily()
    val sans = sansFamily()

    fun heading(
        size: Int,
        lineHeight: Int,
    ) = TextStyle(
        fontFamily = serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
    )

    fun text(
        size: Int,
        lineHeight: Int,
        weight: FontWeight = FontWeight.Normal,
    ) = TextStyle(
        fontFamily = sans,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
    )

    return Typography(
        displayLarge = heading(size = 48, lineHeight = 56),
        displayMedium = heading(size = 40, lineHeight = 48),
        displaySmall = heading(size = 34, lineHeight = 42),
        headlineLarge = heading(size = 30, lineHeight = 38),
        headlineMedium = heading(size = 26, lineHeight = 34),
        headlineSmall = heading(size = 22, lineHeight = 30),
        titleLarge = heading(size = 20, lineHeight = 28),
        titleMedium = text(size = 16, lineHeight = 24, weight = FontWeight.SemiBold),
        titleSmall = text(size = 14, lineHeight = 20, weight = FontWeight.SemiBold),
        bodyLarge = text(size = 16, lineHeight = 24),
        bodyMedium = text(size = 14, lineHeight = 20),
        bodySmall = text(size = 12, lineHeight = 16),
        labelLarge = text(size = 16, lineHeight = 24, weight = FontWeight.SemiBold),
        labelMedium = text(size = 14, lineHeight = 20, weight = FontWeight.SemiBold),
        labelSmall = text(size = 12, lineHeight = 16, weight = FontWeight.SemiBold),
    )
}

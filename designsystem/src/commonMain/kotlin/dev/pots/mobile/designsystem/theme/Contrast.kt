package dev.pots.mobile.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** Lowest contrast ratio WCAG 2 level AA accepts for body text. */
internal const val MIN_TEXT_CONTRAST = 4.5

private const val LUMINANCE_OFFSET = 0.05

/** WCAG 2 contrast ratio between two opaque colours, from 1 (identical) to 21 (black on white). */
internal fun contrastRatio(
    first: Color,
    second: Color,
): Double {
    val lighter = maxOf(first.luminance(), second.luminance())
    val darker = minOf(first.luminance(), second.luminance())
    return (lighter + LUMINANCE_OFFSET) / (darker + LUMINANCE_OFFSET)
}

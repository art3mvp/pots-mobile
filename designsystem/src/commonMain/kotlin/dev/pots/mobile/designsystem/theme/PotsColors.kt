package dev.pots.mobile.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

internal val LightColors: ColorScheme =
    with(PotsPalette) {
        lightColorScheme(
            primary = SoftGreen,
            onPrimary = DarkBrown,
            primaryContainer = SoftGreen,
            onPrimaryContainer = DarkBrown,
            secondary = Sage,
            onSecondary = DarkBrown,
            secondaryContainer = GreyGreen,
            onSecondaryContainer = DarkBrown,
            tertiary = Blue,
            onTertiary = Cream,
            background = Cream,
            onBackground = DarkBrown,
            surface = Cream,
            onSurface = DarkBrown,
            surfaceVariant = GreyGreen,
            onSurfaceVariant = MutedBrown,
            surfaceContainer = GreyGreen,
            outline = DarkBrown,
            outlineVariant = Sage,
            error = Red,
            onError = Cream,
            errorContainer = PaleRed,
            onErrorContainer = Red,
        )
    }

internal val DarkColors: ColorScheme =
    with(PotsPalette) {
        darkColorScheme(
            primary = SoftGreen,
            onPrimary = DarkBrown,
            primaryContainer = SoftGreen,
            onPrimaryContainer = DarkBrown,
            secondary = Sage,
            onSecondary = DarkBrown,
            secondaryContainer = NightSurface,
            onSecondaryContainer = Cream,
            tertiary = PaleBlue,
            onTertiary = NightBrown,
            background = NightBrown,
            onBackground = Cream,
            surface = NightBrown,
            onSurface = Cream,
            surfaceVariant = NightSurface,
            onSurfaceVariant = NightOutline,
            surfaceContainer = NightSurface,
            outline = Cream,
            outlineVariant = Sage,
            error = SoftRed,
            onError = DeepRed,
            errorContainer = DeepRed,
            onErrorContainer = SoftRed,
        )
    }

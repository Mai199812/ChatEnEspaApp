package com.nh.chatenespaapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class EditorialPalette(
    val background: Color,
    val cardSurface: Color,
    val hairline: Color,
    val forestTealStart: Color,
    val forestTealEnd: Color,
    val terracotta: Color,
    val navPill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean
)

val LocalEditorialPalette = staticCompositionLocalOf {
    EditorialPalette(
        background = WarmPaper,
        cardSurface = PureWhite,
        hairline = HairlineLight,
        forestTealStart = ForestTealDark,
        forestTealEnd = ForestTealLight,
        terracotta = Terracotta,
        navPill = SoftPeachPill,
        textPrimary = TextPrimaryLight,
        textSecondary = TextSecondaryLight,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ForestTealDark,
    onPrimary = PureWhite,
    secondary = Terracotta,
    onSecondary = PureWhite,
    background = WarmPaper,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = WarmPaper,
    onSurfaceVariant = TextSecondaryLight,
    outline = HairlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestTealLight,
    onPrimary = PureWhite,
    secondary = TerracottaDark,
    onSecondary = PureWhite,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkCardSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkCardSurface,
    onSurfaceVariant = TextSecondaryDark,
    outline = HairlineDark
)

@Composable
fun ChatEnEspaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) {
        EditorialPalette(
            background = DarkBackground,
            cardSurface = DarkCardSurface,
            hairline = HairlineDark,
            forestTealStart = ForestTealDark,
            forestTealEnd = ForestTealLight,
            terracotta = TerracottaDark,
            navPill = SoftPeachPillDark,
            textPrimary = TextPrimaryDark,
            textSecondary = TextSecondaryDark,
            isDark = true
        )
    } else {
        EditorialPalette(
            background = WarmPaper,
            cardSurface = PureWhite,
            hairline = HairlineLight,
            forestTealStart = ForestTealDark,
            forestTealEnd = ForestTealLight,
            terracotta = Terracotta,
            navPill = SoftPeachPill,
            textPrimary = TextPrimaryLight,
            textSecondary = TextSecondaryLight,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalEditorialPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = EditorialTypography,
            content = content
        )
    }
}

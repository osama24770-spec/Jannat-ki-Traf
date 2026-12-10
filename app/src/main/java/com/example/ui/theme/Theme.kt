package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class JannatPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardElevatedBg: Color,
    val cardBorder: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val cobaltAccent: Color,
    val cobaltContainer: Color,
    val tealAccent: Color,
    val tealContainer: Color,
    val emeraldAccent: Color,
    val crimsonAccent: Color,
    val crimsonContainer: Color,
    val violetAccent: Color,
    val arabicInk: Color,
    val patternAlpha: Float
)

private val DarkPalette = JannatPalette(
    isDark = true,
    bgTop = DeepObsidianTop,
    bgMid = DeepObsidianMid,
    bgBottom = DeepObsidianBottom,
    cardBg = ObsidianCard,
    cardElevatedBg = ObsidianCardElevated,
    cardBorder = ObsidianBorder,
    goldAccent = LuminousGold,
    goldContainer = DeepGoldContainer,
    cobaltAccent = CobaltBlue,
    cobaltContainer = DeepCobaltContainer,
    tealAccent = VibrantTeal,
    tealContainer = DeepTealContainer,
    emeraldAccent = SoftEmeraldAccent,
    crimsonAccent = WarmCrimson,
    crimsonContainer = CrimsonContainer,
    violetAccent = RoyalViolet,
    arabicInk = AlabasterCream,
    patternAlpha = 0.045f
)

private val BrightPalette = JannatPalette(
    isDark = false,
    bgTop = Color(0xFFE4F2EC),
    bgMid = BrightIvoryBackground,
    bgBottom = Color(0xFFFDFBF6),
    cardBg = BrightPureSurface,
    cardElevatedBg = BrightSoftCard,
    cardBorder = BrightBorder,
    goldAccent = BrightGoldDark,
    goldContainer = BrightGoldContainer,
    cobaltAccent = BrightCobaltPrimary,
    cobaltContainer = BrightCobaltContainer,
    tealAccent = BrightTealAccent,
    tealContainer = BrightTealContainer,
    emeraldAccent = BrightEmeraldPrimary,
    crimsonAccent = BrightCrimson,
    crimsonContainer = BrightCrimsonContainer,
    violetAccent = BrightViolet,
    arabicInk = BrightDeepInk,
    patternAlpha = 0.048f
)

val LocalJannatPalette = staticCompositionLocalOf { DarkPalette }

private val JannatDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = MidnightEmerald,
    primaryContainer = DeepGoldContainer,
    onPrimaryContainer = LuminousGold,
    secondary = CobaltBlue,
    onSecondary = Color.White,
    secondaryContainer = DeepCobaltContainer,
    onSecondaryContainer = AlabasterCream,
    tertiary = SoftEmeraldAccent,
    onTertiary = MidnightEmerald,
    background = MidnightEmerald,
    onBackground = AlabasterCream,
    surface = ObsidianCard,
    onSurface = AlabasterCream,
    surfaceVariant = ObsidianCardElevated,
    onSurfaceVariant = SageMuted,
    outline = ObsidianBorder,
    outlineVariant = GoldBorderSubtle,
    error = WarmCrimson,
    onError = AlabasterCream,
    errorContainer = CrimsonContainer,
    onErrorContainer = AlabasterCream
)

private val JannatLightColorScheme = lightColorScheme(
    primary = BrightEmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = BrightGoldContainer,
    onPrimaryContainer = BrightGoldDark,
    secondary = BrightCobaltPrimary,
    onSecondary = Color.White,
    secondaryContainer = BrightCobaltContainer,
    onSecondaryContainer = BrightDeepInk,
    tertiary = BrightGoldDark,
    onTertiary = Color.White,
    background = BrightIvoryBackground,
    onBackground = BrightDeepInk,
    surface = BrightPureSurface,
    onSurface = BrightDeepInk,
    surfaceVariant = BrightSoftCard,
    onSurfaceVariant = BrightMutedInk,
    outline = BrightBorder,
    outlineVariant = BrightGoldDark.copy(alpha = 0.35f),
    error = BrightCrimson,
    onError = Color.White,
    errorContainer = BrightCrimsonContainer,
    onErrorContainer = BrightCrimson
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JannatKiTarafTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else BrightPalette
    val colorScheme = if (darkTheme) JannatDarkColorScheme else JannatLightColorScheme

    CompositionLocalProvider(LocalJannatPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

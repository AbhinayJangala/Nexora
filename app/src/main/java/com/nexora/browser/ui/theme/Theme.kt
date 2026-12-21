package com.nexora.browser.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class NexoraExtras(
    val isDark: Boolean,
    val omniboxBackground: Color,
    val chromeBackground: Color,
    val cardBackground: Color,
    val tileBackground: Color,
    val border: Color,
    val borderSubtle: Color,
    val ambientGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val secureTint: Color
)

private val DarkExtras = NexoraExtras(
    isDark = true,
    omniboxBackground = ObsidianSurfaceElevated,
    chromeBackground = ObsidianSurface,
    cardBackground = ObsidianSurface,
    tileBackground = ObsidianSurfaceElevated,
    border = ObsidianBorder,
    borderSubtle = ObsidianBorderSubtle,
    ambientGlow = ObsidianGlow,
    textPrimary = ObsidianTextPrimary,
    textSecondary = ObsidianTextSecondary,
    textTertiary = ObsidianTextTertiary,
    secureTint = SecureGreenDark
)

private val LightExtras = NexoraExtras(
    isDark = false,
    omniboxBackground = PorcelainSurfaceElevated,
    chromeBackground = PorcelainSurface,
    cardBackground = PorcelainSurface,
    tileBackground = PorcelainSurfaceHighest,
    border = PorcelainBorder,
    borderSubtle = PorcelainBorderSubtle,
    ambientGlow = PorcelainGlow,
    textPrimary = PorcelainTextPrimary,
    textSecondary = PorcelainTextSecondary,
    textTertiary = PorcelainTextTertiary,
    secureTint = SecureGreenLight
)

val LocalNexoraExtras = staticCompositionLocalOf { DarkExtras }

val NexoraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryDark,
    primaryContainer = CobaltPrimaryContainerDark,
    onPrimaryContainer = ObsidianTextPrimary,
    secondary = ObsidianTextSecondary,
    onSecondary = ObsidianBackground,
    secondaryContainer = ObsidianSurfaceHighest,
    onSecondaryContainer = ObsidianTextPrimary,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceHighest,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderSubtle,
    error = DangerRedDark
)

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = CobaltOnPrimaryLight,
    primaryContainer = CobaltPrimaryContainerLight,
    onPrimaryContainer = PorcelainTextPrimary,
    secondary = PorcelainTextSecondary,
    onSecondary = PorcelainSurface,
    secondaryContainer = PorcelainSurfaceHighest,
    onSecondaryContainer = PorcelainTextPrimary,
    background = PorcelainBackground,
    onBackground = PorcelainTextPrimary,
    surface = PorcelainSurface,
    onSurface = PorcelainTextPrimary,
    surfaceVariant = PorcelainSurfaceHighest,
    onSurfaceVariant = PorcelainTextSecondary,
    outline = PorcelainBorder,
    outlineVariant = PorcelainBorderSubtle,
    error = DangerRedLight
)

object NexoraTheme {
    val extras: NexoraExtras
        @Composable get() = LocalNexoraExtras.current
}

@Composable
fun NEXORATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkExtras else LightExtras

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalNexoraExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NexoraShapes,
            content = content
        )
    }
}

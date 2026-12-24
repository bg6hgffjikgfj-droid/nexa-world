package com.example.ui.theme

import android.app.Activity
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class NexaExtendedColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val cyan: Color,
    val cyanContainer: Color,
    val onCyanContainer: Color,
    val success: Color,
    val successContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val cardBorder: Color,
    val bannerSurface: Color,
    val footerBackground: Color,
    val headerBackground: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val isDark: Boolean
)

val LightExtendedColors = NexaExtendedColors(
    gold = GoldAccent,
    goldContainer = GoldSoft,
    onGoldContainer = GoldDeep,
    cyan = CyanDeep,
    cyanContainer = CyanSoft,
    onCyanContainer = NavyPrimary,
    success = SuccessGreen,
    successContainer = SuccessContainerLight,
    danger = ErrorCoral,
    dangerContainer = ErrorContainerLight,
    cardBorder = SlateLightOutline,
    bannerSurface = Color(0xFFEDF3FA),
    footerBackground = NavyPrimary,
    headerBackground = PureWhite,
    heroStart = NavyPrimary,
    heroEnd = Color(0xFF0A3969),
    isDark = false
)

val DarkExtendedColors = NexaExtendedColors(
    gold = GoldBright,
    goldContainer = GoldDarkContainer,
    onGoldContainer = GoldBright,
    cyan = CyanBright,
    cyanContainer = CyanDarkContainer,
    onCyanContainer = CyanBright,
    success = SuccessGreen,
    successContainer = SuccessContainerDark,
    danger = ErrorCoral,
    dangerContainer = ErrorContainerDark,
    cardBorder = NavyCardBorder,
    bannerSurface = Color(0xFF0E2042),
    footerBackground = NavyDeep,
    headerBackground = NavyPrimary,
    heroStart = NavyDeep,
    heroEnd = Color(0xFF0B3560),
    isDark = true
)

val LocalNexaColors = staticCompositionLocalOf { LightExtendedColors }

private val NexaLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = CyanSoft,
    onPrimaryContainer = NavyPrimary,
    secondary = CyanDeep,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFD6EFFF),
    onSecondaryContainer = Color(0xFF063A59),
    tertiary = GoldAccent,
    onTertiary = NavyPrimary,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = GoldDeep,
    background = SlateLightBg,
    onBackground = SlateTextPrimary,
    surface = SlateLightSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateLightVariant,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateLightOutline,
    error = ErrorCoral,
    onError = PureWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val NexaDarkColorScheme = darkColorScheme(
    primary = CyanBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyElevated,
    onPrimaryContainer = DarkTextPrimary,
    secondary = CyanPrimary,
    onSecondary = NavyDeep,
    secondaryContainer = CyanDarkContainer,
    onSecondaryContainer = CyanBright,
    tertiary = GoldBright,
    onTertiary = NavyDeep,
    tertiaryContainer = GoldDarkContainer,
    onTertiaryContainer = GoldBright,
    background = NavyDeep,
    onBackground = DarkTextPrimary,
    surface = NavySurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = NavyCardBorder,
    error = ErrorCoral,
    onError = PureWhite,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val NexaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object NexaTheme {
    val colors: NexaExtendedColors
        @Composable get() = LocalNexaColors.current
}

@Composable
fun NexaWorldTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NexaDarkColorScheme else NexaLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalNexaColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexaTypography,
            shapes = NexaShapes,
            content = content
        )
    }
}

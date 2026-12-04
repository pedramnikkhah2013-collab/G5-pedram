package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepIndigo,
    onPrimary = Color.White,
    primaryContainer = DeepIndigoLight,
    onPrimaryContainer = DeepIndigo,
    secondary = SaffronGold,
    onSecondary = Color.White,
    secondaryContainer = SaffronGoldLight,
    onSecondaryContainer = Color(0xFF5C3504),
    tertiary = EmeraldSage,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSageLight,
    onTertiaryContainer = Color(0xFF0A4032),
    error = TerracottaRed,
    onError = Color.White,
    errorContainer = TerracottaRedLight,
    onErrorContainer = Color(0xFF6B1A1A),
    background = WarmIvory,
    onBackground = InkCharcoal,
    surface = CardSurfaceWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SoftParchment,
    onSurfaceVariant = MutedSlate,
    outline = SoftOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyIndigo,
    onPrimary = Color(0xFF0B2540),
    primaryContainer = SkyIndigoContainer,
    onPrimaryContainer = SkyIndigo,
    secondary = WarmAmberDark,
    onSecondary = Color(0xFF3E2600),
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = WarmAmberDark,
    tertiary = MintSageDark,
    onTertiary = Color(0xFF00382B),
    tertiaryContainer = MintSageContainer,
    onTertiaryContainer = MintSageDark,
    error = SoftCoralDark,
    onError = Color(0xFF490D0D),
    errorContainer = SoftCoralContainer,
    onErrorContainer = SoftCoralDark,
    background = MidnightInk,
    onBackground = CloudText,
    surface = MidnightCard,
    onSurface = CloudText,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = MutedCloud,
    outline = DarkOutline
)

private val G5Shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun G5BoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = G5Typography,
            shapes = G5Shapes,
            content = content
        )
    }
}

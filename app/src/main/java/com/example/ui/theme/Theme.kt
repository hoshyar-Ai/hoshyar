package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SmartShieldColorScheme = darkColorScheme(
    primary = TrustBlue,
    onPrimary = Color.White,
    primaryContainer = TrustBlueContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = SkyAccent,
    onSecondary = DeepNavyDark,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldSafe,
    onTertiary = DeepNavyDark,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = DeepNavy,
    onBackground = TextPrimary,
    surface = SlateBlue,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1E293B),
    error = CrimsonDanger,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFEE2E2)
)

private val SmartShieldShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartShieldTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SmartShieldColorScheme,
            typography = SmartShieldTypography,
            shapes = SmartShieldShapes,
            content = content
        )
    }
}

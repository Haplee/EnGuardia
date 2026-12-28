package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val EnGuardiaColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = AmberDarkText,
    primaryContainer = SurfaceElevated,
    onPrimaryContainer = AmberSoft,
    secondary = MintAccent,
    onSecondary = PetroleumBgDark,
    secondaryContainer = SafeSurface,
    onSecondaryContainer = MintAccent,
    tertiary = SageGreen,
    onTertiary = TextPrimary,
    background = PetroleumBgDark,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = CoralBright,
    onError = TextPrimary,
    errorContainer = DangerSurface,
    onErrorContainer = CoralBright
)

private val EnGuardiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EnGuardiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EnGuardiaColorScheme,
        typography = EnGuardiaTypography,
        shapes = EnGuardiaShapes,
        content = content
    )
}

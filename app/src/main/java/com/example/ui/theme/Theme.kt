package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MetroDashColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = MidnightMetro,
    primaryContainer = RailElevatedSurface,
    onPrimaryContainer = CyanGlow,
    secondary = GraffitiGold,
    onSecondary = MidnightMetro,
    secondaryContainer = RailCardSurface,
    onSecondaryContainer = GraffitiGold,
    tertiary = SignalMagenta,
    onTertiary = TextPrimary,
    background = MidnightMetro,
    onBackground = TextPrimary,
    surface = DeepSlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = RailCardSurface,
    onSurfaceVariant = TextSecondary,
    error = DangerCrimson,
    onError = TextPrimary,
    outline = TrackSteel,
  )

val MetroDashShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun MetroDashTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = MetroDashColorScheme,
    typography = MetroDashTypography,
    shapes = MetroDashShapes,
    content = content,
  )
}

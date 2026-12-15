package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MetroDashColorScheme =
  lightColorScheme(
    primary = SkyButtonBlue,
    onPrimary = SoftWhite,
    primaryContainer = CobaltPanel,
    onPrimaryContainer = SoftWhite,
    secondary = SunnyOrange,
    onSecondary = SoftWhite,
    secondaryContainer = CreamCard,
    onSecondaryContainer = InkTextDark,
    tertiary = BubblePink,
    onTertiary = SoftWhite,
    background = SkyTopBlue,
    onBackground = SoftWhite,
    surface = CreamCard,
    onSurface = InkTextDark,
    surfaceVariant = CreamWarm,
    onSurfaceVariant = InkTextMuted,
    error = HazardRed,
    onError = SoftWhite,
    outline = InkOutline,
  )

val MetroDashShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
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

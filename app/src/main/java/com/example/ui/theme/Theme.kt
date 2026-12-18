package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HoloDarkColorScheme = darkColorScheme(
  primary = HoloCyan,
  onPrimary = HoloMidnight,
  primaryContainer = HoloNavyElevated,
  onPrimaryContainer = HoloCyanBright,
  secondary = IdolGold,
  onSecondary = HoloMidnight,
  secondaryContainer = StageWoodDark,
  onSecondaryContainer = IdolGoldHighlight,
  tertiary = SakuraPink,
  onTertiary = HoloMidnight,
  tertiaryContainer = IdolCrimsonDeep,
  onTertiaryContainer = StarlightWhite,
  background = HoloMidnight,
  onBackground = StarlightWhite,
  surface = HoloNavySurface,
  onSurface = StarlightWhite,
  surfaceVariant = HoloNavyElevated,
  onSurfaceVariant = StarlightMuted,
  outline = HoloIndigoBorder,
  error = IdolCrimson,
  onError = StarlightWhite,
)

val HoloShapes = Shapes(
  small = RoundedCornerShape(6.dp),
  medium = RoundedCornerShape(10.dp),
  large = RoundedCornerShape(16.dp),
)

@Composable
fun HoloTowerTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = HoloDarkColorScheme,
    typography = HoloTowerTypography,
    shapes = HoloShapes,
    content = content,
  )
}

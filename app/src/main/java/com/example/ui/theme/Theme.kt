package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MotoriColorScheme = darkColorScheme(
  primary = PersianTurquoise,
  onPrimary = MidnightTehran,
  secondary = SaffronGold,
  onSecondary = MidnightTehran,
  tertiary = WarmBrick,
  onTertiary = CreamSand,
  background = MidnightTehran,
  onBackground = CreamSand,
  surface = DeepBrickSlate,
  onSurface = CreamSand,
  surfaceVariant = ElevatedCardSlate,
  onSurfaceVariant = MutedSand,
  error = DangerCrimson,
  onError = CreamSand
)

@Composable
fun MotoriTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = MotoriColorScheme,
    typography = Typography,
    content = content
  )
}

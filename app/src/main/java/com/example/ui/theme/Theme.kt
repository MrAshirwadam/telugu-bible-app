package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
  primary = SanctuaryTeal,
  onPrimary = Color.White,
  primaryContainer = SanctuaryTealContainer,
  onPrimaryContainer = OnSanctuaryTealContainer,
  secondary = AntiqueGold,
  onSecondary = Color.White,
  secondaryContainer = AntiqueGoldContainer,
  onSecondaryContainer = OnAntiqueGoldContainer,
  tertiary = TerracottaOlive,
  onTertiary = Color.White,
  tertiaryContainer = TerracottaContainer,
  onTertiaryContainer = OnTerracottaContainer,
  background = ParchmentBg,
  onBackground = InkText,
  surface = LinenSurface,
  onSurface = InkText,
  surfaceVariant = LinenSurfaceVariant,
  onSurfaceVariant = InkMuted,
  outline = LinenOutline,
  outlineVariant = LinenOutlineVariant,
  error = RoseError,
  onError = Color.White,
  errorContainer = RoseErrorContainer,
  onErrorContainer = Color(0xFF4A1010),
)

private val DarkColors = darkColorScheme(
  primary = DarkTealPrimary,
  onPrimary = Color(0xFF042732),
  primaryContainer = DarkTealContainer,
  onPrimaryContainer = DarkOnTealContainer,
  secondary = DarkGoldSecondary,
  onSecondary = Color(0xFF2B1C03),
  secondaryContainer = DarkGoldContainer,
  onSecondaryContainer = AntiqueGoldContainer,
  tertiary = Color(0xFFDDA18B),
  onTertiary = Color(0xFF3A1A0E),
  tertiaryContainer = Color(0xFF5A2C1C),
  onTertiaryContainer = TerracottaContainer,
  background = DarkBg,
  onBackground = DarkText,
  surface = DarkSurface,
  onSurface = DarkText,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextMuted,
  outline = DarkOutline,
  outlineVariant = Color(0xFF2B343C),
  error = Color(0xFFE58C8C),
  onError = Color(0xFF3E0F0F),
  errorContainer = Color(0xFF5C1E1E),
  onErrorContainer = RoseErrorContainer,
)

val BibleShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TeluguBibleTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColors else LightColors

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TeluguBibleTypography,
    shapes = BibleShapes,
    content = content,
  )
}

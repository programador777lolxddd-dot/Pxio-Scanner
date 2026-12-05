package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

private val DarkColorScheme =
  darkColorScheme(
    primary = SkyPrimaryDark,
    onPrimary = SkyOnPrimaryDark,
    primaryContainer = SkyContainerDark,
    onPrimaryContainer = SkyOnContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = TealOnSecondaryDark,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = TealOnContainerDark,
    tertiary = IndigoTertiaryDark,
    tertiaryContainer = IndigoContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SkyPrimaryLight,
    onPrimary = SkyOnPrimaryLight,
    primaryContainer = SkyContainerLight,
    onPrimaryContainer = SkyOnContainerLight,
    secondary = TealSecondaryLight,
    onSecondary = TealOnSecondaryLight,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = TealOnContainerLight,
    tertiary = IndigoTertiaryLight,
    tertiaryContainer = IndigoContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = ErrorLight,
  )

val PxioShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Immutable
data class PxioGlassPalette(
  val isDark: Boolean,
  val glassFill: Color,
  val glassFillElevated: Color,
  val borderHighlight: Color,
  val borderSubtle: Color,
  val meshAccentOne: Color,
  val meshAccentTwo: Color,
  val shimmerBase: Color,
  val shimmerHighlight: Color,
)

val LocalPxioGlass =
  staticCompositionLocalOf {
    PxioGlassPalette(
      isDark = false,
      glassFill = GlassFillLight,
      glassFillElevated = GlassFillElevatedLight,
      borderHighlight = GlassBorderHighlightLight,
      borderSubtle = GlassBorderSubtleLight,
      meshAccentOne = Color(0x3838BDF8),
      meshAccentTwo = Color(0x302DD4BF),
      shimmerBase = Color(0xFFE2E8F0),
      shimmerHighlight = Color(0xFFF8FAFC),
    )
  }

@Composable
fun PxioScannerTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

  val glassPalette =
    if (isDark) {
      PxioGlassPalette(
        isDark = true,
        glassFill = GlassFillDark,
        glassFillElevated = GlassFillElevatedDark,
        borderHighlight = GlassBorderHighlightDark,
        borderSubtle = GlassBorderSubtleDark,
        meshAccentOne = Color(0x330284C7),
        meshAccentTwo = Color(0x2B0D9488),
        shimmerBase = Color(0xFF1A2740),
        shimmerHighlight = Color(0xFF2B3F66),
      )
    } else {
      PxioGlassPalette(
        isDark = false,
        glassFill = GlassFillLight,
        glassFillElevated = GlassFillElevatedLight,
        borderHighlight = GlassBorderHighlightLight,
        borderSubtle = GlassBorderSubtleLight,
        meshAccentOne = Color(0x4238BDF8),
        meshAccentTwo = Color(0x382DD4BF),
        shimmerBase = Color(0xFFDCE7F3),
        shimmerHighlight = Color(0xFFF5FAFF),
      )
    }

  CompositionLocalProvider(LocalPxioGlass provides glassPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = PxioTypography,
      shapes = PxioShapes,
      content = content,
    )
  }
}

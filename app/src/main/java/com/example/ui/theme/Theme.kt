package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class UGymExtendedColors(
  val success: Color,
  val onSuccess: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val successBorder: Color,
  val warning: Color,
  val onWarning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val warningBorder: Color,
  val accentSoftBg: Color,
  val accentSoftBorder: Color,
  val accentIconBg: Color,
  val photoOverlayBg: Color,
  // Signature X monochrome inverse CTA pill (white on dark, black on light)
  val ctaContainer: Color,
  val onCtaContainer: Color,
  val isDark: Boolean,
)

private val LightExtendedColors =
  UGymExtendedColors(
    success = Success,
    onSuccess = OnSuccess,
    successContainer = SuccessContainer,
    onSuccessContainer = OnSuccessContainer,
    successBorder = Success.copy(alpha = 0.34f),
    warning = Warning,
    onWarning = OnWarning,
    warningContainer = WarningContainer,
    onWarningContainer = OnWarningContainer,
    warningBorder = Warning.copy(alpha = 0.34f),
    accentSoftBg = Color(0x123B6FD8),
    accentSoftBorder = Color(0x473B6FD8),
    accentIconBg = Color(0x143B6FD8),
    photoOverlayBg = Color(0xCC0F1419),
    ctaContainer = Color(0xFF0F1419),
    onCtaContainer = Color(0xFFFFFFFF),
    isDark = false,
  )

private val DarkExtendedColors =
  UGymExtendedColors(
    success = DarkSuccess,
    onSuccess = DarkOnSuccess,
    successContainer = Color(0x1A34C78A),
    onSuccessContainer = DarkSuccess,
    successBorder = Color(0x4734C78A),
    warning = DarkWarning,
    onWarning = DarkOnWarning,
    warningContainer = Color(0x1AE5A93C),
    onWarningContainer = DarkWarning,
    warningBorder = Color(0x47E5A93C),
    accentSoftBg = Color(0x166B9DFC),
    accentSoftBorder = Color(0x4D6B9DFC),
    accentIconBg = Color(0x1A6B9DFC),
    photoOverlayBg = Color(0xCC000000),
    ctaContainer = Color(0xFFEFF3F4),
    onCtaContainer = Color(0xFF0F1419),
    isDark = true,
  )

val LocalUGymColors = staticCompositionLocalOf { DarkExtendedColors }

private val UGymLightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,
  )

private val UGymDarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,
  )

val UGymShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

object UGymThemeDefaults {
  val extendedColors: UGymExtendedColors
    @Composable get() = LocalUGymColors.current
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UGymTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) UGymDarkColorScheme else UGymLightColorScheme
  val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
  val softRippleConfiguration =
    RippleConfiguration(
      color = colorScheme.onSurface,
      rippleAlpha =
        RippleAlpha(
          draggedAlpha = 0.06f,
          focusedAlpha = 0.06f,
          hoveredAlpha = 0.05f,
          pressedAlpha = 0.08f,
        ),
    )

  CompositionLocalProvider(
    LocalUGymColors provides extendedColors,
    LocalRippleConfiguration provides softRippleConfiguration,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = UGymTypography,
      shapes = UGymShapes,
      content = content,
    )
  }
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = OnEmeraldDarkPrimary,
    primaryContainer = EmeraldDarkPrimaryContainer,
    onPrimaryContainer = OnEmeraldDarkPrimaryContainer,
    secondary = GoldDarkSecondary,
    onSecondary = OnGoldDarkSecondary,
    secondaryContainer = GoldDarkSecondaryContainer,
    onSecondaryContainer = OnGoldDarkSecondaryContainer,
    tertiary = SapphireDarkTertiary,
    onTertiary = OnSapphireDarkTertiary,
    tertiaryContainer = SapphireDarkTertiaryContainer,
    onTertiaryContainer = OnSapphireDarkTertiaryContainer,
    background = NightEmeraldBackground,
    onBackground = OnNightEmeraldBackground,
    surface = NightCardSurface,
    onSurface = OnNightCardSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = OnNightSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = OnEmeraldPrimaryContainer,
    secondary = GoldSecondary,
    onSecondary = OnGoldSecondary,
    secondaryContainer = GoldSecondaryContainer,
    onSecondaryContainer = OnGoldSecondaryContainer,
    tertiary = SapphireTertiary,
    onTertiary = OnSapphireTertiary,
    tertiaryContainer = SapphireTertiaryContainer,
    onTertiaryContainer = OnSapphireTertiaryContainer,
    background = ParchmentBackground,
    onBackground = OnParchmentBackground,
    surface = WarmIvorySurface,
    onSurface = OnWarmIvorySurface,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = OnSageSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = SubtleOutlineVariant,
  )

val AlHudaShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AlHudaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AlHudaShapes,
    content = content,
  )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val KenzLockColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = CyanContainer,
    onPrimaryContainer = IceWhite,
    secondary = EmeraldUnlocked,
    onSecondary = ObsidianVoid,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = IceWhite,
    tertiary = CyanDeep,
    onTertiary = IceWhite,
    background = ObsidianVoid,
    onBackground = IceWhite,
    surface = ObsidianSurface,
    onSurface = IceWhite,
    surfaceVariant = SlateCard,
    onSurfaceVariant = MutedSteel,
    surfaceContainerHigh = SlateKey,
    outline = SlateKeyBorder,
    error = CrimsonAlert,
    onError = IceWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = IceWhite,
  )

private val KenzLockShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun KenzLockTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = KenzLockColorScheme,
    typography = Typography,
    shapes = KenzLockShapes,
    content = content,
  )
}

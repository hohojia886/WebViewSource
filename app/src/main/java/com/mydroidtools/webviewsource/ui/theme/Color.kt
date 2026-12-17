// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light Palette — Slate-Indigo & Teal Developer Tone
val LightPrimary = Color(0xFF2B59C3)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD9E2FF)
val LightOnPrimaryContainer = Color(0xFF001945)

val LightSecondary = Color(0xFF006A6A)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFF9CF1F0)
val LightOnSecondaryContainer = Color(0xFF002020)

val LightTertiary = Color(0xFF5D5391)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFE4DFFF)
val LightOnTertiaryContainer = Color(0xFF190E4A)

val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)

val LightBackground = Color(0xFFF8F9FD)
val LightOnBackground = Color(0xFF191C22)
val LightSurface = Color(0xFFF8F9FD)
val LightOnSurface = Color(0xFF191C22)
val LightSurfaceVariant = Color(0xFFE1E2EC)
val LightOnSurfaceVariant = Color(0xFF444750)
val LightOutline = Color(0xFF747781)
val LightOutlineVariant = Color(0xFFC4C6D0)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF2F4FA)
val LightSurfaceContainer = Color(0xFFECEEF5)
val LightSurfaceContainerHigh = Color(0xFFE6E8EF)
val LightSurfaceContainerHighest = Color(0xFFE0E2E9)

// Dark Palette — High-Contrast Night Code Tone
val DarkPrimary = Color(0xFFB0C6FF)
val DarkOnPrimary = Color(0xFF002C71)
val DarkPrimaryContainer = Color(0xFF0C419E)
val DarkOnPrimaryContainer = Color(0xFFD9E2FF)

val DarkSecondary = Color(0xFF70D6D5)
val DarkOnSecondary = Color(0xFF003737)
val DarkSecondaryContainer = Color(0xFF004F4F)
val DarkOnSecondaryContainer = Color(0xFF9CF1F0)

val DarkTertiary = Color(0xFFC6BAFF)
val DarkOnTertiary = Color(0xFF2F2460)
val DarkTertiaryContainer = Color(0xFF453B78)
val DarkOnTertiaryContainer = Color(0xFFE4DFFF)

val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

val DarkBackground = Color(0xFF0F131A)
val DarkOnBackground = Color(0xFFE2E3EB)
val DarkSurface = Color(0xFF0F131A)
val DarkOnSurface = Color(0xFFE2E3EB)
val DarkSurfaceVariant = Color(0xFF434752)
val DarkOnSurfaceVariant = Color(0xFFC4C6D2)
val DarkOutline = Color(0xFF8E909C)
val DarkOutlineVariant = Color(0xFF3E424D)
val DarkSurfaceContainerLowest = Color(0xFF0A0D13)
val DarkSurfaceContainerLow = Color(0xFF171B23)
val DarkSurfaceContainer = Color(0xFF1B2029)
val DarkSurfaceContainerHigh = Color(0xFF252A34)
val DarkSurfaceContainerHighest = Color(0xFF30353F)

val AppLightColorScheme = lightColorScheme(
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
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

val AppDarkColorScheme = darkColorScheme(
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
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)

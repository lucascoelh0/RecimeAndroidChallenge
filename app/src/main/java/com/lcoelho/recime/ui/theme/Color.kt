package com.lcoelho.recime.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val Marigold = Color(0xFFF5B700)
internal val Ink = Color(0xFF22201A)
private val InkMuted = Color(0xFF6B675C)
private val Paper = Color(0xFFFFFFFF)

/**
 * Light: a marigold field (primaryContainer) holds the search and filters, with ink
 * text on it; primary actions are ink. Text on marigold is never white: white on
 * this yellow is below 2:1.
 */
internal val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = Marigold,
    onPrimaryContainer = Ink,
    secondary = Color(0xFF6B5A1E),
    onSecondary = Paper,
    secondaryContainer = Color(0xFFFFF1C2),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF7A5600),
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEEEBE3),
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Color(0xFFFAF8F3),
    surfaceContainer = Color(0xFFF5F2EA),
    surfaceContainerHigh = Color(0xFFF0EDE4),
    surfaceContainerHighest = Color(0xFFEEEBE3),
    outline = Color(0xFF8A867A),
    outlineVariant = Color(0xFFD9D5CA),
)

/**
 * Dark: a warm near-black ground; the marigold moves to primary (actions, accents)
 * and the header field becomes a deep amber-brown.
 */
internal val DarkColors = darkColorScheme(
    primary = Marigold,
    onPrimary = Ink,
    // A deep amber, not khaki, so the field still reads as marigold in the dark.
    primaryContainer = Color(0xFF634A00),
    onPrimaryContainer = Color(0xFFFFDF8A),
    secondary = Color(0xFFE3C77A),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF4A3F1E),
    onSecondaryContainer = Color(0xFFFFE7A6),
    tertiary = Color(0xFFF5C842),
    onTertiary = Ink,
    background = Color(0xFF17150F),
    onBackground = Color(0xFFEFEBE0),
    surface = Color(0xFF17150F),
    onSurface = Color(0xFFEFEBE0),
    surfaceVariant = Color(0xFF322E24),
    onSurfaceVariant = Color(0xFFC2BDB0),
    surfaceContainerLowest = Color(0xFF120F0A),
    surfaceContainerLow = Color(0xFF1E1B14),
    surfaceContainer = Color(0xFF221F18),
    surfaceContainerHigh = Color(0xFF2B281F),
    surfaceContainerHighest = Color(0xFF322E24),
    outline = Color(0xFF9A9486),
    outlineVariant = Color(0xFF4A463B),
)

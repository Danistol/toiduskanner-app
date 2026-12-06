package com.example.toiduskanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Hele teema. Ekraanid kasutavad neid rolle, mitte värve otse.
// Erandid on tootepildi valge taust ja Nutri-Score'i ametlikud värvid.
// Card kasutab surfaceContainerHighest ja alumine riba surfaceContainer värvi.
private val FreshColorScheme = lightColorScheme(
    primary = FreshGreen,
    onPrimary = Color.White,
    primaryContainer = FreshGreenLight,
    onPrimaryContainer = FreshGreenDark,
    secondary = FreshOrange,
    onSecondary = Color.White,
    secondaryContainer = FreshOrangeLight,
    onSecondaryContainer = FreshOrangeDark,
    background = FreshBackground,
    onBackground = FreshText,
    surface = FreshBackground,
    onSurface = FreshText,
    surfaceVariant = FreshCard,
    onSurfaceVariant = FreshTextMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = FreshBackground,
    surfaceContainer = FreshCard,
    surfaceContainerHigh = FreshCardHigh,
    surfaceContainerHighest = FreshCardHighest,
    outline = FreshLine,
    outlineVariant = FreshLineLight,
    error = FreshError,
    onError = Color.White
)

// Tume teema
private val DarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkBackground,
    primaryContainer = DarkAccentContainer,
    onPrimaryContainer = DarkTextStrong,
    secondary = DarkTextMuted,
    onSecondary = DarkBackground,
    secondaryContainer = DarkAccentContainer,
    onSecondaryContainer = DarkTextStrong,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkBackground,
    onSurface = DarkText,
    surfaceVariant = DarkCardHigh,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCardHigh,
    surfaceContainerHighest = DarkCardHigh,
    outline = DarkLine,
    outlineVariant = DarkLineLight,
    error = DarkError,
    onError = DarkBackground
)

// darkTheme tuleb ViewModelist, kasutaja saab teemat ülemise riba nupuga vahetada
@Composable
fun ToiduskannerTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else FreshColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

package ie.daniel.dndcampaigncompanion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Returns the background colour used by themed cards.
 *
 * The light theme uses surfaceVariant to give cards a subtle contrast
 * against the main background. The dark theme uses surface instead.
 *
 * Luminance is used to determine whether the current background is light
 * or dark, so the helper works with the active theme's colour scheme.
 */
@Composable
fun themedCardContainerColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }
}

/**
 * Returns the outline colour used for card borders and other subtle outlines.
 *
 * Uses the Material theme's outline colour so borders remain consistent
 * when switching between light and dark themes.
 */
@Composable
fun themedCardOutlineColor(): Color {
    return MaterialTheme.colorScheme.outline
}

/**
 * Returns the theme's secondary colour for accent elements.
 *
 * Using the colour scheme instead of a hardcoded colour allows accents
 * to update automatically when the application theme changes.
 */
@Composable
fun themedAccentColor(): Color {
    return MaterialTheme.colorScheme.secondary
}

/**
 * Returns the text colour used by text buttons.
 *
 * In the light theme, onSurface provides readable text against a light
 * surface. In the dark theme, secondary is used to give text buttons
 * the application's accent colour.
 */
@Composable
fun themedTextButtonColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.secondary
    }
}

/**
 * Returns the background colour used by primary action buttons.
 *
 * The light theme uses primary, while the dark theme uses secondary
 * to maintain the application's intended accent styling.
 */
@Composable
fun themedPrimaryActionColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
}

/**
 * Returns the text or icon colour displayed on a primary action button.
 *
 * Uses onPrimary or onSecondary to provide a foreground colour intended
 * to contrast with the corresponding button background.
 */
@Composable
fun themedPrimaryActionContentColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondary
    }
}
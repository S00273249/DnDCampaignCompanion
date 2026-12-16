package ie.daniel.dndcampaigncompanion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@Composable
fun themedCardContainerColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }
}

@Composable
fun themedCardOutlineColor(): Color {
    return MaterialTheme.colorScheme.outline
}

@Composable
fun themedAccentColor(): Color {
    return MaterialTheme.colorScheme.secondary
}

@Composable
fun themedTextButtonColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.secondary
    }
}

@Composable
fun themedPrimaryActionColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
}

@Composable
fun themedPrimaryActionContentColor(): Color {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return if (isLightTheme) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondary
    }
}
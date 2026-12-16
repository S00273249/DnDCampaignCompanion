package ie.daniel.dndcampaigncompanion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Ember dark theme colour scheme.
 */
private val EmberColorScheme = darkColorScheme(
    primary = EmberColors.Primary,
    onPrimary = EmberColors.Text,
    primaryContainer = EmberColors.SurfaceVariant,
    onPrimaryContainer = EmberColors.Text,

    secondary = EmberColors.Gold,
    onSecondary = EmberColors.Background,
    secondaryContainer = EmberColors.SurfaceVariant,
    onSecondaryContainer = EmberColors.Gold,

    tertiary = EmberColors.GoldMuted,
    onTertiary = EmberColors.Background,

    background = EmberColors.Background,
    onBackground = EmberColors.Text,

    surface = EmberColors.Surface,
    onSurface = EmberColors.Text,

    surfaceVariant = EmberColors.SurfaceVariant,
    onSurfaceVariant = EmberColors.TextSecondary,

    outline = EmberColors.Outline,
    outlineVariant = EmberColors.SurfaceVariant,

    error = EmberColors.Error,
    onError = EmberColors.Text
)

/**
 * Arcane light theme colour scheme.
 */
private val ArcaneColorScheme = lightColorScheme(
    primary = ArcaneColors.Primary,
    onPrimary = ArcaneColors.Surface,
    primaryContainer = ArcaneColors.SurfaceVariant,
    onPrimaryContainer = ArcaneColors.Text,

    secondary = ArcaneColors.Gold,
    onSecondary = ArcaneColors.Surface,
    secondaryContainer = ArcaneColors.SurfaceVariant,
    onSecondaryContainer = ArcaneColors.Text,

    tertiary = ArcaneColors.GoldMuted,
    onTertiary = ArcaneColors.Text,

    background = ArcaneColors.Background,
    onBackground = ArcaneColors.Text,

    surface = ArcaneColors.Surface,
    onSurface = ArcaneColors.Text,

    surfaceVariant = ArcaneColors.SurfaceVariant,
    onSurfaceVariant = ArcaneColors.TextSecondary,

    outline = ArcaneColors.Outline,
    outlineVariant = ArcaneColors.SurfaceVariant,

    error = ArcaneColors.Error,
    onError = ArcaneColors.Surface
)

/**
 * Application-wide theme.
 *
 * Dynamic Android colours are deliberately not used because
 * the application has its own established visual identity.
 */
@Composable
fun DnDCampaignCompanionTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        EmberColorScheme
    } else {
        ArcaneColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
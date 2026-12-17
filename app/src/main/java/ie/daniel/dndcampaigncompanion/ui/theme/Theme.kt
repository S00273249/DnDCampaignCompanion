package ie.daniel.dndcampaigncompanion.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import ie.daniel.dndcampaigncompanion.R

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

/**
 * Displays the background artwork for the currently selected theme.
 *
 * The image fills the available screen space and sits behind the
 * application's interface so the texture can also be seen around
 * screens and behind transparent areas.
 */
@Composable
fun DnDThemedBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Determines which theme is currently being displayed.
    val isLightTheme =
        MaterialTheme.colorScheme.background.red > 0.5f

    // Selects the matching background image for the current theme.
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Displays the theme artwork across the entire background.
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Displays the application interface above the background.
        content()
    }
}
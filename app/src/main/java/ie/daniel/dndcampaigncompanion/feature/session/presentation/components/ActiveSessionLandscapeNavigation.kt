package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.feature.session.presentation.ActiveSessionDestination

/**
 * Displays a vertical navigation rail specifically for landscape orientation.
 *
 * Keeps the session destinations available on the left side of the screen
 * so the main content can use the remaining horizontal space.
 */
@Composable
fun ActiveSessionLandscapeNavigation(
    destinations: List<ActiveSessionDestination>,
    selectedDestination: ActiveSessionDestination,
    isDungeonMaster: Boolean,
    onDestinationSelected: (ActiveSessionDestination) -> Unit
) {
    // Determines the active theme using the background colour's luminance.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Selects the appropriate decorative navigation background.
    val navigationBackground = if (isLightTheme) {
        R.drawable.arcane_illustrated_parchment_navigation_landscape
    } else {
        R.drawable.ember_embossed_ornate_navigation_landscape
    }

    // Uses theme colours to keep navigation items readable against each texture.
    val selectedContentColor = if (isLightTheme) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    val unselectedContentColor = MaterialTheme.colorScheme.onSurface

    // Only displays the navigation rail when destinations are available.
    if (destinations.isNotEmpty()) {
        Box(
            modifier = Modifier
                .width(104.dp)
                .fillMaxHeight()
        ) {
            // Displays the decorative background behind the navigation items.
            Image(
                painter = painterResource(id = navigationBackground),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Keeps the navigation transparent so the background artwork remains visible.
            NavigationRail(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentColor = unselectedContentColor,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                destinations.forEach { destination ->
                    // Uses shorter labels in landscape to prevent text being clipped.
                    val navigationLabel = when (destination) {
                        ActiveSessionDestination.GALLERY -> "Gallery"
                        ActiveSessionDestination.JOURNAL -> {
                            if (isDungeonMaster) "Notes" else "Journal"
                        }
                        else -> destination.label
                    }

                    NavigationRailItem(
                        selected = selectedDestination == destination,
                        onClick = {
                            onDestinationSelected(destination)
                        },
                        icon = {
                            Text(destination.icon)
                        },
                        label = {
                            Text(
                                text = navigationLabel,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = selectedContentColor,
                            selectedTextColor = selectedContentColor,
                            unselectedIconColor = unselectedContentColor,
                            unselectedTextColor = unselectedContentColor,
                            indicatorColor = selectedContentColor.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    }
}

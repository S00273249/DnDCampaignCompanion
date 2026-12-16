package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.feature.session.presentation.ActiveSessionDestination

@Composable
fun ActiveSessionNavigation(
    destinations: List<ActiveSessionDestination>,
    selectedDestination: ActiveSessionDestination,
    isDungeonMaster: Boolean,
    onDestinationSelected: (ActiveSessionDestination) -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    // Determines the active theme using the background colour's luminance.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Selects the appropriate decorative navigation background.
    val navigationBackground = if (isLightTheme) {
        R.drawable.arcane_illustrated_parchment_navigation
    } else {
        R.drawable.ember_embossed_ornate_navigation
    }

    // Uses theme colours to keep navigation items readable against each texture.
    val selectedContentColor = if (isLightTheme) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    val unselectedContentColor = MaterialTheme.colorScheme.onSurface

    if (destinations.isNotEmpty()) {
        Box(
            modifier = Modifier.height(
                if (isLandscape) 64.dp else 72.dp
            )
        ) {

            // Displays the decorative background behind the navigation items.
            Image(
                painter = painterResource(id = navigationBackground),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Keeps the navigation transparent so the background artwork remains visible.
            NavigationBar(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentColor = unselectedContentColor,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                destinations.forEach { destination ->

                    NavigationBarItem(
                        selected = selectedDestination == destination,
                        onClick = {
                            onDestinationSelected(destination)
                        },
                        icon = {
                            Text(destination.icon)
                        },
                        label = {
                            Text(
                                text = if (
                                    isDungeonMaster &&
                                    destination == ActiveSessionDestination.JOURNAL
                                ) {
                                    "Notes"
                                } else {
                                    destination.label
                                }
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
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
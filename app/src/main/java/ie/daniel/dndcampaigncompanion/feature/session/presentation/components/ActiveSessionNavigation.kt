package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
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

    if (destinations.isNotEmpty()) {
        NavigationBar(
            modifier = Modifier.height(if (isLandscape) 64.dp else 72.dp),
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
                    }
                )
            }
        }
    }
}
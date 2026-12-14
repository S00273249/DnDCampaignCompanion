package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole

/**
 * Displays the shared header for the active session.
 *
 * Shows the session title, the current user's campaign role,
 * the profile selector and a button for exiting the active session.
 */
@Composable
fun ActiveSessionHeader(
    sessionTitle: String,
    selectedSessionRole: CampaignRole?,
    selectedUsername: String,
    profiles: List<SessionProfileOption>,
    onProfileSelected: (String) -> Unit,
    onExitSession: () -> Unit
) {
    // Determines whether the device is currently in landscape orientation.
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = sessionTitle,
                style = if (isLandscape) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                }
            )

            Text(
                text = when (selectedSessionRole) {
                    CampaignRole.DM -> "Dungeon Master"
                    CampaignRole.PLAYER -> "Player"
                    null -> "Active Session"
                },
                style = if (isLandscape) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.labelMedium
                },
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Keeps the profile selector beside the Exit button.
        SessionProfileSwitcher(
            selectedUsername = selectedUsername,
            profiles = profiles,
            onProfileSelected = onProfileSelected
        )

        TextButton(
            onClick = onExitSession,
            contentPadding = if (isLandscape) {
                PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            } else {
                PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            }
        ) {
            Text("← Exit")
        }
    }
}

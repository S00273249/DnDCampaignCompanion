package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor

/**
 * Contains the information needed to display a campaign profile
 * in the active-session profile switcher.
 */
data class SessionProfileOption(
    val userId: String,
    val username: String,
    val characterName: String?,
    val role: CampaignRole
)

/**
 * Displays a dropdown menu for switching between campaign profiles.
 *
 * The selected profile is managed by the parent screen.
 */
@Composable
fun SessionProfileSwitcher(
    selectedUsername: String,
    profiles: List<SessionProfileOption>,
    onProfileSelected: (String) -> Unit
) {
    var isMenuExpanded by remember {
        mutableStateOf(false)
    }

    TextButton(
        onClick = {
            isMenuExpanded = true
        }) {
        Text(
            text = "👤 $selectedUsername ▾",
            color = themedAccentColor()
        )
    }

    DropdownMenu(
        expanded = isMenuExpanded,
        onDismissRequest = {
            isMenuExpanded = false
        }
    ) {
        profiles.forEach { profile ->
            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = profile.username,
                            color = themedAccentColor()
                        )

                        profile.characterName?.let { characterName ->
                            Text(
                                text = characterName,
                                style = MaterialTheme.typography.bodySmall,
                                color = themedAccentColor()
                            )
                        }

                        Text(
                            text = when (profile.role) {
                                CampaignRole.DM -> "Dungeon Master"
                                CampaignRole.PLAYER -> "Player"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = themedAccentColor()
                        )
                    }
                },
                onClick = {
                    onProfileSelected(profile.userId)
                    isMenuExpanded = false
                }
            )
        }
    }
}
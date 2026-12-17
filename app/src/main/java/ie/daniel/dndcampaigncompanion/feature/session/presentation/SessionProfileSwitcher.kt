package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole

/**
 * Represents a profile that can be selected during an active campaign session.
 *
 * Contains the profile's ID, username, optional assigned character name
 * and campaign role so the switcher can display useful information.
 */
data class SessionProfileOption(
    val userId: String,
    val username: String,
    val characterName: String?,
    val role: CampaignRole
)

/**
 * Displays a button showing the currently selected profile.
 *
 * Clicking the button opens a dropdown containing the available campaign
 * profiles. Selecting a profile passes its user ID to the parent.
 *
 * The expanded state and profile selection are controlled externally,
 * allowing the parent screen to manage the active profile.
 */
@Composable
fun SessionProfileSwitcher(
    selectedProfileName: String,
    profiles: List<SessionProfileOption>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onProfileSelected: (String) -> Unit
) {
    // Displays the currently active profile.
    // Clicking the button requests that the parent open the dropdown.
    TextButton(
        onClick = {
            onExpandedChange(true)
        }
    ) {
        Text(selectedProfileName)
    }

    // The dropdown is visible only while expanded is true.
    // Dismissing it requests that the parent close the menu.
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = {
            onExpandedChange(false)
        }
    ) {
        // Create one menu item for each available campaign profile.
        profiles.forEach { profile ->
            DropdownMenuItem(
                text = {
                    // Build a readable profile label containing the
                    // username, optional character name and campaign role.
                    Text(
                        buildString {
                            append(profile.username)

                            // Character names are optional, so only include
                            // them in the label when one has been assigned.
                            profile.characterName?.let {
                                append(" ($it)")
                            }

                            append(" - ${profile.role}")
                        }
                    )
                },
                onClick = {
                    // Notify the parent which profile was selected.
                    // The user ID identifies the profile independently
                    // of its display name.
                    onProfileSelected(profile.userId)

                    // Close the dropdown after the selection is made.
                    onExpandedChange(false)
                }
            )
        }
    }
}
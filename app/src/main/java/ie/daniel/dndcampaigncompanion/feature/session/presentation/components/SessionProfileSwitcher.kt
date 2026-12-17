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
 *
 * Each option identifies a campaign member and their assigned role,
 * along with their character name if one is available.
 *
 * @param userId Unique ID of the profile being displayed.
 * @param username Username associated with the profile.
 * @param characterName Name of the assigned character, if available.
 * @param role Campaign role determining whether the profile is a DM or player.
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
 * The currently selected profile is managed by the parent screen.
 * This composable displays the selected username and allows the user
 * to choose another profile from the available campaign members.
 *
 * @param selectedUsername Username of the currently active profile.
 * @param profiles Profiles available for switching within the campaign.
 * @param onProfileSelected Callback passing the selected profile's user ID
 * back to the parent screen.
 */
@Composable
fun SessionProfileSwitcher(
    selectedUsername: String,
    profiles: List<SessionProfileOption>,
    onProfileSelected: (String) -> Unit
) {
    // Controls whether the profile dropdown menu is currently visible.
    // This is local UI state because the menu's visibility does not
    // need to be managed by the parent screen.
    var isMenuExpanded by remember {
        mutableStateOf(false)
    }

    // Display the currently selected profile.
    // Clicking the button opens the list of available profiles.
    TextButton(
        onClick = {
            isMenuExpanded = true
        }
    ) {
        Text(
            text = "👤 $selectedUsername ▾",
            color = themedAccentColor()
        )
    }

    // Displays the available profiles beneath the switcher button.
    DropdownMenu(
        expanded = isMenuExpanded,
        onDismissRequest = {
            // Close the menu if the user taps outside it
            // or otherwise dismisses the dropdown.
            isMenuExpanded = false
        }
    ) {
        // Create one menu item for each available campaign profile.
        profiles.forEach { profile ->
            DropdownMenuItem(
                text = {
                    // Group the profile details vertically so the username,
                    // character name and campaign role are easy to distinguish.
                    Column {
                        Text(
                            text = profile.username,
                            color = themedAccentColor()
                        )

                        // Character names are optional, so only display
                        // this row when the profile has an assigned character.
                        profile.characterName?.let { characterName ->
                            Text(
                                text = characterName,
                                style = MaterialTheme.typography.bodySmall,
                                color = themedAccentColor()
                            )
                        }

                        // Convert the stored campaign role into a readable label.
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
                    // Notify the parent screen which profile was selected.
                    // The parent is responsible for performing the actual
                    // profile switch and updating the active-session state.
                    onProfileSelected(profile.userId)

                    // Close the dropdown after the user makes a selection.
                    isMenuExpanded = false
                }
            )
        }
    }
}
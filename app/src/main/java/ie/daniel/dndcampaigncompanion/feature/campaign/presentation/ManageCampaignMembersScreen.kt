package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays local profiles that can be added to a campaign as players.
 *
 * Loads profiles that are not already members of the selected campaign
 * and delegates the add-player operation to the CampaignViewModel.
 */
@Composable
fun ManageCampaignMembersScreen(
    campaignViewModel: CampaignViewModel,
    campaignId: String,
    onBack: () -> Unit
) {
    // Determine which background artwork matches the current theme.
    // Luminance distinguishes the light parchment theme from the
    // darker leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Collect the ViewModel state as Compose state.
    // The screen automatically recomposes when available profiles change.
    val profilesState by campaignViewModel.availableProfilesUiState.collectAsState()

    // Tracks whether a profile is currently being added and
    // any error reported by the add-player operation.
    val addPlayerState by campaignViewModel.addPlayerUiState.collectAsState()

    // Request profiles that can join the campaign whenever the
    // campaign ID changes. The ViewModel handles loading and filtering.
    LaunchedEffect(campaignId) {
        campaignViewModel.loadAvailableProfiles(campaignId)
    }

    // Draw the background artwork behind the screen content.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Arrange the heading, instructions, messages and profile list
        // vertically. The list area can expand to use available space.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Return to the campaign details screen through
            // the navigation callback provided by the parent.
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text("Back to Campaign")
            }

            // Screen heading and instructions.
            Text(
                text = "Add Players",
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

            Text(
                text = "Select a local profile to add to this campaign as a Player.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Display errors from the add-player operation.
            // These are separate from errors loading available profiles.
            addPlayerState.errorMessage?.let { errorMessage ->
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Display the appropriate content based on the
            // profile loading state and the available results.
            when {
                profilesState.isLoading -> {
                    // Fill the remaining screen space with a centred
                    // loading indicator while profiles are retrieved.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = themedAccentColor()
                        )

                        Text(
                            text = "Loading available profiles...",
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                profilesState.errorMessage != null -> {
                    // Show an error if the ViewModel could not
                    // retrieve the available profiles.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = profilesState.errorMessage
                                ?: "Unable to load profiles.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                profilesState.profiles.isEmpty() -> {
                    // An empty list means there are no profiles
                    // available to add to this campaign.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No available profiles",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        Text(
                            text = "All existing profiles are already members of this campaign.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                else -> {
                    // Display the available profiles in a scrollable list.
                    // weight(1f) allows the list to occupy remaining
                    // space below the heading and instructions.
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Use the profile ID as a stable key so Compose
                        // can track each item when the list changes.
                        items(
                            items = profilesState.profiles,
                            key = { profile -> profile.id }
                        ) { profile ->
                            // Each profile is displayed in a themed card
                            // containing its name and an add-player action.
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = themedCardContainerColor()
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    themedCardOutlineColor()
                                )
                            ) {
                                // Keep profile information and its button
                                // on the same row, centred vertically.
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Display profile details on the left.
                                    // weight(1f) allows this section to
                                    // use available space beside the button.
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = profile.username,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = themedAccentColor()
                                        )

                                        Text(
                                            text = "Local profile",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    // Add the selected profile to the campaign.
                                    // The ViewModel handles the operation,
                                    // while its state controls the button.
                                    Button(
                                        onClick = {
                                            campaignViewModel.addPlayerToCampaign(
                                                campaignId = campaignId,
                                                playerUserId = profile.id,
                                                onSuccess = {}
                                            )
                                        },
                                        // Prevent additional add-player requests
                                        // while an operation is in progress.
                                        enabled = !addPlayerState.isAdding,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = themedPrimaryActionColor(),
                                            contentColor = themedPrimaryActionContentColor()
                                        )
                                    ) {
                                        // Update the button label while
                                        // the profile is being added.
                                        Text(
                                            if (addPlayerState.isAdding) {
                                                "Adding..."
                                            } else {
                                                "Add Player"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
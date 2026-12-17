package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileViewModel
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays the campaigns associated with the currently selected profile.
 *
 * Observes campaign and profile state from their ViewModels.
 * Shows the active profile, campaign list and navigation actions.
 * Campaign selection is passed to the navigation layer through a callback.
 */
@Composable
fun CampaignsScreen(
    campaignViewModel: CampaignViewModel,
    profileViewModel: ProfileViewModel,
    onManageProfiles: () -> Unit,
    onCreateCampaign: () -> Unit,
    onCampaignSelected: (String) -> Unit,
    onOpenCharacters: () -> Unit,
    onManageNotifications: () -> Unit,
    onManageThemePreference: () -> Unit
) {
    // Collect the ViewModel state as Compose state.
    // The screen automatically recomposes when either state changes.
    val campaignState by campaignViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()

    // Find the profile currently selected in the campaign state.
    // This lets the screen display which user is currently playing.
    val activeProfile = profileState.profiles.find {
        it.id == campaignState.activeProfileId
    }

    // Determine which background artwork matches the current theme.
    // Luminance helps distinguish the light parchment theme
    // from the darker leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // The Box allows the background image to fill the screen
    // while the campaign content is displayed on top of it.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.85f
                },
            contentScale = ContentScale.Crop
        )

        // LazyColumn makes the entire screen scrollable.
        // Items are created as needed rather than rendering every
        // campaign and action button at once.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Displays the screen heading at the top of the list.
            item {
                Text(
                    text = "Campaigns",
                    style = MaterialTheme.typography.headlineMedium,
                    color = themedAccentColor()
                )
            }

            // Display the active profile so the user knows
            // which profile's campaigns they are viewing.
            if (activeProfile != null) {
                item {
                    Text(
                        text = "Playing as ${activeProfile.username}",
                        style = MaterialTheme.typography.titleMedium,
                        color = themedAccentColor()
                    )
                }
            }

            // Choose what to display based on the campaign loading state
            // and whether the profile has any associated campaigns.
            when {
                campaignState.isLoading -> {
                    // Show a progress indicator while campaign data
                    // is being retrieved by the ViewModel.
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = "Loading campaigns...",
                                color = themedAccentColor()
                            )
                        }
                    }
                }

                campaignState.campaigns.isEmpty() -> {
                    // Inform the user when there are no campaigns
                    // to display for the currently selected profile.
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "You haven't joined any campaigns yet.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = themedAccentColor()
                            )

                            Text(
                                text = "Create a campaign or join one to get started.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                else -> {
                    // Render each campaign as a card.
                    // The campaign ID is used as a stable key so Compose
                    // can track individual items when the list changes.
                    items(
                        items = campaignState.campaigns,
                        key = { item -> item.campaign.id }
                    ) { item ->
                        Card(
                            // Clicking a campaign passes its ID to the
                            // navigation callback to open its details.
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCampaignSelected(item.campaign.id)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = themedCardContainerColor()
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = themedCardOutlineColor()
                            )
                        ) {
                            // Arrange the campaign information vertically
                            // inside the card with consistent spacing.
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Campaign name is the main heading
                                // within each selectable card.
                                Text(
                                    text = item.campaign.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = themedAccentColor()
                                )

                                // Display the role of the active profile
                                // within this particular campaign.
                                Text(
                                    text = "Role: ${item.membership.role.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = themedAccentColor()
                                )

                                // Display the campaign's current status.
                                Text(
                                    text = "Status: ${item.campaign.status.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Campaign descriptions are optional.
                                // Only display this text when a description exists.
                                item.campaign.description?.let { description ->
                                    // Use a theme-aware colour so descriptions
                                    // remain readable in both light and dark modes.
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Indicates that the card can be tapped
                                // to open the campaign details screen.
                                Text(
                                    text = "Tap to view campaign",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = themedAccentColor()
                                )
                            }
                        }
                    }
                }
            }

            // Action buttons are LazyColumn items too, so they remain
            // part of the scrollable screen below the campaign list.
            item {
                CampaignActionButton(
                    text = "Create Campaign",
                    onClick = onCreateCampaign
                )
            }

            item {
                CampaignActionButton(
                    text = "My Characters",
                    onClick = onOpenCharacters
                )
            }

            item {
                CampaignActionButton(
                    text = "Manage Profiles",
                    onClick = onManageProfiles
                )
            }

            item {
                CampaignActionButton(
                    text = "Manage Notifications",
                    onClick = onManageNotifications
                )
            }

            item {
                CampaignActionButton(
                    text = "Manage Theme Preference",
                    onClick = onManageThemePreference
                )
            }
        }
    }
}

/**
 * Displays a campaign screen action button using the shared theme colours.
 *
 * Extracting the button into a separate composable avoids repeating
 * the same styling and layout code for every action.
 *
 * The supplied callback determines what happens when the button is clicked.
 */
@Composable
private fun CampaignActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = themedPrimaryActionColor(),
            contentColor = themedPrimaryActionContentColor()
        )
    ) {
        Text(text)
    }
}
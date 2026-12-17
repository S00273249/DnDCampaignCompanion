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
 * Shows the user's role and campaign information, and provides navigation
 * to campaign details, character management and profile management.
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
    val campaignState by campaignViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()

    val activeProfile = profileState.profiles.find {
        it.id == campaignState.activeProfileId
    }

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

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

        // Makes the entire screen scrollable, including the heading and action buttons.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Displays the screen heading at the top of the scrollable content.
            item {
                Text(
                    text = "Campaigns",
                    style = MaterialTheme.typography.headlineMedium,
                    color = themedAccentColor()
                )
            }

            // Displays the currently selected profile above the campaign list.
            if (activeProfile != null) {
                item {
                    Text(
                        text = "Playing as ${activeProfile.username}",
                        style = MaterialTheme.typography.titleMedium,
                        color = themedAccentColor()
                    )
                }
            }

            when {
                campaignState.isLoading -> {
                    // Displays a loading indicator while campaign information is being retrieved.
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
                    // Displays a message when the profile has not joined any campaigns.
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
                    // Displays each campaign as a selectable card in the scrollable list.
                    items(
                        items = campaignState.campaigns,
                        key = { item -> item.campaign.id }
                    ) { item ->
                        Card(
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
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.campaign.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = themedAccentColor()
                                )

                                Text(
                                    text = "Role: ${item.membership.role.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = themedAccentColor()
                                )

                                Text(
                                    text = "Status: ${item.campaign.status.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                item.campaign.description?.let { description ->
                                    // Uses a theme-aware colour so user-provided campaign descriptions remain readable.
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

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

            // Places all action buttons after the campaign list so they scroll with the rest of the screen.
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
 * Allows the same button styling to be reused throughout the screen.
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

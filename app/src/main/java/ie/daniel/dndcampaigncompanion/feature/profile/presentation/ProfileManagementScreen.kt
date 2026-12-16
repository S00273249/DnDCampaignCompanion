package ie.daniel.dndcampaigncompanion.feature.profile.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun ProfileManagementScreen(
    viewModel: ProfileViewModel,
    onSwitchProfile: (String) -> Unit,
    onEditProfile: (String) -> Unit,
    onCreateProfile: () -> Unit,
    onBack: () -> Unit
) {
    // Observe the profile list and currently active profile from the ViewModel.
    val uiState by viewModel.uiState.collectAsState()

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Theme-specific background texture behind the screen content.
        Image(
            painter = painterResource(
                id = if (isLightTheme) {
                    R.drawable.arcane_handmade_paper_background
                } else {
                    R.drawable.ember_leather_background
                }
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Manage Profiles",
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

            Text(
                text = "Manage the profiles stored on this device.",
                style = MaterialTheme.typography.bodyLarge
            )

            // Display different content depending on the current profile loading state.
            when {
                // Show a loading indicator while the profile list is being retrieved.
                uiState.isLoading -> {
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
                    }
                }

                // Show a message when there are no profiles stored on the device.
                uiState.profiles.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No profiles have been created yet.",
                            color = themedAccentColor()
                        )
                    }
                }

                else -> {
                    // LazyColumn only composes the profile cards that are currently needed on screen.
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Create one list item for each saved profile.
                        // The profile ID provides a stable key for Compose.
                        items(
                            items = uiState.profiles,
                            key = { profile -> profile.id }
                        ) { profile ->
                            // Check whether this profile is the one currently selected on the device.
                            val isActive =
                                profile.id == uiState.activeProfileId

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = themedCardContainerColor()
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    themedCardOutlineColor()
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = profile.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = themedAccentColor()
                                    )

                                    // Display the profile's current activation status.
                                    Text(
                                        text = if (isActive) {
                                            "Currently active"
                                        } else {
                                            "Not currently active"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Open the editing screen for this profile.
                                        OutlinedButton(
                                            onClick = {
                                                onEditProfile(profile.id)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "Edit",
                                                color = themedAccentColor()
                                            )
                                        }

                                        // Only show the switch button for profiles that are not already active.
                                        if (!isActive) {
                                            Button(
                                                onClick = {
                                                    onSwitchProfile(profile.id)
                                                },
                                                modifier = Modifier.weight(1f),
                                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                                    containerColor = themedPrimaryActionColor(),
                                                    contentColor = themedPrimaryActionContentColor()
                                                )
                                            ) {
                                                Text("Switch")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Navigate to the profile creation screen.
            Button(
                onClick = onCreateProfile,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text("Create New Profile")
            }

            // Return to the previous screen.
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Back",
                    color = themedAccentColor()
                )
            }
        }
    }
}
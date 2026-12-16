package ie.daniel.dndcampaigncompanion.feature.profile.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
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
fun ProfileSelectionScreen(
    viewModel: ProfileViewModel,
    onProfileSelected: () -> Unit,
    onCreateProfile: () -> Unit
) {
    // Observe the available profiles and currently selected profile from the ViewModel.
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
                text = "Select Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

            Text(
                text = "Choose a profile to continue or create a new one.",
                style = MaterialTheme.typography.bodyLarge
            )

            // Show a loading indicator while the profile list is being retrieved.
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = themedAccentColor()
                    )
                }
            } else if (uiState.profiles.isEmpty()) {
                // Display a message when no profiles have been created on this device.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No profiles have been created yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = themedAccentColor()
                    )
                }
            } else {
                // Display the available profiles in a scrollable list.
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Create one selectable card for each profile.
                    // The profile ID provides a stable key for Compose.
                    items(
                        items = uiState.profiles,
                        key = { profile -> profile.id }
                    ) { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Save this profile as the active profile.
                                    viewModel.selectProfile(profile.id)

                                    // Notify the navigation layer that a profile was selected.
                                    onProfileSelected()
                                },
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
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = profile.username,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = themedAccentColor()
                                )

                                // Indicate whether this profile is already selected.
                                Text(
                                    text = if (profile.id == uiState.activeProfileId) {
                                        "Currently selected"
                                    } else {
                                        "Tap to select"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
        }
    }
}
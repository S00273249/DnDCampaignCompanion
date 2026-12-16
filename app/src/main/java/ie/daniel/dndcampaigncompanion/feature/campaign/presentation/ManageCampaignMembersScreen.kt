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

@Composable
fun ManageCampaignMembersScreen(
    campaignViewModel: CampaignViewModel,
    campaignId: String,
    onBack: () -> Unit
) {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val profilesState by campaignViewModel.availableProfilesUiState.collectAsState()

    val addPlayerState by campaignViewModel.addPlayerUiState.collectAsState()

    LaunchedEffect(campaignId) {
        campaignViewModel.loadAvailableProfiles(campaignId)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text("Back to Campaign")
            }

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

            addPlayerState.errorMessage?.let { errorMessage ->
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            when {
                profilesState.isLoading -> {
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
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = profilesState.profiles,
                            key = { profile -> profile.id }
                        ) { profile ->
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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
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

                                    Button(
                                        onClick = {
                                            campaignViewModel.addPlayerToCampaign(
                                                campaignId = campaignId,
                                                playerUserId = profile.id,
                                                onSuccess = {}
                                            )
                                        },
                                        enabled = !addPlayerState.isAdding,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = themedPrimaryActionColor(),
                                            contentColor = themedPrimaryActionContentColor()
                                        )
                                    ) {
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
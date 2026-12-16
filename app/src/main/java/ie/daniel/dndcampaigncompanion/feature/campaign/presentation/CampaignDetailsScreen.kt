package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignStatus
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun CampaignDetailsScreen(
    campaignViewModel: CampaignViewModel,
    campaignId: String,
    onBack: () -> Unit,
    onEditCampaign: (String) -> Unit,
    onManageMembers: (String) -> Unit,
    onManageCharacter: (String) -> Unit,
    onOpenSessions: (String) -> Unit
) {
    val detailsState by campaignViewModel.detailsUiState.collectAsState()
    val campaignListState by campaignViewModel.uiState.collectAsState()

    LaunchedEffect(campaignId) {
        campaignViewModel.loadCampaignDetails(campaignId)
    }

    val campaign = detailsState.campaign
    val activeProfileId = campaignListState.activeProfileId

    val currentMembership = detailsState.members.firstOrNull {
        it.membership.userId == activeProfileId
    }

    val canEditCampaign =
        campaign != null &&
                campaign.status == CampaignStatus.ACTIVE &&
                currentMembership?.membership?.role == CampaignRole.DM

    val canManageCharacter =
        campaign != null &&
                campaign.status == CampaignStatus.ACTIVE &&
                currentMembership?.membership?.role == CampaignRole.PLAYER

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
                Text("Back to Campaigns")
            }

            when {
                detailsState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()

                        Text(
                            text = "Loading campaign...",
                            color = themedAccentColor()
                        )
                    }
                }

                detailsState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        detailsState.errorMessage?.let { errorMessage ->
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                campaign != null -> {
                    val dateFormatter = DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy"
                    )

                    val formattedDate = Instant
                        .ofEpochMilli(campaign.startingDate)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                        .format(dateFormatter)

                    val activePlayerCount = detailsState.members.count {
                        it.membership.role == CampaignRole.PLAYER
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = campaign.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = themedAccentColor()
                                )

                                Text(
                                    text = "Status: ${campaign.status.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = themedAccentColor()
                                )

                                campaign.description?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }

                                Button(
                                    onClick = {
                                        onOpenSessions(campaign.id)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = themedPrimaryActionColor(),
                                        contentColor = themedPrimaryActionContentColor()
                                    )
                                ) {
                                    Text("Sessions")
                                }

                                if (canEditCampaign) {
                                    Button(
                                        onClick = {
                                            onEditCampaign(campaign.id)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = themedPrimaryActionColor(),
                                            contentColor = themedPrimaryActionContentColor()
                                        )
                                    ) {
                                        Text("Edit Campaign")
                                    }

                                    Button(
                                        onClick = {
                                            onManageMembers(campaign.id)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = themedPrimaryActionColor(),
                                            contentColor = themedPrimaryActionContentColor()
                                        )
                                    ) {
                                        Text("Manage Members")
                                    }
                                }

                                if (canManageCharacter) {
                                    Button(
                                        onClick = {
                                            onManageCharacter(campaign.id)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = themedPrimaryActionColor(),
                                            contentColor = themedPrimaryActionContentColor()
                                        )
                                    ) {
                                        Text("Manage My Character")
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = themedCardContainerColor()
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = themedCardOutlineColor()
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Campaign Information",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = themedAccentColor()
                                    )

                                    DetailRow(
                                        label = "Setting",
                                        value = campaign.setting ?: "Not specified"
                                    )

                                    DetailRow(
                                        label = "Location",
                                        value = campaign.location ?: "Not specified"
                                    )

                                    DetailRow(
                                        label = "Starting Date",
                                        value = formattedDate
                                    )

                                    DetailRow(
                                        label = "Maximum Players",
                                        value = campaign.maxPlayers.toString()
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = themedCardContainerColor()
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = themedCardOutlineColor()
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Members",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = themedAccentColor()
                                    )

                                    Text(
                                        text = "$activePlayerCount / ${campaign.maxPlayers} players",
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    HorizontalDivider(
                                        color = themedCardOutlineColor()
                                    )

                                    detailsState.members
                                        .filter {
                                            it.membership.role == CampaignRole.DM
                                        }
                                        .forEach { member ->
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "Dungeon Master",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = themedAccentColor()
                                                )

                                                Text(
                                                    text = member.profile?.username
                                                        ?: "Unknown profile",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }

                                    detailsState.members
                                        .filter {
                                            it.membership.role == CampaignRole.PLAYER
                                        }
                                        .forEachIndexed { index, member ->
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "Player ${index + 1}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = themedAccentColor()
                                                )

                                                Text(
                                                    text = member.profile?.username
                                                        ?: "Unknown profile",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )

                                                val character = member.character

                                                if (character != null) {
                                                    Text(
                                                        text = "Character: ${character.name}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = themedAccentColor()
                                                    )

                                                    val characterDescription = listOfNotNull(
                                                        character.species,
                                                        character.characterClass,
                                                        character.subclass
                                                    ).joinToString(" • ")

                                                    if (characterDescription.isNotBlank()) {
                                                        Text(
                                                            text = characterDescription,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        text = "No character assigned",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = themedAccentColor()
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
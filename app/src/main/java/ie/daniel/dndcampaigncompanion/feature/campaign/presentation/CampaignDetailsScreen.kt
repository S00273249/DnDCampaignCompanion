package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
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

/**
 * Displays the details of a selected campaign.
 *
 * The screen loads the campaign and its members through the ViewModel.
 * It displays campaign information, member profiles and assigned characters.
 *
 * Available actions depend on the current profile's membership role
 * and whether the campaign is still active.
 *
 * Navigation is handled through callbacks so this screen does not need
 * to know how the app's navigation routes are defined.
 */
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
    // Observe the campaign details and campaign list states from the ViewModel.
    // Compose recomposes the screen when either state changes.
    val detailsState by campaignViewModel.detailsUiState.collectAsState()
    val campaignListState by campaignViewModel.uiState.collectAsState()

    // Load the selected campaign's details when the campaign ID changes.
    // LaunchedEffect runs this operation when entering the screen and
    // again if a different campaign ID is supplied.
    LaunchedEffect(campaignId) {
        campaignViewModel.loadCampaignDetails(campaignId)
    }

    // The campaign is null until its details have been loaded successfully.
    val campaign = detailsState.campaign

    // The active profile identifies which campaign membership belongs
    // to the current user of the shared device.
    val activeProfileId = campaignListState.activeProfileId

    // Find the current profile's membership in this campaign.
    // The membership contains the user's campaign role.
    val currentMembership = detailsState.members.firstOrNull {
        it.membership.userId == activeProfileId
    }

    // Only a DM in an active campaign can edit the campaign
    // or manage its members.
    val canEditCampaign =
        campaign != null &&
                campaign.status == CampaignStatus.ACTIVE &&
                currentMembership?.membership?.role == CampaignRole.DM

    // Only a player in an active campaign can manage their character
    // through this screen.
    val canManageCharacter =
        campaign != null &&
                campaign.status == CampaignStatus.ACTIVE &&
                currentMembership?.membership?.role == CampaignRole.PLAYER

    // Body text needs to contrast with both the light parchment and dark leather backgrounds.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Use colours that remain readable against the application's
    // custom light and dark background artwork.
    val bodyTextColor = if (isLightTheme) {
        Color(0xFF3E3028)
    } else {
        Color(0xFFF1E6D0)
    }

    // Select the background image to match the active theme.
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Box allows the background image and screen content
    // to occupy the same space, with the content drawn above it.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Reduce the background opacity so foreground content
                    // remains easier to read.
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
            // Return to the campaign list through the navigation callback.
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text("Back to Campaigns")
            }

            // Display the appropriate content depending on the current
            // state of the campaign details request.
            when {
                detailsState.isLoading -> {
                    // Show a loading indicator while the ViewModel
                    // retrieves the campaign information.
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
                    // If loading fails, display the error message
                    // instead of attempting to display campaign details.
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
                    // Format the campaign's stored starting date
                    // into a readable date for display.
                    val dateFormatter = DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy"
                    )

                    val formattedDate = Instant
                        .ofEpochMilli(campaign.startingDate)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                        .format(dateFormatter)

                    // Count only player memberships.
                    // The DM is not included in the player limit.
                    val activePlayerCount = detailsState.members.count {
                        it.membership.role == CampaignRole.PLAYER
                    }

                    // LazyColumn displays the campaign information in a
                    // vertically scrolling list, creating items as needed.
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // First item contains the campaign heading,
                        // description and available campaign actions.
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

                                // Only display the description if one exists.
                                campaign.description?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = bodyTextColor
                                    )
                                }

                                // Every campaign member can access its sessions.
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

                                // Show campaign management actions only to
                                // the DM of an active campaign.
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

                                // Show the character management action only
                                // to a player in an active campaign.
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

                        // Second item displays the campaign's main information
                        // inside a themed card.
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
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
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Campaign Information",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = themedAccentColor()
                                    )

                                    // Display optional values with a fallback
                                    // when the campaign has no value stored.
                                    DetailRow(
                                        label = "Setting",
                                        value = campaign.setting ?: "Not specified",
                                        bodyTextColor = bodyTextColor
                                    )

                                    DetailRow(
                                        label = "Location",
                                        value = campaign.location ?: "Not specified",
                                        bodyTextColor = bodyTextColor
                                    )

                                    DetailRow(
                                        label = "Starting Date",
                                        value = formattedDate,
                                        bodyTextColor = bodyTextColor
                                    )

                                    DetailRow(
                                        label = "Maximum Players",
                                        value = campaign.maxPlayers.toString(),
                                        bodyTextColor = bodyTextColor
                                    )
                                }
                            }
                        }

                        // Third item displays the campaign's DM and players,
                        // along with any characters assigned to them.
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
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
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Members",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = themedAccentColor()
                                    )

                                    // Display the number of players against
                                    // the campaign's configured player limit.
                                    Text(
                                        text = "$activePlayerCount / ${campaign.maxPlayers} players",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = bodyTextColor
                                    )

                                    HorizontalDivider(
                                        color = themedCardOutlineColor()
                                    )

                                    // Filter the membership list to display
                                    // the Dungeon Master separately from players.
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

                                                // Profile information may be missing,
                                                // so provide a fallback name.
                                                Text(
                                                    text = member.profile?.username
                                                        ?: "Unknown profile",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = bodyTextColor
                                                )
                                            }
                                        }

                                    // Display each player and their assigned character.
                                    // forEachIndexed gives each player a display number.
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
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = bodyTextColor
                                                )

                                                // A player may not have a character assigned yet.
                                                // Display character information only when one exists.
                                                val character = member.character

                                                if (character != null) {
                                                    Text(
                                                        text = "Character: ${character.name}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = themedAccentColor()
                                                    )

                                                    // Combine the available character details
                                                    // into one line, skipping any missing values.
                                                    val characterDescription = listOfNotNull(
                                                        character.species,
                                                        character.characterClass,
                                                        character.subclass
                                                    ).joinToString(" • ")

                                                    // Avoid displaying an empty description
                                                    // if all character details are missing.
                                                    if (characterDescription.isNotBlank()) {
                                                        Text(
                                                            text = characterDescription,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = bodyTextColor
                                                        )
                                                    }
                                                } else {
                                                    // Let the user know that the player
                                                    // currently has no assigned character.
                                                    Text(
                                                        text = "No character assigned",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = bodyTextColor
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

/**
 * Displays a label and its value in a horizontal row.
 *
 * Used to keep campaign information consistently formatted
 * without repeating the same layout code for every field.
 *
 * The label uses the theme accent colour, while the value
 * uses the supplied body text colour for readability.
 */
@Composable
private fun DetailRow(
    label: String,
    value: String,
    bodyTextColor: Color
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
            style = MaterialTheme.typography.bodyMedium,
            color = bodyTextColor
        )
    }
}
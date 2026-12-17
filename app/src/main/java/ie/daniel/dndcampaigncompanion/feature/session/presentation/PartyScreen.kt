package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignMemberUiItem
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor

/**
 * Displays the members of the current campaign.
 *
 * The screen receives its member data and click callback from its parent
 * rather than loading data itself. This keeps it focused on displaying
 * the party and responding to user interaction.
 */
@Composable
fun PartyScreen(
    members: List<CampaignMemberUiItem>,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Count only members with the PLAYER role.
    // The total campaign member count also includes the Dungeon Master.
    val playerCount = members.count {
        it.membership.role == CampaignRole.PLAYER
    }

    // Use the background colour's luminance to determine which
    // decorative background texture suits the current theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundTexture = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Box allows the background image to sit behind the screen content.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundTexture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen heading and a summary of the campaign membership.
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Party",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = themedAccentColor()
                )

                Text(
                    text = "$playerCount players • ${members.size} campaign members",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Display a placeholder card when the campaign has no members.
            if (members.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = themedCardContainerColor()
                    ),
                    border = BorderStroke(
                        1.dp,
                        themedCardOutlineColor()
                    )
                ) {
                    Text(
                        text = "No campaign members found.",
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // LazyColumn only composes the list items currently needed
                // on screen, which is more efficient for larger lists.
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Membership ID provides a stable key for each list item.
                    // This helps Compose track items when the list changes.
                    items(
                        items = members,
                        key = { it.membership.id }
                    ) { member ->
                        PartyMemberCard(
                            member = member,
                            onClick = {
                                // Pass the selected member's user ID to the
                                // parent so it can navigate to their character.
                                onPlayerClick(member.membership.userId)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Displays an individual campaign member and their assigned character.
 *
 * A player card can be clicked to view their character when one is assigned.
 * Dungeon Master cards and players without characters are not clickable.
 */
@Composable
private fun PartyMemberCard(
    member: CampaignMemberUiItem,
    onClick: () -> Unit
) {
    // Provide a fallback username if profile information is unavailable.
    val username = member.profile?.username ?: "Unknown Profile"

    val character = member.character

    // The campaign role determines the member's label and colour styling.
    val isDungeonMaster = member.membership.role == CampaignRole.DM

    // Only regular players with an assigned character can open the card.
    val canOpenCharacter = !isDungeonMaster && character != null

    // Used to choose suitable avatar colours for the current theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                // Add clickable behaviour only when a character can be viewed.
                // Otherwise, the card remains a display-only item.
                if (canOpenCharacter) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(18.dp),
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Circular avatar uses the first letter of the username.
            // Dungeon Masters receive a distinct tertiary colour.
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (isDungeonMaster) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else if (isLightTheme) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = username.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDungeonMaster) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else if (isLightTheme) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }

            // weight(1f) allows the text column to occupy the remaining
            // horizontal space alongside the fixed-size avatar.
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = username,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Role badge visually distinguishes the DM from players.
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isDungeonMaster) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else if (isLightTheme) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ) {
                        Text(
                            text = if (isDungeonMaster) "DM" else "PLAYER",
                            modifier = Modifier.padding(
                                horizontal = 7.dp,
                                vertical = 3.dp
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDungeonMaster) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else if (isLightTheme) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }

                // Show the assigned character's name and details when present.
                if (character != null) {
                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )

                    // Build a description using whichever optional character
                    // details are available, separated by bullet characters.
                    listOfNotNull(
                        character.species,
                        character.characterClass,
                        character.subclass
                    ).joinToString(" • ").let { characterDescription ->
                        if (characterDescription.isNotBlank()) {
                            Text(
                                text = characterDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Explain why there is no character information to show.
                    Text(
                        text = if (isDungeonMaster) {
                            "Dungeon Master"
                        } else {
                            "No character assigned"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Only show the navigation hint when the card is clickable.
                if (canOpenCharacter) {
                    Text(
                        text = "View character →",
                        style = MaterialTheme.typography.labelMedium,
                        color = themedAccentColor()
                    )
                }
            }
        }
    }
}
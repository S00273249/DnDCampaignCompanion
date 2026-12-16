package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor

@Composable
fun CharacterStatsSection(
    assignment: CampaignCharacterEntity,
    viewModel: CharacterViewModel
) {
    // Controls whether the statistics editing dialog is visible.
    var showStatsDialog by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = themedCardContainerColor()
        ),
        border = BorderStroke(
            1.dp,
            themedCardOutlineColor()
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Character Stats",
                    style = MaterialTheme.typography.titleLarge,
                    color = themedAccentColor()
                )

                // Opens the dialog where the player can edit their campaign statistics.
                TextButton(
                    onClick = {
                        showStatsDialog = true
                    }
                ) {
                    Text(
                        text = "Edit",
                        color = themedAccentColor()
                    )
                }
            }

            // Displays the character's level, current/max HP and gold.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatValue(
                    label = "Level",
                    value = assignment.level.toString(),
                    modifier = Modifier.weight(1f)
                )

                StatValue(
                    label = "Hit Points",
                    value = "${assignment.currentHp ?: 0} / ${assignment.maxHp ?: 0}",
                    modifier = Modifier.weight(1.4f)
                )

                StatValue(
                    label = "Gold",
                    value = assignment.gold.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Ability Scores",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            // Displays the first three ability scores.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatValue(
                    "STR",
                    assignment.strength?.toString() ?: "—",
                    Modifier.weight(1f)
                )

                StatValue(
                    "DEX",
                    assignment.dexterity?.toString() ?: "—",
                    Modifier.weight(1f)
                )

                StatValue(
                    "CON",
                    assignment.constitution?.toString() ?: "—",
                    Modifier.weight(1f)
                )
            }

            // Displays the remaining three ability scores.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatValue(
                    "INT",
                    assignment.intelligence?.toString() ?: "—",
                    Modifier.weight(1f)
                )

                StatValue(
                    "WIS",
                    assignment.wisdom?.toString() ?: "—",
                    Modifier.weight(1f)
                )

                StatValue(
                    "CHA",
                    assignment.charisma?.toString() ?: "—",
                    Modifier.weight(1f)
                )
            }
        }
    }

    // Shows the editing dialog and sends the updated values to the ViewModel when saved.
    if (showStatsDialog) {
        CharacterStatsDialog(
            assignment = assignment,
            onDismiss = {
                showStatsDialog = false
            },
            onSave = {
                viewModel.saveCampaignStats(it)
                showStatsDialog = false
            }
        )
    }
}

// Displays one statistic inside a subtly contrasting themed panel.
@Composable
private fun StatValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = themedCardContainerColor(),
        border = BorderStroke(
            1.dp,
            themedCardOutlineColor()
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )
        }
    }
}

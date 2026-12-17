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

/**
 * Displays the campaign-specific statistics for a character.
 *
 * Shows level, hit points, gold and the six ability scores.
 * The player can open a dialog to edit these values.
 * The ViewModel handles saving the updated assignment.
 */
@Composable
fun CharacterStatsSection(
    assignment: CampaignCharacterEntity,
    viewModel: CharacterViewModel
) {
    // Controls whether the statistics editing dialog is visible.
    // This is local UI state because it only affects whether the dialog is displayed.
    var showStatsDialog by remember {
        mutableStateOf(false)
    }

    // Groups the character's statistics inside a themed card.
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
            // Displays the section heading and the action to edit the statistics.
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
            // Each statistic uses a weighted width so the values share the available row space.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatValue(
                    label = "Level",
                    value = assignment.level.toString(),
                    modifier = Modifier.weight(1f)
                )

                // Shows current HP alongside maximum HP.
                // Null values are displayed as zero rather than as missing text.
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

            // Adds a separate heading for the character's six ability scores.
            Text(
                text = "Ability Scores",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            // Displays the first three ability scores: Strength, Dexterity and Constitution.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Optional ability scores display a dash when no value has been entered.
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

            // Displays the remaining three ability scores: Intelligence, Wisdom and Charisma.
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
                // Closes the dialog without saving changes.
                showStatsDialog = false
            },
            onSave = {
                // Passes the updated statistics to the ViewModel for persistence.
                viewModel.saveCampaignStats(it)

                // Closes the dialog after submitting the save operation.
                showStatsDialog = false
            }
        )
    }
}

/**
 * Displays one statistic inside a subtly contrasting themed panel.
 *
 * Reusing this composable keeps the layout, spacing and styling
 * consistent across level, HP, gold and ability score values.
 *
 * The modifier allows each statistic to control its own width in a row.
 */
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
            // Displays the statistic's short label above its value.
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Uses the theme accent colour to make the value stand out.
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )
        }
    }
}
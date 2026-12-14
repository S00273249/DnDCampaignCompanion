package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterEntity

@Composable
fun CharacterStatsSection(
    assignment: CampaignCharacterEntity,
    viewModel: CharacterViewModel
) {
    // Controls whether the statistics editing dialog is visible.
    var showStatsDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Character Stats",
                    style = MaterialTheme.typography.titleLarge
                )

                // Opens the dialog where the player can edit their campaign statistics.
                TextButton(
                    onClick = { showStatsDialog = true }
                ) {
                    Text("Edit")
                }
            }

            // Displays the character's level, current/max HP and gold.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatValue("Level", assignment.level.toString())
                StatValue(
                    "Hit Points",
                    "${assignment.currentHp ?: 0} / ${assignment.maxHp ?: 0}"
                )
                StatValue("Gold", assignment.gold.toString())
            }

            Text(
                "Ability Scores",
                style = MaterialTheme.typography.titleMedium
            )

            // Displays the first three ability scores.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatValue("STR", assignment.strength?.toString() ?: "—")
                StatValue("DEX", assignment.dexterity?.toString() ?: "—")
                StatValue("CON", assignment.constitution?.toString() ?: "—")
            }

            // Displays the remaining three ability scores.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatValue("INT", assignment.intelligence?.toString() ?: "—")
                StatValue("WIS", assignment.wisdom?.toString() ?: "—")
                StatValue("CHA", assignment.charisma?.toString() ?: "—")
            }
        }
    }

    // Shows the editing dialog and sends the updated values to the ViewModel when saved.
    if (showStatsDialog) {
        CharacterStatsDialog(
            assignment = assignment,
            onDismiss = { showStatsDialog = false },
            onSave = {
                viewModel.saveCampaignStats(it)
                showStatsDialog = false
            }
        )
    }
}

// Displays one statistic with its label and value.
@Composable
private fun StatValue(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

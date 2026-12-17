package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SelectRollPurposeDialog(
    combatantName: String,
    onDismiss: () -> Unit,
    onRollPurposeSelected: (String, String?) -> Unit
) {
    var selectedPurpose by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val rollPurposes = listOf(
        "Attack Roll",
        "Damage Roll",
        "Ability Check",
        "Saving Throw",
        "Initiative",
        "Other"
    )

    val abilities = listOf(
        "STR",
        "DEX",
        "CON",
        "INT",
        "WIS",
        "CHA"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (selectedPurpose == null) {
                    "Select Roll Purpose"
                } else {
                    selectedPurpose!!
                },
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            // Allow the dialog options to scroll when landscape height is limited.
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (selectedPurpose == null) {
                    Text(
                        text = "Rolling for $combatantName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    rollPurposes.forEach { purpose ->
                        TextButton(
                            onClick = {
                                if (
                                    purpose == "Attack Roll" ||
                                    purpose == "Ability Check" ||
                                    purpose == "Saving Throw"
                                ) {
                                    selectedPurpose = purpose
                                } else {
                                    onRollPurposeSelected(purpose, null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = purpose,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Select an ability:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    abilities.forEach { ability ->
                        TextButton(
                            onClick = {
                                onRollPurposeSelected(
                                    selectedPurpose!!,
                                    ability
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = ability,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            selectedPurpose = null
                        }
                    ) {
                        Text(
                            text = "Back",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Cancel",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    )
}
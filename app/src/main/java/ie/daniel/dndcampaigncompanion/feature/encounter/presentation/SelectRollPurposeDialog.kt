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

/**
 * Dialog allowing the user to record the purpose of a combatant's dice roll.
 *
 * Some roll purposes require an additional ability selection, so the dialog
 * presents a second step when necessary.
 *
 * @param combatantName Name of the combatant making the roll.
 * @param onDismiss Callback used when the dialog is cancelled or dismissed.
 * @param onRollPurposeSelected Returns the selected roll purpose and optional
 * ability to the calling screen.
 */
@Composable
fun SelectRollPurposeDialog(
    combatantName: String,
    onDismiss: () -> Unit,
    onRollPurposeSelected: (String, String?) -> Unit
) {
    // Stores the selected purpose while the dialog is open.
    // rememberSaveable preserves this selection across configuration changes.
    // A null value means the user is still choosing the initial roll purpose.
    var selectedPurpose by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Roll purposes that can be recorded in encounter history.
    val rollPurposes = listOf(
        "Attack Roll",
        "Damage Roll",
        "Ability Check",
        "Saving Throw",
        "Initiative",
        "Other"
    )

    // Abilities available when the selected roll purpose requires one.
    val abilities = listOf(
        "STR",
        "DEX",
        "CON",
        "INT",
        "WIS",
        "CHA"
    )

    AlertDialog(
        // Handles dismissal through the dialog's normal dismissal mechanism.
        onDismissRequest = onDismiss,
        title = {
            // The title changes to the selected purpose during the second step.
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
                // First step: choose what the combatant is rolling for.
                if (selectedPurpose == null) {
                    Text(
                        text = "Rolling for $combatantName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    rollPurposes.forEach { purpose ->
                        TextButton(
                            onClick = {
                                // These purposes require the user to select
                                // which ability is involved before completing.
                                if (
                                    purpose == "Attack Roll" ||
                                    purpose == "Ability Check" ||
                                    purpose == "Saving Throw"
                                ) {
                                    // Store the purpose and show the ability options.
                                    selectedPurpose = purpose
                                } else {
                                    // These purposes do not require an ability.
                                    // Return the selection immediately.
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
                    // Second step: select the ability associated with the roll.
                    Text(
                        text = "Select an ability:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    abilities.forEach { ability ->
                        TextButton(
                            onClick = {
                                // Return both the original purpose and selected ability.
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

                    // Return to the purpose list without closing the dialog.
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
        // No separate confirm button is needed because selecting an option
        // completes the choice and invokes the callback immediately.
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
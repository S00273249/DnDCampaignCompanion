package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier

/**
 * Displays a dialog for creating a new combat encounter.
 *
 * The user can enter an encounter name and choose whether campaign
 * player characters should automatically be added to the encounter.
 *
 * The dialog manages its temporary form state and passes the completed
 * values to the onCreate callback for handling by the parent screen or ViewModel.
 *
 * isSaving allows the parent to disable actions while creation is in progress.
 */
@Composable
fun CreateEncounterDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, Boolean) -> Unit
) {
    // rememberSaveable retains the entered name across configuration changes,
    // such as rotating the device, while the dialog remains visible.
    var name by rememberSaveable {
        mutableStateOf("")
    }

    // Player characters are included by default.
    // The checkbox lets the user decide whether campaign players
    // should be automatically added to the new encounter.
    var addPlayers by rememberSaveable {
        mutableStateOf(true)
    }

    AlertDialog(
        // Called when the user dismisses the dialog by tapping outside
        // it or pressing the system Back button.
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Encounter",
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            // Allow the dialog content to scroll if landscape height is limited.
            // This prevents the input field and checkbox from being clipped.
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ENCOUNTER NAME
                // The user enters the name that will identify this encounter.
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Encounter Name")
                    },
                    singleLine = true
                )

                // PLAYER CHARACTER OPTION
                // Checkbox state is controlled by addPlayers.
                // Checking it requests that campaign player characters
                // are included when the encounter is created.
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = addPlayers,
                        onCheckedChange = {
                            addPlayers = it
                        }
                    )

                    Text(
                        text = "Add campaign player characters",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            // Require a non-empty encounter name and prevent repeated
            // submissions while the creation operation is in progress.
            TextButton(
                enabled = name.isNotBlank() && !isSaving,
                onClick = {
                    // Remove leading and trailing spaces from the encounter name.
                    // Pass both the name and player inclusion setting to the parent.
                    onCreate(name.trim(), addPlayers)
                }
            ) {
                // Display progress feedback while the encounter is being created.
                Text(
                    text = if (isSaving) "Creating..." else "Create",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        dismissButton = {
            // Prevent dismissal through the Cancel button while saving.
            TextButton(
                enabled = !isSaving,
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
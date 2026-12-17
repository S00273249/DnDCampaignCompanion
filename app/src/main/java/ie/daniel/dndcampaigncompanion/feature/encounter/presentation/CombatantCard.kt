package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays a combatant's information and provides controls for updating
 * their initiative and current hit points during an encounter.
 *
 * The combatant entity supplies the saved data, while callbacks pass
 * changes back to the parent screen or ViewModel for persistence.
 *
 * The current turn combatant is visually highlighted to help the
 * Dungeon Master identify whose turn it is during combat.
 */
@Composable
fun CombatantCard(
    combatant: EncounterCombatantEntity,
    isCurrentTurn: Boolean,
    onInitiativeChanged: (Int) -> Unit,
    onHitPointsChanged: (Int) -> Unit
) {
    // Keep the initiative input as editable text.
    // Reinitialise it when this combatant's ID or saved initiative changes.
    // This allows the field to reflect updated data without resetting it
    // during every normal Compose recomposition.
    var initiativeText by remember(combatant.id, combatant.initiative) {
        mutableStateOf(combatant.initiative.toString())
    }

    // Keep the HP input separate from the saved entity value while editing.
    // Reinitialise it if this combatant's ID or current HP changes.
    var hpText by remember(combatant.id, combatant.currentHp) {
        mutableStateOf(combatant.currentHp.toString())
    }

    // rememberSaveable retains whether the HP editor is open across
    // configuration changes, such as rotating the device.
    var showHpEditor by rememberSaveable(combatant.id) {
        mutableStateOf(false)
    }

    // Card styling changes when this combatant is taking the current turn.
    // The theme helpers provide consistent colours for normal cards.
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentTurn) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                themedCardContainerColor()
            }
        ),
        border = BorderStroke(
            1.dp,
            if (isCurrentTurn) {
                MaterialTheme.colorScheme.secondary
            } else {
                themedCardOutlineColor()
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // COMBATANT DETAILS
            // Show the combatant's name and whether they are a player or enemy.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = combatant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = if (combatant.combatantType == "PLAYER") {
                            "Player Character"
                        } else {
                            "Enemy"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Display a turn indicator when this combatant is active.
                if (isCurrentTurn) {
                    Text(
                        text = "TURN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // INITIATIVE
            // Initiative determines the combatant's position in turn order.
            // The input accepts digits and a minus sign so negative values
            // can also be entered.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = initiativeText,
                    onValueChange = {
                        initiativeText = it.filter { character ->
                            character.isDigit() || character == '-'
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Initiative")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                // Only allow saving when the entered initiative
                // can be converted into a valid integer.
                Button(
                    onClick = {
                        // Convert the text to an integer and pass it to the parent.
                        // let() ensures the callback is only invoked when conversion succeeds.
                        initiativeText.toIntOrNull()?.let(onInitiativeChanged)
                    },
                    enabled = initiativeText.toIntOrNull() != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themedPrimaryActionColor(),
                        contentColor = themedPrimaryActionContentColor()
                    )
                ) {
                    Text("Save")
                }
            }

            // HIT POINTS SUMMARY
            // Display the saved current HP alongside the combatant's maximum HP.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HP: ${combatant.currentHp} / ${combatant.maxHp}",
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary
                )

                // Toggle the inline HP editor open or closed.
                TextButton(
                    onClick = {
                        showHpEditor = !showHpEditor
                    }
                ) {
                    Text(
                        text = if (showHpEditor) "Cancel" else "Update HP",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // CURRENT HP EDITOR
            // Only display the input controls when the user chooses to update HP.
            if (showHpEditor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hpText,
                        onValueChange = {
                            // Only allow numeric input for current hit points.
                            hpText = it.filter { character ->
                                character.isDigit()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Text("Current HP")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    // Save the updated HP if it is a valid integer and does
                    // not exceed the combatant's maximum HP.
                    Button(
                        onClick = {
                            // Send the new HP value to the parent for updating.
                            hpText.toIntOrNull()?.let(onHitPointsChanged)

                            // Close the editor after submitting the update.
                            showHpEditor = false
                        },
                        enabled = hpText.toIntOrNull() != null &&
                                hpText.toIntOrNull()!! <= combatant.maxHp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themedPrimaryActionColor(),
                            contentColor = themedPrimaryActionContentColor()
                        )
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
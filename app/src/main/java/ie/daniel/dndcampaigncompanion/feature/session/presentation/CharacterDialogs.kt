package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignInventoryItemEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor

// These are the available categories when adding an inventory item.
// Keeping them in one list ensures the dropdown uses consistent options.
private val inventoryTypes = listOf(
    "Weapon",
    "Armour",
    "Potion",
    "Equipment",
    "Other"
)

// Allows the player to edit campaign-specific character statistics.
// These values belong to the character's campaign assignment rather than
// the character's general details, so changes apply within this campaign.
@Composable
fun CharacterStatsDialog(
    assignment: CampaignCharacterEntity,
    onDismiss: () -> Unit,
    onSave: (CampaignCharacterEntity) -> Unit
) {
    // Stores the values currently being edited in the dialog.
    // rememberSaveable preserves the form state across configuration changes,
    // such as device rotation, while the dialog remains active.
    var level by rememberSaveable { mutableStateOf(assignment.level) }
    var currentHp by rememberSaveable {
        mutableStateOf(assignment.currentHp?.toString() ?: "0")
    }
    var gold by rememberSaveable { mutableStateOf(assignment.gold.toString()) }
    var strength by rememberSaveable {
        mutableStateOf(assignment.strength?.toString() ?: "")
    }
    var dexterity by rememberSaveable {
        mutableStateOf(assignment.dexterity?.toString() ?: "")
    }
    var constitution by rememberSaveable {
        mutableStateOf(assignment.constitution?.toString() ?: "")
    }
    var intelligence by rememberSaveable {
        mutableStateOf(assignment.intelligence?.toString() ?: "")
    }
    var wisdom by rememberSaveable {
        mutableStateOf(assignment.wisdom?.toString() ?: "")
    }
    var charisma by rememberSaveable {
        mutableStateOf(assignment.charisma?.toString() ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Character Stats",
                color = themedAccentColor()
            )
        },
        text = {
            // A LazyColumn allows the player to scroll through all the editable statistics.
            // The fixed height keeps the dialog usable when the form is taller than the screen.
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(420.dp)
            ) {
                item {
                    Text(
                        text = "Level",
                        style = MaterialTheme.typography.labelLarge,
                        color = themedAccentColor()
                    )

                    // The player can increase or decrease their level using these buttons.
                    // The level is restricted to the usual character range of 1 to 20.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { level = (level - 1).coerceAtLeast(1) },
                            enabled = level > 1,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = themedAccentColor()
                            )
                        ) {
                            Text("−")
                        }

                        Text(
                            text = level.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        OutlinedButton(
                            onClick = { level = (level + 1).coerceAtMost(20) },
                            enabled = level < 20,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = themedAccentColor()
                            )
                        ) {
                            Text("+")
                        }
                    }

                    // Current HP can be edited, but maximum HP is calculated by the repository.
                    NumberField("Current HP", currentHp) { currentHp = it }

                    Text(
                        text = "Maximum HP is calculated automatically from your Hit Die, level and Constitution.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    NumberField("Gold", gold) { gold = it }

                    Text(
                        text = "Ability Scores",
                        style = MaterialTheme.typography.titleMedium,
                        color = themedAccentColor()
                    )

                    // Ability scores are stored as strings while being edited.
                    // They are converted to integers when the player saves the form.
                    NumberField("Strength", strength) { strength = it }
                    NumberField("Dexterity", dexterity) { dexterity = it }
                    NumberField("Constitution", constitution) { constitution = it }
                    NumberField("Intelligence", intelligence) { intelligence = it }
                    NumberField("Wisdom", wisdom) { wisdom = it }
                    NumberField("Charisma", charisma) { charisma = it }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Creates an updated copy of the existing assignment.
                    // copy() preserves fields that are not being edited in this dialog.
                    // Numeric text is converted back to nullable integers where appropriate.
                    val updated = assignment.copy(
                        level = level,
                        currentHp = currentHp.toIntOrNull(),
                        gold = gold.toIntOrNull() ?: assignment.gold,
                        strength = strength.toIntOrNull(),
                        dexterity = dexterity.toIntOrNull(),
                        constitution = constitution.toIntOrNull(),
                        intelligence = intelligence.toIntOrNull(),
                        wisdom = wisdom.toIntOrNull(),
                        charisma = charisma.toIntOrNull()
                    )

                    // Sends the updated assignment back to the screen for saving.
                    // This dialog does not directly access the repository or database.
                    onSave(updated)
                },
                // Current HP must not be blank and Gold must contain a valid integer.
                // Other ability score fields may be left blank.
                enabled = currentHp.isNotBlank() &&
                        gold.toIntOrNull() != null,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedPrimaryActionColor()
                )
            ) {
                Text(
                    text = "Save",
                    color = themedPrimaryActionColor()
                )
            }
        },
        dismissButton = {
            // Closes the dialog without sending the edited values to the parent screen.
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedAccentColor()
                )
            ) {
                Text(
                    text = "Cancel",
                    color = themedAccentColor()
                )
            }
        }
    )
}

// A reusable number input that only accepts digits.
// Keeping this as a separate composable avoids repeating the same input logic
// for character statistics, inventory quantities and item values.
@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            // Prevents letters and other non-numeric characters from being entered.
            // Empty input is allowed so the user can clear the field before typing.
            if (input.isEmpty() || input.all { it.isDigit() }) {
                onValueChange(input)
            }
        },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

// Allows the player to add a new inventory item or edit an existing one.
// The dialog collects item details and passes them back to its parent for saving.
@Composable
fun InventoryItemDialog(
    existingItem: CampaignInventoryItemEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int?) -> Unit
) {
    // When editing, the fields start with the item's existing values.
    // When adding, they start with empty or default values.
    // The existing item's ID acts as a key so switching items resets the form.
    var name by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.name ?: "")
    }
    var type by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.type ?: inventoryTypes.first())
    }
    var quantity by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.quantity?.toString() ?: "1")
    }
    var value by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.value?.toString() ?: "")
    }

    // Controls whether the inventory type dropdown is open.
    // remember is sufficient because this is temporary UI state.
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            // Uses a different title depending on whether an item is being created or edited.
            Text(
                text = if (existingItem == null) "Add Inventory Item" else "Edit Inventory Item",
                color = themedAccentColor()
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Item name is entered as normal text.
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true
                )

                // Opens a dropdown containing the available inventory categories.
                Column {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = themedAccentColor()
                        )
                    ) {
                        Text("Type: $type")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        // Selecting a category updates the form and closes the dropdown.
                        inventoryTypes.forEach { itemType ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = itemType,
                                        color = themedAccentColor()
                                    )
                                },
                                onClick = {
                                    type = itemType
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Reuses NumberField to restrict quantity and value to numeric input.
                NumberField("Quantity", quantity) { quantity = it }
                NumberField("Value in gold (optional)", value) { value = it }
            }
        },
        confirmButton = {
            TextButton(
                // Requires a name, a positive quantity and either a blank value
                // or a valid non-negative integer value.
                enabled = name.isNotBlank() &&
                        (quantity.toIntOrNull() ?: 0) > 0 &&
                        (value.isBlank() || (value.toIntOrNull() ?: -1) >= 0),
                onClick = {
                    // Sends the validated item details back to the inventory section.
                    // A blank optional value is converted to null.
                    onSave(
                        name,
                        type,
                        quantity.toIntOrNull() ?: 1,
                        value.toIntOrNull()
                    )
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedPrimaryActionColor()
                )
            ) {
                Text(
                    text = "Save",
                    color = themedPrimaryActionColor()
                )
            }
        },
        dismissButton = {
            // Closes the dialog without saving the entered item details.
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedAccentColor()
                )
            ) {
                Text(
                    text = "Cancel",
                    color = themedAccentColor()
                )
            }
        }
    )
}

// Allows the player to add a new spell or edit an existing one.
// Spell information is passed back to the parent screen rather than saved here.
@Composable
fun SpellDialog(
    existingSpell: CampaignCharacterSpellEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    // Loads the existing spell values when editing, or empty values when adding.
    // The spell ID key resets the form if a different spell is opened.
    var name by rememberSaveable(existingSpell?.id) {
        mutableStateOf(existingSpell?.name ?: "")
    }
    var description by rememberSaveable(existingSpell?.id) {
        mutableStateOf(existingSpell?.description ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            // Changes the dialog title based on the current operation.
            Text(
                text = if (existingSpell == null) "Add Spell" else "Edit Spell",
                color = themedAccentColor()
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Spell name is required and entered as normal text.
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Spell Name") },
                    singleLine = true
                )

                // Description is optional and allows multiple lines of text.
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(
                // Prevents saving a spell without a name.
                enabled = name.isNotBlank(),
                onClick = {
                    // Sends the spell name and optional description back to the spells section.
                    // A blank description is converted to null.
                    onSave(
                        name,
                        description.takeIf { it.isNotBlank() }
                    )
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedPrimaryActionColor()
                )
            ) {
                Text(
                    text = "Save",
                    color = themedPrimaryActionColor()
                )
            }
        },
        dismissButton = {
            // Closes the dialog without saving the spell.
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedAccentColor()
                )
            ) {
                Text(
                    text = "Cancel",
                    color = themedAccentColor()
                )
            }
        }
    )
}
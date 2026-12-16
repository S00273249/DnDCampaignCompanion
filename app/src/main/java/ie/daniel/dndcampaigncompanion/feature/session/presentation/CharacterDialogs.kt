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
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

// These are the available categories when adding an inventory item.
private val inventoryTypes = listOf(
    "Weapon",
    "Armour",
    "Potion",
    "Equipment",
    "Other"
)

// Allows the player to edit campaign-specific character statistics.
@Composable
fun CharacterStatsDialog(
    assignment: CampaignCharacterEntity,
    onDismiss: () -> Unit,
    onSave: (CampaignCharacterEntity) -> Unit
) {
    // Stores the values currently being edited in the dialog.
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

                    // Changing Constitution will cause the repository to recalculate maximum HP.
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
                    // Copies the edited values into the existing campaign character assignment.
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
                    onSave(updated)
                },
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
@Composable
fun InventoryItemDialog(
    existingItem: CampaignInventoryItemEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int?) -> Unit
) {
    // When editing, the fields start with the item's existing values.
    // When adding, they start with empty or default values.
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
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingItem == null) "Add Inventory Item" else "Edit Inventory Item",
                color = themedAccentColor()
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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

                NumberField("Quantity", quantity) { quantity = it }
                NumberField("Value in gold (optional)", value) { value = it }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() &&
                        (quantity.toIntOrNull() ?: 0) > 0 &&
                        (value.isBlank() || (value.toIntOrNull() ?: -1) >= 0),
                onClick = {
                    // Sends the validated item details back to the inventory section.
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
@Composable
fun SpellDialog(
    existingSpell: CampaignCharacterSpellEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    // Loads the existing spell values when editing, or empty values when adding.
    var name by rememberSaveable(existingSpell?.id) {
        mutableStateOf(existingSpell?.name ?: "")
    }
    var description by rememberSaveable(existingSpell?.id) {
        mutableStateOf(existingSpell?.description ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingSpell == null) "Add Spell" else "Edit Spell",
                color = themedAccentColor()
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Spell Name") },
                    singleLine = true
                )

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
                enabled = name.isNotBlank(),
                onClick = {
                    // Sends the spell name and optional description back to the spells section.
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

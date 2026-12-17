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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor

/**
 * Displays the spells belonging to a character's campaign assignment.
 *
 * Allows the user to add new spells, edit existing spells or delete them.
 * The ViewModel handles the database operations, while this composable
 * manages the UI state for opening and configuring the spell dialog.
 */
@Composable
fun CharacterSpellsSection(
    spells: List<CampaignCharacterSpellEntity>,
    viewModel: CharacterViewModel
) {
    // Stores the spell currently being edited.
    // A null value means the dialog will be used to create a new spell.
    var selectedSpell by remember {
        mutableStateOf<CampaignCharacterSpellEntity?>(null)
    }

    // Controls whether the add/edit spell dialog is visible.
    // The dialog is only added to the UI when this value is true.
    var showSpellDialog by remember {
        mutableStateOf(false)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Displays the section heading and the action to add a new spell.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Spells",
                style = MaterialTheme.typography.titleLarge,
                color = themedAccentColor()
            )

            // Clears the selected spell so the dialog opens in add mode.
            TextButton(
                onClick = {
                    selectedSpell = null
                    showSpellDialog = true
                }
            ) {
                Text(
                    text = "Add Spell",
                    color = themedAccentColor()
                )
            }
        }

        // Displays a message when the character has no spells.
        if (spells.isEmpty()) {
            Text(
                text = "No spells have been added.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // Creates a separate themed card for every spell in the supplied list.
            spells.forEach { spell ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = themedCardContainerColor()
                    ),
                    border = BorderStroke(
                        1.dp,
                        themedCardOutlineColor()
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Displays the spell's name as the main heading.
                        Text(
                            text = spell.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Only displays a description when one has been provided.
                        // takeIf skips blank descriptions, and let displays the remaining text.
                        spell.description
                            ?.takeIf { it.isNotBlank() }
                            ?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        // Places the edit and delete actions at the end of the card.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            // Selects this spell and opens the dialog with its existing values.
                            TextButton(
                                onClick = {
                                    selectedSpell = spell
                                    showSpellDialog = true
                                }
                            ) {
                                Text(
                                    text = "Edit",
                                    color = themedAccentColor()
                                )
                            }

                            // Asks the ViewModel to remove this spell.
                            // The ViewModel is responsible for handling the database operation.
                            TextButton(
                                onClick = {
                                    viewModel.deleteSpell(spell)
                                }
                            ) {
                                Text(
                                    text = "Delete",
                                    color = themedAccentColor()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Displays the shared dialog for adding a new spell or editing an existing one.
    if (showSpellDialog) {
        SpellDialog(
            existingSpell = selectedSpell,
            onDismiss = {
                // Hides the dialog without saving any changes.
                showSpellDialog = false
            },
            onSave = { name, description ->
                val existing = selectedSpell

                if (existing == null) {
                    // Creates a new spell when nothing was selected for editing.
                    viewModel.addSpell(name, description)
                } else {
                    // Updates the selected spell while keeping its existing database ID
                    // and any other entity fields not being edited in this dialog.
                    viewModel.updateSpell(
                        existing.copy(
                            name = name,
                            description = description
                        )
                    )
                }

                // Closes the dialog after submitting the add or update operation.
                showSpellDialog = false
            }
        )
    }
}
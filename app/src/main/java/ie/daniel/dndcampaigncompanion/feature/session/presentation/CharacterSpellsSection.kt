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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity

@Composable
fun CharacterSpellsSection(
    spells: List<CampaignCharacterSpellEntity>,
    viewModel: CharacterViewModel
) {
    // Stores the spell currently being edited. A null value means a new spell is being added.
    var selectedSpell by remember {
        mutableStateOf<CampaignCharacterSpellEntity?>(null)
    }

    // Controls whether the add/edit spell dialog is visible.
    var showSpellDialog by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Spells",
                style = MaterialTheme.typography.titleLarge
            )

            // Clears the selected spell so the dialog opens in add mode.
            TextButton(
                onClick = {
                    selectedSpell = null
                    showSpellDialog = true
                }
            ) {
                Text("Add Spell")
            }
        }

        // Displays a message when the character has no spells.
        if (spells.isEmpty()) {
            Text(
                "No spells have been added.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // Creates a separate card for every spell.
            spells.forEach { spell ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            spell.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Only displays a description when one has been provided.
                        spell.description?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Selects this spell and opens the dialog with its existing values.
                            TextButton(
                                onClick = {
                                    selectedSpell = spell
                                    showSpellDialog = true
                                }
                            ) {
                                Text("Edit")
                            }

                            // Asks the ViewModel to remove this spell.
                            TextButton(
                                onClick = {
                                    viewModel.deleteSpell(spell)
                                }
                            ) {
                                Text("Delete")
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
            onDismiss = { showSpellDialog = false },
            onSave = { name, description ->
                val existing = selectedSpell

                if (existing == null) {
                    // Creates a new spell when nothing was selected.
                    viewModel.addSpell(name, description)
                } else {
                    // Updates the selected spell while keeping its existing database ID.
                    viewModel.updateSpell(
                        existing.copy(
                            name = name,
                            description = description
                        )
                    )
                }

                showSpellDialog = false
            }
        )
    }
}

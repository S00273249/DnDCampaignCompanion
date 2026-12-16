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
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignInventoryItemEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor

@Composable
fun CharacterInventorySection(
    inventory: List<CampaignInventoryItemEntity>,
    viewModel: CharacterViewModel
) {
    // Stores the item currently being edited. A null value means a new item is being added.
    var selectedInventoryItem by remember {
        mutableStateOf<CampaignInventoryItemEntity?>(null)
    }

    // Controls whether the add/edit inventory dialog is visible.
    var showInventoryDialog by remember {
        mutableStateOf(false)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Inventory",
                style = MaterialTheme.typography.titleLarge,
                color = themedAccentColor()
            )

            // Clears the selected item so the dialog opens in add mode.
            TextButton(
                onClick = {
                    selectedInventoryItem = null
                    showInventoryDialog = true
                }
            ) {
                Text(
                    text = "Add Item",
                    color = themedAccentColor()
                )
            }
        }

        // Displays a message when the character has no inventory items.
        if (inventory.isEmpty()) {
            Text(
                text = "No inventory items have been added.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // Creates a separate themed card for every inventory item.
            inventory.forEach { item ->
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
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Shows the item's type, quantity and optional gold value.
                        Text(
                            text = "${item.type} • Quantity: ${item.quantity}" +
                                    (item.value?.let { " • $it gp" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            // Selects this item and opens the dialog with its existing values.
                            TextButton(
                                onClick = {
                                    selectedInventoryItem = item
                                    showInventoryDialog = true
                                }
                            ) {
                                Text(
                                    text = "Edit",
                                    color = themedAccentColor()
                                )
                            }

                            // Asks the ViewModel to remove this item from the campaign character.
                            TextButton(
                                onClick = {
                                    viewModel.deleteInventoryItem(item)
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

    // Displays the shared dialog for adding a new item or editing an existing one.
    if (showInventoryDialog) {
        InventoryItemDialog(
            existingItem = selectedInventoryItem,
            onDismiss = {
                showInventoryDialog = false
            },
            onSave = { name, type, quantity, value ->
                val existing = selectedInventoryItem

                if (existing == null) {
                    // Creates a new inventory item when nothing was selected.
                    viewModel.addInventoryItem(name, type, quantity, value)
                } else {
                    // Updates the selected item while keeping its existing database ID.
                    viewModel.updateInventoryItem(
                        existing.copy(
                            name = name,
                            type = type,
                            quantity = quantity,
                            value = value
                        )
                    )
                }

                showInventoryDialog = false
            }
        )
    }
}

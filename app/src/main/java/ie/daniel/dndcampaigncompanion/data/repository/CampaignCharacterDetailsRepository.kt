package ie.daniel.dndcampaigncompanion.data.repository

import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignCharacterSpellDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignInventoryItemDao
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignInventoryItemEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Handles campaign-specific character inventory and spells.
 *
 * Inventory items and spells are linked to a campaign character assignment,
 * keeping them separate between different campaigns.
 */
class CampaignCharacterDetailsRepository(
    private val inventoryDao: CampaignInventoryItemDao,
    private val spellDao: CampaignCharacterSpellDao
) {

    // Retrieves the inventory belonging to a specific campaign character.
    // The Flow provides an updated list whenever the inventory changes.
    fun getInventory(
        campaignCharacterId: String
    ): Flow<List<CampaignInventoryItemEntity>> {
        return inventoryDao.getItemsForCharacter(campaignCharacterId)
    }

    // Adds a new inventory item for a campaign character.
    suspend fun addInventoryItem(
        campaignCharacterId: String,
        name: String,
        type: String,
        quantity: Int,
        value: Int?
    ) {
        // Makes sure the item has a name before saving it.
        require(name.isNotBlank()) {
            "Enter an item name."
        }

        // An item must have a quantity of at least 1.
        require(quantity > 0) {
            "Quantity must be greater than zero."
        }

        // The item's gold value is optional, but cannot be negative.
        require(value == null || value >= 0) {
            "Item value cannot be negative."
        }

        // Creates a new item with a unique ID and saves it to the database.
        inventoryDao.insertItem(
            CampaignInventoryItemEntity(
                id = UUID.randomUUID().toString(),
                campaignCharacterId = campaignCharacterId,
                name = name.trim(),
                type = type,
                quantity = quantity,
                value = value
            )
        )
    }

    // Updates an existing inventory item.
    suspend fun updateInventoryItem(
        item: CampaignInventoryItemEntity
    ) {
        // Checks the updated item details before saving.
        require(item.name.isNotBlank()) {
            "Enter an item name."
        }
        require(item.quantity > 0) {
            "Quantity must be greater than zero."
        }
        require(item.value == null || item.value >= 0) {
            "Item value cannot be negative."
        }

        // Retrieves the original item so we can check that it exists.
        val existingItem = inventoryDao.getItemById(item.id)
            ?: throw IllegalArgumentException("Inventory item not found.")

        // Makes sure the item still belongs to the same campaign character.
        // This prevents an item from being moved to another character by accident.
        require(existingItem.campaignCharacterId == item.campaignCharacterId) {
            "The inventory item does not belong to this character."
        }

        // Saves the updated item, removing any extra spaces from its name.
        inventoryDao.updateItem(item.copy(name = item.name.trim()))
    }

    // Deletes an inventory item.
    suspend fun deleteInventoryItem(item: CampaignInventoryItemEntity) {
        inventoryDao.deleteItem(item)
    }

    // Retrieves the spells belonging to a specific campaign character.
    // The Flow provides an updated list whenever the spell list changes.
    fun getSpells(
        campaignCharacterId: String
    ): Flow<List<CampaignCharacterSpellEntity>> {
        return spellDao.getSpellsForCharacter(campaignCharacterId)
    }

    // Adds a new spell for a campaign character.
    suspend fun addSpell(
        campaignCharacterId: String,
        name: String,
        description: String?
    ) {
        // Makes sure the spell has a name before saving it.
        require(name.isNotBlank()) {
            "Enter a spell name."
        }

        // Creates a new spell with a unique ID and saves it to the database.
        spellDao.insertSpell(
            CampaignCharacterSpellEntity(
                id = UUID.randomUUID().toString(),
                campaignCharacterId = campaignCharacterId,
                name = name.trim(),
                // Saves the description only if the user entered something.
                description = description?.trim()?.takeIf { it.isNotBlank() }
            )
        )
    }

    // Updates an existing spell.
    suspend fun updateSpell(
        spell: CampaignCharacterSpellEntity
    ) {
        // Makes sure the spell has a name before saving it.
        require(spell.name.isNotBlank()) {
            "Enter a spell name."
        }

        // Retrieves the original spell so we can check that it exists.
        val existingSpell = spellDao.getSpellById(spell.id)
            ?: throw IllegalArgumentException("Spell not found.")

        // Makes sure the spell still belongs to the same campaign character.
        require(existingSpell.campaignCharacterId == spell.campaignCharacterId) {
            "The spell does not belong to this character."
        }

        // Saves the updated spell, removing extra spaces from the name and description.
        spellDao.updateSpell(
            spell.copy(
                name = spell.name.trim(),
                description = spell.description?.trim()?.takeIf { it.isNotBlank() }
            )
        )
    }

    // Deletes a spell from the database.
    suspend fun deleteSpell(spell: CampaignCharacterSpellEntity) {
        spellDao.deleteSpell(spell)
    }
}
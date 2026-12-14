package ie.daniel.dndcampaigncompanion.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents an inventory item belonging to a character in a specific campaign.
 *
 * Each item is linked to a campaign character assignment rather than the saved character.
 * This means the same saved character can have different inventory in different campaigns.
 */
@Entity(
    tableName = "campaign_inventory_items",
    foreignKeys = [
        // Links the inventory item to the character assignment it belongs to.
        // CASCADE automatically deletes these items if the assignment is deleted.
        ForeignKey(
            entity = CampaignCharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignCharacterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Makes it quicker to find all inventory items belonging to a character.
    indices = [Index("campaignCharacterId")]
)
data class CampaignInventoryItemEntity(
    // Unique ID for this inventory item.
    @PrimaryKey
    val id: String,

    // ID of the campaign character assignment this item belongs to.
    val campaignCharacterId: String,

    // Name of the inventory item.
    val name: String,

    // Category of the item, such as Weapon, Armour, Potion or Equipment.
    val type: String,

    // Number of this item the character currently has.
    // Defaults to 1 when a new item is created.
    val quantity: Int = 1,

    // Optional value of the item in gold.
    // Remains null if no value has been recorded.
    val value: Int? = null
)
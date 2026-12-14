package ie.daniel.dndcampaigncompanion.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignInventoryItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Provides database operations for campaign character inventory items.
 */
@Dao
interface CampaignInventoryItemDao {

    // Adds a new inventory item to the database.
    // ABORT prevents the insert if an item with the same ID already exists.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItem(item: CampaignInventoryItemEntity)

    // Updates an existing inventory item.
    @Update
    suspend fun updateItem(item: CampaignInventoryItemEntity)

    // Deletes an inventory item from the database.
    @Delete
    suspend fun deleteItem(item: CampaignInventoryItemEntity)

    // Retrieves all inventory items belonging to a specific campaign character.
    // Flow automatically sends an updated list whenever these database records change.
    // Items are ordered alphabetically, ignoring differences between uppercase and lowercase letters.
    @Query("""
        SELECT * FROM campaign_inventory_items
        WHERE campaignCharacterId = :campaignCharacterId
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getItemsForCharacter(
        campaignCharacterId: String
    ): Flow<List<CampaignInventoryItemEntity>>

    // Finds one inventory item using its unique ID.
    // Returns null if the item cannot be found.
    @Query("""
        SELECT * FROM campaign_inventory_items
        WHERE id = :itemId
        LIMIT 1
    """)
    suspend fun getItemById(itemId: String): CampaignInventoryItemEntity?
}
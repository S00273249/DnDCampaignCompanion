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
 *
 * Room generates the implementation of this interface at compile time.
 * The repository uses these methods to manage inventory without directly
 * handling SQL execution or database connections.
 */
@Dao
interface CampaignInventoryItemDao {

    // Adds a new inventory item to the database.
    // ABORT prevents the insert if an item with the same ID already exists,
    // rather than replacing or ignoring the existing record.
    // suspend allows the database operation to run inside a coroutine.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItem(item: CampaignInventoryItemEntity)

    // Updates an existing inventory item.
    // Room identifies the database row using the entity's primary key.
    @Update
    suspend fun updateItem(item: CampaignInventoryItemEntity)

    // Deletes an inventory item from the database.
    // Room uses the entity's primary key to identify the record to delete.
    @Delete
    suspend fun deleteItem(item: CampaignInventoryItemEntity)

    // Retrieves all inventory items belonging to a specific campaign character.
    // campaignCharacterId identifies which character's inventory should be returned.
    //
    // Flow automatically sends an updated list whenever these database
    // records change, allowing the UI to react to additions, edits and deletions.
    //
    // COLLATE NOCASE sorts item names alphabetically while ignoring
    // differences between uppercase and lowercase letters.
    @Query("""
        SELECT * FROM campaign_inventory_items
        WHERE campaignCharacterId = :campaignCharacterId
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getItemsForCharacter(
        campaignCharacterId: String
    ): Flow<List<CampaignInventoryItemEntity>>

    // Finds one inventory item using its unique ID.
    // LIMIT 1 ensures that at most one matching record is returned.
    // Returns null if the item cannot be found.
    // suspend is appropriate because this is a one-time database lookup.
    @Query("""
        SELECT * FROM campaign_inventory_items
        WHERE id = :itemId
        LIMIT 1
    """)
    suspend fun getItemById(itemId: String): CampaignInventoryItemEntity?
}
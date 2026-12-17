package ie.daniel.dndcampaigncompanion.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity
import kotlinx.coroutines.flow.Flow

/**
 * Provides database operations for spells belonging to campaign characters.
 *
 * Room generates the implementation of this interface at compile time.
 * The repository uses these methods to manage spells without directly
 * handling SQL execution or database connections.
 */
@Dao
interface CampaignCharacterSpellDao {

    // Adds a new spell to the database.
    // ABORT prevents the insert if a spell with the same ID already exists.
    // suspend allows the database operation to run inside a coroutine.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSpell(spell: CampaignCharacterSpellEntity)

    // Updates an existing spell.
    // Room uses the entity's primary key to identify which database row to update.
    @Update
    suspend fun updateSpell(spell: CampaignCharacterSpellEntity)

    // Deletes a spell from the database.
    // Room identifies the record to delete using the entity's primary key.
    @Delete
    suspend fun deleteSpell(spell: CampaignCharacterSpellEntity)

    // Retrieves all spells belonging to a specific campaign character.
    // campaignCharacterId identifies which character's spells should be returned.
    //
    // Flow automatically sends an updated list whenever these database
    // records change, allowing the UI to react to additions, edits and deletions.
    //
    // COLLATE NOCASE sorts alphabetically while ignoring differences
    // between uppercase and lowercase letters.
    @Query("""
        SELECT * FROM campaign_character_spells
        WHERE campaignCharacterId = :campaignCharacterId
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getSpellsForCharacter(
        campaignCharacterId: String
    ): Flow<List<CampaignCharacterSpellEntity>>

    // Finds one spell using its unique ID.
    // LIMIT 1 ensures that at most one matching record is returned.
    // Returns null if the spell cannot be found.
    // suspend is appropriate because this is a one-time database lookup.
    @Query("""
        SELECT * FROM campaign_character_spells
        WHERE id = :spellId
        LIMIT 1
    """)
    suspend fun getSpellById(spellId: String): CampaignCharacterSpellEntity?
}
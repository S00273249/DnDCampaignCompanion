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
 */
@Dao
interface CampaignCharacterSpellDao {

    // Adds a new spell to the database.
    // ABORT prevents the insert if a spell with the same ID already exists.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSpell(spell: CampaignCharacterSpellEntity)

    // Updates an existing spell.
    @Update
    suspend fun updateSpell(spell: CampaignCharacterSpellEntity)

    // Deletes a spell from the database.
    @Delete
    suspend fun deleteSpell(spell: CampaignCharacterSpellEntity)

    // Retrieves all spells belonging to a specific campaign character.
    // Flow automatically sends an updated list whenever these database records change.
    // Spells are ordered alphabetically, ignoring differences between uppercase and lowercase letters.
    @Query("""
        SELECT * FROM campaign_character_spells
        WHERE campaignCharacterId = :campaignCharacterId
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun getSpellsForCharacter(
        campaignCharacterId: String
    ): Flow<List<CampaignCharacterSpellEntity>>

    // Finds one spell using its unique ID.
    // Returns null if the spell cannot be found.
    @Query("""
        SELECT * FROM campaign_character_spells
        WHERE id = :spellId
        LIMIT 1
    """)
    suspend fun getSpellById(spellId: String): CampaignCharacterSpellEntity?
}
package ie.daniel.dndcampaigncompanion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterEntity
import kotlinx.coroutines.flow.Flow

/**
 * Handles database operations for encounters and their combatants.
 *
 * This DAO allows encounters to be created, updated and retrieved.
 * It also provides operations for managing the players and enemies
 * participating in an encounter.
 *
 * Room generates the implementation of this interface at compile time,
 * allowing the repository to access encounter data without writing
 * database execution code manually.
 */
@Dao
interface EncounterDao {

    // Inserts a new encounter into the database.
    // ABORT prevents the insert if it conflicts with an existing record.
    // suspend allows the database operation to run inside a coroutine.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEncounter(encounter: EncounterEntity)

    // Updates an existing encounter using its primary key.
    // Room generates the SQL needed to update the matching database row.
    @Update
    suspend fun updateEncounter(encounter: EncounterEntity)

    // Retrieves an encounter using its unique ID.
    // This is a one-time query rather than a continuously observed result.
    // Returns null if no matching encounter is found.
    @Query("SELECT * FROM encounters WHERE id = :encounterId")
    suspend fun getEncounterById(encounterId: String): EncounterEntity?

    // Observes an encounter and receives updates whenever it changes.
    // Flow allows the ViewModel and UI to react to database changes automatically.
    // Returns null if the encounter does not exist.
    @Query("SELECT * FROM encounters WHERE id = :encounterId")
    fun observeEncounter(encounterId: String): Flow<EncounterEntity?>

    // Retrieves all encounters belonging to a specific session.
    // sessionId identifies which session's encounters should be returned.
    // The most recently created encounters appear first.
    //
    // Flow allows the encounter list to update when records are added or changed.
    @Query("""
        SELECT * FROM encounters
        WHERE sessionId = :sessionId
        ORDER BY createdAt DESC
    """)
    fun getSessionEncounters(
        sessionId: String
    ): Flow<List<EncounterEntity>>

    // Retrieves the active encounter for a specific session.
    // isActive = 1 filters out encounters that are no longer active.
    // Results are ordered by creation time in case multiple active records exist.
    // LIMIT 1 ensures that at most one matching encounter is returned.
    // Returns null if the session does not currently have an active encounter.
    @Query("""
        SELECT * FROM encounters
        WHERE sessionId = :sessionId
        AND isActive = 1
        ORDER BY createdAt DESC
        LIMIT 1
    """)
    suspend fun getActiveEncounter(
        sessionId: String
    ): EncounterEntity?

    // Inserts a new combatant into an encounter.
    // A combatant represents a player character or enemy participating in combat.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCombatant(combatant: EncounterCombatantEntity)

    // Inserts multiple combatants into an encounter.
    // This is useful when adding several player characters at once.
    // Room can execute the batch insert without requiring a separate DAO call
    // for every combatant.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCombatants(combatants: List<EncounterCombatantEntity>)

    // Updates an existing combatant using its primary key.
    // This can be used when their HP, initiative or turn order changes.
    @Update
    suspend fun updateCombatant(combatant: EncounterCombatantEntity)

    // Retrieves a combatant using its unique ID.
    // This is a one-time query rather than a continuously observed result.
    // Returns null if no matching combatant is found.
    @Query("SELECT * FROM encounter_combatants WHERE id = :combatantId")
    suspend fun getCombatantById(
        combatantId: String
    ): EncounterCombatantEntity?

    // Observes all combatants participating in an encounter.
    //
    // initiative DESC sorts combatants by initiative, with the highest score first.
    // turnOrder ASC provides a secondary ordering when initiative scores are equal.
    //
    // Flow allows the encounter screen to react automatically when
    // combatants are added, removed or updated.
    @Query("""
        SELECT * FROM encounter_combatants
        WHERE encounterId = :encounterId
        ORDER BY initiative DESC, turnOrder ASC
    """)
    fun getEncounterCombatants(
        encounterId: String
    ): Flow<List<EncounterCombatantEntity>>

    // Retrieves a one-time list of combatants in initiative order.
    // Uses the same sorting rules as getEncounterCombatants().
    //
    // Unlike the Flow query, this returns the current results once
    // without continuously observing database changes.
    @Query("""
        SELECT * FROM encounter_combatants
        WHERE encounterId = :encounterId
        ORDER BY initiative DESC, turnOrder ASC
    """)
    suspend fun getEncounterCombatantsOnce(
        encounterId: String
    ): List<EncounterCombatantEntity>

    // Removes one combatant from an encounter.
    // The combatant's unique ID identifies which record should be deleted.
    @Query("""
        DELETE FROM encounter_combatants
        WHERE id = :combatantId
    """)
    suspend fun deleteCombatant(
        combatantId: String
    )

    // Removes all combatants belonging to an encounter.
    // This can be used to clear the participants when resetting an encounter.
    //
    // The encounter itself is not deleted.
    // Only the associated combatant records are removed.
    @Query("""
        DELETE FROM encounter_combatants
        WHERE encounterId = :encounterId
    """)
    suspend fun deleteEncounterCombatants(
        encounterId: String
    )
}
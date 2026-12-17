package ie.daniel.dndcampaigncompanion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import kotlinx.coroutines.flow.Flow

/**
 * Handles database operations for dice rolls.
 *
 * This DAO allows dice rolls to be saved and retrieved.
 * It provides queries for viewing rolls across an entire campaign,
 * by a specific user or within an individual session.
 *
 * It also provides separate queries for encounter and combatant roll histories.
 * Room generates the implementation of this interface at compile time.
 */
@Dao
interface DiceRollDao {

    // Inserts a new dice roll record into the database.
    // ABORT means the insert will fail if it conflicts with an existing record,
    // rather than replacing or ignoring the existing data.
    // suspend allows the database operation to run inside a coroutine.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDiceRoll(diceRoll: DiceRollEntity)

    // Retrieves a dice roll using its unique ID.
    // This is a one-time query rather than a continuously observed result.
    // Returns null if no matching roll is found.
    @Query("SELECT * FROM dice_rolls WHERE id = :rollId")
    suspend fun getDiceRollById(rollId: String): DiceRollEntity?

    // Retrieves all dice rolls belonging to a specific campaign.
    // campaignId identifies which campaign's roll history should be returned.
    //
    // Results are ordered by rolledAt in descending order,
    // so the most recent rolls appear first.
    //
    // Flow allows the UI to receive updated roll histories
    // whenever new matching records are added.
    @Query("""
        SELECT * FROM dice_rolls
        WHERE campaignId = :campaignId
        ORDER BY rolledAt DESC
    """)
    fun getCampaignDiceRolls(
        campaignId: String
    ): Flow<List<DiceRollEntity>>

    // Retrieves dice rolls made by a specific user within a campaign.
    // Both the campaign ID and user ID must match.
    //
    // encounterId IS NULL excludes encounter rolls because they belong
    // to the encounter history rather than the user's personal roll history.
    //
    // The most recent rolls appear first.
    // Flow allows the personal roll history to update when new rolls are saved.
    @Query("""
        SELECT * FROM dice_rolls
        WHERE campaignId = :campaignId
        AND userId = :userId
        AND encounterId IS NULL
        ORDER BY rolledAt DESC
    """)
    fun getUserDiceRolls(
        campaignId: String,
        userId: String
    ): Flow<List<DiceRollEntity>>

    // Retrieves dice rolls belonging to a specific session within a campaign.
    // Both the campaign ID and session ID must match.
    // The most recent rolls appear first.
    //
    // Flow allows the session roll history to react to database changes.
    @Query("""
        SELECT * FROM dice_rolls
        WHERE campaignId = :campaignId
        AND sessionId = :sessionId
        ORDER BY rolledAt DESC
    """)
    fun getSessionDiceRolls(
        campaignId: String,
        sessionId: String
    ): Flow<List<DiceRollEntity>>

    // Retrieves a limited number of the most recent dice rolls in a campaign.
    // LIMIT controls how many records are returned.
    // For example, a limit of 10 returns the 10 most recent rolls.
    //
    // Unlike the Flow queries above, this returns a one-time List.
    // suspend allows the database query to run inside a coroutine.
    @Query("""
        SELECT * FROM dice_rolls
        WHERE campaignId = :campaignId
        ORDER BY rolledAt DESC
        LIMIT :limit
    """)
    suspend fun getRecentDiceRolls(
        campaignId: String,
        limit: Int
    ): List<DiceRollEntity>

    // Counts the total number of dice rolls recorded for a campaign.
    // COUNT(*) returns a number rather than retrieving every roll record.
    // This is useful when only the total number of rolls is required.
    @Query("""
        SELECT COUNT(*) FROM dice_rolls
        WHERE campaignId = :campaignId
    """)
    suspend fun getCampaignDiceRollCount(
        campaignId: String
    ): Int

    // Retrieves all dice rolls belonging to a specific encounter.
    // encounterId identifies which encounter's roll history should be returned.
    //
    // Results are ordered with the newest rolls first.
    // Flow allows the encounter tracker to react when new rolls are recorded.
    @Query("""
        SELECT * FROM dice_rolls
        WHERE encounterId = :encounterId
        ORDER BY rolledAt DESC
    """)
    fun getEncounterDiceRolls(
        encounterId: String
    ): Flow<List<DiceRollEntity>>

    // Retrieves encounter rolls for one specific player or enemy.
    // Both the encounter ID and combatant ID must match.
    //
    // This is used by the Dice Roller Results screen when rolling for a combatant,
    // allowing it to display that combatant's own encounter roll history.
    //
    // Results are ordered with the newest rolls first.
    @Query("""
        SELECT * FROM dice_rolls
        WHERE encounterId = :encounterId
        AND combatantId = :combatantId
        ORDER BY rolledAt DESC
    """)
    fun getCombatantEncounterDiceRolls(
        encounterId: String,
        combatantId: String
    ): Flow<List<DiceRollEntity>>
}
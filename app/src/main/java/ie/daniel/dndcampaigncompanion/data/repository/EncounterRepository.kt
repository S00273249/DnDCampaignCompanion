package ie.daniel.dndcampaigncompanion.data.repository

import androidx.room.withTransaction
import ie.daniel.dndcampaigncompanion.data.local.AppDatabase
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import kotlin.random.Random

/**
 * Handles creating and managing encounters.
 *
 * This repository manages encounters, their participating characters and enemies,
 * initiative order, turn progression and hit points.
 */
class EncounterRepository(
    private val database: AppDatabase
) {

    // DAOs used to access encounters and the campaign data they depend on.
    private val encounterDao = database.encounterDao()
    private val campaignCharacterDao = database.campaignCharacterDao()
    private val characterDao = database.characterDao()
    private val sessionDao = database.sessionDao()
    private val membershipDao = database.campaignMembershipDao()

    // Retrieves all encounters belonging to a session.
    // The Flow allows the UI to receive updates when encounters change.
    fun getSessionEncounters(
        sessionId: String
    ): Flow<List<EncounterEntity>> {
        return encounterDao.getSessionEncounters(sessionId)
    }

    // Observes an encounter and receives updates whenever it changes.
    fun observeEncounter(
        encounterId: String
    ): Flow<EncounterEntity?> {
        return encounterDao.observeEncounter(encounterId)
    }

    // Observes the combatants in an encounter, ordered by initiative.
    fun getEncounterCombatants(
        encounterId: String
    ): Flow<List<EncounterCombatantEntity>> {
        return encounterDao.getEncounterCombatants(encounterId)
    }

    // Retrieves the active encounter for a session, if one exists.
    suspend fun getActiveEncounter(
        sessionId: String
    ): EncounterEntity? {
        return encounterDao.getActiveEncounter(sessionId)
    }

    // Creates an encounter and optionally adds the campaign's active player characters.
    suspend fun createEncounter(
        campaignId: String,
        sessionId: String,
        dmUserId: String,
        name: String,
        addPlayerCharacters: Boolean = true
    ): EncounterEntity {

        // Makes sure the encounter has a name.
        require(name.isNotBlank()) {
            "Enter a name for the encounter."
        }

        return database.withTransaction {

            // Checks that the session exists and belongs to the selected campaign.
            val session = sessionDao.getSessionById(sessionId)
                ?: throw IllegalArgumentException("Session not found.")

            require(session.campaignId == campaignId) {
                "The session does not belong to this campaign."
            }

            // Checks that the user creating the encounter is the campaign's DM.
            val membership = membershipDao.getActiveMembership(
                campaignId,
                dmUserId
            ) ?: throw IllegalArgumentException(
                "You must be an active campaign member to create an encounter."
            )

            require(membership.role == CampaignRole.DM) {
                "Only the Dungeon Master can create an encounter."
            }

            // Creates the new encounter with round 1 and turn index 0.
            val encounter = EncounterEntity(
                id = UUID.randomUUID().toString(),
                campaignId = campaignId,
                sessionId = sessionId,
                name = name.trim(),
                createdAt = System.currentTimeMillis()
            )

            encounterDao.insertEncounter(encounter)

            if (addPlayerCharacters) {

                // Retrieves all active player character assignments in the campaign.
                val assignments = campaignCharacterDao
                    .getActiveCampaignCharacters(campaignId)
                    .first()

                // Converts the campaign characters into encounter combatants.
                val combatants = assignments.mapNotNull { assignment ->

                    // Retrieves the saved character to obtain its name.
                    val character = characterDao.getCharacterById(
                        assignment.characterId
                    )

                    // Skips assignments whose original character cannot be found.
                    character?.let {
                        EncounterCombatantEntity(
                            id = UUID.randomUUID().toString(),
                            encounterId = encounter.id,
                            name = it.name,
                            combatantType = "PLAYER",
                            campaignCharacterId = assignment.id,
                            currentHp = assignment.currentHp ?: 0,
                            maxHp = assignment.maxHp ?: 0,

                            // Copies the campaign character's ability scores into the encounter.
                            // Missing scores default to 10.
                            strength = assignment.strength ?: 10,
                            dexterity = assignment.dexterity ?: 10,
                            constitution = assignment.constitution ?: 10,
                            intelligence = assignment.intelligence ?: 10,
                            wisdom = assignment.wisdom ?: 10,
                            charisma = assignment.charisma ?: 10
                        )
                    }
                }

                // Adds all player characters to the encounter together.
                if (combatants.isNotEmpty()) {
                    encounterDao.insertCombatants(combatants)
                }
            }

            encounter
        }
    }

    // Adds a manually entered enemy to an encounter.
    suspend fun addEnemy(
        encounterId: String,
        name: String,
        currentHp: Int,
        maxHp: Int,
        strength: Int,
        dexterity: Int,
        constitution: Int,
        intelligence: Int,
        wisdom: Int,
        charisma: Int
    ): EncounterCombatantEntity {

        require(name.isNotBlank()) {
            "Enter a name for the enemy."
        }

        require(maxHp >= 0) {
            "Maximum HP cannot be negative."
        }

        require(currentHp in 0..maxHp) {
            "Current HP must be between 0 and maximum HP."
        }

        // Makes sure all six ability scores are within the supported range.
        val abilityScores = listOf(
            strength,
            dexterity,
            constitution,
            intelligence,
            wisdom,
            charisma
        )

        require(abilityScores.all { it in 1..30 }) {
            "Ability scores must be between 1 and 30."
        }

        val encounter = encounterDao.getEncounterById(encounterId)
            ?: throw IllegalArgumentException("Encounter not found.")

        require(encounter.isActive) {
            "Enemies cannot be added to an encounter that has ended."
        }

        // Creates an enemy combatant with its hit points and ability scores.
        val enemy = EncounterCombatantEntity(
            id = UUID.randomUUID().toString(),
            encounterId = encounterId,
            name = name.trim(),
            combatantType = "ENEMY",
            currentHp = currentHp,
            maxHp = maxHp,
            strength = strength,
            dexterity = dexterity,
            constitution = constitution,
            intelligence = intelligence,
            wisdom = wisdom,
            charisma = charisma
        )

        encounterDao.insertCombatant(enemy)

        return enemy
    }

    // Updates a combatant's initiative score.
    // The turn order is recalculated so the highest initiative goes first.
    suspend fun updateInitiative(
        encounterId: String,
        combatantId: String,
        initiative: Int
    ) {

        val encounter = encounterDao.getEncounterById(encounterId)
            ?: throw IllegalArgumentException("Encounter not found.")

        require(encounter.isActive) {
            "Initiative cannot be changed after an encounter has ended."
        }

        val combatant = encounterDao.getCombatantById(combatantId)
            ?: throw IllegalArgumentException("Combatant not found.")

        require(combatant.encounterId == encounterId) {
            "The combatant does not belong to this encounter."
        }

        // Saves the new initiative score.
        encounterDao.updateCombatant(
            combatant.copy(initiative = initiative)
        )

        // Retrieves the updated list in initiative order.
        val combatants = encounterDao.getEncounterCombatantsOnce(encounterId)

        // Updates each combatant's position in the turn order.
        combatants.forEachIndexed { index, item ->
            encounterDao.updateCombatant(
                item.copy(turnOrder = index)
            )
        }
    }

    // Rolls initiative for every combatant using a d20 and their Dexterity modifier.
    // The resulting initiative scores are saved and the turn order is recalculated.
    suspend fun rollAllInitiative(
        encounterId: String
    ) {
        database.withTransaction {

            val encounter = encounterDao.getEncounterById(encounterId)
                ?: throw IllegalArgumentException("Encounter not found.")

            require(encounter.isActive) {
                "Initiative cannot be rolled after an encounter has ended."
            }

            val combatants = encounterDao.getEncounterCombatantsOnce(encounterId)

            require(combatants.isNotEmpty()) {
                "Add at least one combatant before rolling initiative."
            }

            // Rolls a d20 for each combatant and adds their Dexterity modifier.
            combatants.forEach { combatant ->

                // Older player character snapshots may not have a Dexterity score.
                // A score of 10 gives a modifier of 0.
                val dexterityScore = combatant.dexterity ?: 10

                // D&D ability modifiers round down, including negative values.
                val dexterityModifier = Math.floorDiv(
                    dexterityScore - 10,
                    2
                )

                val initiativeRoll = Random.nextInt(1, 21)
                val initiative = initiativeRoll + dexterityModifier

                encounterDao.updateCombatant(
                    combatant.copy(initiative = initiative)
                )
            }

            // Retrieves combatants sorted by highest initiative first.
            // Existing turnOrder is retained as the tie-breaker.
            val updatedCombatants =
                encounterDao.getEncounterCombatantsOnce(encounterId)

            // Saves the new turn order for every combatant.
            updatedCombatants.forEachIndexed { index, combatant ->
                encounterDao.updateCombatant(
                    combatant.copy(turnOrder = index)
                )
            }
        }
    }

    // Updates a combatant's current hit points.
    suspend fun updateHitPoints(
        encounterId: String,
        combatantId: String,
        currentHp: Int
    ) {

        val encounter = encounterDao.getEncounterById(encounterId)
            ?: throw IllegalArgumentException("Encounter not found.")

        require(encounter.isActive) {
            "HP cannot be changed after an encounter has ended."
        }

        val combatant = encounterDao.getCombatantById(combatantId)
            ?: throw IllegalArgumentException("Combatant not found.")

        require(combatant.encounterId == encounterId) {
            "The combatant does not belong to this encounter."
        }

        require(currentHp in 0..combatant.maxHp) {
            "Current HP must be between 0 and maximum HP."
        }

        // Saves the updated HP while keeping the other combatant details unchanged.
        encounterDao.updateCombatant(
            combatant.copy(currentHp = currentHp)
        )
    }

    // Advances the encounter to the next combatant's turn.
    // When the final combatant finishes, the round number increases.
    suspend fun advanceTurn(
        encounterId: String
    ) {

        val encounter = encounterDao.getEncounterById(encounterId)
            ?: throw IllegalArgumentException("Encounter not found.")

        require(encounter.isActive) {
            "The encounter has already ended."
        }

        val combatants = encounterDao.getEncounterCombatantsOnce(encounterId)

        require(combatants.isNotEmpty()) {
            "Add at least one combatant before starting the turns."
        }

        // Moves to the next combatant, or starts a new round when necessary.
        val isLastTurn = encounter.currentTurnIndex >= combatants.lastIndex

        val updatedEncounter = if (isLastTurn) {
            encounter.copy(
                roundNumber = encounter.roundNumber + 1,
                currentTurnIndex = 0
            )
        } else {
            encounter.copy(
                currentTurnIndex = encounter.currentTurnIndex + 1
            )
        }

        encounterDao.updateEncounter(updatedEncounter)
    }

    // Ends an encounter and records when it was completed.
    suspend fun endEncounter(
        encounterId: String
    ) {

        val encounter = encounterDao.getEncounterById(encounterId)
            ?: throw IllegalArgumentException("Encounter not found.")

        if (!encounter.isActive) {
            return
        }

        encounterDao.updateEncounter(
            encounter.copy(
                isActive = false,
                completedAt = System.currentTimeMillis()
            )
        )
    }
}

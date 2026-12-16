package ie.daniel.dndcampaigncompanion.feature.dice.domain

import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.feature.encounter.presentation.EncounterUiState

/**
 * Creates the encounter context required by the Dice Roller.
 *
 * Keeps the logic for identifying combatants and calculating ability
 * modifiers outside the screen composables.
 */
object EncounterDiceContextFactory {

    /**
     * Creates a Dice Roller context for the selected combatant.
     *
     * Returns null if the encounter or required information is unavailable.
     */
    fun create(
        encounterState: EncounterUiState,
        combatantId: String,
        rollPurpose: String,
        selectedAbility: String? = null
    ): EncounterDiceContext? {

        val encounter = encounterState.activeEncounter ?: return null
        val campaignId = encounterState.campaignId ?: return null
        val sessionId = encounterState.sessionId ?: return null
        val userId = encounterState.dmUserId ?: return null

        // Finds the combatant selected by the DM.
        val combatant = encounterState.combatants
            .firstOrNull { it.id == combatantId }
            ?: return null

        // Initiative always uses the combatant's Dexterity modifier.
        val ability = when (rollPurpose) {
            "Initiative" -> "DEX"
            "Attack Roll", "Ability Check", "Saving Throw" -> selectedAbility
            else -> null
        }

        // Calculates the modifier when the roll uses an ability.
        val abilityModifier = ability?.let {
            calculateAbilityModifier(combatant, it)
        } ?: 0

        return EncounterDiceContext(
            campaignId = campaignId,
            sessionId = sessionId,
            encounterId = encounter.id,
            userId = userId,
            combatantId = combatant.id,
            combatantName = combatant.name,
            rollPurpose = rollPurpose,
            ability = ability,
            abilityModifier = abilityModifier,
            roundNumber = encounter.roundNumber
        )
    }

    /**
     * Calculates a D&D ability modifier.
     *
     * The formula is floor((ability score - 10) / 2).
     */
    private fun calculateAbilityModifier(
        combatant: EncounterCombatantEntity,
        ability: String
    ): Int {

        val abilityScore = when (ability.uppercase()) {
            "STR" -> combatant.strength
            "DEX" -> combatant.dexterity
            "CON" -> combatant.constitution
            "INT" -> combatant.intelligence
            "WIS" -> combatant.wisdom
            "CHA" -> combatant.charisma
            else -> return 0
        }

        return Math.floorDiv(abilityScore - 10, 2)
    }
}

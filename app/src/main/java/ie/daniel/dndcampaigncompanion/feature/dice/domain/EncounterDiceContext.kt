package ie.daniel.dndcampaigncompanion.feature.dice.domain

/**
 * Stores the encounter information needed when rolling dice for a combatant.
 *
 * This context allows the existing Dice Roller to distinguish between
 * normal personal rolls and rolls made for a player or enemy during combat.
 */
data class EncounterDiceContext(
    // Identifies the campaign, session and encounter.
    val campaignId: String,
    val sessionId: String,
    val encounterId: String,

    // Identifies the DM operating the application.
    val userId: String,

    // Identifies the player character or enemy being rolled for.
    val combatantId: String,
    val combatantName: String,

    // Describes the purpose of the roll, such as Attack Roll or Ability Check.
    val rollPurpose: String,

    // Stores the selected ability when the roll requires one.
    // Examples: STR, DEX, CON, INT, WIS and CHA.
    val ability: String? = null,

    // Stores the calculated ability modifier to apply to the roll.
    // Defaults to zero when no ability modifier is required.
    val abilityModifier: Int = 0,

    // Records the encounter round in which the roll takes place.
    val roundNumber: Int
)

package ie.daniel.dndcampaigncompanion.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a player character or enemy participating in an encounter.
 *
 * Character information is stored as a snapshot so the encounter can
 * retain its history even if the original campaign character changes later.
 */
@Entity(
    tableName = "encounter_combatants",
    foreignKeys = [
        // Links the combatant to the encounter they participate in.
        // CASCADE automatically removes combatants if their encounter is deleted.
        ForeignKey(
            entity = EncounterEntity::class,
            parentColumns = ["id"],
            childColumns = ["encounterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        // These indexes improve searches for combatants belonging to an encounter.
        Index("encounterId"),
        Index("campaignCharacterId"),

        // This index helps retrieve combatants in initiative order.
        Index(value = ["encounterId", "initiative"])
    ]
)
data class EncounterCombatantEntity(
    // Unique ID used to identify the combatant within the encounter.
    @PrimaryKey
    val id: String,

    // ID of the encounter this combatant belongs to.
    val encounterId: String,

    // Name of the player character or enemy.
    val name: String,

    // Identifies whether this combatant is a PLAYER or ENEMY.
    val combatantType: String,

    // Links to an existing campaign character when this is a player character.
    // Remains null for enemies added manually by the DM.
    val campaignCharacterId: String? = null,

    // Current hit points of the combatant.
    val currentHp: Int = 0,

    // Maximum hit points of the combatant.
    val maxHp: Int = 0,

    // The combatant's six ability scores.
    // Each score defaults to 10, which gives an ability modifier of +0.
    @ColumnInfo(defaultValue = "10")
    val strength: Int = 10,

    @ColumnInfo(defaultValue = "10")
    val dexterity: Int = 10,

    @ColumnInfo(defaultValue = "10")
    val constitution: Int = 10,

    @ColumnInfo(defaultValue = "10")
    val intelligence: Int = 10,

    @ColumnInfo(defaultValue = "10")
    val wisdom: Int = 10,

    @ColumnInfo(defaultValue = "10")
    val charisma: Int = 10,

    // Initiative score used to determine turn order.
    val initiative: Int = 0,

    // Position of the combatant in the encounter's turn order.
    val turnOrder: Int = 0
)

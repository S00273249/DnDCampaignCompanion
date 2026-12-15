package ie.daniel.dndcampaigncompanion.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents an encounter taking place during a campaign session.
 *
 * Each encounter belongs to a campaign and is associated with a session.
 * It tracks the current round and turn, as well as whether the encounter
 * is still active.
 */
@Entity(
    tableName = "encounters",
    foreignKeys = [
        // Links the encounter to the campaign it belongs to.
        // RESTRICT prevents a campaign from being deleted while encounters reference it.
        ForeignKey(
            entity = CampaignEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.RESTRICT
        ),

        // Links the encounter to the session in which it takes place.
        // RESTRICT prevents a session from being deleted while encounters reference it.
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        // These indexes improve searches for encounters belonging to campaigns and sessions.
        Index("campaignId"),
        Index("sessionId"),

        // This composite index helps retrieve active encounters for a particular session.
        Index(value = ["sessionId", "isActive"])
    ]
)
data class EncounterEntity(
    // Unique ID used to identify the encounter.
    @PrimaryKey
    val id: String,

    // ID of the campaign this encounter belongs to.
    val campaignId: String,

    // ID of the session in which this encounter takes place.
    val sessionId: String,

    // Name given to the encounter by the DM.
    val name: String,

    // Current round of the encounter.
    // Every new encounter starts at round 1.
    val roundNumber: Int = 1,

    // Position of the combatant whose turn is currently active.
    val currentTurnIndex: Int = 0,

    // Indicates whether the encounter is currently active.
    val isActive: Boolean = true,

    // Records when the encounter was created.
    val createdAt: Long,

    // Records when the encounter was completed.
    // Remains null until the encounter is ended.
    val completedAt: Long? = null
)

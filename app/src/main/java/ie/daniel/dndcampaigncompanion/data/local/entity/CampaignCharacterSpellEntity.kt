package ie.daniel.dndcampaigncompanion.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a spell known by a character in a specific campaign.
 *
 * Each spell is linked to a campaign character assignment rather than the saved character.
 * This allows a character to know different spells in different campaigns.
 */
@Entity(
    tableName = "campaign_character_spells",
    foreignKeys = [
        // Links the spell to the character assignment it belongs to.
        // CASCADE automatically deletes these spells if the assignment is deleted.
        ForeignKey(
            entity = CampaignCharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignCharacterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Makes it quicker to find all spells belonging to a character.
    indices = [Index("campaignCharacterId")]
)
data class CampaignCharacterSpellEntity(
    // Unique ID for this spell record.
    @PrimaryKey
    val id: String,

    // ID of the campaign character assignment this spell belongs to.
    val campaignCharacterId: String,

    // Name of the spell.
    val name: String,

    // Optional description containing additional information about the spell.
    val description: String? = null
)
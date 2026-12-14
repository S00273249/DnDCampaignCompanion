package ie.daniel.dndcampaigncompanion.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a photo uploaded to a campaign.
 *
 * This entity stores the photo's location, optional caption, capture date,
 * the user who uploaded it and the campaign it belongs to.
 * It also stores campaign and session names so historical photos can
 * still display this information if the original records are deleted.
 */
@Entity(
    tableName = "campaign_photos",
    indices = [
        // Indexes improve searches and filtering using these individual columns.
        Index("campaignId"),
        Index("uploadedByUserId"),
        Index("sessionId"),

        // Improves queries that filter by campaign and sort by capture date.
        Index(value = ["campaignId", "capturedAt"]),

        // Improves queries that retrieve photos belonging to a specific session.
        Index(value = ["sessionId", "capturedAt"])
    ]
)
data class CampaignPhotoEntity(
    // Unique ID used to identify the photo.
    @PrimaryKey
    val id: String,

    // ID of the campaign the photo belongs to.
    val campaignId: String,

    // Stores the campaign name at the time the photo was uploaded.
    // This allows the historical campaign name to remain available
    // even if the original campaign record is deleted or renamed.
    val campaignName: String,

    // Optional ID of the session the photo is associated with.
    // Remains null if the photo is not linked to a particular session.
    val sessionId: String? = null,

    // Stores the session name at the time the photo was uploaded.
    // This allows the historical session name to remain available
    // even if the original session record is deleted or renamed.
    val sessionName: String? = null,

    // ID of the user who uploaded the photo.
    val uploadedByUserId: String,

    // URI pointing to the image stored on the device.
    val imageUri: String,

    // Optional caption displayed alongside the photo.
    val caption: String? = null,

    // Records when the photo was captured, stored as a timestamp.
    val capturedAt: Long,

    // Records how the image was added to the gallery.
    // This distinguishes photos taken using the camera from imported images.
    val source: PhotoSource
)

// Identifies how a photo was added to the campaign gallery.
enum class PhotoSource {
    // The photo was taken using the device camera.
    CAMERA,

    // The photo was selected from the device's gallery.
    IMPORT
}

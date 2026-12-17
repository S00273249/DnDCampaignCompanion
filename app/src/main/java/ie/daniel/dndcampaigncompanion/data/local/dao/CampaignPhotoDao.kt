package ie.daniel.dndcampaigncompanion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Handles database operations for campaign photos.
 *
 * This DAO allows photos to be added, updated, retrieved and deleted.
 * It also provides queries for retrieving photos belonging to a campaign
 * or a specific user, checking photo ownership and counting campaign photos.
 *
 * Room generates the implementation of this interface at compile time.
 * The repository uses these methods to access photo metadata in the database.
 */
@Dao
interface CampaignPhotoDao {

    // Inserts a new photo record into the database.
    // ABORT means the insert will fail if it conflicts with an existing record,
    // rather than replacing or ignoring the existing data.
    // suspend allows the database operation to run inside a coroutine.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPhoto(photo: CampaignPhotoEntity)

    // Updates an existing photo record using its primary key.
    // Room generates the SQL needed to update the matching database row.
    @Update
    suspend fun updatePhoto(photo: CampaignPhotoEntity)

    // Retrieves a photo using its unique ID.
    // This is a one-time query rather than a continuously observed result.
    // Returns null if no matching photo is found.
    @Query("SELECT * FROM campaign_photos WHERE id = :photoId")
    suspend fun getPhotoById(photoId: String): CampaignPhotoEntity?

    // Retrieves all photos belonging to a specific campaign.
    // campaignId identifies which campaign's photos should be returned.
    //
    // Results are ordered by capturedAt in descending order,
    // so the most recently captured photos appear first.
    //
    // Flow allows the UI to receive updated photo lists whenever
    // the matching database records change.
    @Query("""
        SELECT * FROM campaign_photos
        WHERE campaignId = :campaignId
        ORDER BY capturedAt DESC
    """)
    fun getCampaignPhotos(
        campaignId: String
    ): Flow<List<CampaignPhotoEntity>>

    // Retrieves photos from a campaign that were uploaded by a specific user.
    // Both the campaign ID and uploader's user ID must match.
    // The most recently captured photos appear first.
    //
    // Flow allows the UI to react automatically when matching photo records change.
    @Query("""
        SELECT * FROM campaign_photos
        WHERE campaignId = :campaignId
        AND uploadedByUserId = :userId
        ORDER BY capturedAt DESC
    """)
    fun getUserCampaignPhotos(
        campaignId: String,
        userId: String
    ): Flow<List<CampaignPhotoEntity>>

    // Retrieves all photos associated with a specific session.
    // The session ID is used to find matching photos.
    // The most recently captured photos appear first.
    //
    // Flow allows the UI to receive updates when session photos are added or removed.
    @Query("""
        SELECT * FROM campaign_photos
        WHERE sessionId = :sessionId
        ORDER BY capturedAt DESC
    """)
    fun getSessionPhotos(
        sessionId: String
    ): Flow<List<CampaignPhotoEntity>>

    // Deletes a photo only if it belongs to the specified user.
    //
    // Both the photo ID and uploader's user ID must match for the deletion to happen.
    // This provides a database-level ownership check for deleting personal photos.
    //
    // Returns the number of rows deleted:
    // 1 means a matching record was deleted, while 0 means no record matched.
    @Query("""
        DELETE FROM campaign_photos
        WHERE id = :photoId
        AND uploadedByUserId = :userId
    """)
    suspend fun deleteOwnPhoto(
        photoId: String,
        userId: String
    ): Int

    // Deletes a photo using its ID without checking who uploaded it.
    // This allows a Dungeon Master to delete any photo in the campaign.
    //
    // The caller is responsible for ensuring that the user has permission
    // to perform this operation before invoking the DAO method.
    //
    // Returns the number of rows deleted:
    // 1 means a matching record was deleted, while 0 means no record matched.
    @Query("""
        DELETE FROM campaign_photos
        WHERE id = :photoId
    """)
    suspend fun deletePhotoAsDungeonMaster(
        photoId: String
    ): Int

    // Checks whether a specific user uploaded a photo.
    // EXISTS returns true if the photo ID and uploader's user ID match,
    // otherwise it returns false.
    //
    // This can be used by the repository or ViewModel to verify ownership
    // before allowing a user to perform an operation on a photo.
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM campaign_photos
            WHERE id = :photoId
            AND uploadedByUserId = :userId
        )
    """)
    suspend fun isPhotoUploadedByUser(
        photoId: String,
        userId: String
    ): Boolean

    // Counts the total number of photos belonging to a campaign.
    // COUNT(*) returns a number rather than a list of photo entities.
    // This is useful when the application only needs the total photo count.
    @Query("""
        SELECT COUNT(*) FROM campaign_photos
        WHERE campaignId = :campaignId
    """)
    suspend fun getCampaignPhotoCount(
        campaignId: String
    ): Int
}
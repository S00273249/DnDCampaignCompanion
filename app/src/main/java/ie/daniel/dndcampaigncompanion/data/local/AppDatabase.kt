package ie.daniel.dndcampaigncompanion.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ie.daniel.dndcampaigncompanion.data.local.converter.Converters
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignCharacterDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignMembershipDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignPhotoDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CharacterDao
import ie.daniel.dndcampaigncompanion.data.local.dao.DiceRollDao
import ie.daniel.dndcampaigncompanion.data.local.dao.SessionDao
import ie.daniel.dndcampaigncompanion.data.local.dao.SessionNoteDao
import ie.daniel.dndcampaigncompanion.data.local.dao.UserProfileDao
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignMembershipEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CharacterEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionNoteEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.UserProfileEntity

/**
 * Main Room database for the application.
 *
 * This class brings together all database entities and provides access
 * to their corresponding DAOs. It also registers the type converters
 * needed to store enum values in the database.
 */
@Database(
    // Lists all entities that Room should create database tables for.
    entities = [
        UserProfileEntity::class,
        CampaignEntity::class,
        CampaignMembershipEntity::class,
        CharacterEntity::class,
        CampaignCharacterEntity::class,
        SessionEntity::class,
        SessionNoteEntity::class,
        DiceRollEntity::class,
        CampaignPhotoEntity::class
    ],
    // Database version used by Room to track changes to the database structure.
    // This is now the second version following the campaign photo changes.
    version = 2,

    // Disables exporting the database schema to a separate file.
    exportSchema = false
)
// Registers the converters that allow Room to store enum values as Strings.
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Provides access to database operations for user profiles.
    abstract fun userProfileDao(): UserProfileDao

    // Provides access to database operations for campaigns.
    abstract fun campaignDao(): CampaignDao

    // Provides access to database operations for campaign memberships.
    abstract fun campaignMembershipDao(): CampaignMembershipDao

    // Provides access to database operations for player characters.
    abstract fun characterDao(): CharacterDao

    // Provides access to database operations for character assignments within campaigns.
    abstract fun campaignCharacterDao(): CampaignCharacterDao

    // Provides access to database operations for campaign sessions.
    abstract fun sessionDao(): SessionDao

    // Provides access to database operations for session notes.
    abstract fun sessionNoteDao(): SessionNoteDao

    // Provides access to database operations for dice rolls.
    abstract fun diceRollDao(): DiceRollDao

    // Provides access to database operations for campaign photos.
    abstract fun campaignPhotoDao(): CampaignPhotoDao

    companion object {

        // Migrates the database from version 1 to version 2.
        // This updates the campaign photos table while preserving existing photo records.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Creates a replacement photo table with the updated structure.
                // Foreign keys are removed so historical photos can remain
                // even if their original campaign or user profile is deleted.
                db.execSQL(
                    """
                    CREATE TABLE campaign_photos_new (
                        id TEXT NOT NULL,
                        campaignId TEXT NOT NULL,
                        campaignName TEXT NOT NULL,
                        sessionId TEXT,
                        sessionName TEXT,
                        uploadedByUserId TEXT NOT NULL,
                        imageUri TEXT NOT NULL,
                        caption TEXT,
                        capturedAt INTEGER NOT NULL,
                        source TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )

                // Copies existing photo records into the replacement table.
                // The campaign name is retrieved from the existing campaigns table.
                // Existing photos are marked as imported because their original
                // source cannot be determined from the previous database structure.
                db.execSQL(
                    """
                    INSERT INTO campaign_photos_new (
                        id,
                        campaignId,
                        campaignName,
                        sessionId,
                        sessionName,
                        uploadedByUserId,
                        imageUri,
                        caption,
                        capturedAt,
                        source
                    )
                    SELECT
                        campaign_photos.id,
                        campaign_photos.campaignId,
                        COALESCE(campaigns.name, 'Unknown campaign'),
                        NULL,
                        NULL,
                        campaign_photos.uploadedByUserId,
                        campaign_photos.imageUri,
                        campaign_photos.caption,
                        campaign_photos.capturedAt,
                        'IMPORT'
                    FROM campaign_photos
                    LEFT JOIN campaigns
                    ON campaign_photos.campaignId = campaigns.id
                    """.trimIndent()
                )

                // Removes the old photo table and its foreign-key constraints.
                db.execSQL("DROP TABLE campaign_photos")

                // Renames the replacement table to the original table name.
                db.execSQL(
                    "ALTER TABLE campaign_photos_new RENAME TO campaign_photos"
                )

                // Recreates the indexes required by CampaignPhotoEntity.
                db.execSQL(
                    "CREATE INDEX index_campaign_photos_campaignId ON campaign_photos(campaignId)"
                )

                db.execSQL(
                    "CREATE INDEX index_campaign_photos_uploadedByUserId ON campaign_photos(uploadedByUserId)"
                )

                db.execSQL(
                    "CREATE INDEX index_campaign_photos_sessionId ON campaign_photos(sessionId)"
                )

                db.execSQL(
                    "CREATE INDEX index_campaign_photos_campaignId_capturedAt ON campaign_photos(campaignId, capturedAt)"
                )

                db.execSQL(
                    "CREATE INDEX index_campaign_photos_sessionId_capturedAt ON campaign_photos(sessionId, capturedAt)"
                )
            }
        }
    }
}

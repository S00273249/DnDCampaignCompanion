package ie.daniel.dndcampaigncompanion.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ie.daniel.dndcampaigncompanion.data.local.converter.Converters
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignCharacterDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignCharacterSpellDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignInventoryItemDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignMembershipDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CampaignPhotoDao
import ie.daniel.dndcampaigncompanion.data.local.dao.CharacterDao
import ie.daniel.dndcampaigncompanion.data.local.dao.DiceRollDao
import ie.daniel.dndcampaigncompanion.data.local.dao.SessionDao
import ie.daniel.dndcampaigncompanion.data.local.dao.SessionNoteDao
import ie.daniel.dndcampaigncompanion.data.local.dao.UserProfileDao
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignInventoryItemEntity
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
        CampaignInventoryItemEntity::class,
        CampaignCharacterSpellEntity::class,
        SessionEntity::class,
        SessionNoteEntity::class,
        DiceRollEntity::class,
        CampaignPhotoEntity::class
    ],
    // Version 4 adds the hitDie column to saved characters.
    version = 4,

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

    // Provides access to database operations for campaign inventory items.
    abstract fun campaignInventoryItemDao(): CampaignInventoryItemDao

    // Provides access to database operations for character spells within campaigns.
    abstract fun campaignCharacterSpellDao(): CampaignCharacterSpellDao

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

        // Migrates the database from version 2 to version 3.
        // This adds gold to campaign characters and creates the inventory and spell tables.
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Adds the gold column to existing campaign character assignments.
                // Existing characters receive 0 gold so their current data is preserved.
                db.execSQL(
                    """
                    ALTER TABLE campaign_characters
                    ADD COLUMN gold INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )

                // Creates a table for inventory items belonging to campaign characters.
                // Each item is linked to its character assignment using campaignCharacterId.
                db.execSQL(
                    """
                    CREATE TABLE campaign_inventory_items (
                        id TEXT NOT NULL,
                        campaignCharacterId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        value INTEGER,
                        PRIMARY KEY(id),
                        FOREIGN KEY(campaignCharacterId)
                            REFERENCES campaign_characters(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                // Creates an index to make it quicker to retrieve items for a character.
                db.execSQL(
                    """
                    CREATE INDEX index_campaign_inventory_items_campaignCharacterId
                    ON campaign_inventory_items(campaignCharacterId)
                    """.trimIndent()
                )

                // Creates a table for spells belonging to campaign characters.
                // Each spell is linked to its character assignment using campaignCharacterId.
                db.execSQL(
                    """
                    CREATE TABLE campaign_character_spells (
                        id TEXT NOT NULL,
                        campaignCharacterId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT,
                        PRIMARY KEY(id),
                        FOREIGN KEY(campaignCharacterId)
                            REFERENCES campaign_characters(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                // Creates an index to make it quicker to retrieve spells for a character.
                db.execSQL(
                    """
                    CREATE INDEX index_campaign_character_spells_campaignCharacterId
                    ON campaign_character_spells(campaignCharacterId)
                    """.trimIndent()
                )
            }
        }

        // Migrates the database from version 3 to version 4.
        // This adds the hitDie column to saved characters.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Existing characters receive a D8 as their default hit die.
                // This preserves all existing character information.
                db.execSQL(
                    """
                    ALTER TABLE characters
                    ADD COLUMN hitDie INTEGER NOT NULL DEFAULT 8
                    """.trimIndent()
                )
            }
        }
    }
}
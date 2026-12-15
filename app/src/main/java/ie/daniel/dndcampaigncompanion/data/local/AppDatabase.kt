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
import ie.daniel.dndcampaigncompanion.data.local.dao.EncounterDao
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
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterEntity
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
        CampaignPhotoEntity::class,
        EncounterEntity::class,
        EncounterCombatantEntity::class
    ],
    // Version 6 adds default ability scores to encounter combatants.
    version = 6,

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

    // Provides access to database operations for encounters and their combatants.
    abstract fun encounterDao(): EncounterDao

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

        // Migrates the database from version 4 to version 5.
        // This creates the encounters and encounter combatants tables.
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Creates the encounters table.
                // Each encounter belongs to an existing campaign and session.
                db.execSQL(
                    """
                    CREATE TABLE encounters (
                        id TEXT NOT NULL,
                        campaignId TEXT NOT NULL,
                        sessionId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        roundNumber INTEGER NOT NULL,
                        currentTurnIndex INTEGER NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        completedAt INTEGER,
                        PRIMARY KEY(id),
                        FOREIGN KEY(campaignId)
                            REFERENCES campaigns(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT,
                        FOREIGN KEY(sessionId)
                            REFERENCES sessions(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )

                // Creates indexes for campaign and session lookups.
                db.execSQL(
                    """
                    CREATE INDEX index_encounters_campaignId
                    ON encounters(campaignId)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX index_encounters_sessionId
                    ON encounters(sessionId)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX index_encounters_sessionId_isActive
                    ON encounters(sessionId, isActive)
                    """.trimIndent()
                )

                // Creates the encounter combatants table.
                // Ability scores are nullable to support existing encounter records.
                db.execSQL(
                    """
                    CREATE TABLE encounter_combatants (
                        id TEXT NOT NULL,
                        encounterId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        combatantType TEXT NOT NULL,
                        campaignCharacterId TEXT,
                        currentHp INTEGER NOT NULL,
                        maxHp INTEGER NOT NULL,
                        strength INTEGER,
                        dexterity INTEGER,
                        constitution INTEGER,
                        intelligence INTEGER,
                        wisdom INTEGER,
                        charisma INTEGER,
                        initiative INTEGER NOT NULL,
                        turnOrder INTEGER NOT NULL,
                        PRIMARY KEY(id),
                        FOREIGN KEY(encounterId)
                            REFERENCES encounters(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                // Creates indexes for encounter and campaign character lookups.
                db.execSQL(
                    """
                    CREATE INDEX index_encounter_combatants_encounterId
                    ON encounter_combatants(encounterId)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX index_encounter_combatants_campaignCharacterId
                    ON encounter_combatants(campaignCharacterId)
                    """.trimIndent()
                )

                // Helps retrieve combatants in initiative order within an encounter.
                db.execSQL(
                    """
                    CREATE INDEX index_encounter_combatants_encounterId_initiative
                    ON encounter_combatants(encounterId, initiative)
                    """.trimIndent()
                )
            }
        }

        // Migrates the database from version 5 to version 6.
        // This adds the six ability score columns without deleting existing combatants.
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Adds Strength. Existing combatants receive a score of 10.
                db.execSQL(
                    """
                    ALTER TABLE encounter_combatants
                    ADD COLUMN strength INTEGER NOT NULL DEFAULT 10
                    """.trimIndent()
                )

                // Adds Dexterity. Existing combatants receive a score of 10.
                db.execSQL(
                    """
                    ALTER TABLE encounter_combatants
                    ADD COLUMN dexterity INTEGER NOT NULL DEFAULT 10
                    """.trimIndent()
                )

                // Adds Constitution. Existing combatants receive a score of 10.
                db.execSQL(
                    """
                    ALTER TABLE encounter_combatants
                    ADD COLUMN constitution INTEGER NOT NULL DEFAULT 10
                    """.trimIndent()
                )

                // Adds Intelligence. Existing combatants receive a score of 10.
                db.execSQL(
                    """
                    ALTER TABLE encounter_combatants
                    ADD COLUMN intelligence INTEGER NOT NULL DEFAULT 10
                    """.trimIndent()
                )

                // Adds Wisdom. Existing combatants receive a score of 10.
                db.execSQL(
                    """
                    ALTER TABLE encounter_combatants
                    ADD COLUMN wisdom INTEGER NOT NULL DEFAULT 10
                    """.trimIndent()
                )

                // Adds Charisma. Existing combatants receive a score of 10.
                db.execSQL(
                    """
                    ALTER TABLE encounter_combatants
                    ADD COLUMN charisma INTEGER NOT NULL DEFAULT 10
                    """.trimIndent()
                )
            }
        }
    }
}
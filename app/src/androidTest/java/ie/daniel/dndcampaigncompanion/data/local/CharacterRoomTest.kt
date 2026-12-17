package ie.daniel.dndcampaigncompanion.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ie.daniel.dndcampaigncompanion.data.local.entity.UserProfileEntity
import ie.daniel.dndcampaigncompanion.data.repository.CharacterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterRoomTest {

    private lateinit var database: AppDatabase
    private lateinit var characterRepository: CharacterRepository

    private val ownerId = "test-profile"

    @Before
    fun setup() = runBlocking {
        // Creates a temporary in-memory database for this test.
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        characterRepository = CharacterRepository(database.characterDao())

        // Characters must belong to an existing profile.
        database.userProfileDao().insertProfile(
            UserProfileEntity(
                id = ownerId,
                username = "Test Player",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    @After
    fun closeDatabase() {
        // Closes the temporary database after each test.
        database.close()
    }

    @Test
    fun createCharacterAndRetrieveIt() = runBlocking {
        val character = characterRepository.createCharacter(
            ownerId = ownerId,
            name = "Aragorn",
            species = "Human",
            characterClass = "Ranger",
            hitDie = 10
        )

        val retrieved = characterRepository.getUserCharacter(
            ownerId,
            character.id
        )

        Assert.assertNotNull(retrieved)
        Assert.assertEquals("Aragorn", retrieved?.name)
        Assert.assertEquals("Human", retrieved?.species)
        Assert.assertEquals("Ranger", retrieved?.characterClass)
        Assert.assertEquals(10, retrieved?.hitDie)
    }

    @Test
    fun updateCharacterAndVerifyChanges() = runBlocking {
        val character = characterRepository.createCharacter(
            ownerId = ownerId,
            name = "Aragorn"
        )

        characterRepository.updateCharacter(
            character.copy(
                name = "Aragorn II",
                species = "Dunedain",
                characterClass = "Fighter"
            )
        )

        val updated = characterRepository.getUserCharacter(
            ownerId,
            character.id
        )

        Assert.assertNotNull(updated)
        Assert.assertEquals("Aragorn II", updated?.name)
        Assert.assertEquals("Dunedain", updated?.species)
        Assert.assertEquals("Fighter", updated?.characterClass)
    }

    @Test
    fun deleteCharacterRemovesItFromActiveQueries() = runBlocking {
        val character = characterRepository.createCharacter(
            ownerId = ownerId,
            name = "Aragorn"
        )

        characterRepository.deleteCharacter(
            ownerId,
            character.id
        )

        val activeCharacter = characterRepository.getUserCharacter(
            ownerId,
            character.id
        )

        val activeCharacters = characterRepository
            .getUserCharacters(ownerId)
            .first()

        // Soft deletion hides the character from normal queries.
        Assert.assertNull(activeCharacter)
        Assert.assertTrue(activeCharacters.isEmpty())

        // The underlying record still exists and is marked as deleted.
        val storedCharacter = database.characterDao()
            .getCharacterById(character.id)

        Assert.assertNotNull(storedCharacter)
        Assert.assertTrue(storedCharacter?.isDeleted == true)
    }

    @Test
    fun restoreDeletedCharacterMakesItAvailableAgain() = runBlocking {
        val character = characterRepository.createCharacter(
            ownerId = ownerId,
            name = "Aragorn"
        )

        characterRepository.deleteCharacter(ownerId, character.id)
        characterRepository.restoreCharacter(ownerId, character.id)

        val restored = characterRepository.getUserCharacter(
            ownerId,
            character.id
        )

        Assert.assertNotNull(restored)
        Assert.assertEquals("Aragorn", restored?.name)
        Assert.assertFalse(restored?.isDeleted ?: true)
    }
}
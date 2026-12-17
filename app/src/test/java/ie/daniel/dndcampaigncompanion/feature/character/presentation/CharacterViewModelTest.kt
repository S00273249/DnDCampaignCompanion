package ie.daniel.dndcampaigncompanion.feature.character.presentation

import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.entity.CharacterEntity
import ie.daniel.dndcampaigncompanion.data.repository.CharacterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterViewModelTest {

    private val repository: CharacterRepository = mock()
    private val activeProfileDataStore: ActiveProfileDataStore = mock()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: CharacterViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        whenever(activeProfileDataStore.activeProfileId)
            .thenReturn(flowOf("profile-1"))

        viewModel = CharacterViewModel(
            characterRepository = repository,
            activeProfileDataStore = activeProfileDataStore
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createCharacter(
        ownerId: String = "profile-1",
        name: String = "Aragorn"
    ) = CharacterEntity(
        id = "character-1",
        ownerId = ownerId,
        name = name,
        characterClass = "Ranger",
        hitDie = 10,
        createdAt = 100L,
        updatedAt = 100L
    )

    @Test
    fun loadCharacterWhenFoundUpdatesDetailState() = runTest {
        val character = createCharacter()

        whenever(
            repository.getUserCharacter("profile-1", "character-1")
        ).thenReturn(character)

        viewModel.loadCharacter("character-1")
        advanceUntilIdle()

        assertEquals(character, viewModel.detailUiState.value.character)
        assertFalse(viewModel.detailUiState.value.isLoading)
        assertNull(viewModel.detailUiState.value.errorMessage)
    }

    @Test
    fun loadCharacterWhenNotFoundShowsError() = runTest {
        whenever(
            repository.getUserCharacter("profile-1", "character-1")
        ).thenReturn(null)

        viewModel.loadCharacter("character-1")
        advanceUntilIdle()

        assertNull(viewModel.detailUiState.value.character)
        assertFalse(viewModel.detailUiState.value.isLoading)
        assertEquals(
            "Character not found.",
            viewModel.detailUiState.value.errorMessage
        )
    }

    @Test
    fun createCharacterSuccessfullyCallsRepositoryAndCallback() = runTest {
        val character = createCharacter()
        var callbackCharacter: CharacterEntity? = null

        whenever(
            repository.createCharacter(
                ownerId = "profile-1",
                name = "Aragorn",
                species = null,
                characterClass = "Ranger",
                subclass = null,
                background = null,
                alignment = null,
                description = null,
                backstory = null,
                strength = 15,
                dexterity = 14,
                constitution = 13,
                intelligence = 12,
                wisdom = 16,
                charisma = 10,
                hitDie = 10
            )
        ).thenReturn(character)

        viewModel.createCharacter(
            name = "Aragorn",
            species = null,
            characterClass = "Ranger",
            subclass = null,
            background = null,
            alignment = null,
            description = null,
            backstory = null,
            strength = 15,
            dexterity = 14,
            constitution = 13,
            intelligence = 12,
            wisdom = 16,
            charisma = 10,
            hitDie = 10
        ) {
            callbackCharacter = it
        }

        advanceUntilIdle()

        assertEquals(character, callbackCharacter)
        assertFalse(viewModel.operationUiState.value.isProcessing)
        assertNull(viewModel.operationUiState.value.errorMessage)
    }

    @Test
    fun createCharacterWhenRepositoryFailsShowsError() = runTest {
        whenever(
            repository.createCharacter(
                ownerId = "profile-1",
                name = "Aragorn",
                species = null,
                characterClass = null,
                subclass = null,
                background = null,
                alignment = null,
                description = null,
                backstory = null,
                strength = null,
                dexterity = null,
                constitution = null,
                intelligence = null,
                wisdom = null,
                charisma = null,
                hitDie = 8
            )
        ).thenThrow(IllegalArgumentException("Character name cannot be empty."))

        viewModel.createCharacter(
            name = "Aragorn",
            species = null,
            characterClass = null,
            subclass = null,
            background = null,
            alignment = null,
            description = null,
            backstory = null,
            strength = null,
            dexterity = null,
            constitution = null,
            intelligence = null,
            wisdom = null,
            charisma = null
        ) {}

        advanceUntilIdle()

        assertFalse(viewModel.operationUiState.value.isProcessing)
        assertEquals(
            "Character name cannot be empty.",
            viewModel.operationUiState.value.errorMessage
        )
    }

    @Test
    fun updateCharacterWithDifferentOwnerShowsError() = runTest {
        val character = createCharacter(ownerId = "another-profile")
        var callbackCalled = false

        viewModel.updateCharacter(character) {
            callbackCalled = true
        }

        advanceUntilIdle()

        assertFalse(callbackCalled)
        assertFalse(viewModel.operationUiState.value.isProcessing)
        assertEquals(
            "You can only edit your own characters.",
            viewModel.operationUiState.value.errorMessage
        )
    }

    @Test
    fun deleteCharacterSuccessfullyCallsRepositoryAndCallback() = runTest {
        var callbackCalled = false

        viewModel.deleteCharacter("character-1") {
            callbackCalled = true
        }

        advanceUntilIdle()

        verify(repository).deleteCharacter(
            ownerId = "profile-1",
            characterId = "character-1"
        )

        assertTrue(callbackCalled)
        assertFalse(viewModel.operationUiState.value.isProcessing)
        assertNull(viewModel.operationUiState.value.errorMessage)
    }
}
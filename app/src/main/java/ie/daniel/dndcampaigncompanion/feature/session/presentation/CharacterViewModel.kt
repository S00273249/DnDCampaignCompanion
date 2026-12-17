package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignCharacterSpellEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignInventoryItemEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.CharacterEntity
import ie.daniel.dndcampaigncompanion.data.repository.CampaignCharacterDetailsRepository
import ie.daniel.dndcampaigncompanion.data.repository.CampaignCharacterRepository
import ie.daniel.dndcampaigncompanion.data.repository.CharacterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Holds the information displayed on the in-session Character screen.
 *
 * The character contains the reusable character information, while the assignment
 * contains campaign-specific data such as level, HP, gold and ability scores.
 *
 * Inventory and spells are stored separately and supplied as lists.
 * Compose observes this state and automatically updates the UI when it changes.
 */
data class CharacterUiState(
    val character: CharacterEntity? = null,
    val assignment: CampaignCharacterEntity? = null,
    val inventory: List<CampaignInventoryItemEntity> = emptyList(),
    val spells: List<CampaignCharacterSpellEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val operationMessage: String? = null
)

/**
 * ViewModel for the character information displayed during an active campaign session.
 *
 * Coordinates the repositories responsible for reusable character data,
 * campaign character assignments, inventory and spells.
 *
 * Exposes a StateFlow so the UI can observe changes without directly
 * accessing repositories or managing database operations.
 */
class CharacterViewModel(
    private val characterRepository: CharacterRepository,
    private val campaignCharacterRepository: CampaignCharacterRepository,
    private val characterDetailsRepository: CampaignCharacterDetailsRepository
) : ViewModel() {

    // Mutable state is kept private so only this ViewModel can directly modify it.
    private val _uiState = MutableStateFlow(CharacterUiState())

    // Exposes a read-only StateFlow for the Compose UI to observe.
    val uiState: StateFlow<CharacterUiState> = _uiState.asStateFlow()

    // Stores the coroutine responsible for loading the current character.
    // Cancels the previous character's data collection when the selected profile changes.
    private var characterJob: Job? = null

    /**
     * Loads the character assigned to a specific user in a campaign.
     *
     * The user ID is passed directly from the Active Session profile selector.
     * This avoids relying on the device's globally selected profile.
     */
    fun loadCharacter(campaignId: String, userId: String) {
        // Stop observing the previous character before loading the new one.
        characterJob?.cancel()

        // Runs repository operations inside the ViewModel's coroutine scope.
        // This scope is automatically cancelled when the ViewModel is cleared.
        characterJob = viewModelScope.launch {
            // Reset the screen state while the new character is being retrieved.
            _uiState.value = CharacterUiState(isLoading = true)

            try {
                // Retrieve this user's active character assignment in the campaign.
                // This determines which character belongs to this profile in this campaign.
                val assignment = campaignCharacterRepository.getActiveCharacterForUser(
                    campaignId = campaignId,
                    userId = userId
                )

                // Stop loading if this profile has no character assigned.
                if (assignment == null) {
                    _uiState.value = CharacterUiState(
                        isLoading = false,
                        errorMessage = "No character has been assigned to this profile."
                    )
                    return@launch
                }

                // Retrieve the reusable character information linked to the assignment.
                // The assignment stores the character ID used to find the original character.
                val character = characterRepository.getCharacterById(
                    assignment.characterId
                )

                // Handle a missing character record separately from a missing assignment.
                if (character == null) {
                    _uiState.value = CharacterUiState(
                        assignment = assignment,
                        isLoading = false,
                        errorMessage = "Unable to find the saved character."
                    )
                    return@launch
                }

                // Observe inventory and spells so the screen updates after changes.
                // combine waits for both flows and emits a new state whenever either list changes.
                // The reusable character and initial assignment are included in each emitted state.
                combine(
                    characterDetailsRepository.getInventory(assignment.id),
                    characterDetailsRepository.getSpells(assignment.id)
                ) { inventory, spells ->
                    CharacterUiState(
                        character = character,
                        assignment = assignment,
                        inventory = inventory,
                        spells = spells,
                        isLoading = false
                    )
                }.collect { state ->
                    // Keep the latest assignment values when the inventory or spell lists update.
                    // This prevents a flow emission from replacing a newer saved assignment
                    // with the original assignment loaded at the start.
                    _uiState.value = state.copy(
                        assignment = _uiState.value.assignment ?: assignment,
                        operationMessage = _uiState.value.operationMessage
                    )
                }
            } catch (exception: CancellationException) {
                // Coroutine cancellation is expected when switching profiles or clearing the ViewModel.
                // Rethrowing it allows cancellation to work correctly instead of treating it as an error.
                throw exception
            } catch (exception: Exception) {
                // Converts repository or loading failures into state the UI can display.
                _uiState.value = CharacterUiState(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load character details."
                )
            }
        }
    }

    /**
     * Saves campaign-specific character statistics.
     *
     * The repository handles persistence and recalculates maximum HP
     * based on character level and Constitution.
     */
    fun saveCampaignStats(assignment: CampaignCharacterEntity) {
        // Runs the database update asynchronously.
        viewModelScope.launch {
            try {
                // Validate important values before attempting to save.
                // These checks prevent invalid character statistics from being persisted.
                require(assignment.level >= 1) {
                    "Character level must be at least 1."
                }

                require(assignment.currentHp == null || assignment.currentHp >= 0) {
                    "Current HP cannot be negative."
                }

                require(assignment.gold >= 0) {
                    "Gold cannot be negative."
                }

                // The repository recalculates maximum HP using level and Constitution.
                campaignCharacterRepository.updateCampaignCharacter(assignment)

                // Retrieve the saved assignment so the UI receives the calculated maximum HP.
                // The database version is used rather than assuming the submitted values
                // contain every calculated or updated field.
                val updatedAssignment = campaignCharacterRepository.getActiveCharacterForUser(
                    campaignId = assignment.campaignId,
                    userId = assignment.userId
                ) ?: throw IllegalStateException(
                    "Unable to retrieve the updated character assignment."
                )

                // Replace the assignment in the UI state with the saved version.
                // copy() preserves the current character, inventory and spell lists.
                _uiState.value = _uiState.value.copy(
                    assignment = updatedAssignment,
                    operationMessage = "Character details saved."
                )
            } catch (exception: CancellationException) {
                // Rethrow cancellation so the coroutine lifecycle remains correct.
                throw exception
            } catch (exception: Exception) {
                // Stores a failure message without discarding the currently displayed character.
                _uiState.value = _uiState.value.copy(
                    operationMessage = exception.message
                        ?: "Unable to save character details."
                )
            }
        }
    }

    /**
     * Adds an inventory item to this campaign character.
     *
     * Uses the currently loaded assignment ID to associate the item
     * with the correct character in the campaign.
     */
    fun addInventoryItem(
        name: String,
        type: String,
        quantity: Int,
        value: Int?
    ) {
        // Return immediately if no character assignment has been loaded.
        // Inventory items require a campaign character ID for their relationship.
        val assignmentId = _uiState.value.assignment?.id ?: return

        viewModelScope.launch {
            try {
                // Delegates creation and persistence to the repository.
                characterDetailsRepository.addInventoryItem(
                    campaignCharacterId = assignmentId,
                    name = name,
                    type = type,
                    quantity = quantity,
                    value = value
                )

                // Clears any previous operation error or status message after success.
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Keeps the error available for the UI to display.
                showOperationMessage(exception.message ?: "Unable to add inventory item.")
            }
        }
    }

    /**
     * Updates an existing inventory item.
     *
     * The entity contains its existing database ID and campaign character relationship.
     */
    fun updateInventoryItem(item: CampaignInventoryItemEntity) {
        viewModelScope.launch {
            try {
                // Passes the updated entity to the repository for persistence.
                characterDetailsRepository.updateInventoryItem(item)

                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to update inventory item.")
            }
        }
    }

    /**
     * Deletes an inventory item from the campaign character's inventory.
     */
    fun deleteInventoryItem(item: CampaignInventoryItemEntity) {
        viewModelScope.launch {
            try {
                // Delegates deletion to the repository.
                characterDetailsRepository.deleteInventoryItem(item)

                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to delete inventory item.")
            }
        }
    }

    /**
     * Adds a spell to this campaign character.
     *
     * The spell is associated with the currently loaded campaign character assignment.
     */
    fun addSpell(name: String, description: String?) {
        // Prevents creating a spell without a valid campaign character relationship.
        val assignmentId = _uiState.value.assignment?.id ?: return

        viewModelScope.launch {
            try {
                // Creates and persists the spell through the repository.
                characterDetailsRepository.addSpell(
                    campaignCharacterId = assignmentId,
                    name = name,
                    description = description
                )

                // The observed spell flow will emit the updated list.
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to add spell.")
            }
        }
    }

    /**
     * Updates an existing spell.
     *
     * The supplied entity retains its database ID and campaign character relationship.
     */
    fun updateSpell(spell: CampaignCharacterSpellEntity) {
        viewModelScope.launch {
            try {
                // Delegates the update to the repository.
                characterDetailsRepository.updateSpell(spell)

                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to update spell.")
            }
        }
    }

    /**
     * Deletes a spell from the campaign character.
     */
    fun deleteSpell(spell: CampaignCharacterSpellEntity) {
        viewModelScope.launch {
            try {
                // Delegates deletion to the repository.
                characterDetailsRepository.deleteSpell(spell)

                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to delete spell.")
            }
        }
    }

    // Clears the message associated with the most recent inventory, spell or stats operation.
    // This is useful after a successful operation so an old error is no longer displayed.
    private fun clearOperationMessage() {
        _uiState.value = _uiState.value.copy(operationMessage = null)
    }

    // Updates the UI state with an operation error or status message.
    // copy() preserves the currently loaded character and its associated data.
    private fun showOperationMessage(message: String) {
        _uiState.value = _uiState.value.copy(operationMessage = message)
    }
}
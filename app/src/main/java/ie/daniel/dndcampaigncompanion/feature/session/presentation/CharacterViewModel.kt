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

// Holds the information displayed on the in-session Character screen.
data class CharacterUiState(
    val character: CharacterEntity? = null,
    val assignment: CampaignCharacterEntity? = null,
    val inventory: List<CampaignInventoryItemEntity> = emptyList(),
    val spells: List<CampaignCharacterSpellEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val operationMessage: String? = null
)

class CharacterViewModel(
    private val characterRepository: CharacterRepository,
    private val campaignCharacterRepository: CampaignCharacterRepository,
    private val characterDetailsRepository: CampaignCharacterDetailsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterUiState())
    val uiState: StateFlow<CharacterUiState> = _uiState.asStateFlow()

    // Cancels the previous character's data collection when the selected profile changes.
    private var characterJob: Job? = null

    /**
     * Loads the character assigned to a specific user in a campaign.
     *
     * The user ID is passed directly from the Active Session profile selector.
     * This avoids relying on the device's globally selected profile.
     */
    fun loadCharacter(campaignId: String, userId: String) {
        characterJob?.cancel()

        characterJob = viewModelScope.launch {
            _uiState.value = CharacterUiState(isLoading = true)

            try {
                // Retrieve this user's active character assignment in the campaign.
                val assignment = campaignCharacterRepository.getActiveCharacterForUser(
                    campaignId = campaignId,
                    userId = userId
                )

                if (assignment == null) {
                    _uiState.value = CharacterUiState(
                        isLoading = false,
                        errorMessage = "No character has been assigned to this profile."
                    )
                    return@launch
                }

                // Retrieve the reusable character information linked to the assignment.
                val character = characterRepository.getCharacterById(
                    assignment.characterId
                )

                if (character == null) {
                    _uiState.value = CharacterUiState(
                        assignment = assignment,
                        isLoading = false,
                        errorMessage = "Unable to find the saved character."
                    )
                    return@launch
                }

                // Observe inventory and spells so the screen updates after changes.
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
                    // Keep the latest assignment values when the lists update.
                    _uiState.value = state.copy(
                        assignment = _uiState.value.assignment ?: assignment,
                        operationMessage = _uiState.value.operationMessage
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = CharacterUiState(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load character details."
                )
            }
        }
    }

    // Saves campaign-specific character statistics.
    fun saveCampaignStats(assignment: CampaignCharacterEntity) {
        viewModelScope.launch {
            try {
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
                val updatedAssignment = campaignCharacterRepository.getActiveCharacterForUser(
                    campaignId = assignment.campaignId,
                    userId = assignment.userId
                ) ?: throw IllegalStateException(
                    "Unable to retrieve the updated character assignment."
                )

                _uiState.value = _uiState.value.copy(
                    assignment = updatedAssignment,
                    operationMessage = "Character details saved."
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    operationMessage = exception.message
                        ?: "Unable to save character details."
                )
            }
        }
    }

    // Adds an inventory item to this campaign character.
    fun addInventoryItem(
        name: String,
        type: String,
        quantity: Int,
        value: Int?
    ) {
        val assignmentId = _uiState.value.assignment?.id ?: return

        viewModelScope.launch {
            try {
                characterDetailsRepository.addInventoryItem(
                    campaignCharacterId = assignmentId,
                    name = name,
                    type = type,
                    quantity = quantity,
                    value = value
                )
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to add inventory item.")
            }
        }
    }

    // Updates an existing inventory item.
    fun updateInventoryItem(item: CampaignInventoryItemEntity) {
        viewModelScope.launch {
            try {
                characterDetailsRepository.updateInventoryItem(item)
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to update inventory item.")
            }
        }
    }

    // Deletes an inventory item.
    fun deleteInventoryItem(item: CampaignInventoryItemEntity) {
        viewModelScope.launch {
            try {
                characterDetailsRepository.deleteInventoryItem(item)
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to delete inventory item.")
            }
        }
    }

    // Adds a spell to this campaign character.
    fun addSpell(name: String, description: String?) {
        val assignmentId = _uiState.value.assignment?.id ?: return

        viewModelScope.launch {
            try {
                characterDetailsRepository.addSpell(
                    campaignCharacterId = assignmentId,
                    name = name,
                    description = description
                )
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to add spell.")
            }
        }
    }

    // Updates an existing spell.
    fun updateSpell(spell: CampaignCharacterSpellEntity) {
        viewModelScope.launch {
            try {
                characterDetailsRepository.updateSpell(spell)
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to update spell.")
            }
        }
    }

    // Deletes a spell.
    fun deleteSpell(spell: CampaignCharacterSpellEntity) {
        viewModelScope.launch {
            try {
                characterDetailsRepository.deleteSpell(spell)
                clearOperationMessage()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showOperationMessage(exception.message ?: "Unable to delete spell.")
            }
        }
    }

    private fun clearOperationMessage() {
        _uiState.value = _uiState.value.copy(operationMessage = null)
    }

    private fun showOperationMessage(message: String) {
        _uiState.value = _uiState.value.copy(operationMessage = message)
    }
}

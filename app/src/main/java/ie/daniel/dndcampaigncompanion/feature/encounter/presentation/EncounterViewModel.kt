package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterEntity
import ie.daniel.dndcampaigncompanion.data.repository.EncounterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EncounterUiState(
    val encounters: List<EncounterEntity> = emptyList(),
    val activeEncounter: EncounterEntity? = null,
    val combatants: List<EncounterCombatantEntity> = emptyList(),
    val selectedCombatantId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val campaignId: String? = null,
    val sessionId: String? = null,
    val dmUserId: String? = null
)

/**
 * Manages the state and actions of the DM Encounter Tracker.
 *
 * The ViewModel communicates with EncounterRepository to create encounters,
 * manage combatants and control turn progression.
 */
class EncounterViewModel(
    private val encounterRepository: EncounterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EncounterUiState())
    val uiState: StateFlow<EncounterUiState> = _uiState.asStateFlow()

    // Jobs allow previous session and encounter observations to be cancelled.
    private var encountersJob: Job? = null
    private var encounterJob: Job? = null
    private var combatantsJob: Job? = null

    /**
     * Loads the encounters belonging to the selected session.
     *
     * The active encounter is also retrieved so the DM can continue
     * an encounter that was already started.
     */
    fun loadSession(
        campaignId: String,
        sessionId: String,
        dmUserId: String
    ) {

        if (
            campaignId.isBlank() ||
            sessionId.isBlank() ||
            dmUserId.isBlank()
        ) {
            _uiState.value = EncounterUiState(
                errorMessage = "A campaign, session and profile must be selected."
            )
            return
        }

        // Avoid restarting the observations when the same session is already loaded.
        if (
            _uiState.value.campaignId == campaignId &&
            _uiState.value.sessionId == sessionId &&
            _uiState.value.dmUserId == dmUserId &&
            encountersJob?.isActive == true
        ) {
            return
        }

        encountersJob?.cancel()
        encounterJob?.cancel()
        combatantsJob?.cancel()

        _uiState.value = EncounterUiState(
            isLoading = true,
            campaignId = campaignId,
            sessionId = sessionId,
            dmUserId = dmUserId
        )

        // Observes all encounters belonging to the selected session.
        encountersJob = viewModelScope.launch {
            try {
                encounterRepository.getSessionEncounters(sessionId).collect { encounters ->
                    _uiState.value = _uiState.value.copy(
                        encounters = encounters,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load encounters."
                )
            }
        }

        // Retrieves an existing active encounter for this session.
        viewModelScope.launch {
            try {
                val activeEncounter =
                    encounterRepository.getActiveEncounter(sessionId)

                if (_uiState.value.sessionId == sessionId) {
                    if (activeEncounter != null) {
                        observeEncounter(activeEncounter.id)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            activeEncounter = null,
                            combatants = emptyList(),
                            selectedCombatantId = null,
                            isLoading = false
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to retrieve the active encounter."
                )
            }
        }
    }

    /**
     * Creates a new encounter for the currently selected session.
     */
    fun createEncounter(
        name: String,
        addPlayerCharacters: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {

        val currentState = _uiState.value
        val campaignId = currentState.campaignId
        val sessionId = currentState.sessionId
        val dmUserId = currentState.dmUserId

        if (
            campaignId.isNullOrBlank() ||
            sessionId.isNullOrBlank() ||
            dmUserId.isNullOrBlank()
        ) {
            setError("A campaign, session and profile must be selected.")
            return
        }

        if (name.isBlank()) {
            setError("Enter a name for the encounter.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                val encounter = encounterRepository.createEncounter(
                    campaignId = campaignId,
                    sessionId = sessionId,
                    dmUserId = dmUserId,
                    name = name,
                    addPlayerCharacters = addPlayerCharacters
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                // Starts observing the newly created encounter.
                observeEncounter(encounter.id)

                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to create the encounter."
                )
            }
        }
    }

    /**
     * Starts observing an encounter and its combatants.
     */
    fun observeEncounter(encounterId: String) {

        encounterJob?.cancel()
        combatantsJob?.cancel()

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            selectedCombatantId = null
        )

        // Observes changes to the encounter, including its current round and turn.
        encounterJob = viewModelScope.launch {
            try {
                encounterRepository.observeEncounter(encounterId).collect { encounter ->
                    _uiState.value = _uiState.value.copy(
                        activeEncounter = encounter,
                        isLoading = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to observe the encounter."
                )
            }
        }

        // Observes combatants and receives updates to their HP and initiative.
        combatantsJob = viewModelScope.launch {
            try {
                encounterRepository.getEncounterCombatants(encounterId)
                    .collect { combatants ->

                        val selectedId = _uiState.value.selectedCombatantId

                        // Keeps the selected combatant if it still exists.
                        // Otherwise, the first combatant becomes selected.
                        val updatedSelection = if (
                            combatants.any { it.id == selectedId }
                        ) {
                            selectedId
                        } else {
                            combatants.firstOrNull()?.id
                        }

                        _uiState.value = _uiState.value.copy(
                            combatants = combatants,
                            selectedCombatantId = updatedSelection,
                            isLoading = false
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load encounter combatants."
                )
            }
        }
    }

    /**
     * Selects a player or enemy in the encounter.
     */
    fun selectCombatant(combatantId: String) {
        if (_uiState.value.combatants.none { it.id == combatantId }) {
            return
        }

        _uiState.value = _uiState.value.copy(
            selectedCombatantId = combatantId
        )
    }

    /**
     * Adds a manually entered enemy to the active encounter.
     */
    fun addEnemy(
        name: String,
        currentHp: Int,
        maxHp: Int,
        strength: Int,
        dexterity: Int,
        constitution: Int,
        intelligence: Int,
        wisdom: Int,
        charisma: Int,
        onSuccess: () -> Unit = {}
    ) {

        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                val enemy = encounterRepository.addEnemy(
                    encounterId = encounterId,
                    name = name,
                    currentHp = currentHp,
                    maxHp = maxHp,
                    strength = strength,
                    dexterity = dexterity,
                    constitution = constitution,
                    intelligence = intelligence,
                    wisdom = wisdom,
                    charisma = charisma
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    selectedCombatantId = enemy.id,
                    errorMessage = null
                )

                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to add the enemy."
                )
            }
        }
    }

    /**
     * Rolls initiative for every combatant in the active encounter.
     */
    fun rollAllInitiative() {
        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        performAction {
            encounterRepository.rollAllInitiative(encounterId)
        }
    }

    /**
     * Updates a combatant's initiative score.
     */
    fun updateInitiative(
        combatantId: String,
        initiative: Int
    ) {

        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        performAction {
            encounterRepository.updateInitiative(
                encounterId = encounterId,
                combatantId = combatantId,
                initiative = initiative
            )
        }
    }

    /**
     * Updates a combatant's current hit points.
     */
    fun updateHitPoints(
        combatantId: String,
        currentHp: Int
    ) {

        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        performAction {
            encounterRepository.updateHitPoints(
                encounterId = encounterId,
                combatantId = combatantId,
                currentHp = currentHp
            )
        }
    }

    /**
     * Advances to the next combatant's turn.
     */
    fun advanceTurn() {

        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        performAction {
            encounterRepository.advanceTurn(encounterId)
        }
    }

    /**
     * Ends the active encounter.
     */
    fun endEncounter(
        onSuccess: () -> Unit = {}
    ) {

        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                encounterRepository.endEncounter(encounterId)

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to end the encounter."
                )
            }
        }
    }

    /**
     * Runs a repository operation and updates the saving and error states.
     */
    private fun performAction(
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                action()

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to complete the encounter operation."
                )
            }
        }
    }

    /**
     * Clears an error displayed by the Encounter Tracker.
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }

    // Updates the UI state with an error message.
    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            errorMessage = message
        )
    }
}

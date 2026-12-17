package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterEntity
import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository
import ie.daniel.dndcampaigncompanion.data.repository.EncounterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Holds all data and UI status required by the Encounter Tracker screen.
 *
 * The ViewModel exposes this state as a StateFlow so the UI can observe
 * changes and automatically recompose when encounter data is updated.
 *
 * Default values represent an empty encounter tracker, with no active
 * encounter, participants, history or ongoing operations.
 */
data class EncounterUiState(
    val encounters: List<EncounterEntity> = emptyList(),
    val activeEncounter: EncounterEntity? = null,
    val combatants: List<EncounterCombatantEntity> = emptyList(),
    val selectedCombatantId: String? = null,
    val encounterRollHistory: List<DiceRollEntity> = emptyList(),
    val historicalEncounter: EncounterEntity? = null,
    val historicalCombatants: List<EncounterCombatantEntity> = emptyList(),
    val historicalRollHistory: List<DiceRollEntity> = emptyList(),
    val isLoadingHistoricalEncounter: Boolean = false,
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
 *
 * It also observes encounter dice rolls through DiceRollRepository.
 *
 * The repositories handle data access, while this ViewModel coordinates
 * operations and exposes the resulting state to the Compose UI.
 */
class EncounterViewModel(
    private val encounterRepository: EncounterRepository,
    private val diceRollRepository: DiceRollRepository
) : ViewModel() {

    // Mutable state is kept private so the UI cannot directly modify it.
    // The ViewModel updates this value whenever data or UI status changes.
    private val _uiState = MutableStateFlow(EncounterUiState())

    // Expose the state as a read-only StateFlow for UI observation.
    // asStateFlow() prevents external code from accessing the mutable flow.
    val uiState: StateFlow<EncounterUiState> = _uiState.asStateFlow()

    // Jobs allow individual Flow observations to be cancelled when
    // switching sessions or encounters, preventing obsolete observations
    // from continuing to update the current screen.
    private var encountersJob: Job? = null
    private var encounterJob: Job? = null
    private var combatantsJob: Job? = null
    private var encounterHistoryJob: Job? = null

    // Separate jobs are used for viewing completed encounters.
    // Historical data is observed independently from the active encounter.
    private var historicalCombatantsJob: Job? = null
    private var historicalRollHistoryJob: Job? = null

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

        // Validate the required identifiers before attempting data access.
        // Without them, the ViewModel cannot determine which session
        // or DM's encounter data should be loaded.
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
        // This prevents unnecessary cancellation and reloading when the screen
        // calls loadSession again with the same identifiers.
        if (
            _uiState.value.campaignId == campaignId &&
            _uiState.value.sessionId == sessionId &&
            _uiState.value.dmUserId == dmUserId &&
            encountersJob?.isActive == true
        ) {
            return
        }

        // Cancel all observations belonging to the previously loaded session.
        // Each job may be collecting a Flow from the database.
        encountersJob?.cancel()
        encounterJob?.cancel()
        combatantsJob?.cancel()
        encounterHistoryJob?.cancel()
        historicalCombatantsJob?.cancel()
        historicalRollHistoryJob?.cancel()

        // Reset the state for the newly selected session.
        // The identifiers are retained so later operations know the context.
        _uiState.value = EncounterUiState(
            isLoading = true,
            campaignId = campaignId,
            sessionId = sessionId,
            dmUserId = dmUserId
        )

        // Observes all encounters belonging to the selected session.
        // Room-backed Flows can emit updated data whenever the database changes.
        encountersJob = viewModelScope.launch {
            try {
                encounterRepository.getSessionEncounters(sessionId).collect { encounters ->
                    // copy() updates only the supplied properties while
                    // preserving the other values in the current UI state.
                    _uiState.value = _uiState.value.copy(
                        encounters = encounters,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                // Cancellation is expected when changing sessions or leaving
                // the screen, so it must be propagated rather than treated as an error.
                throw exception
            } catch (exception: Exception) {
                // Report data loading errors through the state observed by the UI.
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load encounters."
                )
            }
        }

        // Retrieves an existing active encounter for this session.
        // This is a separate coroutine because the session list and active
        // encounter are retrieved through different repository operations.
        viewModelScope.launch {
            try {
                val activeEncounter =
                    encounterRepository.getActiveEncounter(sessionId)

                // Only apply the result if this session is still selected.
                // This prevents an older request from updating the state
                // after the user has switched to a different session.
                if (_uiState.value.sessionId == sessionId) {
                    if (activeEncounter != null) {
                        // Start observing the existing encounter, its
                        // participants and its dice history.
                        observeEncounter(activeEncounter.id)
                    } else {
                        // No active encounter exists, so clear the active
                        // encounter data while keeping the session loaded.
                        _uiState.value = _uiState.value.copy(
                            activeEncounter = null,
                            combatants = emptyList(),
                            selectedCombatantId = null,
                            encounterRollHistory = emptyList(),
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
     * Opens a completed encounter and observes its saved participants and roll history.
     */
    fun openPreviousEncounter(encounter: EncounterEntity) {

        // Only completed encounters can be opened in historical view.
        // Active encounters must continue to use the live tracker.
        if (encounter.isActive) {
            setError("An active encounter cannot be opened as historical data.")
            return
        }

        // Stops observing any previously selected historical encounter.
        // This prevents its data from being mixed with the newly selected one.
        historicalCombatantsJob?.cancel()
        historicalRollHistoryJob?.cancel()

        // Set the selected historical encounter and clear its previous data.
        // The loading flag tells the UI that its saved details are being retrieved.
        _uiState.value = _uiState.value.copy(
            historicalEncounter = encounter,
            historicalCombatants = emptyList(),
            historicalRollHistory = emptyList(),
            isLoadingHistoricalEncounter = true,
            errorMessage = null
        )

        // Observes the participants saved for this encounter.
        // The Flow allows the UI to receive any database updates automatically.
        historicalCombatantsJob = viewModelScope.launch {
            try {
                encounterRepository.getEncounterCombatants(encounter.id)
                    .collect { combatants ->
                        _uiState.value = _uiState.value.copy(
                            historicalCombatants = combatants,
                            isLoadingHistoricalEncounter = false
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingHistoricalEncounter = false,
                    errorMessage = exception.message
                        ?: "Unable to load historical encounter participants."
                )
            }
        }

        // Observes all dice rolls saved for this completed encounter.
        // This runs independently from participant loading.
        historicalRollHistoryJob = viewModelScope.launch {
            try {
                diceRollRepository.getEncounterDiceRolls(encounter.id)
                    .collect { history ->
                        _uiState.value = _uiState.value.copy(
                            historicalRollHistory = history,
                            isLoadingHistoricalEncounter = false
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingHistoricalEncounter = false,
                    errorMessage = exception.message
                        ?: "Unable to load historical encounter roll history."
                )
            }
        }
    }

    /**
     * Closes the historical encounter view and clears its displayed data.
     */
    fun closeHistoricalEncounter() {
        // Stop collecting historical data once the user leaves this view.
        historicalCombatantsJob?.cancel()
        historicalCombatantsJob = null

        historicalRollHistoryJob?.cancel()
        historicalRollHistoryJob = null

        // Clear the selected historical encounter and its associated data.
        // The normal active encounter state is left intact.
        _uiState.value = _uiState.value.copy(
            historicalEncounter = null,
            historicalCombatants = emptyList(),
            historicalRollHistory = emptyList(),
            isLoadingHistoricalEncounter = false,
            errorMessage = null
        )
    }

    /**
     * Creates a new encounter for the currently selected session.
     */
    fun createEncounter(
        name: String,
        addPlayerCharacters: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {

        // Retrieve the current session context from the UI state.
        // This avoids requiring the screen to pass these identifiers
        // every time an encounter operation is performed.
        val currentState = _uiState.value
        val campaignId = currentState.campaignId
        val sessionId = currentState.sessionId
        val dmUserId = currentState.dmUserId

        // An encounter must belong to a valid campaign, session and DM profile.
        if (
            campaignId.isNullOrBlank() ||
            sessionId.isNullOrBlank() ||
            dmUserId.isNullOrBlank()
        ) {
            setError("A campaign, session and profile must be selected.")
            return
        }

        // Prevent creation of an encounter without a meaningful name.
        if (name.isBlank()) {
            setError("Enter a name for the encounter.")
            return
        }

        // Repository operations are suspend functions, so they run
        // inside a coroutine rather than blocking the UI thread.
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                // Create the encounter and optionally include campaign
                // player characters through the repository.
                val encounter = encounterRepository.createEncounter(
                    campaignId = campaignId,
                    sessionId = sessionId,
                    dmUserId = dmUserId,
                    name = name,
                    addPlayerCharacters = addPlayerCharacters
                )

                // Creation has completed, so stop showing the saving state.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                // Start observing the newly created encounter so its
                // details, participants and history appear in the tracker.
                observeEncounter(encounter.id)

                // Notify the UI that creation succeeded.
                // The screen uses this callback to close its creation dialog.
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Keep the dialog available for correction or retry
                // and display the operation failure in the screen state.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to create the encounter."
                )
            }
        }
    }

    /**
     * Starts observing an encounter, its combatants and its dice history.
     */
    fun observeEncounter(encounterId: String) {

        // Cancel observations from any previously selected active encounter.
        encounterJob?.cancel()
        combatantsJob?.cancel()
        encounterHistoryJob?.cancel()

        // Reset encounter-specific UI values before loading the new data.
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            selectedCombatantId = null,
            encounterRollHistory = emptyList()
        )

        // Observes changes to the encounter, including its current round and turn.
        // Each new Flow value updates the active encounter in the UI state.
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

                        // Read the currently selected combatant.
                        val selectedId = _uiState.value.selectedCombatantId

                        // Keeps the selected combatant if it still exists.
                        // Otherwise, the first combatant becomes selected.
                        // This handles changes to the combatant list, such as
                        // adding or removing participants.
                        val updatedSelection = if (
                            combatants.any { it.id == selectedId }
                        ) {
                            selectedId
                        } else {
                            combatants.firstOrNull()?.id
                        }

                        // Update the participant list and maintain a valid selection.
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

        // Observes every dice roll saved for this encounter.
        // The results automatically update whenever a new roll is saved.
        encounterHistoryJob = viewModelScope.launch {
            try {
                diceRollRepository.getEncounterDiceRolls(encounterId)
                    .collect { history ->
                        _uiState.value = _uiState.value.copy(
                            encounterRollHistory = history
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = exception.message
                        ?: "Unable to load encounter roll history."
                )
            }
        }
    }

    /**
     * Selects a player or enemy in the encounter.
     */
    fun selectCombatant(combatantId: String) {
        // Only allow selection of a combatant that exists in the current list.
        // This prevents the UI state from storing an invalid combatant ID.
        if (_uiState.value.combatants.none { it.id == combatantId }) {
            return
        }

        // Update the selected ID without changing the rest of the encounter state.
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

        // The enemy must be attached to an existing active encounter.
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
                // Delegate enemy creation and persistence to the repository.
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

                // The enemy has been created successfully.
                // Select it so subsequent encounter actions can target it.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    selectedCombatantId = enemy.id,
                    errorMessage = null
                )

                // Notify the UI that the enemy creation operation succeeded.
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
        // Initiative can only be rolled for an existing active encounter.
        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        // Use the shared operation handler for saving state and error handling.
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

        // Retrieve the encounter ID so the repository knows
        // which encounter contains the combatant.
        val encounterId = _uiState.value.activeEncounter?.id

        if (encounterId.isNullOrBlank()) {
            setError("There is no active encounter.")
            return
        }

        // Delegate the update to the repository.
        // The combatant Flow will emit the updated initiative value.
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

        // Persist the new HP value through the repository.
        // Observed combatant data updates the displayed card afterward.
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

        // The repository handles initiative progression and round changes.
        // Its encounter Flow updates the current turn displayed by the UI.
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

        // Only an active encounter can be ended.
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
                // Marks the encounter as completed in the database.
                encounterRepository.endEncounter(encounterId)

                // Stop observing the completed encounter and its combatants.
                // The session-level encounter list remains observed so the
                // completed encounter can still appear in previous encounters.
                encounterJob?.cancel()
                encounterJob = null

                combatantsJob?.cancel()
                combatantsJob = null

                encounterHistoryJob?.cancel()
                encounterHistoryJob = null

                // Clear the active encounter data so the tracker returns
                // to its no-active-encounter state.
                _uiState.value = _uiState.value.copy(
                    activeEncounter = null,
                    combatants = emptyList(),
                    selectedCombatantId = null,
                    encounterRollHistory = emptyList(),
                    isSaving = false,
                    errorMessage = null
                )

                // Notify the UI that the encounter has ended successfully.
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
     *
     * This helper avoids repeating the same coroutine, loading state
     * and exception handling logic for simple encounter operations.
     */
    private fun performAction(
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            // Disable actions in the UI while the operation is running
            // and remove any previous error message.
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                // Execute the repository operation supplied by the caller.
                // The suspend function allows database work without
                // blocking the main thread.
                action()

                // Reset the saving state after successful completion.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )
            } catch (exception: CancellationException) {
                // Preserve coroutine cancellation rather than converting
                // it into a normal operation failure.
                throw exception
            } catch (exception: Exception) {
                // Report failures through the shared UI state.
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
        // Remove the current error while preserving the rest of the state.
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }

    // Updates the UI state with an error message.
    // Used for validation failures that occur before a repository operation.
    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            errorMessage = message
        )
    }
}
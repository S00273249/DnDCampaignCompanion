package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.converter.DiceRollJsonSerializer
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceRoller
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceSelection
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceType
import ie.daniel.dndcampaigncompanion.feature.dice.domain.EncounterDiceContext
import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollConfiguration
import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Represents the different stages of the Dice Roller screen.
 *
 * The UI uses this value to determine which content to display
 * and which user interactions are currently available.
 */
enum class DiceRollStage {
    SELECTION,       // The user is configuring which dice to roll.
    AWAITING_SHAKE,  // The configuration is confirmed and the user can trigger the roll.
    ROLLING,         // The dice animation is playing.
    RESULTS          // The animation is complete and the final result is displayed.
}

/**
 * Holds all the state required to display and operate the Dice Roller screen.
 *
 * The ViewModel updates this data class through StateFlow, allowing Compose
 * to react automatically whenever the state changes.
 *
 * Default values provide an initial state when the screen is first opened.
 */
data class DiceRollUiState(
    val diceQuantities: Map<DiceType, Int> = emptyMap(),
    val modifier: Int = 0,
    val stage: DiceRollStage = DiceRollStage.SELECTION,
    val pendingResult: RollResult? = null,
    val latestResult: RollResult? = null,
    val rollHistory: List<RollResult> = emptyList(),

    // Stores encounter information when the Dice Roller is opened from combat.
    // Remains null when the player uses the normal Dice Roller.
    val encounterContext: EncounterDiceContext? = null,

    // Stores the encounter rolls retrieved from the Room database.
    // This is separate from the user's personal roll history.
    val encounterHistory: List<DiceRollEntity> = emptyList(),

    // Stores any error that occurs while saving an encounter roll.
    val saveError: String? = null
) {
    // Calculates the total number of dice currently selected across all dice types.
    // This is derived from the map, so it does not need to be stored separately.
    val totalDice: Int
        get() = diceQuantities.values.sum()

    // A roll is only allowed when at least one die has been selected.
    // This value can be used by the UI to enable or disable the roll button.
    val canRoll: Boolean
        get() = totalDice > 0
}

/**
 * Manages the Dice Roller configuration, rolling process, animation state
 * transitions and personal or encounter roll history.
 *
 * The ViewModel keeps the screen's state separate from the Compose UI
 * and delegates the actual dice calculations and database operations
 * to the domain and repository layers.
 */
class DiceRollViewModel(
    private val diceRollRepository: DiceRollRepository,
    private val diceRoller: DiceRoller = DiceRoller()
) : ViewModel() {

    // Mutable StateFlow is kept private so state changes are controlled by the ViewModel.
    // The UI receives a read-only StateFlow and observes updates through collectAsState().
    private val _uiState = MutableStateFlow(DiceRollUiState())
    val uiState: StateFlow<DiceRollUiState> = _uiState.asStateFlow()

    // Tracks the active database history observer.
    // Keeping its Job allows the previous observer to be cancelled when the context changes.
    private var encounterHistoryJob: Job? = null

    /**
     * Observes the saved encounter rolls belonging to the selected combatant.
     *
     * The repository returns a Flow, so the history can update automatically
     * when new rolls are inserted into the database.
     */
    private fun observeEncounterHistory(context: EncounterDiceContext) {
        // Cancel the previous observer so it does not continue collecting
        // history for a different encounter or combatant.
        encounterHistoryJob?.cancel()

        // Launch the database observation in the ViewModel's coroutine scope.
        // This coroutine is automatically cancelled when the ViewModel is cleared.
        encounterHistoryJob = viewModelScope.launch {
            diceRollRepository.getCombatantEncounterDiceRolls(
                encounterId = context.encounterId,
                combatantId = context.combatantId
            ).collect { history ->
                // Update the UI state whenever the repository emits new history.
                _uiState.update { currentState ->
                    // Only update the history if this combatant is still selected.
                    // This prevents an old observer from overwriting the current screen's data.
                    val activeContext = currentState.encounterContext

                    if (
                        activeContext?.encounterId == context.encounterId &&
                        activeContext.combatantId == context.combatantId
                    ) {
                        currentState.copy(
                            encounterHistory = history
                        )
                    } else {
                        // Return the existing state unchanged if the context no longer matches.
                        currentState
                    }
                }
            }
        }
    }

    /**
     * Sets the encounter information when the Dice Roller is opened
     * for a particular combatant.
     *
     * This switches the roller into encounter mode and prepares it
     * to load the selected combatant's saved roll history.
     */
    fun setEncounterContext(context: EncounterDiceContext) {
        // copy() creates a new state while preserving values not explicitly changed.
        _uiState.update { currentState ->
            currentState.copy(
                encounterContext = context,
                // Loads the combatant's ability modifier into the editable modifier field.
                modifier = context.abilityModifier,
                stage = DiceRollStage.SELECTION,
                pendingResult = null,
                latestResult = null,
                encounterHistory = emptyList(),
                saveError = null
            )
        }

        // Starts observing the selected combatant's saved encounter rolls.
        observeEncounterHistory(context)
    }

    /**
     * Clears the encounter information when leaving encounter dice rolling.
     *
     * This returns the Dice Roller to its normal personal-roll mode.
     */
    fun clearEncounterContext() {
        // Stop collecting encounter history when leaving encounter mode.
        encounterHistoryJob?.cancel()
        encounterHistoryJob = null

        // Remove encounter-specific state and return to the initial selection stage.
        _uiState.update { currentState ->
            currentState.copy(
                encounterContext = null,
                stage = DiceRollStage.SELECTION,
                pendingResult = null,
                latestResult = null,
                encounterHistory = emptyList(),
                saveError = null
            )
        }
    }

    /**
     * Updates the quantity selected for a particular dice type.
     *
     * A quantity of zero removes that dice type from the selection map.
     */
    fun updateDiceQuantity(
        diceType: DiceType,
        quantity: Int
    ) {
        // Prevent invalid negative quantities from entering the UI state.
        require(quantity >= 0) {
            "Dice quantity cannot be negative."
        }

        _uiState.update { currentState ->
            // Create a mutable copy because the existing state map is treated as immutable.
            val updatedQuantities =
                currentState.diceQuantities.toMutableMap()

            if (quantity == 0) {
                // Remove dice types with a quantity of zero to keep the selection map concise.
                updatedQuantities.remove(diceType)
            } else {
                // Store the new quantity for this dice type.
                updatedQuantities[diceType] = quantity
            }

            // Publish a new state containing the updated selection.
            currentState.copy(
                diceQuantities = updatedQuantities
            )
        }
    }

    /**
     * Updates the modifier applied to the dice roll.
     *
     * In encounter mode this initially contains the combatant's ability modifier,
     * but the user can change it before rolling.
     */
    fun updateModifier(modifier: Int) {
        _uiState.update { currentState ->
            currentState.copy(modifier = modifier)
        }
    }

    /**
     * Confirms the current dice configuration and moves to the roll-ready stage.
     *
     * The transition only occurs if the user is still on the selection screen
     * and has at least one die selected.
     */
    fun confirmSelection() {
        _uiState.update { currentState ->
            if (
                currentState.stage == DiceRollStage.SELECTION &&
                currentState.canRoll
            ) {
                currentState.copy(
                    stage = DiceRollStage.AWAITING_SHAKE,
                    pendingResult = null,
                    saveError = null
                )
            } else {
                // Leave the state unchanged if the selection cannot be confirmed.
                currentState
            }
        }
    }

    /**
     * Starts a dice roll after the shake gesture or manual roll button is triggered.
     *
     * The roll is calculated immediately, but the result is held as pending
     * until the UI finishes playing the dice animation.
     */
    fun onShakeDetected() {
        // Read the current state to validate the roll and build its configuration.
        val currentState = _uiState.value

        // Ignore shake events outside the stage where a roll is expected.
        if (currentState.stage != DiceRollStage.AWAITING_SHAKE) {
            return
        }

        // Prevent a roll if the configuration contains no dice.
        if (!currentState.canRoll) {
            return
        }

        // Uses the modifier currently displayed in the Dice Roller.
        // This already includes the combatant's ability modifier unless the player changes it.
        val configuration = RollConfiguration(
            // Convert the selected dice map into the DiceSelection objects
            // expected by the domain-level DiceRoller.
            diceSelections = currentState.diceQuantities.map { (type, quantity) ->
                DiceSelection(
                    diceType = type,
                    quantity = quantity
                )
            },
            modifier = currentState.modifier
        )

        // The domain class performs the actual random dice calculations.
        // The UI does not calculate the result itself.
        val result = diceRoller.roll(configuration)

        // Move into the rolling stage and store the result for the animation.
        // Check the stage again in the update to avoid changing state if another
        // action has already moved the screen away from the roll-ready stage.
        _uiState.update { state ->
            if (state.stage == DiceRollStage.AWAITING_SHAKE) {
                state.copy(
                    stage = DiceRollStage.ROLLING,
                    pendingResult = result
                )
            } else {
                state
            }
        }
    }

    /**
     * Completes the dice roll after the animation finishes.
     *
     * Moves the result into the completed state and updates personal history
     * or saves the roll to the database when operating in encounter mode.
     */
    fun completeRollAnimation() {
        // Read the current pending result before updating the state.
        val currentState = _uiState.value
        val result = currentState.pendingResult

        // Ignore completion callbacks if the screen is no longer rolling
        // or there is no result waiting to be finalised.
        if (
            currentState.stage != DiceRollStage.ROLLING ||
            result == null
        ) {
            return
        }

        // Encounter rolls are saved separately and are not added
        // to the operating user's personal roll history.
        val encounterContext = currentState.encounterContext

        // Publish the completed result and move the screen to the results stage.
        _uiState.update { state ->
            // Recheck the state before updating so a stale animation callback
            // cannot finalise a roll that is no longer active.
            if (
                state.stage == DiceRollStage.ROLLING &&
                state.pendingResult != null
            ) {
                state.copy(
                    stage = DiceRollStage.RESULTS,
                    pendingResult = null,
                    latestResult = result,
                    // Personal rolls are added to the front of the history list.
                    // Encounter rolls use the database history instead.
                    rollHistory = if (encounterContext == null) {
                        listOf(result) + state.rollHistory
                    } else {
                        state.rollHistory
                    },
                    saveError = null
                )
            } else {
                state
            }
        }

        // Only encounter rolls are saved to the database here.
        // Personal rolls remain in the ViewModel's in-memory history.
        if (encounterContext != null) {
            saveEncounterRoll(
                result = result,
                context = encounterContext
            )
        }
    }

    /**
     * Saves an encounter roll with its combatant and encounter information.
     *
     * Normal personal rolls are not saved through this function.
     */
    private fun saveEncounterRoll(
        result: RollResult,
        context: EncounterDiceContext
    ) {
        // Database work runs in a coroutine so it does not block the UI thread.
        viewModelScope.launch {
            try {
                // Converts the dice configuration and individual results into JSON.
                // These serialized values can be stored in the database entity.
                val diceSelectionsJson =
                    DiceRollJsonSerializer.serializeDiceSelections(result)

                val individualResultsJson =
                    DiceRollJsonSerializer.serializeIndividualResults(result)

                // Includes the selected ability in the description when applicable.
                // This gives the saved roll a readable purpose in encounter history.
                val description = if (context.ability != null) {
                    "${context.rollPurpose} (${context.ability})"
                } else {
                    context.rollPurpose
                }

                // Save the result with the encounter, campaign, user and combatant details.
                // The repository handles the database operation.
                diceRollRepository.saveDiceRoll(
                    campaignId = context.campaignId,
                    userId = context.userId,
                    diceSelectionsJson = diceSelectionsJson,
                    individualResultsJson = individualResultsJson,
                    modifier = result.modifier,
                    subtotal = result.subtotal,
                    total = result.total,
                    description = description,
                    encounterId = context.encounterId,
                    combatantId = context.combatantId,
                    combatantName = context.combatantName,
                    rollPurpose = context.rollPurpose,
                    roundNumber = context.roundNumber
                )
            } catch (exception: Exception) {
                // If saving fails, the completed roll remains visible to the user.
                // Store the error in the UI state so the screen can display feedback.
                _uiState.update { currentState ->
                    currentState.copy(
                        saveError = exception.message
                            ?: "Unable to save encounter roll."
                    )
                }
            }
        }
    }

    /**
     * Returns to the dice configuration screen from the results
     * or roll-ready stage.
     *
     * The current selection and modifier are preserved.
     */
    fun returnToSelection() {
        _uiState.update { currentState ->
            if (
                currentState.stage == DiceRollStage.RESULTS ||
                currentState.stage == DiceRollStage.AWAITING_SHAKE
            ) {
                currentState.copy(
                    stage = DiceRollStage.SELECTION,
                    pendingResult = null
                )
            } else {
                // Do not change the state if the screen is already rolling
                // or in another stage.
                currentState
            }
        }
    }

    /**
     * Resets the visible Dice Roller screen when the player returns
     * to the Dice destination in an active session.
     *
     * Selected dice, modifier, latest result and roll history are preserved.
     */
    fun resetForSessionEntry() {
        // Reset only the current screen stage and pending animation result.
        // This allows the user to revisit the Dice destination without losing
        // their existing configuration or completed rolls.
        _uiState.update { currentState ->
            currentState.copy(
                stage = DiceRollStage.SELECTION,
                pendingResult = null
            )
        }
    }

    /**
     * Clears the personal roll history stored in the current UI state.
     *
     * This does not delete encounter rolls saved in the database.
     */
    fun clearHistory() {
        _uiState.update { currentState ->
            currentState.copy(
                rollHistory = emptyList()
            )
        }
    }

    /**
     * Clears the selected dice and resets the modifier.
     *
     * This resets the configuration without changing the current stage,
     * encounter context or saved roll history.
     */
    fun resetConfiguration() {
        _uiState.update { currentState ->
            currentState.copy(
                diceQuantities = emptyMap(),
                modifier = 0
            )
        }
    }
}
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

enum class DiceRollStage {
    SELECTION,
    AWAITING_SHAKE,
    ROLLING,
    RESULTS
}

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
    val totalDice: Int
        get() = diceQuantities.values.sum()

    val canRoll: Boolean
        get() = totalDice > 0
}

class DiceRollViewModel(
    private val diceRollRepository: DiceRollRepository,
    private val diceRoller: DiceRoller = DiceRoller()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiceRollUiState())
    val uiState: StateFlow<DiceRollUiState> = _uiState.asStateFlow()

    // Tracks the active database history observer.
    private var encounterHistoryJob: Job? = null

    /**
     * Observes the saved encounter rolls belonging to the selected combatant.
     */
    private fun observeEncounterHistory(context: EncounterDiceContext) {
        encounterHistoryJob?.cancel()

        encounterHistoryJob = viewModelScope.launch {
            diceRollRepository.getCombatantEncounterDiceRolls(
                encounterId = context.encounterId,
                combatantId = context.combatantId
            ).collect { history ->
                _uiState.update { currentState ->
                    // Only update the history if this combatant is still selected.
                    val activeContext = currentState.encounterContext

                    if (
                        activeContext?.encounterId == context.encounterId &&
                        activeContext.combatantId == context.combatantId
                    ) {
                        currentState.copy(
                            encounterHistory = history
                        )
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    /**
     * Sets the encounter information when the Dice Roller is opened
     * for a particular combatant.
     */
    fun setEncounterContext(context: EncounterDiceContext) {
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
     * This returns the Dice Roller to its normal personal-roll mode.
     */
    fun clearEncounterContext() {
        encounterHistoryJob?.cancel()
        encounterHistoryJob = null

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

    fun updateDiceQuantity(
        diceType: DiceType,
        quantity: Int
    ) {
        require(quantity >= 0) {
            "Dice quantity cannot be negative."
        }

        _uiState.update { currentState ->
            val updatedQuantities =
                currentState.diceQuantities.toMutableMap()

            if (quantity == 0) {
                updatedQuantities.remove(diceType)
            } else {
                updatedQuantities[diceType] = quantity
            }

            currentState.copy(
                diceQuantities = updatedQuantities
            )
        }
    }

    fun updateModifier(modifier: Int) {
        _uiState.update { currentState ->
            currentState.copy(modifier = modifier)
        }
    }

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
                currentState
            }
        }
    }

    fun onShakeDetected() {
        val currentState = _uiState.value

        if (currentState.stage != DiceRollStage.AWAITING_SHAKE) {
            return
        }

        if (!currentState.canRoll) {
            return
        }

        // Uses the modifier currently displayed in the Dice Roller.
        // This already includes the combatant's ability modifier unless the player changes it.
        val configuration = RollConfiguration(
            diceSelections = currentState.diceQuantities.map { (type, quantity) ->
                DiceSelection(
                    diceType = type,
                    quantity = quantity
                )
            },
            modifier = currentState.modifier
        )

        val result = diceRoller.roll(configuration)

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

    fun completeRollAnimation() {
        val currentState = _uiState.value
        val result = currentState.pendingResult

        if (
            currentState.stage != DiceRollStage.ROLLING ||
            result == null
        ) {
            return
        }

        // Encounter rolls are saved separately and are not added
        // to the operating user's personal roll history.
        val encounterContext = currentState.encounterContext

        _uiState.update { state ->
            if (
                state.stage == DiceRollStage.ROLLING &&
                state.pendingResult != null
            ) {
                state.copy(
                    stage = DiceRollStage.RESULTS,
                    pendingResult = null,
                    latestResult = result,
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
        viewModelScope.launch {
            try {
                // Converts the dice configuration and individual results into JSON.
                val diceSelectionsJson =
                    DiceRollJsonSerializer.serializeDiceSelections(result)

                val individualResultsJson =
                    DiceRollJsonSerializer.serializeIndividualResults(result)

                // Includes the selected ability in the description when applicable.
                val description = if (context.ability != null) {
                    "${context.rollPurpose} (${context.ability})"
                } else {
                    context.rollPurpose
                }

                // Saves the roll against the selected combatant and encounter.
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
                // Keeps the roll visible while recording the database error.
                _uiState.update { currentState ->
                    currentState.copy(
                        saveError = exception.message
                            ?: "Unable to save encounter roll."
                    )
                }
            }
        }
    }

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
        _uiState.update { currentState ->
            currentState.copy(
                stage = DiceRollStage.SELECTION,
                pendingResult = null
            )
        }
    }

    fun clearHistory() {
        _uiState.update { currentState ->
            currentState.copy(
                rollHistory = emptyList()
            )
        }
    }

    fun resetConfiguration() {
        _uiState.update { currentState ->
            currentState.copy(
                diceQuantities = emptyMap(),
                modifier = 0
            )
        }
    }
}
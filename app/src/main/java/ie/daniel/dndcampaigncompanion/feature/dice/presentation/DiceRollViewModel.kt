package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.lifecycle.ViewModel
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceRoller
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceSelection
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceType
import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollConfiguration
import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
    val rollHistory: List<RollResult> = emptyList()
) {
    val totalDice: Int
        get() = diceQuantities.values.sum()

    val canRoll: Boolean
        get() = totalDice > 0
}

class DiceRollViewModel(
    private val diceRoller: DiceRoller = DiceRoller()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiceRollUiState())
    val uiState: StateFlow<DiceRollUiState> = _uiState.asStateFlow()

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
                    pendingResult = null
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
        _uiState.update { currentState ->
            val result = currentState.pendingResult

            if (
                currentState.stage == DiceRollStage.ROLLING &&
                result != null
            ) {
                currentState.copy(
                    stage = DiceRollStage.RESULTS,
                    pendingResult = null,
                    latestResult = result,
                    rollHistory = listOf(result) + currentState.rollHistory
                )
            } else {
                currentState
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
package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository

/**
 * Creates the DiceRollViewModel with the repository it needs
 * to save and retrieve dice roll information.
 */
class DiceRollViewModelFactory(
    private val diceRollRepository: DiceRollRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DiceRollViewModel::class.java)) {
            return DiceRollViewModel(
                diceRollRepository = diceRollRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}

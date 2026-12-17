package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository

/**
 * Creates the DiceRollViewModel with the repository it needs
 * to save and retrieve dice roll information.
 *
 * A Factory is used because the ViewModel requires constructor parameters.
 * Android's default ViewModel creation mechanism cannot automatically
 * provide these dependencies.
 */
class DiceRollViewModelFactory(
    private val diceRollRepository: DiceRollRepository
) : ViewModelProvider.Factory {

    /**
     * Creates the requested ViewModel instance.
     *
     * ViewModelProvider calls this method when it needs to create a ViewModel
     * that cannot be constructed using the default mechanism.
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Check whether the requested ViewModel type is DiceRollViewModel
        // or a compatible subclass.
        if (modelClass.isAssignableFrom(DiceRollViewModel::class.java)) {
            // Pass the repository dependency into the ViewModel constructor.
            // The cast is required because the Factory method returns a generic type T.
            return DiceRollViewModel(
                diceRollRepository = diceRollRepository
            ) as T
        }

        // Fail explicitly if this Factory is asked to create a ViewModel
        // that it does not support.
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
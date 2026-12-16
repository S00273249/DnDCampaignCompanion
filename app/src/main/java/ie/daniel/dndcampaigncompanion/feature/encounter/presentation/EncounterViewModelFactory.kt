package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository
import ie.daniel.dndcampaigncompanion.data.repository.EncounterRepository

/**
 * Creates EncounterViewModel instances with their required dependencies.
 *
 * The repositories are supplied by the application's shared AppContainer.
 */
class EncounterViewModelFactory(
    private val encounterRepository: EncounterRepository,
    private val diceRollRepository: DiceRollRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(EncounterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EncounterViewModel(
                encounterRepository = encounterRepository,
                diceRollRepository = diceRollRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}

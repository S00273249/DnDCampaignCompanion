package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository
import ie.daniel.dndcampaigncompanion.data.repository.EncounterRepository

/**
 * Creates EncounterViewModel instances with their required dependencies.
 *
 * The repositories are supplied by the application's shared AppContainer.
 *
 * A factory is needed because EncounterViewModel has constructor parameters
 * that the standard ViewModelProvider cannot create automatically.
 *
 * This allows the ViewModel to receive its repositories while still being
 * managed by Android's ViewModelProvider.
 */
class EncounterViewModelFactory(
    private val encounterRepository: EncounterRepository,
    private val diceRollRepository: DiceRollRepository
) : ViewModelProvider.Factory {

    /**
     * Creates the requested ViewModel type.
     *
     * ViewModelProvider calls this method when it needs a ViewModel instance.
     * The factory checks the requested class and supplies the dependencies
     * required by EncounterViewModel.
     */
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Check whether the requested ViewModel type is EncounterViewModel
        // or a compatible class.
        if (modelClass.isAssignableFrom(EncounterViewModel::class.java)) {

            // The factory creates EncounterViewModel directly, but Kotlin
            // cannot automatically verify that this instance matches the
            // generic type T requested by ViewModelProvider.
            // The cast is safe because the requested class was checked above.
            @Suppress("UNCHECKED_CAST")
            return EncounterViewModel(
                encounterRepository = encounterRepository,
                diceRollRepository = diceRollRepository
            ) as T
        }

        // Fail clearly if this factory is used to request a ViewModel
        // that it was not designed to create.
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
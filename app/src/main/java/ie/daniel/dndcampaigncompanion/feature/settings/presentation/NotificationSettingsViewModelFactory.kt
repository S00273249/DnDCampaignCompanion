package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.repository.SessionRepository

/**
 * Creates NotificationSettingsViewModel instances with their required dependencies.
 *
 * Used because the ViewModel requires dependencies in its constructor
 * and cannot be instantiated using the default ViewModelProvider factory.
 */
class NotificationSettingsViewModelFactory(
    // Dependencies are supplied when the factory is created
    // and passed into the ViewModel's constructor.
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val sessionRepository: SessionRepository
) : ViewModelProvider.Factory {

    // Called by ViewModelProvider when a ViewModel instance is requested.
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Check whether the requested ViewModel is NotificationSettingsViewModel
        // before attempting to create an instance.
        if (modelClass.isAssignableFrom(NotificationSettingsViewModel::class.java)) {

            // Construct the ViewModel with its required dependencies.
            // The unchecked cast is safe because the class check above
            // confirms that this factory is handling the correct ViewModel.
            @Suppress("UNCHECKED_CAST")
            return NotificationSettingsViewModel(
                activeProfileDataStore = activeProfileDataStore,
                sessionRepository = sessionRepository
            ) as T
        }

        // Fail explicitly if this factory is asked to create
        // a ViewModel type that it does not support.
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
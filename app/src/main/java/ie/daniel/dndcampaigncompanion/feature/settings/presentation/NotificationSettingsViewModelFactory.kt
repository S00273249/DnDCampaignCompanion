package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.repository.SessionRepository

/**
 * Creates NotificationSettingsViewModel instances with their required dependencies.
 */
class NotificationSettingsViewModelFactory(
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val sessionRepository: SessionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(NotificationSettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotificationSettingsViewModel(
                activeProfileDataStore = activeProfileDataStore,
                sessionRepository = sessionRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}

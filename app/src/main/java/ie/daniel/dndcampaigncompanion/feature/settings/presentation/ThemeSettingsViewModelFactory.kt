package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore

/**
 * Creates ThemeSettingsViewModel instances with their required dependencies.
 */
class ThemeSettingsViewModelFactory(
    private val activeProfileDataStore: ActiveProfileDataStore
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(ThemeSettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThemeSettingsViewModel(
                activeProfileDataStore = activeProfileDataStore
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}

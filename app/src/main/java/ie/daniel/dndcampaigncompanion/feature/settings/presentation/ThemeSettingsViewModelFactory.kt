package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore

/**
 * Creates ThemeSettingsViewModel instances with their required dependencies.
 *
 * Used because the ViewModel requires a dependency in its constructor
 * and cannot be instantiated using the default ViewModelProvider factory.
 */
class ThemeSettingsViewModelFactory(
    // Provides access to the user's saved theme preference.
    private val activeProfileDataStore: ActiveProfileDataStore
) : ViewModelProvider.Factory {

    // Called by ViewModelProvider when a ViewModel instance is requested.
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Check whether the requested ViewModel is ThemeSettingsViewModel
        // before attempting to create an instance.
        if (modelClass.isAssignableFrom(ThemeSettingsViewModel::class.java)) {

            // Construct the ViewModel with its required DataStore dependency.
            // The unchecked cast is safe because the class check above
            // confirms that this factory is handling the correct ViewModel.
            @Suppress("UNCHECKED_CAST")
            return ThemeSettingsViewModel(
                activeProfileDataStore = activeProfileDataStore
            ) as T
        }

        // Fail explicitly if this factory is asked to create
        // a ViewModel type that it does not support.
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
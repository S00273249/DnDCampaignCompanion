package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.ThemePreference
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Manages the application's theme preference.
 *
 * Observes the saved theme selection from DataStore and updates it
 * whenever the user chooses a different theme.
 *
 * The ViewModel acts as the connection between the UI and the
 * DataStore, keeping persistence logic out of the composable screen.
 */
class ThemeSettingsViewModel(
    private val activeProfileDataStore: ActiveProfileDataStore
) : ViewModel() {

    // Converts the DataStore Flow into a StateFlow that the UI can observe.
    // The UI automatically updates whenever the saved preference changes.
    val themePreference: StateFlow<ThemePreference> =
        activeProfileDataStore.themePreference.stateIn(
            // Uses the ViewModel's coroutine scope, so the collection
            // is cancelled automatically when the ViewModel is cleared.
            scope = viewModelScope,

            // Starts collecting while the UI is subscribed.
            // Keeps the upstream Flow active for 5 seconds after the
            // last subscriber disappears, avoiding unnecessary restarts
            // during brief screen transitions.
            started = SharingStarted.WhileSubscribed(5000),

            // Provides an initial value before DataStore emits its
            // saved preference. Automatic is the default selection.
            initialValue = ThemePreference.AUTOMATIC
        )

    // Saves the selected theme preference.
    fun setThemePreference(preference: ThemePreference) {
        // Launches the suspend operation in the ViewModel's coroutine scope.
        // This allows the preference to be saved without blocking the UI.
        viewModelScope.launch {
            // Delegates persistence to the DataStore rather than
            // storing the preference directly inside the ViewModel.
            activeProfileDataStore.setThemePreference(preference)
        }
    }
}
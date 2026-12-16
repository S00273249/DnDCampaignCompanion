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
 */
class ThemeSettingsViewModel(
    private val activeProfileDataStore: ActiveProfileDataStore
) : ViewModel() {

    // Observes the saved theme preference from DataStore.
    // The UI automatically updates whenever the preference changes.
    val themePreference: StateFlow<ThemePreference> =
        activeProfileDataStore.themePreference.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemePreference.AUTOMATIC
        )

    // Saves the selected theme preference.
    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            activeProfileDataStore.setThemePreference(preference)
        }
    }
}

package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.SessionReminderPreferences
import ie.daniel.dndcampaigncompanion.data.repository.SessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Manages the user's session notification preferences.
 *
 * Observes reminder settings from DataStore and updates scheduled
 * WorkManager tasks whenever a reminder preference changes.
 */
class NotificationSettingsViewModel(
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    // Observes the saved reminder preferences from DataStore.
    // The settings are shared with the UI and update automatically
    // whenever the user changes one of the reminder options.
    val reminderPreferences: StateFlow<SessionReminderPreferences> =
        activeProfileDataStore.sessionReminderPreferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionReminderPreferences()
        )

    // Enables or disables the 24-hour reminder.
    fun setReminder24Hours(enabled: Boolean) {
        viewModelScope.launch {
            activeProfileDataStore.setReminder24Hours(enabled)
            refreshScheduledReminders()
        }
    }

    // Enables or disables the 3-hour reminder.
    fun setReminder3Hours(enabled: Boolean) {
        viewModelScope.launch {
            activeProfileDataStore.setReminder3Hours(enabled)
            refreshScheduledReminders()
        }
    }

    // Enables or disables the 1-hour reminder.
    fun setReminder1Hour(enabled: Boolean) {
        viewModelScope.launch {
            activeProfileDataStore.setReminder1Hour(enabled)
            refreshScheduledReminders()
        }
    }

    // Enables or disables the 15-minute reminder.
    fun setReminder15Minutes(enabled: Boolean) {
        viewModelScope.launch {
            activeProfileDataStore.setReminder15Minutes(enabled)
            refreshScheduledReminders()
        }
    }

    /**
     * Updates the WorkManager tasks for every planned session.
     *
     * This ensures changes to notification preferences also affect
     * sessions that were scheduled before the preferences were changed.
     */
    private suspend fun refreshScheduledReminders() {
        sessionRepository.rescheduleAllPlannedSessionReminders()
    }
}

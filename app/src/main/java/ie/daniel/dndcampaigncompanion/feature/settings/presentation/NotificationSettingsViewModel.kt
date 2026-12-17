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
 *
 * The ViewModel connects the settings UI to the data layer,
 * keeping persistence and reminder scheduling out of the composable.
 */
class NotificationSettingsViewModel(
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    // Converts the DataStore Flow into a StateFlow that the UI can observe.
    // The settings automatically update whenever a saved preference changes.
    val reminderPreferences: StateFlow<SessionReminderPreferences> =
        activeProfileDataStore.sessionReminderPreferences.stateIn(
            // Uses the ViewModel's coroutine scope, so collection is
            // cancelled automatically when the ViewModel is cleared.
            scope = viewModelScope,

            // Collects the upstream Flow while the UI is subscribed.
            // Keeps it active for 5 seconds after the last subscriber
            // disappears, avoiding unnecessary restarts during transitions.
            started = SharingStarted.WhileSubscribed(5000),

            // Provides default reminder settings before DataStore
            // emits the user's saved preferences.
            initialValue = SessionReminderPreferences()
        )

    // Enables or disables the 24-hour reminder.
    fun setReminder24Hours(enabled: Boolean) {
        // Launches the suspend operation without blocking the UI.
        viewModelScope.launch {
            // Saves the new preference to persistent storage.
            activeProfileDataStore.setReminder24Hours(enabled)

            // Recalculates scheduled reminders so existing sessions
            // use the updated preference rather than the previous setting.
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
        // Delegates reminder scheduling to the repository.
        // The repository handles finding planned sessions and
        // updating their scheduled reminder work.
        sessionRepository.rescheduleAllPlannedSessionReminders()
    }
}
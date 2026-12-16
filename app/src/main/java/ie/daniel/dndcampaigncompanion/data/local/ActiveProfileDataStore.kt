package ie.daniel.dndcampaigncompanion.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Creates a DataStore instance for storing user preferences.
// The name identifies the preferences file used by the application.
private val Context.dataStore by preferencesDataStore(
    name = "user_preferences"
)

/**
 * Available application theme preferences.
 *
 * AUTOMATIC will use the ambient light sensor once that functionality
 * is implemented. Until then, it will use the default dark theme.
 */
enum class ThemePreference {
    AUTOMATIC,
    LIGHT,
    DARK
}

/**
 * Handles storing and retrieving application preferences.
 *
 * DataStore is used to save the currently active user profile,
 * notification reminder preferences and application theme preference.
 */
class ActiveProfileDataStore(
    private val context: Context
) {

    companion object {
        // Key used to store and retrieve the active profile ID in DataStore.
        private val ACTIVE_PROFILE_ID =
            stringPreferencesKey("active_profile_id")

        // Keys used to store the user's session reminder preferences.
        private val REMINDER_24_HOURS =
            booleanPreferencesKey("reminder_24_hours")

        private val REMINDER_3_HOURS =
            booleanPreferencesKey("reminder_3_hours")

        private val REMINDER_1_HOUR =
            booleanPreferencesKey("reminder_1_hour")

        private val REMINDER_15_MINUTES =
            booleanPreferencesKey("reminder_15_minutes")

        // Key used to store the selected application theme preference.
        private val THEME_PREFERENCE =
            stringPreferencesKey("theme_preference")
    }

    // Observes the currently active profile ID from DataStore.
    // Returns null if no active profile ID has been saved.
    val activeProfileId: Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[ACTIVE_PROFILE_ID]
        }

    // Observes all session reminder preferences.
    // All reminders are enabled by default if no preference has been saved.
    val sessionReminderPreferences: Flow<SessionReminderPreferences> =
        context.dataStore.data.map { preferences ->
            SessionReminderPreferences(
                reminder24Hours = preferences[REMINDER_24_HOURS] ?: true,
                reminder3Hours = preferences[REMINDER_3_HOURS] ?: true,
                reminder1Hour = preferences[REMINDER_1_HOUR] ?: true,
                reminder15Minutes = preferences[REMINDER_15_MINUTES] ?: true
            )
        }

    // Observes the selected application theme preference.
    // Automatic is used by default if no preference has been saved.
    val themePreference: Flow<ThemePreference> =
        context.dataStore.data.map { preferences ->
            preferences[THEME_PREFERENCE]
                ?.let { savedPreference ->
                    runCatching {
                        ThemePreference.valueOf(savedPreference)
                    }.getOrNull()
                } ?: ThemePreference.AUTOMATIC
        }

    // Saves the selected profile ID.
    // This allows the app to remember which profile was last active.
    suspend fun setActiveProfile(profileId: String) {
        context.dataStore.edit { preferences ->
            preferences[ACTIVE_PROFILE_ID] = profileId
        }
    }

    // Removes the active profile ID from DataStore.
    suspend fun clearActiveProfile() {
        context.dataStore.edit { preferences ->
            preferences.remove(ACTIVE_PROFILE_ID)
        }
    }

    // Updates whether the 24-hour session reminder is enabled.
    suspend fun setReminder24Hours(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_24_HOURS] = enabled
        }
    }

    // Updates whether the 3-hour session reminder is enabled.
    suspend fun setReminder3Hours(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_3_HOURS] = enabled
        }
    }

    // Updates whether the 1-hour session reminder is enabled.
    suspend fun setReminder1Hour(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_1_HOUR] = enabled
        }
    }

    // Updates whether the 15-minute session reminder is enabled.
    suspend fun setReminder15Minutes(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_15_MINUTES] = enabled
        }
    }

    // Saves the user's selected application theme preference.
    suspend fun setThemePreference(preference: ThemePreference) {
        context.dataStore.edit { preferences ->
            preferences[THEME_PREFERENCE] = preference.name
        }
    }
}

/**
 * Stores the enabled or disabled state of each session reminder.
 *
 * All four reminders are enabled by default.
 */
data class SessionReminderPreferences(
    val reminder24Hours: Boolean = true,
    val reminder3Hours: Boolean = true,
    val reminder1Hour: Boolean = true,
    val reminder15Minutes: Boolean = true
)

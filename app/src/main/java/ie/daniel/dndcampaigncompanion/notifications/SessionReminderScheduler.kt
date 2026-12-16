package ie.daniel.dndcampaigncompanion.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Handles scheduling and cancelling background reminders for campaign sessions.
 *
 * Each planned session receives four possible reminders:
 * 24 hours, 3 hours, 1 hour and 15 minutes before its scheduled start time.
 */
object SessionReminderScheduler {

    // The reminder intervals, expressed in minutes.
    private val reminderIntervals = listOf(
        1440,
        180,
        60,
        15
    )

    /**
     * Schedules all enabled reminders for a planned session.
     *
     * Existing reminders are cancelled first so that editing a session
     * cannot leave notifications scheduled for its previous date or time.
     */
    suspend fun scheduleSessionReminders(
        context: Context,
        session: SessionEntity
    ) {
        // Remove any previously scheduled reminders for this session.
        cancelSessionReminders(context, session.id)

        // Reminders are only required for planned sessions.
        if (session.status != SessionStatus.PLANNED) {
            return
        }

        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)
        val currentTime = System.currentTimeMillis()

        // Retrieves the latest reminder preferences from DataStore.
        val preferences = ActiveProfileDataStore(appContext)
            .sessionReminderPreferences
            .first()

        // Associates each reminder interval with its enabled preference.
        val enabledReminders = listOf(
            1440 to preferences.reminder24Hours,
            180 to preferences.reminder3Hours,
            60 to preferences.reminder1Hour,
            15 to preferences.reminder15Minutes
        )

        // Schedule each reminder independently.
        enabledReminders.forEach { (reminderMinutes, enabled) ->

            // Skip reminders that the user has disabled.
            if (!enabled) {
                return@forEach
            }

            // Calculate when this reminder should be displayed.
            val reminderTime = session.scheduledAt -
                    TimeUnit.MINUTES.toMillis(reminderMinutes.toLong())

            // Skip reminders whose scheduled time has already passed.
            if (reminderTime <= currentTime) {
                return@forEach
            }

            // Calculate how long WorkManager should wait before running.
            val initialDelay = reminderTime - currentTime

            // Pass the session ID and reminder interval to the worker.
            val inputData = Data.Builder()
                .putString(SessionReminderWorker.KEY_SESSION_ID, session.id)
                .putInt(SessionReminderWorker.KEY_REMINDER_MINUTES, reminderMinutes)
                .build()

            // Create a unique name for this session and reminder interval.
            val uniqueWorkName =
                "session_reminder_${session.id}_$reminderMinutes"

            // Create the background work request.
            val reminderRequest = OneTimeWorkRequestBuilder<SessionReminderWorker>()
                .setInputData(inputData)
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .addTag("session_reminder_${session.id}")
                .build()

            // Schedule the reminder without duplicating existing work.
            workManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.REPLACE,
                reminderRequest
            )
        }
    }

    /**
     * Cancels every scheduled reminder belonging to a particular session.
     */
    fun cancelSessionReminders(
        context: Context,
        sessionId: String
    ) {
        val workManager = WorkManager.getInstance(context.applicationContext)

        // Cancel all four reminder intervals for this session.
        reminderIntervals.forEach { reminderMinutes ->
            val uniqueWorkName =
                "session_reminder_${sessionId}_$reminderMinutes"

            workManager.cancelUniqueWork(uniqueWorkName)
        }
    }
}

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
 *
 * WorkManager handles the background scheduling, allowing reminders to
 * remain scheduled even if the application is closed.
 */
object SessionReminderScheduler {

    // The reminder intervals, expressed in minutes.
    // These values are also used when generating unique WorkManager request names.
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
        // This prevents duplicate work and removes outdated reminder times.
        cancelSessionReminders(context, session.id)

        // Reminders are only required for planned sessions.
        // Sessions that have started, completed or been cancelled
        // should not receive upcoming-session notifications.
        if (session.status != SessionStatus.PLANNED) {
            return
        }

        // Use the application context rather than an Activity context.
        // This avoids holding a reference to a UI component that may be destroyed.
        val appContext = context.applicationContext

        // Retrieves WorkManager, which is responsible for scheduling
        // and executing background work.
        val workManager = WorkManager.getInstance(appContext)

        // Gets the current time in milliseconds since the Unix epoch.
        // This is compared with the session's scheduled timestamp
        // to determine whether each reminder is still in the future.
        val currentTime = System.currentTimeMillis()

        // Retrieves the latest reminder preferences from DataStore.
        //
        // first() collects the Flow until its first value is emitted,
        // then returns that value instead of continuously observing preferences.
        val preferences = ActiveProfileDataStore(appContext)
            .sessionReminderPreferences
            .first()

        // Associates each reminder interval with its enabled preference.
        // Each reminder can be independently enabled or disabled by the user.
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
            //
            // For example, a 60-minute reminder is scheduled
            // one hour before the session's scheduled start time.
            //
            // TimeUnit converts the reminder interval from minutes to milliseconds
            // so it can be subtracted from the session's timestamp.
            val reminderTime = session.scheduledAt -
                    TimeUnit.MINUTES.toMillis(reminderMinutes.toLong())

            // Skip reminders whose scheduled time has already passed.
            // This prevents scheduling notifications for times in the past
            // when a session is created or edited close to its start time.
            if (reminderTime <= currentTime) {
                return@forEach
            }

            // Calculate how long WorkManager should wait before running.
            // WorkManager uses a delay relative to the current time,
            // rather than requiring the exact reminder timestamp.
            val initialDelay = reminderTime - currentTime

            // Pass the session ID and reminder interval to the worker.
            //
            // Data is WorkManager's input container for primitive values.
            // SessionReminderWorker reads these values when the background
            // task executes to determine which session and reminder to process.
            val inputData = Data.Builder()
                .putString(SessionReminderWorker.KEY_SESSION_ID, session.id)
                .putInt(SessionReminderWorker.KEY_REMINDER_MINUTES, reminderMinutes)
                .build()

            // Create a unique name for this session and reminder interval.
            //
            // Including both values means each session can have multiple
            // reminders while each individual reminder can be replaced
            // or cancelled independently.
            val uniqueWorkName =
                "session_reminder_${session.id}_$reminderMinutes"

            // Create the background work request.
            // OneTimeWorkRequest schedules the worker to execute once.
            //
            // setInputData provides the values the worker needs.
            // setInitialDelay determines how long WorkManager waits.
            // addTag groups reminders belonging to the same session,
            // allowing them to be identified together if needed.
            val reminderRequest = OneTimeWorkRequestBuilder<SessionReminderWorker>()
                .setInputData(inputData)
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .addTag("session_reminder_${session.id}")
                .build()

            // Schedule the reminder without duplicating existing work.
            //
            // enqueueUniqueWork uses the unique name to identify the request.
            // REPLACE cancels an existing request with the same name
            // and replaces it with the newly configured request.
            //
            // This is useful when a session's date, time or reminder settings change.
            workManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.REPLACE,
                reminderRequest
            )
        }
    }

    /**
     * Cancels every scheduled reminder belonging to a particular session.
     *
     * Each reminder has its own unique WorkManager name,
     * so all four intervals must be cancelled individually.
     */
    fun cancelSessionReminders(
        context: Context,
        sessionId: String
    ) {

        // Use the application context so cancellation does not depend
        // on the lifetime of an Activity or other UI component.
        val workManager = WorkManager.getInstance(context.applicationContext)

        // Cancel all four reminder intervals for this session.
        reminderIntervals.forEach { reminderMinutes ->

            // Reconstruct the unique work name used when scheduling.
            // The session ID ensures reminders for other sessions are unaffected.
            val uniqueWorkName =
                "session_reminder_${sessionId}_$reminderMinutes"

            // Requests cancellation of the WorkManager task with this unique name.
            // This prevents the scheduled reminder from executing if it is still pending.
            workManager.cancelUniqueWork(uniqueWorkName)
        }
    }
}
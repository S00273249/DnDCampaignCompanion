package ie.daniel.dndcampaigncompanion.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ie.daniel.dndcampaigncompanion.DndCampaignApplication
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus

/**
 * Background worker responsible for displaying upcoming session reminders.
 *
 * Each worker is associated with a specific session and reminder interval.
 * Before displaying a notification, it checks the latest session information
 * in the database to make sure the session is still planned.
 *
 * CoroutineWorker allows the background task to use suspend functions
 * and Kotlin coroutines when accessing repositories or other asynchronous APIs.
 */
class SessionReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        // Keys used to pass information into the worker.
        //
        // These must match the keys used by SessionReminderScheduler
        // when building the WorkManager request's input Data.
        const val KEY_SESSION_ID = "session_id"
        const val KEY_REMINDER_MINUTES = "reminder_minutes"
    }

    /**
     * Entry point called by WorkManager when this background task executes.
     *
     * The returned Result tells WorkManager whether the task succeeded,
     * failed or should be retried.
     */
    override suspend fun doWork(): Result {

        // Retrieves the session ID supplied when the work was scheduled.
        //
        // The worker needs this ID to retrieve the correct session
        // from the database.
        //
        // If the ID is missing, the worker cannot perform its task,
        // so it returns failure rather than continuing with invalid data.
        val sessionId = inputData.getString(KEY_SESSION_ID)
            ?: return Result.failure()

        // Retrieves the reminder interval in minutes.
        //
        // getInt requires a default value in case the key is missing.
        // -1 is used because a negative reminder interval is invalid.
        val reminderMinutes = inputData.getInt(KEY_REMINDER_MINUTES, -1)

        // Validate the reminder interval before continuing.
        // A missing or invalid value means the work request is malformed.
        if (reminderMinutes <= 0) {
            return Result.failure()
        }

        // Retrieves the existing application dependency container.
        //
        // The application object provides access to shared dependencies,
        // including repositories, without manually constructing them here.
        //
        // This allows the worker to use the same repository and database
        // infrastructure as the rest of the application.
        val appContainer = (applicationContext as DndCampaignApplication).appContainer

        // Retrieves the latest session information from the Room database.
        //
        // The session may have been edited, cancelled or deleted
        // since this background work was originally scheduled.
        //
        // If it no longer exists, there is nothing to remind the user about.
        val session = appContainer.sessionRepository.getSessionById(sessionId)
            ?: return Result.success()

        // Only display reminders for sessions that are still planned.
        //
        // This prevents notifications for sessions that have been cancelled,
        // deleted or already started.
        //
        // Returning success means the worker has finished its task
        // without needing to display a notification.
        if (session.status != SessionStatus.PLANNED) {
            return Result.success()
        }

        // Prevents a delayed worker from displaying a reminder after the session starts.
        //
        // WorkManager may execute background tasks later than their requested time.
        // Checking the current session timestamp helps avoid showing an outdated
        // reminder if the session has already reached its scheduled start time.
        if (session.scheduledAt <= System.currentTimeMillis()) {
            return Result.success()
        }

        // Creates a suitable message based on the reminder interval.
        //
        // The interval is passed into the worker by SessionReminderScheduler.
        // The when expression selects the matching notification message.
        //
        // The else branch provides a fallback message if an unexpected
        // positive reminder interval is supplied.
        val reminderMessage = when (reminderMinutes) {
            1440 -> "Your session starts in 24 hours."
            180 -> "Your session starts in 3 hours."
            60 -> "Your session starts in 1 hour."
            15 -> "Your session starts in 15 minutes."
            else -> "Your session is coming up soon."
        }

        // Creates a unique notification ID for this session and reminder interval.
        //
        // Combining the session ID and interval allows different reminders
        // to use different notification IDs.
        //
        // hashCode converts the combined String into an Int,
        // which is the type required by Android's notification API.
        val notificationId = "$sessionId-$reminderMinutes".hashCode()

        // Displays the session reminder notification.
        //
        // SessionNotificationHelper contains the Android notification-building
        // logic, keeping notification presentation separate from the worker's
        // background processing and session validation.
        //
        // The application context is used so the notification does not depend
        // on an Activity or screen being open.
        SessionNotificationHelper.showSessionReminder(
            context = applicationContext,
            notificationId = notificationId,
            sessionTitle = session.title,
            reminderMessage = reminderMessage
        )

        // Tells WorkManager that the background task completed successfully.
        // The reminder has been processed and does not need to be retried.
        return Result.success()
    }
}
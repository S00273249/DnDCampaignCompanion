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
 */
class SessionReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        // Keys used to pass information into the worker.
        const val KEY_SESSION_ID = "session_id"
        const val KEY_REMINDER_MINUTES = "reminder_minutes"
    }

    override suspend fun doWork(): Result {

        // Retrieves the session ID and reminder interval supplied when the work was scheduled.
        val sessionId = inputData.getString(KEY_SESSION_ID)
            ?: return Result.failure()

        val reminderMinutes = inputData.getInt(KEY_REMINDER_MINUTES, -1)

        if (reminderMinutes <= 0) {
            return Result.failure()
        }

        // Retrieves the existing application dependency container.
        val appContainer = (applicationContext as DndCampaignApplication).appContainer

        // Retrieves the latest session information from the Room database.
        val session = appContainer.sessionRepository.getSessionById(sessionId)
            ?: return Result.success()

        // Only display reminders for sessions that are still planned.
        // This prevents notifications for sessions that have been cancelled,
        // deleted or already started.
        if (session.status != SessionStatus.PLANNED) {
            return Result.success()
        }

        // Prevents a delayed worker from displaying a reminder after the session starts.
        if (session.scheduledAt <= System.currentTimeMillis()) {
            return Result.success()
        }

        // Creates a suitable message based on the reminder interval.
        val reminderMessage = when (reminderMinutes) {
            1440 -> "Your session starts in 24 hours."
            180 -> "Your session starts in 3 hours."
            60 -> "Your session starts in 1 hour."
            15 -> "Your session starts in 15 minutes."
            else -> "Your session is coming up soon."
        }

        // Creates a unique notification ID for this session and reminder interval.
        val notificationId = "$sessionId-$reminderMinutes".hashCode()

        // Displays the session reminder notification.
        SessionNotificationHelper.showSessionReminder(
            context = applicationContext,
            notificationId = notificationId,
            sessionTitle = session.title,
            reminderMessage = reminderMessage
        )

        return Result.success()
    }
}

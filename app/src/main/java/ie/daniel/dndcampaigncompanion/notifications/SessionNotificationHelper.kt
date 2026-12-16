package ie.daniel.dndcampaigncompanion.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ie.daniel.dndcampaigncompanion.MainActivity

/**
 * Handles the creation of notification channels and the display of session reminders.
 */
object SessionNotificationHelper {

    private const val CHANNEL_ID = "session_reminders"
    private const val CHANNEL_NAME = "Session Reminders"
    private const val CHANNEL_DESCRIPTION = "Reminders about upcoming D&D campaign sessions."

    /**
     * Creates the notification channel used for session reminders.
     *
     * Notification channels are required on Android 8.0 and newer.
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Displays a reminder for an upcoming campaign session.
     *
     * The notification will only be displayed if notification permission
     * has been granted on Android 13 and newer.
     */
    fun showSessionReminder(
        context: Context,
        notificationId: Int,
        sessionTitle: String,
        reminderMessage: String
    ) {
        // Check whether the application has permission to display notifications.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        // Opens the application when the user taps the notification.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(sessionTitle)
            .setContentText(reminderMessage)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(reminderMessage)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}

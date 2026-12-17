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
 *
 * This helper centralizes notification configuration and display logic
 * so the reminder system can show notifications without duplicating
 * the Android notification setup throughout the application.
 */
object SessionNotificationHelper {

    // Unique identifier used to associate notifications with their channel.
    // Android uses the channel ID to determine the notification's settings.
    private const val CHANNEL_ID = "session_reminders"

    // Human-readable name displayed in Android's notification settings.
    private const val CHANNEL_NAME = "Session Reminders"

    // Explains the purpose of this notification channel to the user.
    private const val CHANNEL_DESCRIPTION =
        "Reminders about upcoming D&D campaign sessions."

    /**
     * Creates the notification channel used for session reminders.
     *
     * Notification channels are required on Android 8.0 and newer.
     * The application's minimum SDK is already API 26 or higher,
     * so no SDK version check is needed before creating the channel.
     *
     * Creating a channel allows users to control its notification settings
     * through Android's system settings.
     */
    fun createNotificationChannel(context: Context) {

        // Defines the channel's ID, display name and importance.
        // IMPORTANCE_DEFAULT allows notifications to appear normally
        // without being configured as high-priority interruptions.
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            // Sets the descriptive text shown in Android's channel settings.
            description = CHANNEL_DESCRIPTION
        }

        // Retrieves Android's system notification service.
        // This service is responsible for registering notification channels
        // and managing notifications displayed by the application.
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Registers the channel with Android.
        // Recreating an existing channel with the same ID is safe.
        notificationManager.createNotificationChannel(channel)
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

        // Android 13 (API 33) introduced runtime notification permission.
        // Check whether the application has permission to display notifications.
        //
        // If permission is missing, return immediately rather than attempting
        // to display a notification that Android will not allow.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        // Creates an Intent that opens MainActivity when the notification is tapped.
        // FLAG_ACTIVITY_NEW_TASK allows the activity to be launched from a context
        // that is not itself an Activity.
        // FLAG_ACTIVITY_CLEAR_TASK clears the existing task before opening MainActivity.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        // A PendingIntent allows Android's notification system to launch
        // the application later, when the user interacts with the notification.
        //
        // notificationId is also used as the request code to distinguish
        // PendingIntents associated with different reminder notifications.
        //
        // FLAG_UPDATE_CURRENT updates an existing matching PendingIntent
        // with the latest Intent details.
        // FLAG_IMMUTABLE prevents the PendingIntent from being modified
        // by the recipient after it has been created.
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Builds the notification using AndroidX NotificationCompat.
        // NotificationCompat helps provide notification support
        // across different Android versions.
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)

            // Sets the small icon shown in the notification status area.
            .setSmallIcon(android.R.drawable.ic_dialog_info)

            // Sets the notification heading, such as the session title.
            .setContentTitle(sessionTitle)

            // Sets the short message displayed in the notification.
            .setContentText(reminderMessage)

            // BigTextStyle allows the message to expand and display
            // more text when the user expands the notification.
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(reminderMessage)
            )

            // Sets the notification's priority for older Android versions.
            // The notification channel controls importance on Android 8.0+.
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

            // Automatically dismisses the notification when the user taps it.
            .setAutoCancel(true)

            // Associates the notification with the PendingIntent.
            // Tapping the notification launches MainActivity.
            .setContentIntent(pendingIntent)

            // Builds the configured notification into a Notification object.
            .build()

        // Retrieves the notification manager and displays the notification.
        //
        // notificationId identifies the notification.
        // Reusing the same ID updates an existing notification,
        // while a different ID allows another notification to appear.
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
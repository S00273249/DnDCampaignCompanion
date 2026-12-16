package ie.daniel.dndcampaigncompanion

import android.app.Application
import ie.daniel.dndcampaigncompanion.data.AppContainer
import ie.daniel.dndcampaigncompanion.notifications.SessionNotificationHelper
import ie.daniel.dndcampaigncompanion.notifications.SessionReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Custom Application class for D&D Campaign Companion.
 *
 * Provides a central place to initialise application-wide dependencies
 * that need to be shared across different activities and components.
 */
class DndCampaignApplication : Application() {

    // Holds the shared AppContainer used throughout the application.
    // lateinit allows it to be initialised when the application starts,
    // rather than requiring an instance when the class is first created.
    // The private setter prevents other classes from replacing the container.
    lateinit var appContainer: AppContainer
        private set

    // Provides a background coroutine scope for application-wide tasks.
    // SupervisorJob prevents one failed task from cancelling other tasks.
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Called by Android when the application process is created.
    override fun onCreate() {
        super.onCreate()

        // Creates the shared dependency container.
        // Passing the Application context allows the container to initialise
        // the database, DataStore and repositories for the application.
        appContainer = AppContainer(this)

        // Creates the notification channel used for upcoming session reminders.
        SessionNotificationHelper.createNotificationChannel(this)

        // Reconciles session reminders with the sessions currently stored in Room.
        applicationScope.launch {
            val plannedSessions = appContainer.sessionRepository.getAllPlannedSessions()

            // Schedules reminders for every planned session across all campaigns.
            plannedSessions.forEach { session ->
                SessionReminderScheduler.scheduleSessionReminders(
                    this@DndCampaignApplication,
                    session
                )
            }
        }
    }
}

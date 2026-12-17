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
 *
 * Android creates this Application instance when the application process
 * starts, before creating its individual Activities.
 */
class DndCampaignApplication : Application() {

    // Holds the shared AppContainer used throughout the application.
    //
    // lateinit allows it to be initialised when the application starts,
    // rather than requiring an instance when the class is first created.
    //
    // The private setter prevents other classes from replacing the container,
    // while still allowing them to access its dependencies.
    lateinit var appContainer: AppContainer
        private set

    // Provides a background coroutine scope for application-wide tasks.
    //
    // SupervisorJob prevents one failed child coroutine from automatically
    // cancelling other independent child coroutines in the same scope.
    //
    // Dispatchers.IO is intended for background operations such as
    // database access and other input/output work.
    //
    // This scope is independent of an Activity's lifecycle, allowing
    // application-level tasks to continue if a screen is closed.
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Called by Android when the application process is created.
     *
     * This is where shared dependencies and application-wide setup
     * are initialised before the user interacts with the app.
     */
    override fun onCreate() {
        super.onCreate()

        // Creates the shared dependency container.
        //
        // Passing the Application context allows the container to initialise
        // the database, DataStore and repositories for the application.
        //
        // Other components can access these shared dependencies through
        // appContainer instead of creating their own separate instances.
        appContainer = AppContainer(this)

        // Creates the notification channel used for upcoming session reminders.
        //
        // Android requires notification channels on Android 8.0 and newer.
        // Creating the channel during application startup ensures it exists
        // before the app attempts to display session reminder notifications.
        SessionNotificationHelper.createNotificationChannel(this)

        // Reconciles session reminders with the sessions currently stored in Room.
        //
        // This runs asynchronously in the application coroutine scope,
        // so retrieving sessions and scheduling reminders does not block
        // the main thread during application startup.
        applicationScope.launch {

            // Retrieves all sessions that are currently planned.
            //
            // The repository provides access to the database,
            // keeping database operations separate from this Application class.
            //
            // This allows existing planned sessions to have their reminders
            // scheduled again when the application process starts.
            val plannedSessions = appContainer.sessionRepository.getAllPlannedSessions()

            // Schedules reminders for every planned session across all campaigns.
            //
            // Each session is passed to the scheduler, which checks the user's
            // reminder preferences and schedules the applicable future reminders.
            //
            // This helps restore reminder scheduling after the application
            // process has been restarted.
            plannedSessions.forEach { session ->
                SessionReminderScheduler.scheduleSessionReminders(
                    this@DndCampaignApplication,
                    session
                )
            }
        }
    }
}
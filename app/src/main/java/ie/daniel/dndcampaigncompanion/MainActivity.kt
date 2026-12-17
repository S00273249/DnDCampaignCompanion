package ie.daniel.dndcampaigncompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import ie.daniel.dndcampaigncompanion.data.local.ThemePreference
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignViewModel
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterViewModel
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollViewModel
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileViewModel
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionViewModel
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.NotificationSettingsViewModel
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.NotificationSettingsViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.ThemeSettingsViewModel
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.ThemeSettingsViewModelFactory
import ie.daniel.dndcampaigncompanion.navigation.AppNavigation
import ie.daniel.dndcampaigncompanion.navigation.Screen
import ie.daniel.dndcampaigncompanion.ui.theme.DnDCampaignCompanionTheme
import ie.daniel.dndcampaigncompanion.ui.theme.DnDThemedBackground

/**
 * Main entry point of the application.
 *
 * Sets up the Jetpack Compose interface, creates the required ViewModels
 * and controls the initial navigation based on the user's active profile.
 *
 * Also applies the selected application theme.
 * Automatic theme selection uses the device's ambient light sensor.
 *
 * MainActivity acts as the connection between Android's Activity lifecycle,
 * the application's shared dependencies, Compose UI and navigation.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allows the application content to draw behind system bars.
        // The UI can then handle system bar insets to use the available screen space.
        enableEdgeToEdge()

        // Retrieves the shared AppContainer from the custom Application class.
        // This provides access to the repositories and DataStore used by the ViewModels.
        //
        // The Application instance is created by Android before MainActivity,
        // so the container has already been initialised in DndCampaignApplication.
        val appContainer =
            (application as DndCampaignApplication).appContainer

        // Creates the ambient light sensor manager for automatic theme selection.
        //
        // This object monitors environmental lighting and reports whether
        // the application should use its light or dark theme.
        val ambientLightSensor = AmbientLightSensor(this)

        // Sets up the Jetpack Compose interface using the application's theme.
        //
        // setContent replaces the traditional XML layout approach with
        // a Compose UI hierarchy defined directly in Kotlin.
        setContent {

            // Observes the saved application theme preference.
            //
            // collectAsState converts the DataStore Flow into Compose state.
            // When the preference changes, Compose automatically recomposes
            // the affected UI using the new value.
            //
            // AUTOMATIC is the initial value used before DataStore emits
            // the user's saved preference.
            val themePreference by appContainer.activeProfileDataStore
                .themePreference.collectAsState(
                    initial = ThemePreference.AUTOMATIC
                )

            // Remembers the theme selected by the ambient light sensor.
            //
            // remember keeps this value across recompositions instead of
            // resetting it every time Compose redraws the UI.
            //
            // Automatic initially defaults to Ember Dark until a sensor
            // reading is received.
            var sensorDarkTheme by remember {
                mutableStateOf(true)
            }

            // Observes the lifecycle of the current activity.
            //
            // This allows sensor monitoring to start and stop based on
            // whether the activity is active or in the background.
            val lifecycleOwner = LocalLifecycleOwner.current

            // Manages the lifetime of the sensor monitoring setup.
            //
            // DisposableEffect runs its setup when its keys change and
            // executes onDispose when the effect is removed or restarted.
            //
            // Including themePreference means the effect is recreated
            // when the user changes between Automatic, Light and Dark.
            DisposableEffect(
                themePreference,
                lifecycleOwner
            ) {
                // Handles activity lifecycle events while Automatic mode is active.
                //
                // The observer receives lifecycle events from Android
                // and responds to the activity becoming active or inactive.
                val lifecycleObserver = LifecycleEventObserver { _, event ->

                    when (event) {

                        // Start monitoring when the activity becomes active.
                        //
                        // Sensor monitoring is only required when Automatic
                        // theme selection is enabled and the device supports
                        // an ambient light sensor.
                        Lifecycle.Event.ON_START -> {
                            if (
                                themePreference == ThemePreference.AUTOMATIC &&
                                ambientLightSensor.isAvailable
                            ) {
                                // Registers the sensor listener.
                                //
                                // The callback receives the updated theme decision
                                // and stores it in Compose state.
                                // Updating this state causes recomposition so
                                // the application can display the new theme.
                                ambientLightSensor.start { isDark ->
                                    sensorDarkTheme = isDark
                                }
                            }
                        }

                        // Stop monitoring when the activity moves into the background.
                        //
                        // This prevents unnecessary sensor activity when
                        // the user is no longer actively using the application.
                        Lifecycle.Event.ON_STOP -> {
                            ambientLightSensor.stop()
                        }

                        // Other lifecycle events do not require sensor changes.
                        else -> Unit
                    }
                }

                // Register the lifecycle observer.
                //
                // The observer will receive lifecycle changes from the
                // current activity for as long as this effect remains active.
                lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

                // If the activity is already started, begin monitoring immediately.
                //
                // A lifecycle observer only receives future events, so this check
                // handles the case where the activity is already active when
                // the effect is created.
                if (
                    lifecycleOwner.lifecycle.currentState.isAtLeast(
                        Lifecycle.State.STARTED
                    ) &&
                    themePreference == ThemePreference.AUTOMATIC &&
                    ambientLightSensor.isAvailable
                ) {
                    ambientLightSensor.start { isDark ->
                        sensorDarkTheme = isDark
                    }
                }

                // Remove the lifecycle observer and stop the sensor when this effect ends.
                //
                // This cleanup runs when the theme preference changes,
                // the lifecycle owner changes or the composable leaves composition.
                //
                // It prevents the sensor listener and observer from remaining
                // registered after they are no longer needed.
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
                    ambientLightSensor.stop()
                }
            }

            // Determines the effective theme.
            //
            // Automatic uses the latest theme decision from the light sensor.
            // Manual Light and Dark preferences always override the sensor.
            //
            // This separates the user's preference from the sensor's reading.
            val darkTheme = when (themePreference) {
                ThemePreference.AUTOMATIC -> sensorDarkTheme
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            // Applies the application's shared Material 3 theme.
            //
            // Passing darkTheme allows the theme implementation to select
            // the appropriate colours, typography and component styling.
            //
            // All composables inside this block receive the selected theme
            // through Compose's MaterialTheme system.
            DnDCampaignCompanionTheme(
                darkTheme = darkTheme
            ) {

                // Updates the system bar appearance to match the selected theme.
                //
                // SideEffect runs after successful recomposition, making it
                // suitable for synchronising Compose state with external
                // objects such as the Android Window.
                SideEffect {

                    // Allows the application background to extend behind system bars.
                    //
                    // The UI must then account for system bar insets so
                    // interactive content is not obscured.
                    WindowCompat.setDecorFitsSystemWindows(
                        window,
                        false
                    )

                    // Controls whether the system bar icons are dark or light.
                    //
                    // Dark icons are easier to read against the light parchment theme.
                    // Light icons are used against the darker Ember theme.
                    val windowInsetsController =
                        WindowInsetsControllerCompat(
                            window,
                            window.decorView
                        )

                    // true requests dark status bar icons.
                    // This is the opposite of the application's dark theme setting.
                    windowInsetsController.isAppearanceLightStatusBars =
                        !darkTheme

                    // Applies the same icon contrast decision to the navigation bar.
                    windowInsetsController.isAppearanceLightNavigationBars =
                        !darkTheme
                }

                // Creates and remembers the navigation controller.
                //
                // NavController manages navigation between the application's screens,
                // including the back stack and destination changes.
                //
                // rememberNavController keeps the controller stable across
                // recompositions instead of creating a new one each time.
                val navController = rememberNavController()

                // Creates the dice roller ViewModel and provides its repository.
                //
                // viewModel() retains the ViewModel across recompositions
                // and associates its lifetime with the current ViewModelStoreOwner.
                //
                // The factory supplies dependencies that the ViewModel
                // needs to access its data and business logic.
                val diceRollViewModel: DiceRollViewModel = viewModel(
                    factory = DiceRollViewModelFactory(
                        diceRollRepository =
                            appContainer.diceRollRepository
                    )
                )

                // Creates the profile ViewModel and provides the dependencies
                // it needs to manage user profiles and the active profile selection.
                //
                // The repository handles profile data, while DataStore
                // stores which profile is currently active.
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModelFactory(
                        userProfileRepository =
                            appContainer.userProfileRepository,
                        activeProfileDataStore =
                            appContainer.activeProfileDataStore
                    )
                )

                // Creates the campaign ViewModel and provides the repositories
                // and DataStore needed to manage campaigns, memberships and characters.
                //
                // Multiple repositories are injected because campaign operations
                // may need to coordinate campaign records, members, profiles
                // and character assignments.
                val campaignViewModel: CampaignViewModel = viewModel(
                    factory = CampaignViewModelFactory(
                        campaignRepository =
                            appContainer.campaignRepository,
                        campaignMembershipRepository =
                            appContainer.campaignMembershipRepository,
                        activeProfileDataStore =
                            appContainer.activeProfileDataStore,
                        userProfileRepository =
                            appContainer.userProfileRepository,
                        campaignCharacterRepository =
                            appContainer.campaignCharacterRepository,
                        characterRepository =
                            appContainer.characterRepository
                    )
                )

                // Creates the character ViewModel and provides access to saved characters
                // and the currently selected user profile.
                //
                // This allows character operations to be performed through
                // the ViewModel rather than directly from the UI.
                val characterViewModel: CharacterViewModel = viewModel(
                    factory = CharacterViewModelFactory(
                        characterRepository =
                            appContainer.characterRepository,
                        activeProfileDataStore =
                            appContainer.activeProfileDataStore
                    )
                )

                // Creates the session ViewModel and provides access to sessions,
                // photo storage, campaign photos and the currently selected profile.
                //
                // The ViewModel coordinates session-related data and operations,
                // while the repositories and storage manager handle persistence.
                val sessionViewModel: SessionViewModel = viewModel(
                    factory = SessionViewModelFactory(
                        sessionRepository =
                            appContainer.sessionRepository,
                        activeProfileDataStore =
                            appContainer.activeProfileDataStore,
                        campaignPhotoRepository =
                            appContainer.campaignPhotoRepository,
                        photoStorageManager =
                            appContainer.photoStorageManager
                    )
                )

                // Creates the notification settings ViewModel and provides
                // access to the saved reminder preferences and session repository.
                //
                // The ViewModel manages notification settings and coordinates
                // refreshing session reminders when those settings change.
                val notificationSettingsViewModel: NotificationSettingsViewModel =
                    viewModel(
                        factory = NotificationSettingsViewModelFactory(
                            activeProfileDataStore =
                                appContainer.activeProfileDataStore,
                            sessionRepository =
                                appContainer.sessionRepository
                        )
                    )

                // Creates the theme settings ViewModel and provides
                // access to the saved application theme preference.
                //
                // This ViewModel manages the stored Light, Dark or Automatic choice.
                val themeSettingsViewModel: ThemeSettingsViewModel =
                    viewModel(
                        factory = ThemeSettingsViewModelFactory(
                            activeProfileDataStore =
                                appContainer.activeProfileDataStore
                        )
                    )

                // Observes the profile ViewModel's UI state.
                //
                // collectAsState converts the ViewModel's StateFlow into
                // Compose state, allowing the UI to react automatically
                // when the active profile, profile list or loading state changes.
                //
                // The by keyword allows the current state to be accessed directly
                // without writing profileUiState.value each time.
                val profileUiState by
                profileViewModel.uiState.collectAsState()

                // Runs whenever the active profile ID, available profiles
                // or loading state changes.
                //
                // LaunchedEffect starts a coroutine tied to the composable's
                // lifecycle and restarts it when one of its keys changes.
                //
                // This keeps the stored active profile selection valid.
                LaunchedEffect(
                    profileUiState.activeProfileId,
                    profileUiState.profiles,
                    profileUiState.isLoading
                ) {
                    val activeProfileId =
                        profileUiState.activeProfileId

                    // Checks whether the selected profile still exists.
                    //
                    // The check is only performed after profile loading finishes
                    // and when there is an active profile ID to validate.
                    //
                    // If the selected profile cannot be found, the active profile
                    // selection is cleared so the app does not continue using
                    // a profile that no longer exists.
                    if (
                        !profileUiState.isLoading &&
                        activeProfileId != null &&
                        profileUiState.profiles.none {
                            it.id == activeProfileId
                        }
                    ) {
                        profileViewModel.clearActiveProfile()
                    }
                }

                // Displays the application background behind all screens.
                //
                // The background automatically changes when the theme changes.
                // Placing navigation and Scaffold inside this composable allows
                // the background artwork to remain visible throughout the app.
                DnDThemedBackground {

                    // Scaffold provides the main layout structure for the application
                    // and supplies the padding needed to account for system bars.
                    //
                    // Its transparent background allows the themed artwork
                    // to remain visible behind the screen content.
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    ) { innerPadding ->

                        // Displays a loading indicator while the profile information
                        // is being retrieved from the database and DataStore.
                        //
                        // The innerPadding ensures the loading content respects
                        // the available space around the system bars.
                        if (profileUiState.isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {

                            // Checks whether the selected active profile exists
                            // in the list of profiles retrieved by the database and DataStore.
                            //
                            // A non-null ID alone is not enough: the profile must
                            // also exist in the currently loaded profile collection.
                            val hasValidActiveProfile =
                                profileUiState.profiles.any {
                                    it.id == profileUiState.activeProfileId
                                }

                            // Determines which screen should be displayed first.
                            //
                            // Users with a valid active profile go to their campaigns.
                            // Otherwise, they are taken to profile selection.
                            //
                            // This ensures the user chooses or creates a profile
                            // before accessing profile-dependent campaign features.
                            val startDestination =
                                if (hasValidActiveProfile) {
                                    Screen.CAMPAIGNS
                                } else {
                                    Screen.PROFILE_SELECTION
                                }

                            // Sets up the application's navigation graph.
                            //
                            // The shared ViewModels are passed into navigation so
                            // the relevant screens can access their data and operations.
                            //
                            // Passing the same instances allows different screens
                            // to share state and operations through their ViewModels.
                            //
                            // The modifier applies Scaffold's content padding
                            // to the navigation content.
                            AppNavigation(
                                navController = navController,
                                diceRollViewModel = diceRollViewModel,
                                profileViewModel = profileViewModel,
                                campaignViewModel = campaignViewModel,
                                characterViewModel = characterViewModel,
                                sessionViewModel = sessionViewModel,
                                notificationSettingsViewModel =
                                    notificationSettingsViewModel,
                                themeSettingsViewModel =
                                    themeSettingsViewModel,
                                startDestination = startDestination,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
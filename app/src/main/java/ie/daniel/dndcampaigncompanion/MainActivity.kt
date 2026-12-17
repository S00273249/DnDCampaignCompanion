package ie.daniel.dndcampaigncompanion

import android.graphics.Color as AndroidColor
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
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allows the application content to draw behind system bars.
        // The UI can then handle system bar insets to use the available screen space.
        enableEdgeToEdge()

        // Retrieves the shared AppContainer from the custom Application class.
        // This provides access to the repositories and DataStore used by the ViewModels.
        val appContainer =
            (application as DndCampaignApplication).appContainer

        // Creates the ambient light sensor manager for automatic theme selection.
        val ambientLightSensor = AmbientLightSensor(this)

        // Sets up the Jetpack Compose interface using the application's theme.
        setContent {

            // Observes the saved application theme preference.
            val themePreference by appContainer.activeProfileDataStore
                .themePreference.collectAsState(
                    initial = ThemePreference.AUTOMATIC
                )

            // Remembers the theme selected by the ambient light sensor.
            // Automatic initially defaults to Ember Dark until a sensor reading is received.
            var sensorDarkTheme by remember {
                mutableStateOf(true)
            }

            // Observes the lifecycle of the current activity.
            val lifecycleOwner = LocalLifecycleOwner.current

            // Starts or stops sensor monitoring depending on the selected theme preference
            // and whether the application is currently active.
            DisposableEffect(
                themePreference,
                lifecycleOwner
            ) {
                // Handles activity lifecycle events while Automatic mode is active.
                val lifecycleObserver = LifecycleEventObserver { _, event ->

                    when (event) {
                        // Start monitoring when the activity becomes active.
                        Lifecycle.Event.ON_START -> {
                            if (
                                themePreference == ThemePreference.AUTOMATIC &&
                                ambientLightSensor.isAvailable
                            ) {
                                ambientLightSensor.start { isDark ->
                                    sensorDarkTheme = isDark
                                }
                            }
                        }

                        // Stop monitoring when the activity moves into the background.
                        Lifecycle.Event.ON_STOP -> {
                            ambientLightSensor.stop()
                        }

                        else -> Unit
                    }
                }

                // Register the lifecycle observer.
                lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

                // If the activity is already started, begin monitoring immediately.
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
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
                    ambientLightSensor.stop()
                }
            }

            // Determines the effective theme.
            // Manual Light and Dark preferences always override the sensor.
            val darkTheme = when (themePreference) {
                ThemePreference.AUTOMATIC -> sensorDarkTheme
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            DnDCampaignCompanionTheme(
                darkTheme = darkTheme
            ) {

                // Updates the system bar appearance to match the selected theme.
                // This prevents Android's status bar and navigation bar from
                // displaying a bright background when the application is in light mode.
                SideEffect {
                    // Allows the application background to extend behind system bars.
                    WindowCompat.setDecorFitsSystemWindows(
                        window,
                        false
                    )

                    // Makes the system bar backgrounds transparent so the themed
                    // application background can be seen behind them.
                    window.statusBarColor = AndroidColor.TRANSPARENT
                    window.navigationBarColor = AndroidColor.TRANSPARENT

                    // Controls whether the system bar icons are dark or light.
                    // Dark icons are easier to read against the light parchment theme.
                    val windowInsetsController =
                        WindowInsetsControllerCompat(
                            window,
                            window.decorView
                        )

                    windowInsetsController.isAppearanceLightStatusBars =
                        !darkTheme

                    windowInsetsController.isAppearanceLightNavigationBars =
                        !darkTheme
                }

                // Creates and remembers the navigation controller.
                // This manages navigation between the application's screens.
                val navController = rememberNavController()

                // Creates the dice roller ViewModel and provides its repository.
                val diceRollViewModel: DiceRollViewModel = viewModel(
                    factory = DiceRollViewModelFactory(
                        diceRollRepository =
                            appContainer.diceRollRepository
                    )
                )

                // Creates the profile ViewModel and provides the dependencies
                // it needs to manage user profiles and the active profile selection.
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
                val themeSettingsViewModel: ThemeSettingsViewModel =
                    viewModel(
                        factory = ThemeSettingsViewModelFactory(
                            activeProfileDataStore =
                                appContainer.activeProfileDataStore
                        )
                    )

                // Observes the profile ViewModel's UI state.
                // The by keyword allows the current state to be accessed directly
                // and automatically updated when the ViewModel emits new values.
                val profileUiState by
                profileViewModel.uiState.collectAsState()

                // Runs whenever the active profile ID, available profiles
                // or loading state changes.
                // This keeps the stored active profile selection valid.
                LaunchedEffect(
                    profileUiState.activeProfileId,
                    profileUiState.profiles,
                    profileUiState.isLoading
                ) {
                    val activeProfileId =
                        profileUiState.activeProfileId

                    // Checks whether the selected profile still exists.
                    // If loading has finished but the selected profile cannot
                    // be found, the active profile selection is cleared.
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
                // The background automatically changes when the theme changes.
                DnDThemedBackground {

                    // Scaffold provides the main layout structure for the application
                    // and supplies the padding needed to account for system bars.
                    // Its transparent background allows the themed artwork to remain visible.
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    ) { innerPadding ->

                        // Displays a loading indicator while the profile information
                        // is being retrieved from the database and DataStore.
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
                            val hasValidActiveProfile =
                                profileUiState.profiles.any {
                                    it.id == profileUiState.activeProfileId
                                }

                            // Determines which screen should be displayed first.
                            // Users with a valid active profile go to their campaigns.
                            // Otherwise, they are taken to profile selection.
                            val startDestination =
                                if (hasValidActiveProfile) {
                                    Screen.CAMPAIGNS
                                } else {
                                    Screen.PROFILE_SELECTION
                                }

                            // Sets up the application's navigation graph.
                            // The shared ViewModels are passed into navigation so
                            // the relevant screens can access their data and operations.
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
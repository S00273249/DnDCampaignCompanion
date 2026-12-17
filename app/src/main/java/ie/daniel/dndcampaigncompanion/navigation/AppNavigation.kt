package ie.daniel.dndcampaigncompanion.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignCreationScreen
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignDetailsScreen
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignEditScreen
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignViewModel
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignsScreen
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CharacterAssignmentScreen
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.ManageCampaignMembersScreen
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterCreationScreen
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterDetailsScreen
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterEditScreen
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterListScreen
import ie.daniel.dndcampaigncompanion.feature.character.presentation.CharacterViewModel
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollScreen
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollViewModel
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileCreationScreen
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileEditScreen
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileManagementScreen
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileSelectionScreen
import ie.daniel.dndcampaigncompanion.feature.profile.presentation.ProfileViewModel
import ie.daniel.dndcampaigncompanion.feature.session.presentation.ActiveSessionScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionCreationScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionDetailsScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionViewModel
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionsScreen
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.NotificationSettingsScreen
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.NotificationSettingsViewModel
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.ThemeSettingsScreen
import ie.daniel.dndcampaigncompanion.feature.settings.presentation.ThemeSettingsViewModel

/**
 * Sets up navigation between the different screens in the application.
 *
 * Receives the shared ViewModels and NavController so that screens can
 * access application data and navigate to other destinations.
 *
 * Each composable defines a navigation destination and provides its screen
 * with the ViewModel and callbacks it needs.
 *
 * The NavController manages the navigation back stack, allowing the app
 * to move between screens and return to previous destinations.
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    diceRollViewModel: DiceRollViewModel,
    profileViewModel: ProfileViewModel,
    campaignViewModel: CampaignViewModel,
    characterViewModel: CharacterViewModel,
    sessionViewModel: SessionViewModel,
    notificationSettingsViewModel: NotificationSettingsViewModel,
    themeSettingsViewModel: ThemeSettingsViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.PROFILE_SELECTION
) {
    // NavHost contains all available destinations and controls which screen is displayed.
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize()
    ) {
        // The user selects an existing profile or chooses to create a new one.
        composable(Screen.PROFILE_SELECTION) {
            ProfileSelectionScreen(
                viewModel = profileViewModel,
                onProfileSelected = {
                    // Once a profile is selected, move to campaigns and remove
                    // profile selection from the back stack.
                    navController.navigate(Screen.CAMPAIGNS) {
                        popUpTo(Screen.PROFILE_SELECTION) {
                            inclusive = true
                        }
                    }
                },
                onCreateProfile = {
                    navController.navigate(Screen.PROFILE_CREATION)
                }
            )
        }

        // Profile creation can be opened from profile selection or profile management.
        composable(Screen.PROFILE_CREATION) {
            ProfileCreationScreen(
                viewModel = profileViewModel,
                onProfileCreated = {
                    // If profile creation was opened from management, return there.
                    // Otherwise, continue to the campaigns screen after creating a profile.
                    if (
                        navController.previousBackStackEntry
                            ?.destination?.route == Screen.PROFILE_MANAGEMENT
                    ) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.CAMPAIGNS) {
                            popUpTo(Screen.PROFILE_SELECTION) {
                                inclusive = true
                            }
                        }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        // Profile IDs are passed through the navigation route so the edit screen
        // knows which profile should be loaded.
        composable(
            route = Screen.PROFILE_EDIT,
            arguments = listOf(
                navArgument("profileId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val profileId =
                backStackEntry.arguments?.getString("profileId")

            // Check that the required ID was supplied before opening the screen.
            if (profileId != null) {
                ProfileEditScreen(
                    viewModel = profileViewModel,
                    profileId = profileId,
                    onSaved = {
                        navController.popBackStack()
                    },
                    onCancel = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Profile not found")
            }
        }

        composable(Screen.PROFILE_MANAGEMENT) {
            ProfileManagementScreen(
                viewModel = profileViewModel,
                onSwitchProfile = { profileId ->
                    // Update the active profile in the ViewModel before
                    // navigating to campaigns for the newly selected profile.
                    profileViewModel.selectProfile(profileId)

                    // Remove profile management from the back stack so Back
                    // does not return to the previous profile management screen.
                    navController.navigate(Screen.CAMPAIGNS) {
                        popUpTo(Screen.PROFILE_MANAGEMENT) {
                            inclusive = true
                        }
                    }
                },
                onEditProfile = { profileId ->
                    navController.navigate(
                        Screen.profileEdit(profileId)
                    )
                },
                onCreateProfile = {
                    navController.navigate(Screen.PROFILE_CREATION)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Main campaigns screen. It acts as a starting point for the
        // campaign, character, profile and application settings features.
        composable(Screen.CAMPAIGNS) {
            CampaignsScreen(
                campaignViewModel = campaignViewModel,
                profileViewModel = profileViewModel,
                onManageProfiles = {
                    navController.navigate(Screen.PROFILE_MANAGEMENT)
                },
                onCreateCampaign = {
                    navController.navigate(Screen.CAMPAIGN_CREATION)
                },
                onCampaignSelected = { campaignId ->
                    navController.navigate(
                        Screen.campaignDetails(campaignId)
                    )
                },
                onOpenCharacters = {
                    navController.navigate(Screen.CHARACTERS)
                },
                onManageNotifications = {
                    navController.navigate(Screen.NOTIFICATION_SETTINGS)
                },
                onManageThemePreference = {
                    navController.navigate(Screen.THEME_SETTINGS)
                }
            )
        }

        // Displays the global notification settings screen.
        composable(Screen.NOTIFICATION_SETTINGS) {
            NotificationSettingsScreen(
                viewModel = notificationSettingsViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Displays the global application theme settings screen.
        composable(Screen.THEME_SETTINGS) {
            ThemeSettingsScreen(
                viewModel = themeSettingsViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CAMPAIGN_CREATION) {
            CampaignCreationScreen(
                campaignViewModel = campaignViewModel,
                onCampaignCreated = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Campaign IDs are passed as route arguments so the details screen
        // can load the correct campaign from the ViewModel.
        composable(
            route = Screen.CAMPAIGN_DETAILS,
            arguments = listOf(
                navArgument("campaignId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val campaignId =
                backStackEntry.arguments?.getString("campaignId")

            if (campaignId != null) {
                CampaignDetailsScreen(
                    campaignViewModel = campaignViewModel,
                    campaignId = campaignId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onEditCampaign = { selectedCampaignId ->
                        navController.navigate(
                            Screen.campaignEdit(selectedCampaignId)
                        )
                    },
                    onManageMembers = { selectedCampaignId ->
                        navController.navigate(
                            Screen.campaignMemberManagement(selectedCampaignId)
                        )
                    },
                    onManageCharacter = { selectedCampaignId ->
                        navController.navigate(
                            Screen.campaignCharacterAssignment(selectedCampaignId)
                        )
                    },
                    onOpenSessions = { selectedCampaignId ->
                        navController.navigate(
                            Screen.sessions(selectedCampaignId)
                        )
                    }
                )
            } else {
                PlaceholderScreen("Campaign not found")
            }
        }

        composable(
            route = Screen.CAMPAIGN_EDIT,
            arguments = listOf(
                navArgument("campaignId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val campaignId =
                backStackEntry.arguments?.getString("campaignId")

            if (campaignId != null) {
                CampaignEditScreen(
                    campaignId = campaignId,
                    campaignViewModel = campaignViewModel,
                    onCampaignUpdated = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Campaign not found")
            }
        }

        composable(
            route = Screen.CAMPAIGN_MEMBER_MANAGEMENT,
            arguments = listOf(
                navArgument("campaignId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val campaignId =
                backStackEntry.arguments?.getString("campaignId")

            if (campaignId != null) {
                ManageCampaignMembersScreen(
                    campaignViewModel = campaignViewModel,
                    campaignId = campaignId,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Campaign not found")
            }
        }

        composable(
            route = Screen.CAMPAIGN_CHARACTER_ASSIGNMENT,
            arguments = listOf(
                navArgument("campaignId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val campaignId =
                backStackEntry.arguments?.getString("campaignId")

            if (campaignId != null) {
                CharacterAssignmentScreen(
                    campaignViewModel = campaignViewModel,
                    campaignId = campaignId,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Campaign not found")
            }
        }

        composable(Screen.CHARACTERS) {
            CharacterListScreen(
                viewModel = characterViewModel,
                onCreateCharacter = {
                    navController.navigate(Screen.CHARACTER_CREATION)
                },
                onCharacterSelected = { characterId ->
                    navController.navigate(
                        Screen.characterDetails(characterId)
                    )
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CHARACTER_CREATION) {
            CharacterCreationScreen(
                viewModel = characterViewModel,
                onCharacterCreated = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Character IDs are passed between destinations to identify
        // which character should be displayed or edited.
        composable(
            route = Screen.CHARACTER_DETAILS,
            arguments = listOf(
                navArgument("characterId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val characterId =
                backStackEntry.arguments?.getString("characterId")

            if (characterId != null) {
                CharacterDetailsScreen(
                    viewModel = characterViewModel,
                    characterId = characterId,
                    onEditCharacter = { selectedCharacterId ->
                        navController.navigate(
                            Screen.characterEdit(selectedCharacterId)
                        )
                    },
                    onCharacterDeleted = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Character not found")
            }
        }

        composable(
            route = Screen.CHARACTER_EDIT,
            arguments = listOf(
                navArgument("characterId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val characterId =
                backStackEntry.arguments?.getString("characterId")

            if (characterId != null) {
                CharacterEditScreen(
                    viewModel = characterViewModel,
                    characterId = characterId,
                    onCharacterUpdated = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Character not found")
            }
        }

        // The campaign ID determines which campaign's sessions are displayed.
        // The campaign's membership role is also used to determine whether
        // the current user is a Dungeon Master.
        composable(
            route = Screen.SESSIONS,
            arguments = listOf(
                navArgument("campaignId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val campaignId =
                backStackEntry.arguments?.getString("campaignId")

            // Observe the campaign ViewModel's state so Compose can update
            // this screen when campaign or membership information changes.
            val campaignState by campaignViewModel.uiState.collectAsState()

            // Find the selected campaign and retrieve the active profile's
            // membership information for that campaign.
            val campaignMembership = campaignState.campaigns.firstOrNull {
                it.campaign.id == campaignId
            }?.membership

            // The role is passed to the sessions screen so it can provide
            // the appropriate functionality for a DM or regular player.
            val isDungeonMaster =
                campaignMembership?.role == CampaignRole.DM

            if (campaignId != null) {
                SessionsScreen(
                    sessionViewModel = sessionViewModel,
                    campaignId = campaignId,
                    isDungeonMaster = isDungeonMaster,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSessionSelected = { sessionId ->
                        navController.navigate(
                            Screen.sessionDetails(sessionId)
                        )
                    },
                    onCreateSession = {
                        navController.navigate(
                            Screen.sessionCreation(campaignId)
                        )
                    }
                )
            } else {
                PlaceholderScreen("Campaign not found")
            }
        }

        composable(
            route = Screen.SESSION_CREATION,
            arguments = listOf(
                navArgument("campaignId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val campaignId =
                backStackEntry.arguments?.getString("campaignId")

            if (campaignId != null) {
                SessionCreationScreen(
                    sessionViewModel = sessionViewModel,
                    campaignId = campaignId,
                    onSessionCreated = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Campaign not found")
            }
        }

        // Session IDs are passed through the route so the details screen
        // can load the correct session.
        composable(
            route = Screen.SESSION_DETAILS,
            arguments = listOf(
                navArgument("sessionId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val sessionId =
                backStackEntry.arguments?.getString("sessionId")

            if (sessionId != null) {
                SessionDetailsScreen(
                    sessionViewModel = sessionViewModel,
                    sessionId = sessionId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onStartSession = {
                        navController.navigate(
                            Screen.activeSession(sessionId)
                        )
                    },
                    onEnterSession = {
                        navController.navigate(
                            Screen.activeSession(sessionId)
                        )
                    }
                )
            } else {
                PlaceholderScreen("Session not found")
            }
        }

        // The dice roller uses its shared ViewModel so its state and
        // roll history can be retained as the user navigates through the app.
        composable(Screen.DICE_ROLLER) {
            DiceRollScreen(
                viewModel = diceRollViewModel
            )
        }

        // This destination is currently a placeholder for a future feature.
        composable(Screen.CAMPAIGN_GALLERY) {
            PlaceholderScreen("Campaign Gallery")
        }

        // The active session receives the session ID and shared ViewModels
        // needed to manage session activities, encounters and dice rolls.
        composable(
            route = Screen.ACTIVE_SESSION,
            arguments = listOf(
                navArgument("sessionId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val sessionId =
                backStackEntry.arguments?.getString("sessionId")

            if (sessionId != null) {
                ActiveSessionScreen(
                    sessionId = sessionId,
                    sessionViewModel = sessionViewModel,
                    campaignViewModel = campaignViewModel,
                    diceRollViewModel = diceRollViewModel,
                    onExitSession = {
                        navController.popBackStack()
                    }
                )
            } else {
                PlaceholderScreen("Session not found")
            }
        }
    }
}

/**
 * Displays a simple message in the centre of the screen.
 *
 * Used as a fallback when a required navigation argument is missing,
 * or for destinations that have not yet been fully implemented.
 */
@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
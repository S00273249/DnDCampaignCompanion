package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.daniel.dndcampaigncompanion.DndCampaignApplication
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.data.local.entity.PhotoSource
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignViewModel
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollViewModel
import ie.daniel.dndcampaigncompanion.feature.encounter.presentation.EncounterViewModel
import ie.daniel.dndcampaigncompanion.feature.encounter.presentation.EncounterViewModelFactory
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.ActiveSessionContent
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.ActiveSessionHeader
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.ActiveSessionLandscapeHeader
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.ActiveSessionLandscapeNavigation
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.ActiveSessionNavigation
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.CampaignCameraScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.components.SessionProfileOption

@Composable
fun ActiveSessionScreen(
    sessionId: String,
    sessionViewModel: SessionViewModel,
    campaignViewModel: CampaignViewModel,
    diceRollViewModel: DiceRollViewModel,
    onExitSession: () -> Unit
) {
    // Provides access to the application-level dependency container.
    // Repositories are shared across the app and injected into ViewModels through factories.
    val context = LocalContext.current
    val appContainer =
        (context.applicationContext as DndCampaignApplication).appContainer

    // Creates the Journal ViewModel using the repository responsible for session notes.
    // The ViewModel is scoped to this navigation destination and manages the journal state.
    val journalViewModel: JournalViewModel = viewModel(
        factory = JournalViewModelFactory(
            sessionNoteRepository = appContainer.sessionNoteRepository
        )
    )

    // Creates the Character ViewModel using the campaign character repositories.
    // This is separate from the ViewModel used for character creation and management.
    val characterViewModel: CharacterViewModel = viewModel(
        factory = CharacterViewModelFactory(
            characterRepository = appContainer.characterRepository,
            campaignCharacterRepository = appContainer.campaignCharacterRepository,
            characterDetailsRepository = appContainer.campaignCharacterDetailsRepository
        )
    )

    // Creates the Encounter ViewModel using the shared encounter repository.
    // It manages encounter state and combat actions while the session is active.
    val encounterViewModel: EncounterViewModel = viewModel(
        factory = EncounterViewModelFactory(
            encounterRepository = appContainer.encounterRepository,
            diceRollRepository = appContainer.diceRollRepository
        )
    )

    // Loads the requested session whenever the session ID changes.
    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    // Collects ViewModel StateFlows as Compose state.
    // Compose automatically recomposes the screen when these values change.
    val sessionState by sessionViewModel.uiState.collectAsState()
    val campaignState by campaignViewModel.uiState.collectAsState()
    val campaignDetailsState by campaignViewModel.detailsUiState.collectAsState()
    val campaignPhotosState by sessionViewModel.campaignPhotosUiState.collectAsState()
    val operationState by sessionViewModel.operationUiState.collectAsState()

    // Extracts the loaded session for easier access throughout the screen.
    val session = sessionState.session

    // Reads the actual dimensions of the current Compose window.
    // containerSize is measured in pixels and reflects the available window area.
    // Comparing its width and height determines whether the layout is landscape.
    val containerSize = LocalWindowInfo.current.containerSize
    val isLandscape = containerSize.width > containerSize.height

    // Once the session has loaded, fetches its campaign details and gallery photos.
    // The campaign ID is used as the effect key so these loads run again if the campaign changes.
    LaunchedEffect(session?.campaignId) {
        session?.campaignId?.let { campaignId ->
            campaignViewModel.loadCampaignDetails(campaignId)
            sessionViewModel.loadCampaignPhotos(campaignId)
        }
    }

    // Remembers which profile is currently being used within this session.
    // The session ID key resets this selection when entering a different session.
    var selectedSessionProfileId by rememberSaveable(sessionId) {
        mutableStateOf<String?>(null)
    }

    // Defaults the session profile to the currently active app profile.
    // Only sets the default while no session profile has been selected.
    LaunchedEffect(sessionId, campaignState.activeProfileId) {
        if (selectedSessionProfileId == null) {
            selectedSessionProfileId = campaignState.activeProfileId
        }
    }

    // Loads the private journal notes belonging to the selected profile.
    // Changing profiles reloads the notes for that profile within the current session.
    LaunchedEffect(sessionId, selectedSessionProfileId) {
        selectedSessionProfileId?.let { userId ->
            journalViewModel.loadNotes(
                sessionId = sessionId,
                userId = userId
            )
        }
    }

    // Finds the selected profile's campaign membership.
    // Membership provides the user's campaign role and associated character information.
    val selectedSessionMember = campaignDetailsState.members.firstOrNull {
        it.membership.userId == selectedSessionProfileId
    }

    // Determines whether the selected profile is a DM or a player.
    // This role controls which session destinations and features are available.
    val selectedSessionRole = selectedSessionMember?.membership?.role
    val isDungeonMaster = selectedSessionRole == CampaignRole.DM

    // Loads encounter data only when the selected profile is a DM
    // and both the campaign ID and DM profile ID are available.
    LaunchedEffect(
        session?.campaignId,
        sessionId,
        selectedSessionProfileId,
        selectedSessionRole
    ) {
        val campaignId = session?.campaignId
        val dmUserId = selectedSessionProfileId

        if (
            selectedSessionRole == CampaignRole.DM &&
            !campaignId.isNullOrBlank() &&
            !dmUserId.isNullOrBlank()
        ) {
            encounterViewModel.loadSession(
                campaignId = campaignId,
                sessionId = sessionId,
                dmUserId = dmUserId
            )
        }
    }

    // Converts campaign membership information into the simpler profile options
    // expected by the session profile switcher in the header.
    val sessionProfiles = campaignDetailsState.members.map { member ->
        SessionProfileOption(
            userId = member.membership.userId,
            username = member.profile?.username ?: "Unknown Profile",
            characterName = member.character?.name,
            role = member.membership.role
        )
    }

    // Creates a lookup from profile IDs to usernames.
    // This is useful when displaying gallery photos with the name of their uploader.
    val uploaderUsernames = campaignDetailsState.members.associate { member ->
        member.membership.userId to (member.profile?.username ?: "Unknown User")
    }

    // Builds the navigation destinations according to the selected profile's role.
    // Players see their character and journal, while DMs see session management tools.
    // The gallery is available to both roles.
    val destinations = when (selectedSessionRole) {
        CampaignRole.DM -> listOf(
            ActiveSessionDestination.SESSION,
            ActiveSessionDestination.PARTY,
            ActiveSessionDestination.NOTES,
            ActiveSessionDestination.TOOLS,
            ActiveSessionDestination.GALLERY
        )

        CampaignRole.PLAYER -> listOf(
            ActiveSessionDestination.CHARACTER,
            ActiveSessionDestination.JOURNAL,
            ActiveSessionDestination.DICE,
            ActiveSessionDestination.GALLERY
        )

        // No destinations are shown until a valid campaign role is available.
        null -> emptyList()
    }

    // Remembers the currently displayed session section.
    // The selected destination is restored when the device rotates within the session.
    var selectedDestination by rememberSaveable(sessionId) {
        mutableStateOf(ActiveSessionDestination.CHARACTER)
    }

    // Tracks which profile has already triggered the default destination selection.
    // This prevents the default from being repeatedly applied during recomposition.
    var lastHandledProfileId by rememberSaveable(sessionId) {
        mutableStateOf<String?>(null)
    }

    // Controls whether the full camera screen is displayed instead of session content.
    var showCamera by rememberSaveable(sessionId) {
        mutableStateOf(false)
    }

    // When the selected profile changes, opens the appropriate starting section.
    // DMs start at Session and players start at Character.
    LaunchedEffect(selectedSessionProfileId, selectedSessionRole) {
        if (
            selectedSessionProfileId != null &&
            selectedSessionRole != null &&
            lastHandledProfileId != selectedSessionProfileId
        ) {
            selectedDestination = when (selectedSessionRole) {
                CampaignRole.DM -> ActiveSessionDestination.SESSION
                CampaignRole.PLAYER -> ActiveSessionDestination.CHARACTER
            }

            lastHandledProfileId = selectedSessionProfileId
        }
    }

    // Handles deliberate navigation to the Dice Roller.
    // Resets its session-entry state only when navigating into Dice from another section.
    // This avoids resetting the dice state when the screen is recomposed or rotated.
    fun selectDestination(destination: ActiveSessionDestination) {
        if (
            destination == ActiveSessionDestination.DICE &&
            selectedDestination != ActiveSessionDestination.DICE
        ) {
            diceRollViewModel.resetForSessionEntry()
        }

        selectedDestination = destination
    }

    // Displays the dedicated camera screen when the user chooses to capture or import a photo.
    if (showCamera) {
        CampaignCameraScreen(
            // Saves captured photos to the session gallery under the selected profile.
            onPhotoCaptured = { uri ->
                selectedSessionMember?.membership?.userId?.let { userId ->
                    sessionViewModel.recordSessionPhoto(
                        sessionId = sessionId,
                        userId = userId,
                        imageUri = uri,
                        source = PhotoSource.CAMERA
                    )
                }

                // Returns to the session screen after the capture callback.
                showCamera = false
            },
            // Saves imported photos using the same gallery flow, but records their source as IMPORT.
            onPhotoImported = { uri ->
                selectedSessionMember?.membership?.userId?.let { userId ->
                    sessionViewModel.recordSessionPhoto(
                        sessionId = sessionId,
                        userId = userId,
                        imageUri = uri,
                        source = PhotoSource.IMPORT
                    )
                }

                showCamera = false
            },
            // Allows the user to leave the camera screen without saving a photo.
            onBack = {
                showCamera = false
            }
        )
    } else {
        // Scaffold provides the main session layout and handles system window insets.
        Scaffold(
            containerColor = Color.Transparent,
            // In landscape, only horizontal and bottom safe areas are applied here.
            // In portrait, the full safe drawing insets are used.
            contentWindowInsets = if (isLandscape) {
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            } else {
                WindowInsets.safeDrawing
            },
            // Portrait navigation appears at the bottom of the screen.
            // Landscape uses a navigation rail beside the active content instead.
            bottomBar = {
                if (!isLandscape) {
                    ActiveSessionNavigation(
                        destinations = destinations,
                        selectedDestination = selectedDestination,
                        isDungeonMaster = isDungeonMaster,
                        onDestinationSelected = { destination ->
                            selectDestination(destination)
                        }
                    )
                }
            }
        ) { innerPadding ->
            // Keeps the header at the top and the active content below it.
            // Scaffold's inner padding prevents content from overlapping system bars or navigation.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Uses the original decorative header in portrait and a
                // compact header in landscape to save vertical space.
                // Both headers allow profile switching and exiting the session.
                if (isLandscape) {
                    ActiveSessionLandscapeHeader(
                        sessionTitle = session?.title ?: "Active Session",
                        selectedSessionRole = selectedSessionRole,
                        selectedUsername = selectedSessionMember?.profile?.username
                            ?: "Select Profile",
                        profiles = sessionProfiles,
                        onProfileSelected = { profileId ->
                            selectedSessionProfileId = profileId
                        },
                        onExitSession = onExitSession
                    )
                } else {
                    ActiveSessionHeader(
                        sessionTitle = session?.title ?: "Active Session",
                        selectedSessionRole = selectedSessionRole,
                        selectedUsername = selectedSessionMember?.profile?.username
                            ?: "Select Profile",
                        profiles = sessionProfiles,
                        onProfileSelected = { profileId ->
                            selectedSessionProfileId = profileId
                        },
                        onExitSession = onExitSession
                    )
                }

                // In landscape, places the navigation rail beside the main
                // content instead of underneath it.
                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        ActiveSessionLandscapeNavigation(
                            destinations = destinations,
                            selectedDestination = selectedDestination,
                            isDungeonMaster = isDungeonMaster,
                            onDestinationSelected = { destination ->
                                selectDestination(destination)
                            }
                        )

                        // Gives the active screen all remaining horizontal space.
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            // Displays the content for the selected session destination.
                            // Shared ViewModels and callbacks allow each section to perform
                            // actions without directly managing the overall session navigation.
                            ActiveSessionContent(
                                isLoading = sessionState.isLoading || campaignDetailsState.isLoading,
                                sessionExists = session != null,
                                hasSelectedMember = selectedSessionMember != null,
                                selectedDestination = selectedDestination,
                                isDungeonMaster = isDungeonMaster,
                                currentUserId = selectedSessionMember?.membership?.userId.orEmpty(),
                                campaignId = session?.campaignId.orEmpty(),
                                session = session,
                                operationState = operationState,
                                campaignMembers = campaignDetailsState.members,
                                campaignPhotos = campaignPhotosState.photos,
                                uploaderUsernames = uploaderUsernames,
                                photosLoading = campaignPhotosState.isLoading,
                                photoErrorMessage = campaignPhotosState.errorMessage,
                                diceRollViewModel = diceRollViewModel,
                                journalViewModel = journalViewModel,
                                characterViewModel = characterViewModel,
                                encounterViewModel = encounterViewModel,
                                // Completes the session for the selected profile.
                                onCompleteSession = {
                                    sessionViewModel.completeSession(
                                        sessionId = sessionId,
                                        userId = selectedSessionMember?.membership?.userId.orEmpty(),
                                        onSuccess = {}
                                    )
                                },
                                // Records a camera photo in the campaign gallery.
                                onPhotoCaptured = { uri ->
                                    selectedSessionMember?.membership?.userId?.let { userId ->
                                        sessionViewModel.recordSessionPhoto(
                                            sessionId = sessionId,
                                            userId = userId,
                                            imageUri = uri,
                                            source = PhotoSource.CAMERA
                                        )
                                    }
                                },
                                // Records an imported photo in the campaign gallery.
                                onPhotoImported = { uri ->
                                    selectedSessionMember?.membership?.userId?.let { userId ->
                                        sessionViewModel.recordSessionPhoto(
                                            sessionId = sessionId,
                                            userId = userId,
                                            imageUri = uri,
                                            source = PhotoSource.IMPORT
                                        )
                                    }
                                },
                                // Deletes a gallery photo using the selected profile's user ID.
                                onDeletePhoto = { photoId ->
                                    selectedSessionMember?.membership?.userId?.let { userId ->
                                        sessionViewModel.deleteCampaignPhoto(
                                            photoId = photoId,
                                            userId = userId
                                        )
                                    }
                                },
                                // Opens the dedicated camera screen.
                                onOpenCamera = {
                                    showCamera = true
                                },
                                // Returns to the default section for the selected role.
                                onBack = {
                                    selectedDestination = if (isDungeonMaster) {
                                        ActiveSessionDestination.SESSION
                                    } else {
                                        ActiveSessionDestination.CHARACTER
                                    }
                                }
                            )
                        }
                    }
                } else {
                    // Preserves the existing portrait content layout.
                    // The active destination takes up the remaining space below the header.
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        // Displays the same session content and callbacks as landscape.
                        // Only the surrounding navigation and layout change with orientation.
                        ActiveSessionContent(
                            isLoading = sessionState.isLoading || campaignDetailsState.isLoading,
                            sessionExists = session != null,
                            hasSelectedMember = selectedSessionMember != null,
                            selectedDestination = selectedDestination,
                            isDungeonMaster = isDungeonMaster,
                            currentUserId = selectedSessionMember?.membership?.userId.orEmpty(),
                            campaignId = session?.campaignId.orEmpty(),
                            session = session,
                            operationState = operationState,
                            campaignMembers = campaignDetailsState.members,
                            campaignPhotos = campaignPhotosState.photos,
                            uploaderUsernames = uploaderUsernames,
                            photosLoading = campaignPhotosState.isLoading,
                            photoErrorMessage = campaignPhotosState.errorMessage,
                            diceRollViewModel = diceRollViewModel,
                            journalViewModel = journalViewModel,
                            characterViewModel = characterViewModel,
                            encounterViewModel = encounterViewModel,
                            // Completes the session for the selected profile.
                            onCompleteSession = {
                                sessionViewModel.completeSession(
                                    sessionId = sessionId,
                                    userId = selectedSessionMember?.membership?.userId.orEmpty(),
                                    onSuccess = {}
                                )
                            },
                            // Records a camera photo in the campaign gallery.
                            onPhotoCaptured = { uri ->
                                selectedSessionMember?.membership?.userId?.let { userId ->
                                    sessionViewModel.recordSessionPhoto(
                                        sessionId = sessionId,
                                        userId = userId,
                                        imageUri = uri,
                                        source = PhotoSource.CAMERA
                                    )
                                }
                            },
                            // Records an imported photo in the campaign gallery.
                            onPhotoImported = { uri ->
                                selectedSessionMember?.membership?.userId?.let { userId ->
                                    sessionViewModel.recordSessionPhoto(
                                        sessionId = sessionId,
                                        userId = userId,
                                        imageUri = uri,
                                        source = PhotoSource.IMPORT
                                    )
                                }
                            },
                            // Deletes a gallery photo using the selected profile's user ID.
                            onDeletePhoto = { photoId ->
                                selectedSessionMember?.membership?.userId?.let { userId ->
                                    sessionViewModel.deleteCampaignPhoto(
                                        photoId = photoId,
                                        userId = userId
                                    )
                                }
                            },
                            // Opens the dedicated camera screen.
                            onOpenCamera = {
                                showCamera = true
                            },
                            // Returns to the default section for the selected role.
                            onBack = {
                                selectedDestination = if (isDungeonMaster) {
                                    ActiveSessionDestination.SESSION
                                } else {
                                    ActiveSessionDestination.CHARACTER
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
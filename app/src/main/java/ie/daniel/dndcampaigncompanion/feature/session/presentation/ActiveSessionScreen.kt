package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
    val context = LocalContext.current
    val appContainer =
        (context.applicationContext as DndCampaignApplication).appContainer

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
    val encounterViewModel: EncounterViewModel = viewModel(
        factory = EncounterViewModelFactory(
            encounterRepository = appContainer.encounterRepository,
            diceRollRepository = appContainer.diceRollRepository
        )
    )

    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    val sessionState by sessionViewModel.uiState.collectAsState()
    val campaignState by campaignViewModel.uiState.collectAsState()
    val campaignDetailsState by campaignViewModel.detailsUiState.collectAsState()
    val campaignPhotosState by sessionViewModel.campaignPhotosUiState.collectAsState()
    val operationState by sessionViewModel.operationUiState.collectAsState()

    val session = sessionState.session

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    LaunchedEffect(session?.campaignId) {
        session?.campaignId?.let { campaignId ->
            campaignViewModel.loadCampaignDetails(campaignId)
            sessionViewModel.loadCampaignPhotos(campaignId)
        }
    }

    var selectedSessionProfileId by rememberSaveable(sessionId) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(sessionId, campaignState.activeProfileId) {
        if (selectedSessionProfileId == null) {
            selectedSessionProfileId = campaignState.activeProfileId
        }
    }

    // Loads the private notes belonging to the currently selected session profile.
    // Changing profiles automatically loads that profile's own notes.
    LaunchedEffect(sessionId, selectedSessionProfileId) {
        selectedSessionProfileId?.let { userId ->
            journalViewModel.loadNotes(
                sessionId = sessionId,
                userId = userId
            )
        }
    }

    val selectedSessionMember = campaignDetailsState.members.firstOrNull {
        it.membership.userId == selectedSessionProfileId
    }

    val selectedSessionRole = selectedSessionMember?.membership?.role
    val isDungeonMaster = selectedSessionRole == CampaignRole.DM

    // Loads encounters for the currently selected DM profile and session.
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

    val sessionProfiles = campaignDetailsState.members.map { member ->
        SessionProfileOption(
            userId = member.membership.userId,
            username = member.profile?.username ?: "Unknown Profile",
            characterName = member.character?.name,
            role = member.membership.role
        )
    }

    val uploaderUsernames = campaignDetailsState.members.associate { member ->
        member.membership.userId to (member.profile?.username ?: "Unknown User")
    }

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

        null -> emptyList()
    }

    var selectedDestination by rememberSaveable(sessionId) {
        mutableStateOf(ActiveSessionDestination.CHARACTER)
    }

    var lastHandledProfileId by rememberSaveable(sessionId) {
        mutableStateOf<String?>(null)
    }

    var showCamera by rememberSaveable(sessionId) {
        mutableStateOf(false)
    }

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

    // Reset the Dice Roller's current screen whenever the Dice destination
    // becomes selected. The ViewModel preserves dice, modifier and history.
    LaunchedEffect(selectedDestination) {
        if (selectedDestination == ActiveSessionDestination.DICE) {
            diceRollViewModel.resetForSessionEntry()
        }
    }

    if (showCamera) {
        CampaignCameraScreen(
            onPhotoCaptured = { uri ->
                selectedSessionMember?.membership?.userId?.let { userId ->
                    sessionViewModel.recordSessionPhoto(
                        sessionId = sessionId,
                        userId = userId,
                        imageUri = uri,
                        source = PhotoSource.CAMERA
                    )
                }

                showCamera = false
            },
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
            onBack = {
                showCamera = false
            }
        )
    } else {
        Scaffold(
            contentWindowInsets = if (isLandscape) {
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            } else {
                WindowInsets.safeDrawing
            },
            bottomBar = {
                ActiveSessionNavigation(
                    destinations = destinations,
                    selectedDestination = selectedDestination,
                    isDungeonMaster = isDungeonMaster,
                    onDestinationSelected = { destination ->
                        selectedDestination = destination
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(
                        horizontal = if (isLandscape) 12.dp else 16.dp,
                        vertical = if (isLandscape) 0.dp else 2.dp
                    )
            ) {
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

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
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
                        onCompleteSession = {
                            sessionViewModel.completeSession(
                                sessionId = sessionId,
                                userId = selectedSessionMember?.membership?.userId.orEmpty(),
                                onSuccess = {}
                            )
                        },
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
                        onDeletePhoto = { photoId ->
                            selectedSessionMember?.membership?.userId?.let { userId ->
                                sessionViewModel.deleteCampaignPhoto(
                                    photoId = photoId,
                                    userId = userId
                                )
                            }
                        },
                        onOpenCamera = {
                            showCamera = true
                        },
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
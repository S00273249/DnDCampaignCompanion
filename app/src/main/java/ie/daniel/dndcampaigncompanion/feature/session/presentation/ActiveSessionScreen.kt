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
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.data.local.entity.PhotoSource
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignViewModel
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
    onExitSession: () -> Unit
) {
    // Loads the selected session when the screen is opened.
    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    // Observes session, campaign and campaign-member information.
    val sessionState by sessionViewModel.uiState.collectAsState()
    val campaignState by campaignViewModel.uiState.collectAsState()
    val campaignDetailsState by campaignViewModel.detailsUiState.collectAsState()
    val campaignPhotosState by sessionViewModel.campaignPhotosUiState.collectAsState()

    val session = sessionState.session

    // Determines whether the device is currently in landscape orientation.
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    // Loads campaign members when the session's campaign becomes available.
    LaunchedEffect(session?.campaignId) {
        session?.campaignId?.let { campaignId ->
            campaignViewModel.loadCampaignDetails(campaignId)
            sessionViewModel.loadCampaignPhotos(campaignId)
        }
    }

    // Tracks the profile selected specifically for this session.
    var selectedSessionProfileId by rememberSaveable(sessionId) {
        mutableStateOf<String?>(null)
    }

    // Initially selects the app's active profile when entering the session.
    LaunchedEffect(sessionId, campaignState.activeProfileId) {
        if (selectedSessionProfileId == null) {
            selectedSessionProfileId = campaignState.activeProfileId
        }
    }

    // Retrieves the currently selected campaign member.
    val selectedSessionMember = campaignDetailsState.members.firstOrNull {
        it.membership.userId == selectedSessionProfileId
    }

    // The selected session profile determines the role.
    val selectedSessionRole = selectedSessionMember?.membership?.role

    val isDungeonMaster = selectedSessionRole == CampaignRole.DM

    // Converts campaign members into the simpler data used by the profile switcher.
    val sessionProfiles = campaignDetailsState.members.map { member ->
        SessionProfileOption(
            userId = member.membership.userId,
            username = member.profile?.username ?: "Unknown Profile",
            characterName = member.character?.name,
            role = member.membership.role
        )
    }

    // Maps campaign member IDs to usernames for displaying photo uploaders.
    val uploaderUsernames = campaignDetailsState.members.associate { member ->
        member.membership.userId to (member.profile?.username ?: "Unknown User")
    }

    // Defines destinations based on the currently selected profile's role.
    val destinations = when (selectedSessionRole) {
        CampaignRole.DM -> listOf(
            ActiveSessionDestination.SESSION,
            ActiveSessionDestination.PARTY,
            ActiveSessionDestination.JOURNAL,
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

    // Tracks the currently selected destination and preserves it during rotation.
    var selectedDestination by rememberSaveable(sessionId) {
        mutableStateOf(ActiveSessionDestination.CHARACTER)
    }

    // Remembers which profile last triggered a navigation reset.
    var lastHandledProfileId by rememberSaveable(sessionId) {
        mutableStateOf<String?>(null)
    }

    // Tracks whether the full-screen camera is currently open.
    var showCamera by rememberSaveable(sessionId) {
        mutableStateOf(false)
    }

    // Resets the destination only when the selected profile actually changes.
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

    // Displays the camera separately from the normal session interface.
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
                // Shared session header.
                // This remains visible regardless of the selected destination.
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

                // Gives the selected destination the remaining available screen height.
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
                        campaignPhotos = campaignPhotosState.photos,
                        uploaderUsernames = uploaderUsernames,
                        photosLoading = campaignPhotosState.isLoading,
                        photoErrorMessage = campaignPhotosState.errorMessage,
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
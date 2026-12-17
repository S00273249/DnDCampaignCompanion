package ie.daniel.dndcampaigncompanion.feature.session.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.PhotoStorageManager
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.PhotoSource
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionEntity
import ie.daniel.dndcampaigncompanion.data.repository.CampaignPhotoRepository
import ie.daniel.dndcampaigncompanion.data.repository.SessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Holds the sessions belonging to a campaign displayed by the UI.
// State objects group related values together so the UI can observe
// loading, error and data changes through a single StateFlow.
data class SessionsUiState(
    val sessions: List<SessionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Holds the session information displayed by the UI.
// A nullable session allows the state to represent a session that
// has not loaded yet or could not be found.
data class SessionUiState(
    val session: SessionEntity? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Tracks the progress and any errors when performing session operations.
// Used for actions such as starting, completing or cancelling a session.
data class SessionOperationUiState(
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
)

// Tracks the progress and any errors when creating a session.
// Kept separate from other operations so creation has its own UI state.
data class SessionCreationUiState(
    val isCreating: Boolean = false,
    val errorMessage: String? = null
)

// Tracks the progress and any errors when saving a session photo.
data class SessionPhotoUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

// Holds the campaign photos displayed in the gallery.
// Also tracks loading, deletion progress and any errors.
data class CampaignPhotosUiState(
    val photos: List<CampaignPhotoEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isDeleting: Boolean = false
)

/**
 * Manages session-related data and operations for the presentation layer.
 *
 * Connects the SessionRepository and active profile DataStore to the UI.
 * Exposes observable session information and handles session lifecycle
 * operations requested by the screens.
 *
 * The ViewModel survives configuration changes such as device rotation,
 * allowing its state to remain available while the UI is recreated.
 */
class SessionViewModel(
    // Repositories handle database access and business rules.
    private val sessionRepository: SessionRepository,
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val campaignPhotoRepository: CampaignPhotoRepository,
    private val photoStorageManager: PhotoStorageManager
) : ViewModel() {

    // Mutable StateFlows are private so only this ViewModel can update them.
    // The UI receives read-only StateFlows and observes changes automatically.
    private val _sessionsUiState = MutableStateFlow(SessionsUiState())
    val sessionsUiState: StateFlow<SessionsUiState> =
        _sessionsUiState.asStateFlow()

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private val _operationUiState = MutableStateFlow(SessionOperationUiState())
    val operationUiState: StateFlow<SessionOperationUiState> =
        _operationUiState.asStateFlow()

    private val _sessionCreationUiState =
        MutableStateFlow(SessionCreationUiState())
    val sessionCreationUiState: StateFlow<SessionCreationUiState> =
        _sessionCreationUiState.asStateFlow()

    private val _photoUiState = MutableStateFlow(SessionPhotoUiState())
    val photoUiState: StateFlow<SessionPhotoUiState> =
        _photoUiState.asStateFlow()

    private val _campaignPhotosUiState =
        MutableStateFlow(CampaignPhotosUiState())
    val campaignPhotosUiState: StateFlow<CampaignPhotosUiState> =
        _campaignPhotosUiState.asStateFlow()

    // Jobs keep track of ongoing database observations.
    // Cancelling an old job prevents multiple collectors from continuing
    // to observe data when the user switches to another campaign or session.
    private var sessionsJob: Job? = null
    private var sessionJob: Job? = null
    private var campaignPhotosJob: Job? = null

    // Observes all sessions belonging to a campaign.
    // The UI automatically receives updates whenever the database changes.
    fun loadCampaignSessions(campaignId: String) {
        // Stop observing the previous campaign before loading this one.
        sessionsJob?.cancel()

        // viewModelScope automatically cancels this coroutine when
        // the ViewModel is cleared, such as when its owner is finished.
        sessionsJob = viewModelScope.launch {
            // Reset the state so the UI displays loading for the new campaign.
            _sessionsUiState.value = SessionsUiState()

            try {
                // collect keeps listening to the repository Flow.
                // Database changes are emitted as new session lists.
                sessionRepository.getCampaignSessions(campaignId)
                    .collect { sessions ->
                        _sessionsUiState.value = SessionsUiState(
                            sessions = sessions,
                            isLoading = false
                        )
                    }
            } catch (exception: CancellationException) {
                // Coroutine cancellation is expected when changing campaigns
                // or clearing the ViewModel, so it must not become a UI error.
                throw exception
            } catch (exception: Exception) {
                // Any other failure is exposed through the UI state.
                _sessionsUiState.value = SessionsUiState(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load campaign sessions."
                )
            }
        }
    }

    // Observes a session using its unique ID.
    // The UI receives updates whenever the session changes in the database.
    fun loadSession(sessionId: String) {
        // Stop observing the previously selected session.
        sessionJob?.cancel()

        sessionJob = viewModelScope.launch {
            // Clear the previous session while the new one is loading.
            _uiState.value = SessionUiState()

            try {
                // The repository Flow keeps the session details up to date.
                sessionRepository.observeSessionById(sessionId)
                    .collect { session ->
                        _uiState.value = SessionUiState(
                            session = session,
                            isLoading = false,
                            // A null result means the requested session no longer exists.
                            errorMessage = if (session == null) {
                                "Session not found."
                            } else {
                                null
                            }
                        )
                    }
            } catch (exception: CancellationException) {
                // Preserve normal coroutine cancellation behaviour.
                throw exception
            } catch (exception: Exception) {
                _uiState.value = SessionUiState(
                    isLoading = false,
                    errorMessage = exception.message
                        ?: "Unable to load session."
                )
            }
        }
    }

    // Observes all photos belonging to a campaign.
    // The UI automatically receives updates whenever photos are added or removed.
    fun loadCampaignPhotos(campaignId: String) {
        // Cancel the previous gallery observation if the campaign changes.
        campaignPhotosJob?.cancel()

        campaignPhotosJob = viewModelScope.launch {
            // Start with an empty loading state for the selected campaign.
            _campaignPhotosUiState.value = CampaignPhotosUiState()

            try {
                campaignPhotoRepository.getCampaignPhotos(campaignId)
                    .collect { photos ->
                        // copy() updates only the supplied properties,
                        // preserving any other values in the existing state.
                        _campaignPhotosUiState.value =
                            _campaignPhotosUiState.value.copy(
                                photos = photos,
                                isLoading = false,
                                errorMessage = null
                            )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Keep the existing state but stop loading and expose the error.
                _campaignPhotosUiState.value =
                    _campaignPhotosUiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to load campaign photos."
                    )
            }
        }
    }

    // Deletes a campaign photo and its stored image.
    // The repository checks whether the user is allowed to delete the photo.
    fun deleteCampaignPhoto(
        photoId: String,
        userId: String
    ) {
        // This is a one-off operation rather than a long-running Flow,
        // so it does not need its own stored Job.
        viewModelScope.launch {
            _campaignPhotosUiState.value =
                _campaignPhotosUiState.value.copy(
                    isDeleting = true,
                    errorMessage = null
                )

            try {
                // Retrieves the photo so its stored image URI is available
                // before the database record is deleted.
                val photo = campaignPhotoRepository.getPhotoById(photoId)
                    ?: throw IllegalArgumentException("Photo not found.")

                // Deletes the database record after checking the user's permissions.
                campaignPhotoRepository.deletePhoto(
                    photoId = photoId,
                    userId = userId
                )

                // Deletes the image file after the database record is removed.
                photoStorageManager.deleteImage(photo.imageUri)

                // Clear the deletion progress once both operations succeed.
                _campaignPhotosUiState.value =
                    _campaignPhotosUiState.value.copy(
                        isDeleting = false,
                        errorMessage = null
                    )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Stop the progress indicator and expose the failure to the UI.
                _campaignPhotosUiState.value =
                    _campaignPhotosUiState.value.copy(
                        isDeleting = false,
                        errorMessage = exception.message
                            ?: "Unable to delete photo."
                    )
            }
        }
    }

    // Records a captured or imported image in the current session.
    // The image has already been copied into permanent storage by the camera screen.
    fun recordSessionPhoto(
        sessionId: String,
        userId: String,
        imageUri: Uri,
        source: PhotoSource
    ) {
        viewModelScope.launch {
            _photoUiState.value = SessionPhotoUiState(isSaving = true)

            try {
                // A profile is required to associate the photo with its uploader.
                require(userId.isNotBlank()) {
                    "No session profile is selected."
                }

                // Retrieves the current session and its campaign.
                // The session state was loaded earlier by the screen.
                val session = _uiState.value.session
                    ?: throw IllegalArgumentException("Session not found.")

                // Prevent saving a photo against a different session
                // from the one currently displayed by this ViewModel.
                require(session.id == sessionId) {
                    "The selected session does not match the current session."
                }

                // Saves the existing image URI and its details in the database.
                // The image file itself is already stored permanently.
                campaignPhotoRepository.uploadPhoto(
                    campaignId = session.campaignId,
                    userId = userId,
                    imageUri = imageUri.toString(),
                    sessionId = sessionId,
                    source = source
                )

                // Reset the photo state after successful database insertion.
                _photoUiState.value = SessionPhotoUiState()
            } catch (exception: CancellationException) {
                // Removes the stored image if the database operation is cancelled.
                // This prevents a file remaining without a corresponding database record.
                photoStorageManager.deleteImage(imageUri.toString())
                throw exception
            } catch (exception: Exception) {
                // Removes the stored image if saving its database record fails.
                photoStorageManager.deleteImage(imageUri.toString())

                // The UI can display this message and allow the user to retry.
                _photoUiState.value = SessionPhotoUiState(
                    errorMessage = exception.message
                        ?: "Unable to save photo. Please try again."
                )
            }
        }
    }

    // Creates a new planned session for a campaign.
    // Only the campaign's current Dungeon Master can create sessions.
    fun createSession(
        campaignId: String,
        title: String,
        scheduledAt: Long,
        description: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            // Tell the UI that creation is in progress.
            _sessionCreationUiState.value =
                SessionCreationUiState(isCreating = true)

            try {
                // Retrieves the currently selected profile from DataStore.
                // first() reads the current value and then completes,
                // unlike collect(), which would continue observing changes.
                val activeProfileId =
                    activeProfileDataStore.activeProfileId.first()

                require(!activeProfileId.isNullOrBlank()) {
                    "No active profile is selected."
                }

                // Delegates session creation and validation to the repository.
                // The repository is responsible for enforcing business rules.
                sessionRepository.createSession(
                    campaignId = campaignId,
                    userId = activeProfileId,
                    title = title,
                    scheduledAt = scheduledAt,
                    description = description
                )

                // Clears the creation state after successful creation.
                _sessionCreationUiState.value =
                    SessionCreationUiState()

                // Notifies the screen that the session was created.
                // The screen can close the form or navigate elsewhere.
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Exposes the error to the creation screen.
                _sessionCreationUiState.value =
                    SessionCreationUiState(
                        errorMessage = exception.message
                            ?: "Unable to create session. Please try again."
                    )
            }
        }
    }

    // Starts a planned session.
    // The currently selected profile is passed to the repository
    // so it can verify that the user is authorised to start it.
    fun startSession(sessionId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            // Show processing state while the repository performs the operation.
            _operationUiState.value =
                SessionOperationUiState(isProcessing = true)

            try {
                // Retrieves the currently selected profile.
                val activeProfileId =
                    activeProfileDataStore.activeProfileId.first()

                require(!activeProfileId.isNullOrBlank()) {
                    "No active profile is selected."
                }

                // Repository handles session status validation and persistence.
                sessionRepository.startSession(
                    sessionId = sessionId,
                    userId = activeProfileId
                )

                // Clear the operation state and notify the screen on success.
                _operationUiState.value = SessionOperationUiState()
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // The UI can display the error and allow another attempt.
                _operationUiState.value = SessionOperationUiState(
                    errorMessage = exception.message
                        ?: "Unable to start session. Please try again."
                )
            }
        }
    }

    // Marks a session as completed.
    // The user ID is supplied by the calling screen so the repository
    // can check the user's permissions before updating the session.
    fun completeSession(
        sessionId: String,
        userId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _operationUiState.value =
                SessionOperationUiState(isProcessing = true)

            try {
                // Do not allow the operation to proceed without a profile.
                require(userId.isNotBlank()) {
                    "No session profile is selected."
                }

                // Repository handles permission checks and the status update.
                sessionRepository.completeSession(
                    sessionId = sessionId,
                    userId = userId
                )

                // Reset the operation state and notify the screen.
                _operationUiState.value = SessionOperationUiState()
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _operationUiState.value = SessionOperationUiState(
                    errorMessage = exception.message
                        ?: "Unable to complete session. Please try again."
                )
            }
        }
    }

    // Cancels a planned session.
    // Only the campaign's Dungeon Master can cancel sessions.
    fun cancelSession(sessionId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationUiState.value =
                SessionOperationUiState(isProcessing = true)

            try {
                // Retrieves the currently selected profile.
                val activeProfileId =
                    activeProfileDataStore.activeProfileId.first()

                require(!activeProfileId.isNullOrBlank()) {
                    "No active profile is selected."
                }

                // Delegates session cancellation and validation to the repository.
                sessionRepository.cancelSession(
                    sessionId = sessionId,
                    userId = activeProfileId
                )

                // Clears the operation state after successful cancellation.
                _operationUiState.value = SessionOperationUiState()

                // Notifies the screen that the session was cancelled.
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Exposes the error to the screen.
                _operationUiState.value = SessionOperationUiState(
                    errorMessage = exception.message
                        ?: "Unable to cancel session. Please try again."
                )
            }
        }
    }
}
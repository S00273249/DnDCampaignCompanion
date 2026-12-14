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
data class SessionsUiState(
    val sessions: List<SessionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Holds the session information displayed by the UI.
data class SessionUiState(
    val session: SessionEntity? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Tracks the progress and any errors when performing session operations.
data class SessionOperationUiState(
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
)

// Tracks the progress and any errors when creating a session.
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
 */
class SessionViewModel(
    private val sessionRepository: SessionRepository,
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val campaignPhotoRepository: CampaignPhotoRepository,
    private val photoStorageManager: PhotoStorageManager
) : ViewModel() {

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

    private var sessionsJob: Job? = null
    private var sessionJob: Job? = null
    private var campaignPhotosJob: Job? = null

    // Observes all sessions belonging to a campaign.
    // The UI automatically receives updates whenever the database changes.
    fun loadCampaignSessions(campaignId: String) {
        sessionsJob?.cancel()
        sessionsJob = viewModelScope.launch {
            _sessionsUiState.value = SessionsUiState()

            try {
                sessionRepository.getCampaignSessions(campaignId)
                    .collect { sessions ->
                        _sessionsUiState.value = SessionsUiState(
                            sessions = sessions,
                            isLoading = false
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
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
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            _uiState.value = SessionUiState()

            try {
                sessionRepository.observeSessionById(sessionId)
                    .collect { session ->
                        _uiState.value = SessionUiState(
                            session = session,
                            isLoading = false,
                            errorMessage = if (session == null) {
                                "Session not found."
                            } else {
                                null
                            }
                        )
                    }
            } catch (exception: CancellationException) {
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
        campaignPhotosJob?.cancel()
        campaignPhotosJob = viewModelScope.launch {
            _campaignPhotosUiState.value = CampaignPhotosUiState()

            try {
                campaignPhotoRepository.getCampaignPhotos(campaignId)
                    .collect { photos ->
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
        viewModelScope.launch {
            _campaignPhotosUiState.value =
                _campaignPhotosUiState.value.copy(
                    isDeleting = true,
                    errorMessage = null
                )

            try {
                // Retrieves the photo so its stored image can be deleted afterwards.
                val photo = campaignPhotoRepository.getPhotoById(photoId)
                    ?: throw IllegalArgumentException("Photo not found.")

                // Deletes the database record after checking the user's permissions.
                campaignPhotoRepository.deletePhoto(
                    photoId = photoId,
                    userId = userId
                )

                // Deletes the image file after the database record is removed.
                photoStorageManager.deleteImage(photo.imageUri)

                _campaignPhotosUiState.value =
                    _campaignPhotosUiState.value.copy(
                        isDeleting = false,
                        errorMessage = null
                    )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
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
                require(userId.isNotBlank()) {
                    "No session profile is selected."
                }

                // Retrieves the current session and its campaign.
                val session = _uiState.value.session
                    ?: throw IllegalArgumentException("Session not found.")

                require(session.id == sessionId) {
                    "The selected session does not match the current session."
                }

                // Saves the existing image URI and its details in the database.
                campaignPhotoRepository.uploadPhoto(
                    campaignId = session.campaignId,
                    userId = userId,
                    imageUri = imageUri.toString(),
                    sessionId = sessionId,
                    source = source
                )

                _photoUiState.value = SessionPhotoUiState()
            } catch (exception: CancellationException) {
                // Removes the stored image if the database operation is cancelled.
                photoStorageManager.deleteImage(imageUri.toString())
                throw exception
            } catch (exception: Exception) {
                // Removes the stored image if saving its database record fails.
                photoStorageManager.deleteImage(imageUri.toString())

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
            _sessionCreationUiState.value =
                SessionCreationUiState(isCreating = true)

            try {
                // Retrieves the currently selected profile.
                val activeProfileId =
                    activeProfileDataStore.activeProfileId.first()

                require(!activeProfileId.isNullOrBlank()) {
                    "No active profile is selected."
                }

                // Delegates session creation and validation to the repository.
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

    fun startSession(sessionId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationUiState.value =
                SessionOperationUiState(isProcessing = true)

            try {
                val activeProfileId =
                    activeProfileDataStore.activeProfileId.first()

                require(!activeProfileId.isNullOrBlank()) {
                    "No active profile is selected."
                }

                sessionRepository.startSession(
                    sessionId = sessionId,
                    userId = activeProfileId
                )

                _operationUiState.value = SessionOperationUiState()
                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _operationUiState.value = SessionOperationUiState(
                    errorMessage = exception.message
                        ?: "Unable to start session. Please try again."
                )
            }
        }
    }

    fun completeSession(sessionId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationUiState.value =
                SessionOperationUiState(isProcessing = true)

            try {
                val activeProfileId =
                    activeProfileDataStore.activeProfileId.first()

                require(!activeProfileId.isNullOrBlank()) {
                    "No active profile is selected."
                }

                sessionRepository.completeSession(
                    sessionId = sessionId,
                    userId = activeProfileId
                )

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

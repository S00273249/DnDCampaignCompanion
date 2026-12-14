package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionNoteEntity
import ie.daniel.dndcampaigncompanion.data.repository.SessionNoteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class JournalUiState(
    val notes: List<SessionNoteEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val sessionId: String? = null,
    val userId: String? = null
)

/**
 * Manages the current player's session journal.
 *
 * Notes are loaded using both the session ID and selected profile ID.
 * Changing either value cancels the previous observation and loads
 * the notes belonging to the new session/profile combination.
 */
class JournalViewModel(
    private val sessionNoteRepository: SessionNoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    private var notesJob: Job? = null

    /**
     * Observes notes belonging to the supplied session and user.
     */
    fun loadNotes(
        sessionId: String,
        userId: String
    ) {
        if (
            sessionId.isBlank() ||
            userId.isBlank()
        ) {
            notesJob?.cancel()
            _uiState.value = JournalUiState(
                isLoading = false,
                errorMessage = "A session and profile must be selected."
            )
            return
        }

        // Avoid restarting the observation if the same profile
        // and session are already being observed.
        if (
            _uiState.value.sessionId == sessionId &&
            _uiState.value.userId == userId &&
            notesJob?.isActive == true
        ) {
            return
        }

        notesJob?.cancel()

        _uiState.value = JournalUiState(
            isLoading = true,
            sessionId = sessionId,
            userId = userId
        )

        notesJob = viewModelScope.launch {
            try {
                sessionNoteRepository.getSessionNotes(
                    sessionId = sessionId,
                    userId = userId
                ).collect { notes ->
                    // Ignore results if the selected profile or session
                    // has changed while this observation was running.
                    if (
                        _uiState.value.sessionId == sessionId &&
                        _uiState.value.userId == userId
                    ) {
                        _uiState.value = _uiState.value.copy(
                            notes = notes,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (
                    _uiState.value.sessionId == sessionId &&
                    _uiState.value.userId == userId
                ) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to load journal notes."
                    )
                }
            }
        }
    }

    /**
     * Creates a note for the currently selected session and user.
     */
    fun createNote(
        content: String,
        onSuccess: () -> Unit
    ) {
        val currentState = _uiState.value
        val sessionId = currentState.sessionId
        val userId = currentState.userId

        if (
            sessionId.isNullOrBlank() ||
            userId.isNullOrBlank()
        ) {
            _uiState.value = currentState.copy(
                errorMessage = "A session and profile must be selected."
            )
            return
        }

        if (content.isBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "Note content cannot be empty."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                sessionNoteRepository.createNote(
                    sessionId = sessionId,
                    userId = userId,
                    content = content
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to create note."
                )
            }
        }
    }

    /**
     * Updates an existing note belonging to the selected user.
     */
    fun updateNote(
        noteId: String,
        content: String,
        onSuccess: () -> Unit
    ) {
        val currentState = _uiState.value
        val userId = currentState.userId

        if (userId.isNullOrBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "A profile must be selected."
            )
            return
        }

        if (content.isBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "Note content cannot be empty."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                sessionNoteRepository.updateNote(
                    noteId = noteId,
                    userId = userId,
                    content = content
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                onSuccess()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to update note."
                )
            }
        }
    }

    /**
     * Deletes a note belonging to the currently selected user.
     */
    fun deleteNote(noteId: String) {
        val currentState = _uiState.value
        val userId = currentState.userId

        if (userId.isNullOrBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "A profile must be selected."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                sessionNoteRepository.deleteNote(
                    noteId = noteId,
                    userId = userId
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.message
                        ?: "Unable to delete note."
                )
            }
        }
    }

    /**
     * Clears an error displayed by the Journal interface.
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }
}

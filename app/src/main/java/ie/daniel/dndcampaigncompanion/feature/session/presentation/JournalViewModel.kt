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

/**
 * Holds the complete UI state for the session journal.
 *
 * The screen observes this state to display notes, loading indicators,
 * save progress and error messages.
 *
 * Keeping these values together in one data class allows the ViewModel
 * to update individual properties using copy() without replacing
 * the other existing state values.
 */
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
 *
 * The ViewModel communicates with the repository for database operations
 * and exposes its state to the Compose UI through StateFlow.
 */
class JournalViewModel(
    private val sessionNoteRepository: SessionNoteRepository
) : ViewModel() {

    // Mutable state used internally by the ViewModel.
    // StateFlow emits the latest state whenever its value changes.
    private val _uiState = MutableStateFlow(JournalUiState())

    // Exposes a read-only StateFlow so the UI can observe state
    // without being able to modify it directly.
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    // Holds the coroutine observing the current session's notes.
    // Keeping its Job allows the previous observation to be cancelled
    // when a different session or profile is selected.
    private var notesJob: Job? = null

    /**
     * Observes notes belonging to the supplied session and user.
     *
     * The repository returns a Flow, allowing the UI state to update
     * automatically whenever the stored notes change.
     */
    fun loadNotes(
        sessionId: String,
        userId: String
    ) {
        // Both IDs are required to identify which profile's notes
        // should be loaded for the current session.
        if (
            sessionId.isBlank() ||
            userId.isBlank()
        ) {
            // Stop observing any previously selected session/profile.
            notesJob?.cancel()

            // Reset the state so old notes are not displayed
            // when the current selection is invalid.
            _uiState.value = JournalUiState(
                isLoading = false,
                errorMessage = "A session and profile must be selected."
            )
            return
        }

        // Avoid restarting the observation if the same profile
        // and session are already being observed.
        // This prevents unnecessary repository subscriptions.
        if (
            _uiState.value.sessionId == sessionId &&
            _uiState.value.userId == userId &&
            notesJob?.isActive == true
        ) {
            return
        }

        // Cancel the previous observation before loading a new selection.
        notesJob?.cancel()

        // Reset the state for the new session/profile combination.
        // isLoading tells the UI to display a loading indicator.
        _uiState.value = JournalUiState(
            isLoading = true,
            sessionId = sessionId,
            userId = userId
        )

        // Launch the repository observation in viewModelScope.
        // This coroutine is automatically cancelled when the ViewModel
        // is cleared, such as when its owner is permanently removed.
        notesJob = viewModelScope.launch {
            try {
                sessionNoteRepository.getSessionNotes(
                    sessionId = sessionId,
                    userId = userId
                ).collect { notes ->
                    // Ignore results if the selected profile or session
                    // has changed while this observation was running.
                    // This prevents an older observation from replacing
                    // the notes belonging to the current selection.
                    if (
                        _uiState.value.sessionId == sessionId &&
                        _uiState.value.userId == userId
                    ) {
                        // copy() updates the note list and loading/error state
                        // while preserving the other existing state values.
                        _uiState.value = _uiState.value.copy(
                            notes = notes,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (exception: CancellationException) {
                // Cancellation is part of normal coroutine lifecycle handling.
                // Rethrowing it allows the coroutine to terminate correctly
                // instead of treating cancellation as an application error.
                throw exception
            } catch (exception: Exception) {
                // Only report the error if this is still the active
                // session/profile combination.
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
     *
     * The onSuccess callback allows the UI to close its editor
     * only after the repository operation has completed successfully.
     */
    fun createNote(
        content: String,
        onSuccess: () -> Unit
    ) {
        // Read the current selection from the ViewModel state.
        // This ensures the new note is associated with the active session
        // and profile rather than relying on values supplied by the UI.
        val currentState = _uiState.value
        val sessionId = currentState.sessionId
        val userId = currentState.userId

        // Prevent note creation when a session or profile is not selected.
        if (
            sessionId.isNullOrBlank() ||
            userId.isNullOrBlank()
        ) {
            _uiState.value = currentState.copy(
                errorMessage = "A session and profile must be selected."
            )
            return
        }

        // Reject empty or whitespace-only note content.
        if (content.isBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "Note content cannot be empty."
            )
            return
        }

        // Perform the database operation asynchronously.
        // viewModelScope keeps the coroutine tied to the ViewModel lifecycle.
        viewModelScope.launch {
            // Update the UI to show that a save operation is in progress.
            // Clear any previous error before attempting the operation.
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                // The repository handles creating and storing the note.
                sessionNoteRepository.createNote(
                    sessionId = sessionId,
                    userId = userId,
                    content = content
                )

                // Saving has finished successfully.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                // Notify the UI that creation succeeded.
                // The screen can use this to close the editor.
                onSuccess()
            } catch (exception: CancellationException) {
                // Rethrow cancellation so coroutine lifecycle handling
                // continues to work correctly.
                throw exception
            } catch (exception: Exception) {
                // Report the error and remove the saving indicator.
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
     *
     * The note ID identifies the record to update, while the user ID
     * ensures the operation is associated with the current profile.
     */
    fun updateNote(
        noteId: String,
        content: String,
        onSuccess: () -> Unit
    ) {
        // Retrieve the currently selected profile from the UI state.
        val currentState = _uiState.value
        val userId = currentState.userId

        // A profile is required to update a private journal note.
        if (userId.isNullOrBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "A profile must be selected."
            )
            return
        }

        // Prevent saving empty or whitespace-only content.
        if (content.isBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "Note content cannot be empty."
            )
            return
        }

        // Launch the update operation asynchronously.
        viewModelScope.launch {
            // Tell the UI that a save operation is running.
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                // Repository updates the existing note using its ID
                // and the selected user's ID.
                sessionNoteRepository.updateNote(
                    noteId = noteId,
                    userId = userId,
                    content = content
                )

                // Clear the saving state after a successful update.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )

                // Notify the UI that the update succeeded.
                onSuccess()
            } catch (exception: CancellationException) {
                // Rethrow coroutine cancellation rather than
                // handling it as an ordinary application error.
                throw exception
            } catch (exception: Exception) {
                // Stop showing progress and expose the update error.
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
     *
     * The repository handles the actual deletion.
     * The active notes Flow can then emit the updated list.
     */
    fun deleteNote(noteId: String) {
        // Retrieve the current profile so the deletion
        // is performed in the context of that user's journal.
        val currentState = _uiState.value
        val userId = currentState.userId

        // Prevent deletion when no profile is selected.
        if (userId.isNullOrBlank()) {
            _uiState.value = currentState.copy(
                errorMessage = "A profile must be selected."
            )
            return
        }

        // Perform the deletion asynchronously.
        viewModelScope.launch {
            // Display progress and clear any previous error.
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            try {
                // Requests deletion of the specified note
                // belonging to the current user.
                sessionNoteRepository.deleteNote(
                    noteId = noteId,
                    userId = userId
                )

                // Mark the operation as complete.
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = null
                )
            } catch (exception: CancellationException) {
                // Rethrow cancellation to preserve coroutine behaviour.
                throw exception
            } catch (exception: Exception) {
                // Stop showing progress and report the deletion error.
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
     *
     * This allows the UI to dismiss an old error when the user
     * starts a new operation or closes the editor.
     */
    fun clearError() {
        // copy() clears only the error message while preserving
        // the current notes, selection and operation state.
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }
}
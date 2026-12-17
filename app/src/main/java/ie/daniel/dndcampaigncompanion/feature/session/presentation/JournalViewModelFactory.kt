package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.SessionNoteRepository

/**
 * Creates JournalViewModel instances with their required dependencies.
 *
 * The repository is supplied by the application's shared AppContainer.
 */
class JournalViewModelFactory(
    private val sessionNoteRepository: SessionNoteRepository
) : ViewModelProvider.Factory {

    /**
     * Creates the requested ViewModel and supplies its dependencies.
     *
     * Android's ViewModelProvider uses this factory because
     * JournalViewModel requires a repository in its constructor
     * rather than having a parameterless constructor.
     */
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        // Checks whether the requested ViewModel type is compatible
        // with JournalViewModel before attempting to construct it.
        if (modelClass.isAssignableFrom(JournalViewModel::class.java)) {

            // The factory creates a JournalViewModel and injects
            // the repository it needs to access session notes.
            // The cast is necessary because create() must return
            // the generic ViewModel type requested by ViewModelProvider.
            @Suppress("UNCHECKED_CAST")
            return JournalViewModel(
                sessionNoteRepository = sessionNoteRepository
            ) as T
        }

        // Prevents the factory from silently creating an unsupported
        // ViewModel type if it is asked to handle another class.
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
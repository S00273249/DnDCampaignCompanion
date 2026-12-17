package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.PhotoStorageManager
import ie.daniel.dndcampaigncompanion.data.repository.CampaignPhotoRepository
import ie.daniel.dndcampaigncompanion.data.repository.SessionRepository

/**
 * Creates SessionViewModel instances with their required dependencies.
 *
 * Used when the ViewModel cannot be created using the default constructor
 * because it requires repositories and other dependencies.
 *
 * ViewModelProvider uses this factory to create the ViewModel when requested.
 */
class SessionViewModelFactory(
    // Dependencies are supplied by the part of the application
    // responsible for creating the factory.
    private val sessionRepository: SessionRepository,
    private val activeProfileDataStore: ActiveProfileDataStore,
    private val campaignPhotoRepository: CampaignPhotoRepository,
    private val photoStorageManager: PhotoStorageManager
) : ViewModelProvider.Factory {

    // Called by ViewModelProvider when a ViewModel instance is requested.
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Check whether the requested ViewModel is SessionViewModel
        // before attempting to create an instance of it.
        if (modelClass.isAssignableFrom(SessionViewModel::class.java)) {

            // The factory returns the requested generic ViewModel type.
            // The cast is unchecked because Kotlin cannot verify the generic
            // type at runtime, but the class check above ensures it is correct.
            @Suppress("UNCHECKED_CAST")
            return SessionViewModel(
                sessionRepository = sessionRepository,
                activeProfileDataStore = activeProfileDataStore,
                campaignPhotoRepository = campaignPhotoRepository,
                photoStorageManager = photoStorageManager
            ) as T
        }

        // Prevents the factory from silently creating an unsupported ViewModel type.
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
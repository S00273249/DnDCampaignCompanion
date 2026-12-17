package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.CampaignCharacterDetailsRepository
import ie.daniel.dndcampaigncompanion.data.repository.CampaignCharacterRepository
import ie.daniel.dndcampaigncompanion.data.repository.CharacterRepository

/**
 * Factory responsible for creating CharacterViewModel instances.
 *
 * The ViewModel requires repository dependencies in its constructor.
 * ViewModelProvider cannot automatically provide these custom dependencies,
 * so this factory creates the ViewModel and passes the required repositories.
 */
class CharacterViewModelFactory(
    private val characterRepository: CharacterRepository,
    private val campaignCharacterRepository: CampaignCharacterRepository,
    private val characterDetailsRepository: CampaignCharacterDetailsRepository
) : ViewModelProvider.Factory {

    // ViewModelProvider.Factory uses a generic return type.
    // The cast is necessary because the factory creates a specific ViewModel
    // and returns it as the requested generic type.
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Checks whether the requested ViewModel type can be created by this factory.
        if (modelClass.isAssignableFrom(CharacterViewModel::class.java)) {
            // Creates the ViewModel and injects its required repositories.
            // These dependencies allow it to load and update character data.
            return CharacterViewModel(
                characterRepository = characterRepository,
                campaignCharacterRepository = campaignCharacterRepository,
                characterDetailsRepository = characterDetailsRepository
            ) as T
        }

        // Prevents this factory from silently creating an unsupported ViewModel type.
        throw IllegalArgumentException("Unknown ViewModel class.")
    }
}
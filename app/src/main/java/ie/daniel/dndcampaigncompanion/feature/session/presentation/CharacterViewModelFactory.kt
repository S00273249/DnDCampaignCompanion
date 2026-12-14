package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ie.daniel.dndcampaigncompanion.data.repository.CampaignCharacterDetailsRepository
import ie.daniel.dndcampaigncompanion.data.repository.CampaignCharacterRepository
import ie.daniel.dndcampaigncompanion.data.repository.CharacterRepository

class CharacterViewModelFactory(
    private val characterRepository: CharacterRepository,
    private val campaignCharacterRepository: CampaignCharacterRepository,
    private val characterDetailsRepository: CampaignCharacterDetailsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharacterViewModel::class.java)) {
            return CharacterViewModel(
                characterRepository = characterRepository,
                campaignCharacterRepository = campaignCharacterRepository,
                characterDetailsRepository = characterDetailsRepository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class.")
    }
}

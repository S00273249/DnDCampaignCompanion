package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CharacterScreen(
    campaignId: String,
    userId: String,
    viewModel: CharacterViewModel,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    // Collects the latest character information from the ViewModel.
    val uiState by viewModel.uiState.collectAsState()

    // Loads the character assigned to this user whenever the campaign or profile changes.
    LaunchedEffect(campaignId, userId) {
        viewModel.loadCharacter(campaignId, userId)
    }

    when {
        // Shows a loading indicator while the character information is retrieved.
        uiState.isLoading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (onBack != null) {
                    TextButton(onClick = onBack) {
                        Text("← Back to Party")
                    }
                }

                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp)
                )
                Text("Loading character...")
            }
        }

        // Displays an error if the character could not be retrieved.
        uiState.errorMessage != null -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (onBack != null) {
                    TextButton(onClick = onBack) {
                        Text("← Back to Party")
                    }
                }

                Text(
                    text = uiState.errorMessage ?: "Unable to load character.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        // Displays the character once both the reusable character and campaign assignment are available.
        uiState.character != null && uiState.assignment != null -> {
            val character = uiState.character!!
            val assignment = uiState.assignment!!

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gives the DM a way to return to the Party list.
                if (onBack != null) {
                    item {
                        TextButton(onClick = onBack) {
                            Text("← Back to Party")
                        }
                    }
                }

                // Displays the character's name, species, class and background information.
                item {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = character.name,
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text(
                            text = listOfNotNull(
                                character.species,
                                character.characterClass,
                                character.subclass
                            ).joinToString(" • ").ifBlank { "Character" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = listOfNotNull(
                                character.background,
                                character.alignment
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Displays campaign-specific statistics and allows the player to edit them.
                item {
                    CharacterStatsSection(
                        assignment = assignment,
                        viewModel = viewModel
                    )
                }

                // Inventory appears before spells and character background.
                item {
                    CharacterInventorySection(
                        inventory = uiState.inventory,
                        viewModel = viewModel
                    )
                }

                // Displays the spells belonging to this campaign character.
                item {
                    CharacterSpellsSection(
                        spells = uiState.spells,
                        viewModel = viewModel
                    )
                }

                // Displays the character's description and backstory at the bottom.
                if (!character.description.isNullOrBlank() ||
                    !character.backstory.isNullOrBlank()
                ) {
                    item {
                        CharacterBackgroundSection(
                            description = character.description,
                            backstory = character.backstory
                        )
                    }
                }

                // Adds a little space after the final section.
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

// Displays the character's description and backstory.
@Composable
private fun CharacterBackgroundSection(
    description: String?,
    backstory: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Character Background",
                style = MaterialTheme.typography.titleLarge
            )

            // Only displays the description when one has been provided.
            description?.takeIf { it.isNotBlank() }?.let {
                Text(it)
            }

            // Only displays the backstory when one has been provided.
            backstory?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

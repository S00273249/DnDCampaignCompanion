package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedTextButtonColor

/**
 * Displays the character assigned to a specific profile within a campaign.
 *
 * The screen combines reusable character information with campaign-specific
 * statistics, inventory, spells and background details.
 *
 * Character data is loaded and managed by the CharacterViewModel.
 * An optional back callback allows this screen to be used inside
 * the DM's Party section as well as a standalone character destination.
 */
@Composable
fun CharacterScreen(
    campaignId: String,
    userId: String,
    viewModel: CharacterViewModel,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    // Collects the latest character information from the ViewModel.
    // Compose automatically recomposes the screen when the StateFlow changes.
    val uiState by viewModel.uiState.collectAsState()

    // Loads the character assigned to this user whenever the campaign or profile changes.
    // LaunchedEffect prevents the load operation from being triggered on every recomposition.
    LaunchedEffect(campaignId, userId) {
        viewModel.loadCharacter(campaignId, userId)
    }

    // Selects the appropriate background texture for the active theme.
    // Luminance measures how bright the background colour is, allowing the screen
    // to distinguish between the light and dark application themes.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Places the background image behind all existing screen content.
    // The Box allows the image and the foreground UI to occupy the same space.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Chooses which content to display based on the ViewModel's loading state.
        // Loading and error states are handled before the character content is shown.
        when {
            // Shows a loading indicator while the character information is retrieved.
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    // Displays a back button when this screen was opened from another section.
                    if (onBack != null) {
                        TextButton(
                            onClick = onBack,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = themedTextButtonColor()
                            )
                        ) {
                            Text("← Back to Party")
                        }
                    }

                    CircularProgressIndicator(
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "Loading character...",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Displays an error if the character could not be retrieved.
            uiState.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    // Allows the user to return to the previous section even if loading failed.
                    if (onBack != null) {
                        TextButton(
                            onClick = onBack,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = themedTextButtonColor()
                            )
                        ) {
                            Text("← Back to Party")
                        }
                    }

                    Text(
                        text = uiState.errorMessage ?: "Unable to load character.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Displays the character once both the reusable character
            // and its campaign assignment are available.
            // The assignment contains campaign-specific information such as level and HP.
            uiState.character != null && uiState.assignment != null -> {
                val character = uiState.character!!
                val assignment = uiState.assignment!!

                // LazyColumn makes the character profile vertically scrollable.
                // Each item represents a separate section of the character screen.
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Gives the DM a way to return to the Party list.
                    // This item is only included when a back callback was supplied.
                    if (onBack != null) {
                        item {
                            TextButton(
                                onClick = onBack,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = themedTextButtonColor()
                                )
                            ) {
                                Text("← Back to Party")
                            }
                        }
                    }

                    // Displays the character's name, species, class and background information.
                    // This information comes from the reusable character record.
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = themedCardContainerColor()
                            ),
                            border = BorderStroke(
                                1.dp,
                                themedCardOutlineColor()
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "CHARACTER PROFILE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                Text(
                                    text = character.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Combines the available character details into a single summary.
                                // listOfNotNull prevents missing optional values from appearing.
                                Text(
                                    text = listOfNotNull(
                                        character.species,
                                        character.characterClass,
                                        character.subclass
                                    ).joinToString(" • ").ifBlank { "Character" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Displays background and alignment only when at least one is available.
                                val backgroundDetails = listOfNotNull(
                                    character.background,
                                    character.alignment
                                ).joinToString(" • ")

                                if (backgroundDetails.isNotBlank()) {
                                    Text(
                                        text = backgroundDetails,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Displays campaign-specific statistics and allows the player to edit them.
                    // The ViewModel handles changes to the underlying assignment.
                    item {
                        CharacterStatsSection(
                            assignment = assignment,
                            viewModel = viewModel
                        )
                    }

                    // Displays the inventory belonging to this campaign character.
                    // Add, edit and delete operations are delegated to the ViewModel.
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
                    // The section is omitted entirely when both fields are blank or null.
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
}

/**
 * Displays the character's description and backstory.
 *
 * This section is separate from the main character profile because
 * these longer text fields are optional and can contain more detail.
 */
@Composable
private fun CharacterBackgroundSection(
    description: String?,
    backstory: String?
) {
    // Uses the shared themed card colours and outline
    // so the section matches the rest of the character screen.
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = themedCardContainerColor()
        ),
        border = BorderStroke(
            1.dp,
            themedCardOutlineColor()
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Character Background",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary
            )

            // Only displays the description when one has been provided.
            // takeIf returns null for blank text, so the section is skipped.
            description?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Only displays the backstory when one has been provided.
            // Uses a secondary text colour to visually distinguish it from the description.
            backstory?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
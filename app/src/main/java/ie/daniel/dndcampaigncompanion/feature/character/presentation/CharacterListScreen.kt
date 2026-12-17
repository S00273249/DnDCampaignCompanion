package ie.daniel.dndcampaigncompanion.feature.character.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    viewModel: CharacterViewModel,
    onCreateCharacter: () -> Unit,
    onCharacterSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    // Observe the character list state from the ViewModel.
    // The state contains the characters for the active profile,
    // along with loading, error and profile selection information.
    val uiState by viewModel.listUiState.collectAsState()

    // Select the background artwork based on the active theme.
    // Luminance distinguishes the light parchment theme from the dark leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Draw the background behind the entire screen, including the app bar.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Scaffold provides the app bar and floating action button.
        // Its transparent container allows the background artwork to remain visible.
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "My Characters",
                            color = themedAccentColor()
                        )
                    },
                    navigationIcon = {
                        // Return to the previous screen through the navigation callback.
                        TextButton(onClick = onBack) {
                            Text(
                                text = "Back",
                                color = themedAccentColor()
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            floatingActionButton = {
                // Opens the character creation screen.
                FloatingActionButton(
                    onClick = onCreateCharacter,
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                ) {
                    Text("+")
                }
            }
        ) { innerPadding ->

            // Display the appropriate content based on the current list state.
            when {
                // Show a loading indicator while the character list is being retrieved.
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = themedAccentColor()
                        )
                    }
                }

                // A profile must be selected before its saved characters can be displayed.
                uiState.activeProfileId == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Select a profile to view its characters.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = themedAccentColor()
                        )
                    }
                }

                // Display any error returned while loading the character list.
                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.errorMessage
                                ?: "Something went wrong.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Show an empty state when the selected profile has no saved characters.
                uiState.characters.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "No characters yet",
                                style = MaterialTheme.typography.headlineSmall,
                                color = themedAccentColor()
                            )

                            Text(
                                text = "Create a character to start building your collection.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    // Display the saved characters in a scrollable list.
                    // LazyColumn only composes the items needed for the visible list,
                    // making it more efficient than rendering every item at once.
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Use each character's ID as a stable key.
                        // Compose can use these keys to track items correctly
                        // when the list changes or recomposes.
                        items(
                            items = uiState.characters,
                            key = { character -> character.id }
                        ) { character ->

                            // Each character is displayed inside a clickable themed card.
                            // Selecting a card passes its ID to the navigation callback.
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCharacterSelected(character.id)
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = themedCardContainerColor()
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    themedCardOutlineColor()
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Display the character's name as the card heading.
                                    Text(
                                        text = character.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = themedAccentColor()
                                    )

                                    // Combine species and class into a short summary.
                                    // Missing values are excluded from the resulting text.
                                    val characterDetails = listOfNotNull(
                                        character.species,
                                        character.characterClass
                                    ).joinToString(" • ")

                                    // Only display the summary when at least one value exists.
                                    if (characterDetails.isNotBlank()) {
                                        Text(
                                            text = characterDetails,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Display the subclass separately when one has been set.
                                    if (!character.subclass.isNullOrBlank()) {
                                        Text(
                                            text = character.subclass,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
package ie.daniel.dndcampaigncompanion.feature.character.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import androidx.compose.foundation.layout.fillMaxSize
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailsScreen(
    viewModel: CharacterViewModel,
    characterId: String,
    onEditCharacter: (String) -> Unit,
    onCharacterDeleted: () -> Unit,
    onBack: () -> Unit
) {
    // Select the background artwork based on the current theme.
    // Luminance distinguishes the light parchment theme from the dark leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Collect the ViewModel's StateFlows as Compose state.
    // The screen automatically updates when character details or operation status changes.
    val detailState by viewModel.detailUiState.collectAsState()
    val operationState by viewModel.operationUiState.collectAsState()

    // Controls whether the delete confirmation dialog is displayed.
    // This is temporary UI state and does not need to be saved with the character.
    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    // Load the character whenever the supplied ID changes.
    // LaunchedEffect prevents the loading request from running on every recomposition.
    LaunchedEffect(characterId) {
        viewModel.loadCharacter(characterId)
    }

    // Show a confirmation dialog before permanently removing the character.
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text(
                    text = "Delete Character?",
                    color = themedAccentColor()
                )
            },
            text = {
                // Explain that the character is removed but campaign history remains.
                Text(
                    "This character will be removed from your character list. " +
                            "Existing campaign history will be retained."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Delegate deletion to the ViewModel.
                        // Navigate away only after deletion succeeds.
                        viewModel.deleteCharacter(
                            characterId = characterId,
                            onSuccess = {
                                showDeleteConfirmation = false
                                onCharacterDeleted()
                            }
                        )
                    },
                    // Prevent another deletion request while processing.
                    enabled = !operationState.isProcessing
                ) {
                    Text(
                        text = "Delete",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                // Close the dialog without deleting the character.
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = themedAccentColor()
                    )
                }
            }
        )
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

        // Transparent Scaffold allows the background artwork to remain visible.
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Character Details",
                            color = themedAccentColor()
                        )
                    },
                    navigationIcon = {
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
            }
        ) { innerPadding ->
            // Display the appropriate content based on the character loading state.
            when {
                // Show a loading indicator while the ViewModel retrieves the character.
                detailState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = themedAccentColor()
                        )
                    }
                }

                // Display an error if the character could not be loaded.
                // The user can return to the previous screen.
                detailState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = detailState.errorMessage
                                ?: "Unable to load character.",
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = onBack,
                            modifier = Modifier.padding(top = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            Text("Go Back")
                        }
                    }
                }

                // Display the character details once the ViewModel has loaded them.
                detailState.character != null -> {
                    // The null check above ensures a character is available here.
                    val character = detailState.character!!

                    // The details page scrolls vertically to support smaller screens
                    // and characters with longer descriptions or backstories.
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Display the character name as the main heading.
                        Text(
                            text = character.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = themedAccentColor()
                        )

                        // Combine species and class into a short summary.
                        // Missing values are excluded from the summary.
                        val characterSummary = listOfNotNull(
                            character.species,
                            character.characterClass
                        ).joinToString(" • ")

                        // Only display the summary when at least one value exists.
                        if (characterSummary.isNotBlank()) {
                            Text(
                                text = characterSummary,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(
                            color = themedCardOutlineColor()
                        )

                        Text(
                            text = "Character Information",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        // CharacterDetailItem hides fields that are blank or null.
                        CharacterDetailItem("Species", character.species)
                        CharacterDetailItem("Class", character.characterClass)
                        CharacterDetailItem("Subclass", character.subclass)
                        CharacterDetailItem("Background", character.background)
                        CharacterDetailItem("Alignment", character.alignment)

                        // Only show the description section when content exists.
                        if (!character.description.isNullOrBlank()) {
                            HorizontalDivider(
                                color = themedCardOutlineColor()
                            )

                            Text(
                                text = "Description",
                                style = MaterialTheme.typography.titleLarge,
                                color = themedAccentColor()
                            )

                            Text(
                                text = character.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Backstory is optional and receives its own section
                        // when the character has one.
                        if (!character.backstory.isNullOrBlank()) {
                            HorizontalDivider(
                                color = themedCardOutlineColor()
                            )

                            Text(
                                text = "Backstory",
                                style = MaterialTheme.typography.titleLarge,
                                color = themedAccentColor()
                            )

                            Text(
                                text = character.backstory,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        HorizontalDivider(
                            color = themedCardOutlineColor()
                        )

                        Text(
                            text = "Ability Scores",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        // Each ability score uses the same reusable row component.
                        AbilityScoreRow(
                            label = "Strength",
                            score = character.strength
                        )

                        AbilityScoreRow(
                            label = "Dexterity",
                            score = character.dexterity
                        )

                        AbilityScoreRow(
                            label = "Constitution",
                            score = character.constitution
                        )

                        AbilityScoreRow(
                            label = "Intelligence",
                            score = character.intelligence
                        )

                        AbilityScoreRow(
                            label = "Wisdom",
                            score = character.wisdom
                        )

                        AbilityScoreRow(
                            label = "Charisma",
                            score = character.charisma
                        )

                        HorizontalDivider(
                            color = themedCardOutlineColor()
                        )

                        // Display errors from character operations such as editing or deletion.
                        operationState.errorMessage?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        // Pass the character ID to the edit navigation callback.
                        Button(
                            onClick = {
                                onEditCharacter(character.id)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !operationState.isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            Text("Edit Character")
                        }

                        // Open the confirmation dialog rather than deleting immediately.
                        OutlinedButton(
                            onClick = {
                                showDeleteConfirmation = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !operationState.isProcessing
                        ) {
                            Text(
                                text = "Delete Character",
                                color = themedAccentColor()
                            )
                        }

                        // Show progress while a character operation is running.
                        if (operationState.isProcessing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = themedAccentColor()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Displays an optional character detail using a label and its value.
 *
 * Blank or null values are hidden so the details screen does not
 * display empty fields for information the user has not entered.
 */
@Composable
private fun CharacterDetailItem(
    label: String,
    value: String?
) {
    if (!value.isNullOrBlank()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = themedAccentColor()
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

/**
 * Displays an ability score with its name and value.
 *
 * Ability scores are optional, so null values are displayed as "Not set".
 */
@Composable
private fun AbilityScoreRow(
    label: String,
    score: Int?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = score?.toString() ?: "Not set",
            style = MaterialTheme.typography.titleMedium,
            color = themedAccentColor()
        )
    }
}
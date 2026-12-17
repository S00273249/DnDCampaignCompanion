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
import androidx.compose.material3.Divider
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
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val detailState by viewModel.detailUiState.collectAsState()
    val operationState by viewModel.operationUiState.collectAsState()

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(characterId) {
        viewModel.loadCharacter(characterId)
    }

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
                Text(
                    "This character will be removed from your character list. " +
                            "Existing campaign history will be retained."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCharacter(
                            characterId = characterId,
                            onSuccess = {
                                showDeleteConfirmation = false
                                onCharacterDeleted()
                            }
                        )
                    },
                    enabled = !operationState.isProcessing
                ) {
                    Text(
                        text = "Delete",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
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
            when {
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

                detailState.character != null -> {
                    val character = detailState.character!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = character.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = themedAccentColor()
                        )

                        val characterSummary = listOfNotNull(
                            character.species,
                            character.characterClass
                        ).joinToString(" • ")

                        if (characterSummary.isNotBlank()) {
                            Text(
                                text = characterSummary,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Divider(
                            color = themedCardOutlineColor()
                        )

                        Text(
                            text = "Character Information",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        CharacterDetailItem("Species", character.species)
                        CharacterDetailItem("Class", character.characterClass)
                        CharacterDetailItem("Subclass", character.subclass)
                        CharacterDetailItem("Background", character.background)
                        CharacterDetailItem("Alignment", character.alignment)

                        if (!character.description.isNullOrBlank()) {
                            Divider(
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

                        if (!character.backstory.isNullOrBlank()) {
                            Divider(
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

                        Divider(
                            color = themedCardOutlineColor()
                        )

                        Text(
                            text = "Ability Scores",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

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

                        Divider(
                            color = themedCardOutlineColor()
                        )

                        operationState.errorMessage?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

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
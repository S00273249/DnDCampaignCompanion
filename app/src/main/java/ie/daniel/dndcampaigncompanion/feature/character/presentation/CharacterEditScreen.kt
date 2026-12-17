package ie.daniel.dndcampaigncompanion.feature.character.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterEditScreen(
    viewModel: CharacterViewModel,
    characterId: String,
    onCharacterUpdated: () -> Unit,
    onBack: () -> Unit
) {
    // Collect the ViewModel's character details and operation status.
    // Compose observes these flows and updates the screen when their values change.
    val detailState by viewModel.detailUiState.collectAsState()
    val operationState by viewModel.operationUiState.collectAsState()

    // The character being edited is supplied by the ViewModel after loading.
    val character = detailState.character

    // Form values are stored separately from the character data.
    // This lets the user make changes without immediately modifying the loaded character.
    //
    // characterId is used as the rememberSaveable key so the form state is reset
    // when navigating to edit a different character.
    var name by rememberSaveable(characterId) { mutableStateOf("") }
    var species by rememberSaveable(characterId) { mutableStateOf("") }
    var characterClass by rememberSaveable(characterId) { mutableStateOf("") }
    var subclass by rememberSaveable(characterId) { mutableStateOf("") }
    var background by rememberSaveable(characterId) { mutableStateOf("") }
    var alignment by rememberSaveable(characterId) { mutableStateOf("") }
    var description by rememberSaveable(characterId) { mutableStateOf("") }
    var backstory by rememberSaveable(characterId) { mutableStateOf("") }

    // D8 is the initial Hit Die value until the loaded character's
    // existing Hit Die is copied into the form.
    var hitDie by rememberSaveable(characterId) { mutableStateOf(8) }

    // Ability scores are stored as strings while being edited.
    // They are converted to integers when the user saves the character.
    var strength by rememberSaveable(characterId) { mutableStateOf("") }
    var dexterity by rememberSaveable(characterId) { mutableStateOf("") }
    var constitution by rememberSaveable(characterId) { mutableStateOf("") }
    var intelligence by rememberSaveable(characterId) { mutableStateOf("") }
    var wisdom by rememberSaveable(characterId) { mutableStateOf("") }
    var charisma by rememberSaveable(characterId) { mutableStateOf("") }

    // Tracks whether the loaded character has been copied into the form.
    // This prevents the form from being repeatedly overwritten by ViewModel updates.
    var hasLoadedCharacter by remember(characterId) {
        mutableStateOf(false)
    }

    // Stores validation errors created by the form.
    // ViewModel operation errors are displayed separately.
    var validationError by rememberSaveable(characterId) {
        mutableStateOf<String?>(null)
    }

    // Select the background artwork based on the active theme.
    // Luminance distinguishes the light parchment theme from the dark leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Request the character details when the character ID changes.
    // LaunchedEffect prevents the request from running on every recomposition.
    LaunchedEffect(characterId) {
        viewModel.loadCharacter(characterId)
    }

    // Populate the form after the correct character has been loaded.
    // The character ID check prevents data from another character being copied in.
    // hasLoadedCharacter ensures the user's edits are not overwritten by later updates.
    LaunchedEffect(character?.id) {
        if (character != null && character.id == characterId && !hasLoadedCharacter) {
            name = character.name
            species = character.species.orEmpty()
            characterClass = character.characterClass.orEmpty()
            subclass = character.subclass.orEmpty()
            background = character.background.orEmpty()
            alignment = character.alignment.orEmpty()
            description = character.description.orEmpty()
            backstory = character.backstory.orEmpty()
            hitDie = character.hitDie

            // Convert existing integer ability scores into strings for the input fields.
            // Missing scores become empty strings.
            strength = character.strength?.toString().orEmpty()
            dexterity = character.dexterity?.toString().orEmpty()
            constitution = character.constitution?.toString().orEmpty()
            intelligence = character.intelligence?.toString().orEmpty()
            wisdom = character.wisdom?.toString().orEmpty()
            charisma = character.charisma?.toString().orEmpty()

            // Mark the form as initialized so later recompositions
            // do not replace the user's changes with the original data.
            hasLoadedCharacter = true
        }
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
                            text = "Edit Character",
                            color = themedAccentColor()
                        )
                    },
                    navigationIcon = {
                        // Cancel returns to the previous screen without saving.
                        // It is disabled while an update is being processed.
                        TextButton(
                            onClick = onBack,
                            enabled = !operationState.isProcessing
                        ) {
                            Text(
                                text = "Cancel",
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

            // Select the content to display based on loading and error states.
            when {
                // Wait until the character has loaded and its form values
                // have been initialized before displaying the editable fields.
                detailState.isLoading || !hasLoadedCharacter -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = themedAccentColor()
                        )
                    }
                }

                // Display an error if loading failed or no character was found.
                // The user can return to the previous screen.
                character == null || detailState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = detailState.errorMessage
                                ?: "Character not found.",
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            Text("Go Back")
                        }
                    }
                }

                // Display the editable form once the character has loaded successfully.
                else -> {
                    // The preceding conditions ensure the character is available here.
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Character Information",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        // Character name is required.
                        // Editing it clears any previous name validation error.
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                validationError = null
                            },
                            label = { Text("Character Name *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !operationState.isProcessing
                        )

                        // Optional character information can be edited or left blank.
                        OutlinedTextField(
                            value = species,
                            onValueChange = { species = it },
                            label = { Text("Species") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !operationState.isProcessing
                        )

                        OutlinedTextField(
                            value = characterClass,
                            onValueChange = { characterClass = it },
                            label = { Text("Class") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !operationState.isProcessing
                        )

                        OutlinedTextField(
                            value = subclass,
                            onValueChange = { subclass = it },
                            label = { Text("Subclass") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !operationState.isProcessing
                        )

                        OutlinedTextField(
                            value = background,
                            onValueChange = { background = it },
                            label = { Text("Background") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !operationState.isProcessing
                        )

                        OutlinedTextField(
                            value = alignment,
                            onValueChange = { alignment = it },
                            label = { Text("Alignment") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !operationState.isProcessing
                        )

                        // Multi-line fields support longer descriptions and backstories.
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            enabled = !operationState.isProcessing
                        )

                        OutlinedTextField(
                            value = backstory,
                            onValueChange = { backstory = it },
                            label = { Text("Backstory") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4,
                            enabled = !operationState.isProcessing
                        )

                        // The Hit Die is stored as a number and selected using chips.
                        // The selected value is used when saving the character.
                        Text(
                            text = "Hit Die",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        Text(
                            text = "Select the Hit Die used by this character's class. This is used to calculate maximum HP.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(6, 8, 10, 12).forEach { die ->
                                FilterChip(
                                    selected = hitDie == die,
                                    onClick = { hitDie = die },
                                    label = { Text("D$die") },
                                    enabled = !operationState.isProcessing
                                )
                            }
                        }

                        Text(
                            text = "Ability Scores",
                            style = MaterialTheme.typography.titleLarge,
                            color = themedAccentColor()
                        )

                        Text(
                            text = "Update the character's base ability scores.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Reuse the same input component for all six ability scores.
                        EditAbilityScoreField(
                            label = "Strength",
                            value = strength,
                            onValueChange = { strength = it },
                            enabled = !operationState.isProcessing
                        )

                        EditAbilityScoreField(
                            label = "Dexterity",
                            value = dexterity,
                            onValueChange = { dexterity = it },
                            enabled = !operationState.isProcessing
                        )

                        EditAbilityScoreField(
                            label = "Constitution",
                            value = constitution,
                            onValueChange = { constitution = it },
                            enabled = !operationState.isProcessing
                        )

                        EditAbilityScoreField(
                            label = "Intelligence",
                            value = intelligence,
                            onValueChange = { intelligence = it },
                            enabled = !operationState.isProcessing
                        )

                        EditAbilityScoreField(
                            label = "Wisdom",
                            value = wisdom,
                            onValueChange = { wisdom = it },
                            enabled = !operationState.isProcessing
                        )

                        EditAbilityScoreField(
                            label = "Charisma",
                            value = charisma,
                            onValueChange = { charisma = it },
                            enabled = !operationState.isProcessing
                        )

                        // Display validation errors from the form.
                        validationError?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        // Display errors returned by the ViewModel during an operation.
                        operationState.errorMessage?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        // Validate the form and submit the updated character.
                        Button(
                            onClick = {
                                // A character must have a non-blank name.
                                if (name.isBlank()) {
                                    validationError = "Please enter a character name."
                                    return@Button
                                }

                                // Collect all ability score inputs to apply
                                // the same validation rule to each one.
                                val scoreInputs = listOf(
                                    strength,
                                    dexterity,
                                    constitution,
                                    intelligence,
                                    wisdom,
                                    charisma
                                )

                                // Blank scores are allowed, but any entered score
                                // must be a valid whole number.
                                if (scoreInputs.any {
                                        it.isNotBlank() && it.toIntOrNull() == null
                                    }
                                ) {
                                    validationError =
                                        "Ability scores must be valid whole numbers."
                                    return@Button
                                }

                                // Create an updated copy of the loaded character.
                                // This preserves the existing character fields
                                // while replacing them with the current form values.
                                viewModel.updateCharacter(
                                    character = character.copy(
                                        name = name.trim(),
                                        species = species.trim().ifBlank { null },
                                        characterClass = characterClass.trim().ifBlank { null },
                                        subclass = subclass.trim().ifBlank { null },
                                        background = background.trim().ifBlank { null },
                                        alignment = alignment.trim().ifBlank { null },
                                        description = description.trim().ifBlank { null },
                                        backstory = backstory.trim().ifBlank { null },
                                        strength = strength.toIntOrNull(),
                                        dexterity = dexterity.toIntOrNull(),
                                        constitution = constitution.toIntOrNull(),
                                        intelligence = intelligence.toIntOrNull(),
                                        wisdom = wisdom.toIntOrNull(),
                                        charisma = charisma.toIntOrNull(),
                                        hitDie = hitDie
                                    ),
                                    // Navigate away only after the update succeeds.
                                    onSuccess = onCharacterUpdated
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            // Prevent multiple update requests while processing.
                            enabled = !operationState.isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            // Display progress while the ViewModel is saving changes.
                            if (operationState.isProcessing) {
                                CircularProgressIndicator(
                                    color = themedPrimaryActionContentColor()
                                )
                            } else {
                                Text("Save Changes")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable input field for editing a character's ability score.
 *
 * The value remains a string while the user edits it.
 * Only digit characters are accepted, and the form checks that
 * the value can be converted to an integer before saving.
 */
@Composable
private fun EditAbilityScoreField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean
) {
    OutlinedTextField(
        value = value,
        // Prevent non-digit characters from being entered.
        // Integer conversion is checked again when the form is submitted.
        onValueChange = { input ->
            if (input.all { it.isDigit() }) {
                onValueChange(input)
            }
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled
    )
}
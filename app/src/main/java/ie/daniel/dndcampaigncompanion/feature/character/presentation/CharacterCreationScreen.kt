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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
fun CharacterCreationScreen(
    viewModel: CharacterViewModel,
    onCharacterCreated: () -> Unit,
    onBack: () -> Unit
) {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val operationState by viewModel.operationUiState.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var species by rememberSaveable { mutableStateOf("") }
    var characterClass by rememberSaveable { mutableStateOf("") }
    var subclass by rememberSaveable { mutableStateOf("") }
    var background by rememberSaveable { mutableStateOf("") }
    var alignment by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var backstory by rememberSaveable { mutableStateOf("") }

    var hitDie by rememberSaveable { mutableStateOf(8) }

    var strength by rememberSaveable { mutableStateOf("") }
    var dexterity by rememberSaveable { mutableStateOf("") }
    var constitution by rememberSaveable { mutableStateOf("") }
    var intelligence by rememberSaveable { mutableStateOf("") }
    var wisdom by rememberSaveable { mutableStateOf("") }
    var charisma by rememberSaveable { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }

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
                            text = "Create Character",
                            color = themedAccentColor()
                        )
                    },
                    navigationIcon = {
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
                    text = "Enter the character's base ability scores. These can be left blank and filled in later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AbilityScoreField(
                    label = "Strength",
                    value = strength,
                    onValueChange = { strength = it },
                    enabled = !operationState.isProcessing
                )

                AbilityScoreField(
                    label = "Dexterity",
                    value = dexterity,
                    onValueChange = { dexterity = it },
                    enabled = !operationState.isProcessing
                )

                AbilityScoreField(
                    label = "Constitution",
                    value = constitution,
                    onValueChange = { constitution = it },
                    enabled = !operationState.isProcessing
                )

                AbilityScoreField(
                    label = "Intelligence",
                    value = intelligence,
                    onValueChange = { intelligence = it },
                    enabled = !operationState.isProcessing
                )

                AbilityScoreField(
                    label = "Wisdom",
                    value = wisdom,
                    onValueChange = { wisdom = it },
                    enabled = !operationState.isProcessing
                )

                AbilityScoreField(
                    label = "Charisma",
                    value = charisma,
                    onValueChange = { charisma = it },
                    enabled = !operationState.isProcessing
                )

                validationError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                operationState.errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = {
                        if (name.isBlank()) {
                            validationError = "Please enter a character name."
                            return@Button
                        }

                        val scoreInputs = listOf(
                            strength,
                            dexterity,
                            constitution,
                            intelligence,
                            wisdom,
                            charisma
                        )

                        if (scoreInputs.any {
                                it.isNotBlank() && it.toIntOrNull() == null
                            }
                        ) {
                            validationError = "Ability scores must be valid whole numbers."
                            return@Button
                        }

                        viewModel.createCharacter(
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
                            hitDie = hitDie,
                            onSuccess = {
                                onCharacterCreated()
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !operationState.isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themedPrimaryActionColor(),
                        contentColor = themedPrimaryActionContentColor()
                    )
                ) {
                    if (operationState.isProcessing) {
                        CircularProgressIndicator()
                    } else {
                        Text("Create Character")
                    }
                }
            }
        }
    }
}

@Composable
private fun AbilityScoreField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean
) {
    OutlinedTextField(
        value = value,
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
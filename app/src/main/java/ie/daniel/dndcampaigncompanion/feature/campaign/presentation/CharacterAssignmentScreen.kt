package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.CharacterEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterAssignmentScreen(
    campaignViewModel: CampaignViewModel,
    campaignId: String,
    onBack: () -> Unit
) {
    // Determine which background artwork matches the current theme.
    // Luminance distinguishes the light parchment theme from the
    // darker leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Collect the ViewModel's state as Compose state.
    // The screen automatically recomposes when these values change.
    val availableCharactersState by
    campaignViewModel.availableCharactersUiState.collectAsState()

    val assignmentsState by
    campaignViewModel.characterAssignmentsUiState.collectAsState()

    val operationState by
    campaignViewModel.characterAssignmentOperationUiState.collectAsState()

    // rememberSaveable preserves this dialog visibility state across
    // configuration changes, such as device rotation.
    var showLeaveConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    // Load the campaign's character assignments when the campaign ID
    // changes. LaunchedEffect runs this operation when its key changes.
    LaunchedEffect(campaignId) {
        campaignViewModel.loadCampaignCharacterAssignments(campaignId)
    }

    // Find the full character record for the current assignment.
    // The assignment stores the character ID, while the available
    // character state contains the character details.
    val assignedCharacter = assignmentsState.myAssignment?.let { assignment ->
        availableCharactersState.characters.firstOrNull {
            it.id == assignment.characterId
        }
    }

    // Remove the already-assigned character from the available list.
    // This prevents the user from seeing their current character
    // as another character they could assign.
    val availableCharacters = availableCharactersState.characters.filter {
        it.id != assignmentsState.myAssignment?.characterId
    }

    // Scaffold provides the screen structure and handles the top
    // app bar layout separately from the main content.
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Character Assignment",
                        color = themedAccentColor()
                    )
                },
                navigationIcon = {
                    // Return to the previous screen through the
                    // navigation callback supplied by the parent.
                    TextButton(onClick = onBack) {
                        Text(
                            text = "Back",
                            color = themedAccentColor()
                        )
                    }
                },
                // Keep the app bar transparent so the themed
                // background artwork remains visible behind it.
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        // Draw the background artwork behind the scrollable content.
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = backgroundImage),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // LazyColumn allows the assignment details, character list
            // and messages to scroll together when content is lengthy.
            // innerPadding accounts for the space occupied by the app bar.
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Heading for the section showing the current assignment.
                item {
                    Text(
                        text = "Your Campaign Character",
                        style = MaterialTheme.typography.headlineSmall,
                        color = themedAccentColor()
                    )
                }

                // Display the current assignment state.
                // Loading, errors, an existing assignment and no assignment
                // are handled separately so the user sees the correct content.
                item {
                    when {
                        assignmentsState.isLoading -> {
                            // Show progress while assignment data is loading.
                            CircularProgressIndicator(
                                color = themedAccentColor()
                            )
                        }

                        assignmentsState.errorMessage != null -> {
                            // Display any error reported while loading
                            // the campaign's character assignment.
                            Text(
                                text = assignmentsState.errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        assignmentsState.myAssignment != null -> {
                            // Show the assigned character and its campaign
                            // level, with an option to leave the assignment.
                            AssignedCharacterCard(
                                assignmentName = assignedCharacter?.name
                                    ?: "Assigned character",
                                character = assignedCharacter,
                                level = assignmentsState.myAssignment!!.level,
                                onLeave = {
                                    // Ask for confirmation before removing
                                    // the character from the campaign.
                                    showLeaveConfirmation = true
                                },
                                isProcessing = operationState.isProcessing
                            )
                        }

                        else -> {
                            // Inform the user that no character is currently
                            // assigned to this campaign.
                            Text(
                                text = "You haven't assigned a character to this campaign yet.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Only display the character selection section when
                // the profile does not already have an assignment.
                if (assignmentsState.myAssignment == null) {
                    item {
                        Text(
                            text = "Available Characters",
                            style = MaterialTheme.typography.headlineSmall,
                            color = themedAccentColor()
                        )
                    }

                    // Handle the available character list's loading,
                    // error, empty and populated states.
                    when {
                        availableCharactersState.isLoading -> {
                            item {
                                // Show progress while character records
                                // are being retrieved.
                                CircularProgressIndicator(
                                    color = themedAccentColor()
                                )
                            }
                        }

                        availableCharactersState.errorMessage != null -> {
                            item {
                                // Display any error from loading
                                // the available character records.
                                Text(
                                    text = availableCharactersState.errorMessage.orEmpty(),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        availableCharacters.isEmpty() -> {
                            item {
                                // Explain why no characters can be assigned
                                // and what the user needs to do next.
                                Text(
                                    text = "You don't have any available characters. Create a character first, then return here to assign it.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        else -> {
                            // Display each available character as a card.
                            // The character ID provides a stable key so
                            // Compose can track list items efficiently.
                            items(
                                items = availableCharacters,
                                key = { character -> character.id }
                            ) { character ->
                                AvailableCharacterCard(
                                    character = character,
                                    isProcessing = operationState.isProcessing,
                                    onAssign = {
                                        // Send the campaign and character IDs
                                        // to the ViewModel to perform assignment.
                                        // The ViewModel handles the data operation.
                                        campaignViewModel.assignCharacterToCampaign(
                                            campaignId = campaignId,
                                            characterId = character.id,
                                            onSuccess = {}
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Display errors from assignment or leave operations
                // separately from errors encountered while loading data.
                if (operationState.errorMessage != null) {
                    item {
                        Text(
                            text = operationState.errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    // Show a confirmation dialog before leaving the assignment.
    // This helps prevent accidental removal of a campaign character.
    if (showLeaveConfirmation) {
        AlertDialog(
            onDismissRequest = {
                // Dismiss the dialog without changing the assignment.
                showLeaveConfirmation = false
            },
            title = {
                Text(
                    text = "Leave character assignment?",
                    color = themedAccentColor()
                )
            },
            text = {
                // Explain that leaving does not delete the character
                // or erase their campaign progression.
                Text(
                    "Your character's campaign progression will be preserved. You can reassign this character later."
                )
            },
            confirmButton = {
                TextButton(
                    // Prevent another leave operation while one is running.
                    enabled = !operationState.isProcessing,
                    onClick = {
                        // Close the dialog and request the leave operation.
                        showLeaveConfirmation = false

                        campaignViewModel.leaveCharacterInCampaign(
                            campaignId = campaignId,
                            onSuccess = {}
                        )
                    }
                ) {
                    Text(
                        text = "Leave Assignment",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                // Cancel the operation and keep the existing assignment.
                TextButton(
                    onClick = {
                        showLeaveConfirmation = false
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
}

/**
 * Displays the character currently assigned to the campaign.
 *
 * Shows character details, campaign level and an option to leave.
 * The processing state disables the leave button while an operation
 * is running and displays a progress indicator.
 */
@Composable
private fun AssignedCharacterCard(
    assignmentName: String,
    character: CharacterEntity?,
    level: Int,
    onLeave: () -> Unit,
    isProcessing: Boolean
) {
    // Shared card colours and outline keep this component consistent
    // with the rest of the app in both light and dark themes.
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Display the assigned character's name.
            Text(
                text = assignmentName,
                style = MaterialTheme.typography.titleLarge,
                color = themedAccentColor()
            )

            // Character details may be unavailable if the assignment
            // exists but its character record has not been found.
            if (character != null) {
                CharacterDescription(character)
            }

            // The assignment level is stored separately from
            // the character's own details.
            Text(
                text = "Campaign Level: $level",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Request that the user leave the assignment.
            // The parent screen decides whether confirmation is needed.
            OutlinedButton(
                onClick = onLeave,
                enabled = !isProcessing
            ) {
                Text(
                    text = "Leave Assignment",
                    color = themedAccentColor()
                )
            }

            // Show progress while the assignment operation is running.
            if (isProcessing) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
        }
    }
}

/**
 * Displays a character that can be assigned to the campaign.
 *
 * Shows the character's name and details, along with an assign button.
 * The assignment action is provided through a callback so this
 * composable does not need to know how the data is saved.
 */
@Composable
private fun AvailableCharacterCard(
    character: CharacterEntity,
    isProcessing: Boolean,
    onAssign: () -> Unit
) {
    // Use the shared card styling to maintain a consistent
    // appearance across the campaign screens.
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Display the character's name as the card heading.
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleLarge,
                color = themedAccentColor()
            )

            // Reuse the same description component as the assigned card.
            CharacterDescription(character)

            // Align the assignment action to the right of the card.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    // Delegate the assignment action to the parent screen.
                    onClick = onAssign,
                    // Prevent multiple assignment requests while processing.
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themedPrimaryActionColor(),
                        contentColor = themedPrimaryActionContentColor()
                    )
                ) {
                    Text("Assign Character")
                }
            }

            // Show progress while the assignment operation is running.
            if (isProcessing) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
        }
    }
}

/**
 * Builds a short description from a character's species, class and subclass.
 *
 * Missing values are excluded so the description does not contain
 * empty sections or unnecessary separators.
 */
@Composable
private fun CharacterDescription(character: CharacterEntity) {
    // Build the description using only values that are present.
    // The bullet separator keeps the details compact and readable.
    val description = listOfNotNull(
        character.species,
        character.characterClass,
        character.subclass
    ).joinToString(" • ")

    // Avoid displaying an empty description when all three
    // character details are missing.
    if (description.isNotBlank()) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
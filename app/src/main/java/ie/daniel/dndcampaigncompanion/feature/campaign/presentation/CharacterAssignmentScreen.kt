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
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val availableCharactersState by
    campaignViewModel.availableCharactersUiState.collectAsState()

    val assignmentsState by
    campaignViewModel.characterAssignmentsUiState.collectAsState()

    val operationState by
    campaignViewModel.characterAssignmentOperationUiState.collectAsState()

    var showLeaveConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(campaignId) {
        campaignViewModel.loadCampaignCharacterAssignments(campaignId)
    }

    val assignedCharacter = assignmentsState.myAssignment?.let { assignment ->
        availableCharactersState.characters.firstOrNull {
            it.id == assignment.characterId
        }
    }

    val availableCharacters = availableCharactersState.characters.filter {
        it.id != assignmentsState.myAssignment?.characterId
    }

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
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = backgroundImage),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Your Campaign Character",
                        style = MaterialTheme.typography.headlineSmall,
                        color = themedAccentColor()
                    )
                }

                item {
                    when {
                        assignmentsState.isLoading -> {
                            CircularProgressIndicator(
                                color = themedAccentColor()
                            )
                        }

                        assignmentsState.errorMessage != null -> {
                            Text(
                                text = assignmentsState.errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        assignmentsState.myAssignment != null -> {
                            AssignedCharacterCard(
                                assignmentName = assignedCharacter?.name
                                    ?: "Assigned character",
                                character = assignedCharacter,
                                level = assignmentsState.myAssignment!!.level,
                                onLeave = {
                                    showLeaveConfirmation = true
                                },
                                isProcessing = operationState.isProcessing
                            )
                        }

                        else -> {
                            Text(
                                text = "You haven't assigned a character to this campaign yet.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                if (assignmentsState.myAssignment == null) {
                    item {
                        Text(
                            text = "Available Characters",
                            style = MaterialTheme.typography.headlineSmall,
                            color = themedAccentColor()
                        )
                    }

                    when {
                        availableCharactersState.isLoading -> {
                            item {
                                CircularProgressIndicator(
                                    color = themedAccentColor()
                                )
                            }
                        }

                        availableCharactersState.errorMessage != null -> {
                            item {
                                Text(
                                    text = availableCharactersState.errorMessage.orEmpty(),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        availableCharacters.isEmpty() -> {
                            item {
                                Text(
                                    text = "You don't have any available characters. Create a character first, then return here to assign it.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        else -> {
                            items(
                                items = availableCharacters,
                                key = { character -> character.id }
                            ) { character ->
                                AvailableCharacterCard(
                                    character = character,
                                    isProcessing = operationState.isProcessing,
                                    onAssign = {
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

    if (showLeaveConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showLeaveConfirmation = false
            },
            title = {
                Text(
                    text = "Leave character assignment?",
                    color = themedAccentColor()
                )
            },
            text = {
                Text(
                    "Your character's campaign progression will be preserved. You can reassign this character later."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !operationState.isProcessing,
                    onClick = {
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

@Composable
private fun AssignedCharacterCard(
    assignmentName: String,
    character: CharacterEntity?,
    level: Int,
    onLeave: () -> Unit,
    isProcessing: Boolean
) {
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
            Text(
                text = assignmentName,
                style = MaterialTheme.typography.titleLarge,
                color = themedAccentColor()
            )

            if (character != null) {
                CharacterDescription(character)
            }

            Text(
                text = "Campaign Level: $level",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = onLeave,
                enabled = !isProcessing
            ) {
                Text(
                    text = "Leave Assignment",
                    color = themedAccentColor()
                )
            }

            if (isProcessing) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
        }
    }
}

@Composable
private fun AvailableCharacterCard(
    character: CharacterEntity,
    isProcessing: Boolean,
    onAssign: () -> Unit
) {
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
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleLarge,
                color = themedAccentColor()
            )

            CharacterDescription(character)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onAssign,
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themedPrimaryActionColor(),
                        contentColor = themedPrimaryActionContentColor()
                    )
                ) {
                    Text("Assign Character")
                }
            }

            if (isProcessing) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
        }
    }
}

@Composable
private fun CharacterDescription(character: CharacterEntity) {
    val description = listOfNotNull(
        character.species,
        character.characterClass,
        character.subclass
    ).joinToString(" • ")

    if (description.isNotBlank()) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
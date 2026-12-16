package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.PhotoStorageManager
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionEntity
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignMemberUiItem
import ie.daniel.dndcampaigncompanion.feature.dice.domain.EncounterDiceContext
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollScreen
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.DiceRollViewModel
import ie.daniel.dndcampaigncompanion.feature.encounter.presentation.EncounterTrackerScreen
import ie.daniel.dndcampaigncompanion.feature.encounter.presentation.EncounterViewModel
import ie.daniel.dndcampaigncompanion.feature.session.presentation.ActiveSessionDestination
import ie.daniel.dndcampaigncompanion.feature.session.presentation.CharacterScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.CharacterViewModel
import ie.daniel.dndcampaigncompanion.feature.session.presentation.DmSessionScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.JournalScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.JournalViewModel
import ie.daniel.dndcampaigncompanion.feature.session.presentation.PartyScreen
import ie.daniel.dndcampaigncompanion.feature.session.presentation.SessionOperationUiState

@Composable
fun ActiveSessionContent(
    isLoading: Boolean,
    sessionExists: Boolean,
    hasSelectedMember: Boolean,
    selectedDestination: ActiveSessionDestination,
    isDungeonMaster: Boolean,
    currentUserId: String,
    campaignId: String,
    session: SessionEntity?,
    operationState: SessionOperationUiState,
    campaignMembers: List<CampaignMemberUiItem>,
    campaignPhotos: List<CampaignPhotoEntity>,
    uploaderUsernames: Map<String, String>,
    photosLoading: Boolean,
    photoErrorMessage: String?,
    diceRollViewModel: DiceRollViewModel,
    journalViewModel: JournalViewModel,
    characterViewModel: CharacterViewModel,
    encounterViewModel: EncounterViewModel,
    onCompleteSession: () -> Unit,
    onPhotoCaptured: (Uri) -> Unit,
    onPhotoImported: (Uri) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val photoStorageManager = remember {
        PhotoStorageManager(context)
    }

    var showAddPhotoOptions by remember {
        mutableStateOf(false)
    }

    // Stores the player whose character sheet the DM has opened.
    var selectedPartyMemberUserId by remember(campaignId) {
        mutableStateOf<String?>(null)
    }

    // Stores the encounter context while the DM is using the encounter Dice Roller.
    var encounterDiceContext by remember(campaignId, currentUserId) {
        mutableStateOf<EncounterDiceContext?>(null)
    }

    // Returns to the Party list when the DM navigates to another section.
    LaunchedEffect(selectedDestination) {
        if (selectedDestination != ActiveSessionDestination.PARTY) {
            selectedPartyMemberUserId = null
        }
    }

    // Clears encounter dice context if the DM leaves the Tools destination.
    LaunchedEffect(selectedDestination) {
        if (selectedDestination != ActiveSessionDestination.TOOLS) {
            encounterDiceContext = null
            diceRollViewModel.clearEncounterContext()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val savedUri = photoStorageManager.saveImage(uri)
                onPhotoImported(savedUri)
            } catch (exception: Exception) {
                Toast.makeText(
                    context,
                    exception.message ?: "Unable to import photo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    DisposableEffect(selectedDestination, isDungeonMaster) {
        if (
            selectedDestination == ActiveSessionDestination.DICE &&
            !isDungeonMaster
        ) {
            onDispose {
                diceRollViewModel.resetForSessionEntry()
            }
        } else {
            onDispose {}
        }
    }

    if (showAddPhotoOptions) {
        AlertDialog(
            onDismissRequest = {
                showAddPhotoOptions = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = "Add Photo",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Choose how you'd like to add a photo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    PhotoOption(
                        symbol = "▧",
                        title = "Import Photo",
                        description = "Choose an image from your gallery.",
                        onClick = {
                            showAddPhotoOptions = false

                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    )

                    PhotoOption(
                        symbol = "◉",
                        title = "Take Photo",
                        description = "Capture a new campaign photo.",
                        onClick = {
                            showAddPhotoOptions = false
                            onOpenCamera()
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAddPhotoOptions = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    when {
        isLoading -> {
            ActiveSessionStatus(
                message = "Loading session...",
                isLoading = true
            )
        }

        !sessionExists -> {
            ActiveSessionStatus(
                message = "Session not found"
            )
        }

        !hasSelectedMember -> {
            ActiveSessionStatus(
                message = "Campaign member not found",
                description = "Select a valid campaign profile to continue."
            )
        }

        selectedDestination == ActiveSessionDestination.SESSION &&
                isDungeonMaster && session != null -> {
            DmSessionScreen(
                session = session,
                operationState = operationState,
                onCompleteSession = onCompleteSession,
                modifier = Modifier.fillMaxSize()
            )
        }

        selectedDestination == ActiveSessionDestination.PARTY && isDungeonMaster -> {
            if (selectedPartyMemberUserId != null) {
                // Loads the selected player's character using their campaign user ID.
                CharacterScreen(
                    campaignId = campaignId,
                    userId = selectedPartyMemberUserId!!,
                    viewModel = characterViewModel,
                    modifier = Modifier.fillMaxSize(),
                    onBack = {
                        selectedPartyMemberUserId = null
                    }
                )
            } else {
                // Shows the party roster until the DM selects a player.
                PartyScreen(
                    members = campaignMembers,
                    onPlayerClick = { userId ->
                        selectedPartyMemberUserId = userId
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        selectedDestination == ActiveSessionDestination.NOTES && isDungeonMaster -> {
            JournalScreen(
                viewModel = journalViewModel,
                modifier = Modifier.fillMaxSize(),
                screenTitle = "Session Notes",
                screenDescription = "Your private Dungeon Master notes"
            )
        }

        selectedDestination == ActiveSessionDestination.TOOLS && isDungeonMaster -> {
            if (encounterDiceContext != null) {
                // Opens the existing Dice Roller with the selected encounter context.
                DiceRollScreen(
                    viewModel = diceRollViewModel,
                    onBack = {
                        diceRollViewModel.clearEncounterContext()
                        encounterDiceContext = null
                    }
                )
            } else {
                EncounterTrackerScreen(
                    viewModel = encounterViewModel,
                    modifier = Modifier.fillMaxSize(),
                    onOpenDiceRoller = { diceContext ->
                        // Stores the selected combatant and roll information.
                        encounterDiceContext = diceContext

                        // Activates encounter mode in the existing Dice Roller.
                        diceRollViewModel.setEncounterContext(diceContext)
                    }
                )
            }
        }

        selectedDestination == ActiveSessionDestination.CHARACTER && !isDungeonMaster -> {
            CharacterScreen(
                campaignId = campaignId,
                userId = currentUserId,
                viewModel = characterViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }

        selectedDestination == ActiveSessionDestination.DICE && !isDungeonMaster -> {
            DiceRollScreen(
                viewModel = diceRollViewModel
            )
        }

        selectedDestination == ActiveSessionDestination.JOURNAL && !isDungeonMaster -> {
            JournalScreen(
                viewModel = journalViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }

        selectedDestination == ActiveSessionDestination.GALLERY -> {
            CampaignGalleryScreen(
                photos = campaignPhotos,
                uploaderUsernames = uploaderUsernames,
                isLoading = photosLoading,
                errorMessage = photoErrorMessage,
                currentUserId = currentUserId,
                isDungeonMaster = isDungeonMaster,
                onDeletePhoto = onDeletePhoto,
                onAddPhotoClick = {
                    showAddPhotoOptions = true
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        else -> {
            ActiveSessionPlaceholder(
                destination = selectedDestination
            )
        }
    }
}

@Composable
private fun PhotoOption(
    symbol: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
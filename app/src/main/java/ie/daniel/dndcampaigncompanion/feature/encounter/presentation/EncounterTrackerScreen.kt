package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity
import ie.daniel.dndcampaigncompanion.feature.dice.domain.EncounterDiceContext
import ie.daniel.dndcampaigncompanion.feature.dice.domain.EncounterDiceContextFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Main screen for managing an active encounter and viewing completed encounters.
 *
 * The ViewModel supplies the encounter data and handles operations such as
 * creating encounters, advancing turns, updating combatants and saving rolls.
 *
 * This composable manages the presentation and temporary UI state, including
 * which dialogs are currently open.
 *
 * The onOpenDiceRoller callback allows the encounter screen to navigate to
 * the dice roller with the appropriate combatant and roll context.
 */
@Composable
fun EncounterTrackerScreen(
    viewModel: EncounterViewModel,
    modifier: Modifier = Modifier,
    onOpenDiceRoller: (EncounterDiceContext) -> Unit
) {
    // Collect the ViewModel's StateFlow as Compose state.
    // When the encounter data changes, Compose automatically recomposes
    // the relevant UI to display the latest information.
    val uiState by viewModel.uiState.collectAsState()

    // Save the visibility of each dialog across configuration changes.
    // These values control presentation only; encounter data is held by the ViewModel.
    var showCreateDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showAddEnemyDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showEndEncounterDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showSelectRollPurposeDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Determine which theme is active by checking the background luminance.
    // This allows the screen to select a suitable background texture
    // and button colours for both light and dark themes.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Use parchment artwork in the light theme and leather artwork in dark mode.
    val backgroundTexture = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Use the theme's secondary colour for headings and accent elements.
    val accentColor = MaterialTheme.colorScheme.secondary

    // Configure the main action buttons differently for each theme
    // so that their background and text remain visually distinct.
    val actionButtonColors = ButtonDefaults.buttonColors(
        containerColor = if (isLightTheme) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondary
        },
        contentColor = if (isLightTheme) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSecondary
        }
    )

    // Box allows the background image to sit behind the screen content.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundTexture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // The entire screen is vertically scrollable to support smaller
        // displays and landscape orientation where vertical space is limited.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen title and a short description of the encounter tracker.
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Encounter Tracker",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )

                Text(
                    text = "Manage combat, initiative and participant HP.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Display any error reported by the ViewModel.
            // The error container colours distinguish the message from normal content.
            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = uiState.errorMessage!!,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Show a loading indicator while encounter data is being retrieved.
            // Historical encounters have their own loading state because
            // their participants and roll history may need to be loaded separately.
            if (uiState.isLoading || uiState.isLoadingHistoricalEncounter) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = accentColor
                )
            } else {
                // If a completed encounter has been selected, show its saved
                // information instead of the active encounter controls.
                val historicalEncounter = uiState.historicalEncounter

                if (historicalEncounter != null) {
                    // Return to the normal encounter tracker by closing
                    // the historical encounter view in the ViewModel.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.closeHistoricalEncounter()
                            }
                        ) {
                            Text("Back")
                        }
                    }

                    // Display the name of the selected completed encounter.
                    Text(
                        text = historicalEncounter.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )

                    // A status label makes it clear that this encounter
                    // is being viewed as history rather than actively managed.
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "COMPLETED",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    // Convert the completion timestamp into a readable date.
                    // If no completion timestamp exists, display a fallback message.
                    Text(
                        text = historicalEncounter.completedAt?.let { timestamp ->
                            "Completed ${SimpleDateFormat(
                                "dd MMM yyyy, HH:mm",
                                Locale.getDefault()
                            ).format(Date(timestamp))}"
                        } ?: "Completion date unavailable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Display the combatants as they were recorded
                    // when the encounter was completed.
                    Text(
                        text = "Final Participants",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )

                    // Show an empty message if the encounter has no saved participants.
                    if (uiState.historicalCombatants.isEmpty()) {
                        Text(
                            text = "No participants were recorded for this encounter.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        // Each historical combatant is displayed in a separate card.
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            uiState.historicalCombatants.forEach { combatant ->
                                HistoricalCombatantCard(
                                    combatant = combatant
                                )
                            }
                        }
                    }

                    // Historical roll records are displayed using the reusable
                    // encounter roll history section.
                    Text(
                        text = "Roll History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )

                    EncounterRollHistorySection(
                        rolls = uiState.historicalRollHistory
                    )

                    // Another way to exit the historical encounter view.
                    OutlinedButton(
                        onClick = {
                            viewModel.closeHistoricalEncounter()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Previous Encounters")
                    }
                } else {
                    // No historical encounter is selected, so display
                    // the current active encounter or the creation screen.
                    val encounter = uiState.activeEncounter

                    if (encounter == null) {
                        // Empty state shown when there is no active encounter.
                        // The user can start a new encounter from here.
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
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "No Active Encounter",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentColor
                                )

                                Text(
                                    text = "Create an encounter to begin tracking combat.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Opens the encounter creation dialog.
                                Button(
                                    onClick = {
                                        showCreateDialog = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = actionButtonColors
                                ) {
                                    Text("Create Encounter")
                                }
                            }
                        }

                        // If previous encounters exist, allow the user to
                        // open them and review their saved details.
                        if (uiState.encounters.isNotEmpty()) {
                            Text(
                                text = "Previous Encounters",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )

                            // Only display completed/inactive encounters here.
                            uiState.encounters
                                .filter { !it.isActive }
                                .forEach { previousEncounter ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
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
                                                text = previousEncounter.name,
                                                fontWeight = FontWeight.Medium,
                                                color = accentColor
                                            )

                                            // Display the completion date when available.
                                            Text(
                                                text = previousEncounter.completedAt?.let { timestamp ->
                                                    "Completed ${SimpleDateFormat(
                                                        "dd MMM yyyy, HH:mm",
                                                        Locale.getDefault()
                                                    ).format(Date(timestamp))}"
                                                } ?: "Completed encounter",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            // Ask the ViewModel to load this encounter
                                            // into the historical encounter view.
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.openPreviousEncounter(previousEncounter)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("View Details")
                                            }
                                        }
                                    }
                                }
                        }
                    } else {
                        // The active encounter exists, so retrieve the combatant
                        // whose index currently matches the active turn.
                        val currentCombatant =
                            uiState.combatants.getOrNull(encounter.currentTurnIndex)

                        // Display the encounter name, current round and active status.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = encounter.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )

                                Text(
                                    text = "Round ${encounter.roundNumber}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = accentColor
                                )
                            }

                            // Status badge distinguishes an active encounter
                            // from one being viewed in historical mode.
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 7.dp
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // Highlight the combatant whose turn it currently is.
                        // This card is only shown when a valid current combatant exists.
                        if (currentCombatant != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    accentColor
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "CURRENT TURN",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )

                                    Text(
                                        text = currentCombatant.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }

                        // Main encounter actions.
                        // Weight gives the first two buttons equal available width.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Advance to the next combatant's turn.
                            // Disabled if there are no combatants or an operation is saving.
                            Button(
                                onClick = {
                                    viewModel.advanceTurn()
                                },
                                modifier = Modifier.weight(1f),
                                enabled = uiState.combatants.isNotEmpty() && !uiState.isSaving,
                                colors = actionButtonColors
                            ) {
                                Text("Next Turn")
                            }

                            // Opens the dialog for adding an enemy combatant.
                            OutlinedButton(
                                onClick = {
                                    showAddEnemyDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !uiState.isSaving
                            ) {
                                Text("Add Enemy")
                            }

                            // Select the current combatant and open the roll purpose dialog.
                            // The selected combatant ID is stored in the ViewModel.
                            IconButton(
                                onClick = {
                                    if (currentCombatant != null) {
                                        viewModel.selectCombatant(currentCombatant.id)
                                        showSelectRollPurposeDialog = true
                                    }
                                },
                                enabled = currentCombatant != null && !uiState.isSaving
                            ) {
                                Text(
                                    text = "🎲",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                        }

                        // Roll initiative for every combatant in the encounter.
                        // Disable the action while saving or when the list is empty.
                        OutlinedButton(
                            onClick = {
                                viewModel.rollAllInitiative()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.combatants.isNotEmpty() && !uiState.isSaving
                        ) {
                            Text(
                                if (uiState.isSaving) {
                                    "Rolling Initiative..."
                                } else {
                                    "Roll All Initiative"
                                }
                            )
                        }

                        // Display combatants in their current initiative order.
                        Text(
                            text = "Initiative Order",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor
                        )

                        // Show an empty state if no combatants have been added yet.
                        if (uiState.combatants.isEmpty()) {
                            Text(
                                text = "No participants have been added yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            // Each combatant card receives its current-turn status
                            // and callbacks for updating initiative and hit points.
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                uiState.combatants.forEach { combatant ->
                                    CombatantCard(
                                        combatant = combatant,
                                        isCurrentTurn = combatant.id == currentCombatant?.id,
                                        onInitiativeChanged = { initiative ->
                                            // Forward initiative changes to the ViewModel
                                            // so the encounter state can be updated.
                                            viewModel.updateInitiative(
                                                combatantId = combatant.id,
                                                initiative = initiative
                                            )
                                        },
                                        onHitPointsChanged = { hp ->
                                            // Forward HP changes to the ViewModel.
                                            viewModel.updateHitPoints(
                                                combatantId = combatant.id,
                                                currentHp = hp
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // Ending an encounter is a separate action that requires
                        // confirmation before the ViewModel completes it.
                        OutlinedButton(
                            onClick = {
                                showEndEncounterDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isSaving
                        ) {
                            Text("End Encounter")
                        }

                        // Show the dice rolls recorded during the active encounter.
                        EncounterRollHistorySection(
                            rolls = uiState.encounterRollHistory
                        )
                    }
                }
            }
        }
    }

    // Encounter creation dialog.
    // The dialog closes only after the ViewModel reports successful creation.
    if (showCreateDialog) {
        CreateEncounterDialog(
            isSaving = uiState.isSaving,
            onDismiss = {
                showCreateDialog = false
            },
            onCreate = { name, addPlayers ->
                viewModel.createEncounter(
                    name = name,
                    addPlayerCharacters = addPlayers,
                    onSuccess = {
                        showCreateDialog = false
                    }
                )
            }
        )
    }

    // Dialog for adding an enemy to the active encounter.
    // The entered HP is used as both current and maximum HP for the new enemy.
    if (showAddEnemyDialog) {
        AddEnemyDialog(
            isSaving = uiState.isSaving,
            onDismiss = {
                showAddEnemyDialog = false
            },
            onAdd = { name, hp, strength, dexterity, constitution, intelligence, wisdom, charisma ->
                viewModel.addEnemy(
                    name = name,
                    currentHp = hp,
                    maxHp = hp,
                    strength = strength,
                    dexterity = dexterity,
                    constitution = constitution,
                    intelligence = intelligence,
                    wisdom = wisdom,
                    charisma = charisma,
                    onSuccess = {
                        showAddEnemyDialog = false
                    }
                )
            }
        )
    }

    // Show the roll purpose dialog for the combatant selected above.
    if (showSelectRollPurposeDialog) {
        // Find the selected combatant from the current encounter state.
        val selectedCombatant = uiState.combatants.firstOrNull {
            it.id == uiState.selectedCombatantId
        }

        // Only display the dialog if the selected combatant still exists.
        if (selectedCombatant != null) {
            SelectRollPurposeDialog(
                combatantName = selectedCombatant.name,
                onDismiss = {
                    showSelectRollPurposeDialog = false
                },
                onRollPurposeSelected = { purpose, ability ->
                    // Build a dice context containing the encounter state,
                    // combatant, roll purpose and optional selected ability.
                    // This context allows the dice roller to understand
                    // what the roll is being used for.
                    val diceContext = EncounterDiceContextFactory.create(
                        encounterState = uiState,
                        combatantId = selectedCombatant.id,
                        rollPurpose = purpose,
                        selectedAbility = ability
                    )

                    // Close the dialog before navigating to the dice roller.
                    showSelectRollPurposeDialog = false

                    // The factory may return null if it cannot create
                    // a valid context for the selected roll.
                    if (diceContext != null) {
                        onOpenDiceRoller(diceContext)
                    }
                }
            )
        }
    }

    // Confirmation dialog to prevent accidentally ending an encounter.
    if (showEndEncounterDialog) {
        AlertDialog(
            onDismissRequest = {
                showEndEncounterDialog = false
            },
            title = {
                Text("End Encounter?")
            },
            text = {
                Text("Are you sure you want to end this encounter?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Ask the ViewModel to complete the encounter.
                        // Close the dialog once the operation finishes successfully.
                        viewModel.endEncounter {
                            showEndEncounterDialog = false
                        }
                    }
                ) {
                    Text("End Encounter")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        // Leave the encounter active if the user cancels.
                        showEndEncounterDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Displays a combatant from a completed encounter.
 *
 * Unlike CombatantCard, this card is read-only because it represents
 * saved historical information rather than a live combat participant.
 */
@Composable
private fun HistoricalCombatantCard(
    combatant: EncounterCombatantEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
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
            // Show the combatant's name and type alongside their final HP.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = combatant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = combatant.combatantType,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Display the saved current and maximum hit points.
                Text(
                    text = "${combatant.currentHp} / ${combatant.maxHp} HP",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // Initiative is displayed as a saved historical value.
            Text(
                text = "Initiative: ${combatant.initiative}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
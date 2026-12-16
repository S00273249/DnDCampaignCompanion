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

@Composable
fun EncounterTrackerScreen(
    viewModel: EncounterViewModel,
    modifier: Modifier = Modifier,
    onOpenDiceRoller: (EncounterDiceContext) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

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

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundTexture = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val accentColor = MaterialTheme.colorScheme.secondary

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

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundTexture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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

            if (uiState.isLoading || uiState.isLoadingHistoricalEncounter) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = accentColor
                )
            } else {
                val historicalEncounter = uiState.historicalEncounter

                if (historicalEncounter != null) {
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

                    Text(
                        text = historicalEncounter.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )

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

                    Text(
                        text = "Final Participants",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )

                    if (uiState.historicalCombatants.isEmpty()) {
                        Text(
                            text = "No participants were recorded for this encounter.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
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

                    Text(
                        text = "Roll History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )

                    EncounterRollHistorySection(
                        rolls = uiState.historicalRollHistory
                    )

                    OutlinedButton(
                        onClick = {
                            viewModel.closeHistoricalEncounter()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Previous Encounters")
                    }
                } else {
                    val encounter = uiState.activeEncounter

                    if (encounter == null) {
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

                        if (uiState.encounters.isNotEmpty()) {
                            Text(
                                text = "Previous Encounters",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )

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
                        val currentCombatant =
                            uiState.combatants.getOrNull(encounter.currentTurnIndex)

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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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

                            OutlinedButton(
                                onClick = {
                                    showAddEnemyDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !uiState.isSaving
                            ) {
                                Text("Add Enemy")
                            }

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

                        Text(
                            text = "Initiative Order",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor
                        )

                        if (uiState.combatants.isEmpty()) {
                            Text(
                                text = "No participants have been added yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                uiState.combatants.forEach { combatant ->
                                    CombatantCard(
                                        combatant = combatant,
                                        isCurrentTurn = combatant.id == currentCombatant?.id,
                                        onInitiativeChanged = { initiative ->
                                            viewModel.updateInitiative(
                                                combatantId = combatant.id,
                                                initiative = initiative
                                            )
                                        },
                                        onHitPointsChanged = { hp ->
                                            viewModel.updateHitPoints(
                                                combatantId = combatant.id,
                                                currentHp = hp
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                showEndEncounterDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isSaving
                        ) {
                            Text("End Encounter")
                        }

                        EncounterRollHistorySection(
                            rolls = uiState.encounterRollHistory
                        )
                    }
                }
            }
        }
    }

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

    if (showSelectRollPurposeDialog) {
        val selectedCombatant = uiState.combatants.firstOrNull {
            it.id == uiState.selectedCombatantId
        }

        if (selectedCombatant != null) {
            SelectRollPurposeDialog(
                combatantName = selectedCombatant.name,
                onDismiss = {
                    showSelectRollPurposeDialog = false
                },
                onRollPurposeSelected = { purpose, ability ->
                    val diceContext = EncounterDiceContextFactory.create(
                        encounterState = uiState,
                        combatantId = selectedCombatant.id,
                        rollPurpose = purpose,
                        selectedAbility = ability
                    )

                    showSelectRollPurposeDialog = false

                    if (diceContext != null) {
                        onOpenDiceRoller(diceContext)
                    }
                }
            )
        }
    }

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
                        showEndEncounterDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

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

                Text(
                    text = "${combatant.currentHp} / ${combatant.maxHp} HP",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = "Initiative: ${combatant.initiative}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.EncounterCombatantEntity

@Composable
fun EncounterTrackerScreen(
    viewModel: EncounterViewModel,
    modifier: Modifier = Modifier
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Encounter Tracker",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Manage combat, initiative and participant HP.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            val encounter = uiState.activeEncounter

            if (encounter == null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "No Active Encounter",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Create an encounter to begin tracking combat."
                        )

                        Button(
                            onClick = {
                                showCreateDialog = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Encounter")
                        }
                    }
                }

                if (uiState.encounters.isNotEmpty()) {
                    Text(
                        text = "Previous Encounters",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    uiState.encounters.forEach { previousEncounter ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = previousEncounter.name,
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    text = "Completed encounter",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Round ${encounter.roundNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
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
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (currentCombatant != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CURRENT TURN",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = currentCombatant.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.advanceTurn()
                        },
                        modifier = Modifier.weight(1f),
                        enabled = uiState.combatants.isNotEmpty() && !uiState.isSaving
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
                }

                OutlinedButton(
                    onClick = {
                        viewModel.rollAllInitiative()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.combatants.isNotEmpty() && !uiState.isSaving
                ) {
                    Text(if (uiState.isSaving) "Rolling Initiative..." else "Roll All Initiative")
                }

                Text(
                    text = "Initiative Order",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (uiState.combatants.isEmpty()) {
                    Text(
                        text = "No participants have been added yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.combatants,
                            key = { it.id }
                        ) { combatant ->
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
private fun CombatantCard(
    combatant: EncounterCombatantEntity,
    isCurrentTurn: Boolean,
    onInitiativeChanged: (Int) -> Unit,
    onHitPointsChanged: (Int) -> Unit
) {
    var initiativeText by remember(combatant.id, combatant.initiative) {
        mutableStateOf(combatant.initiative.toString())
    }

    var hpText by remember(combatant.id, combatant.currentHp) {
        mutableStateOf(combatant.currentHp.toString())
    }

    var showHpEditor by rememberSaveable(combatant.id) {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentTurn) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = combatant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = if (combatant.combatantType == "PLAYER") {
                            "Player Character"
                        } else {
                            "Enemy"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isCurrentTurn) {
                    Text(
                        text = "TURN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = initiativeText,
                    onValueChange = {
                        initiativeText = it.filter { character ->
                            character.isDigit() || character == '-'
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Initiative")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Button(
                    onClick = {
                        initiativeText.toIntOrNull()?.let(onInitiativeChanged)
                    },
                    enabled = initiativeText.toIntOrNull() != null
                ) {
                    Text("Save")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HP: ${combatant.currentHp} / ${combatant.maxHp}",
                    fontWeight = FontWeight.Medium
                )

                TextButton(
                    onClick = {
                        showHpEditor = !showHpEditor
                    }
                ) {
                    Text(if (showHpEditor) "Cancel" else "Update HP")
                }
            }

            if (showHpEditor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hpText,
                        onValueChange = {
                            hpText = it.filter { character ->
                                character.isDigit()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Text("Current HP")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    Button(
                        onClick = {
                            hpText.toIntOrNull()?.let(onHitPointsChanged)
                            showHpEditor = false
                        },
                        enabled = hpText.toIntOrNull() != null &&
                                hpText.toIntOrNull()!! <= combatant.maxHp
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateEncounterDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, Boolean) -> Unit
) {
    var name by rememberSaveable {
        mutableStateOf("")
    }

    var addPlayers by rememberSaveable {
        mutableStateOf(true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Create Encounter")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Encounter Name")
                    },
                    singleLine = true
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = addPlayers,
                        onCheckedChange = {
                            addPlayers = it
                        }
                    )

                    Text("Add campaign player characters")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && !isSaving,
                onClick = {
                    onCreate(name.trim(), addPlayers)
                }
            ) {
                Text(if (isSaving) "Creating..." else "Create")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AddEnemyDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int, Int, Int, Int, Int, Int) -> Unit
) {
    var name by rememberSaveable {
        mutableStateOf("")
    }

    var hpText by rememberSaveable {
        mutableStateOf("10")
    }

    // Enemy ability scores default to 10, which gives a modifier of +0.
    var strengthText by rememberSaveable {
        mutableStateOf("10")
    }

    var dexterityText by rememberSaveable {
        mutableStateOf("10")
    }

    var constitutionText by rememberSaveable {
        mutableStateOf("10")
    }

    var intelligenceText by rememberSaveable {
        mutableStateOf("10")
    }

    var wisdomText by rememberSaveable {
        mutableStateOf("10")
    }

    var charismaText by rememberSaveable {
        mutableStateOf("10")
    }

    val strength = strengthText.toIntOrNull()
    val dexterity = dexterityText.toIntOrNull()
    val constitution = constitutionText.toIntOrNull()
    val intelligence = intelligenceText.toIntOrNull()
    val wisdom = wisdomText.toIntOrNull()
    val charisma = charismaText.toIntOrNull()

    // All ability scores must be valid D&D scores between 1 and 30.
    val abilityScoresAreValid = listOf(
        strength,
        dexterity,
        constitution,
        intelligence,
        wisdom,
        charisma
    ).all { it != null && it in 1..30 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add Enemy")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Enemy Name")
                    },
                    singleLine = true
                )

                OutlinedTextField(
                    value = hpText,
                    onValueChange = {
                        hpText = it.filter(Char::isDigit)
                    },
                    label = {
                        Text("Hit Points")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Text(
                    text = "Ability Scores",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AbilityScoreField(
                        label = "STR",
                        value = strengthText,
                        onValueChange = { strengthText = it },
                        modifier = Modifier.weight(1f)
                    )

                    AbilityScoreField(
                        label = "DEX",
                        value = dexterityText,
                        onValueChange = { dexterityText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AbilityScoreField(
                        label = "CON",
                        value = constitutionText,
                        onValueChange = { constitutionText = it },
                        modifier = Modifier.weight(1f)
                    )

                    AbilityScoreField(
                        label = "INT",
                        value = intelligenceText,
                        onValueChange = { intelligenceText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AbilityScoreField(
                        label = "WIS",
                        value = wisdomText,
                        onValueChange = { wisdomText = it },
                        modifier = Modifier.weight(1f)
                    )

                    AbilityScoreField(
                        label = "CHA",
                        value = charismaText,
                        onValueChange = { charismaText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Ability scores must be between 1 and 30.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() &&
                        (hpText.toIntOrNull() ?: 0) > 0 &&
                        abilityScoresAreValid &&
                        !isSaving,
                onClick = {
                    onAdd(
                        name.trim(),
                        hpText.toInt(),
                        strength!!,
                        dexterity!!,
                        constitution!!,
                        intelligence!!,
                        wisdom!!,
                        charisma!!
                    )
                }
            ) {
                Text(if (isSaving) "Adding..." else "Add Enemy")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AbilityScoreField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = {
            onValueChange(it.filter(Char::isDigit))
        },
        modifier = modifier,
        label = {
            Text(label)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        )
    )
}

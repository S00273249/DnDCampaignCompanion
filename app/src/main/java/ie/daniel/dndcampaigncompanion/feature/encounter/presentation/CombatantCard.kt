package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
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
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

@Composable
fun CombatantCard(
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
                themedCardContainerColor()
            }
        ),
        border = BorderStroke(
            1.dp,
            if (isCurrentTurn) {
                MaterialTheme.colorScheme.secondary
            } else {
                themedCardOutlineColor()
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
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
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
                        color = MaterialTheme.colorScheme.secondary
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
                    enabled = initiativeText.toIntOrNull() != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themedPrimaryActionColor(),
                        contentColor = themedPrimaryActionContentColor()
                    )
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
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary
                )

                TextButton(
                    onClick = {
                        showHpEditor = !showHpEditor
                    }
                ) {
                    Text(
                        text = if (showHpEditor) "Cancel" else "Update HP",
                        color = MaterialTheme.colorScheme.secondary
                    )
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
                                hpText.toIntOrNull()!! <= combatant.maxHp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themedPrimaryActionColor(),
                            contentColor = themedPrimaryActionContentColor()
                        )
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
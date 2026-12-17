package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddEnemyDialog(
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
            Text(
                text = "Add Enemy",
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            // The content can scroll when the dialog is too tall for the screen.
            // This is especially useful in landscape orientation.
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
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
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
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
                Text(
                    text = if (isSaving) "Adding..." else "Add Enemy",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text(
                    text = "Cancel",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    )
}

@Composable
fun AbilityScoreField(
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
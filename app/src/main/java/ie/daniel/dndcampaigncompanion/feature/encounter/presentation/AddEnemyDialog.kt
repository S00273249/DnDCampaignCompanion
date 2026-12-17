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

/**
 * Displays a dialog allowing the Dungeon Master to add a custom enemy
 * to the current encounter.
 *
 * The dialog collects the enemy's name, hit points and six ability scores.
 * It validates the entered values before passing them to the onAdd callback.
 *
 * isSaving is controlled by the parent screen or ViewModel so the dialog
 * can disable its buttons while the enemy is being saved.
 */
@Composable
fun AddEnemyDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int, Int, Int, Int, Int, Int) -> Unit
) {
    // rememberSaveable retains the form values across configuration changes,
    // such as device rotation, while the dialog remains part of the UI.
    var name by rememberSaveable {
        mutableStateOf("")
    }

    // Store numeric input as Strings because text fields can temporarily
    // contain empty or incomplete values while the user is typing.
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

    // Convert the ability score text values to integers.
    // toIntOrNull() returns null if a value is empty or cannot be parsed.
    val strength = strengthText.toIntOrNull()
    val dexterity = dexterityText.toIntOrNull()
    val constitution = constitutionText.toIntOrNull()
    val intelligence = intelligenceText.toIntOrNull()
    val wisdom = wisdomText.toIntOrNull()
    val charisma = charismaText.toIntOrNull()

    // All six ability scores must be valid D&D scores between 1 and 30.
    // all() returns true only when every score passes the validation.
    val abilityScoresAreValid = listOf(
        strength,
        dexterity,
        constitution,
        intelligence,
        wisdom,
        charisma
    ).all { it != null && it in 1..30 }

    AlertDialog(
        // Clicking outside the dialog or pressing Back requests dismissal.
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
                // ENEMY NAME
                // The name is entered as text and displayed on a single line.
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

                // HIT POINTS
                // Keep the value as text while editing, but allow only digits.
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

                // ABILITY SCORES
                Text(
                    text = "Ability Scores",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )

                // Display two ability score fields per row.
                // Each field uses weight(1f) to share the available row width.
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

                // Inform the user of the valid range for ability scores.
                Text(
                    text = "Ability scores must be between 1 and 30.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            // Prevent submission unless the name, HP and all ability scores
            // are valid, and prevent repeated submissions while saving.
            TextButton(
                enabled = name.isNotBlank() &&
                        (hpText.toIntOrNull() ?: 0) > 0 &&
                        abilityScoresAreValid &&
                        !isSaving,
                onClick = {
                    // Convert the validated input to the values expected by the callback.
                    // trim() removes leading and trailing spaces from the enemy name.
                    // The non-null assertions are safe here because the button is
                    // disabled unless all ability scores have passed validation.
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
                // Show progress text while the parent is saving the enemy.
                Text(
                    text = if (isSaving) "Adding..." else "Add Enemy",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        dismissButton = {
            // Disable cancellation while the save operation is in progress.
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

/**
 * Reusable numeric text field for a D&D ability score.
 *
 * Receives its current value and change callback from the parent dialog,
 * keeping the actual form state managed in AddEnemyDialog.
 */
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
            // Filter out non-digit characters before passing the new value
            // back to the parent dialog.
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
package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays the recorded dice rolls belonging to an encounter.
 *
 * The list of DiceRollEntity objects is supplied by the parent composable.
 * This screen section is responsible for presenting the history, not
 * retrieving or modifying the stored rolls.
 *
 * Each roll is displayed in its own card with the combatant, roll purpose,
 * dice expression, modifier, total, encounter round and timestamp.
 */
@Composable
fun EncounterRollHistorySection(
    rolls: List<DiceRollEntity>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section heading identifies the history associated with this encounter.
        Text(
            text = "Encounter Roll History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary
        )

        // Display a placeholder when the encounter has no recorded rolls.
        if (rolls.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = themedCardContainerColor()
                ),
                border = BorderStroke(
                    1.dp,
                    themedCardOutlineColor()
                )
            ) {
                Text(
                    text = "No rolls have been recorded for this encounter yet.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Create a separate history card for every recorded roll.
            rolls.forEach { roll ->
                EncounterRollHistoryCard(roll = roll)
            }
        }
    }
}

/**
 * Displays the details of one recorded encounter dice roll.
 *
 * The DiceRollEntity contains the saved result and roll metadata.
 * The dice selection JSON is converted into a readable dice expression
 * before it is displayed.
 */
@Composable
private fun EncounterRollHistoryCard(
    roll: DiceRollEntity
) {
    // Convert the stored dice selection JSON into a readable expression,
    // such as "2d6 + 1d8".
    val diceExpression = formatDiceExpression(roll.diceSelectionsJson)

    // Convert the stored timestamp into a human-readable date and time.
    val timestamp = rememberFormattedTimestamp(roll.rolledAt)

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
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Display the combatant and roll purpose on the left,
            // with the final numerical result aligned to the right.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Use a fallback label if the roll has no combatant name.
                    Text(
                        text = roll.combatantName ?: "Unknown Combatant",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Indicates what the dice roll was used for,
                    // such as an attack, damage or another roll purpose.
                    Text(
                        text = roll.rollPurpose ?: "Other",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    // The stored total is the final result of the roll,
                    // including any modifier that was applied.
                    Text(
                        text = roll.total.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Show which dice were rolled, independently of the final total.
            Text(
                text = diceExpression,
                style = MaterialTheme.typography.bodyMedium
            )

            // Only display the modifier when it is non-zero.
            // Positive modifiers include a leading plus sign for clarity.
            if (roll.modifier != 0) {
                Text(
                    text = "Modifier: ${if (roll.modifier > 0) "+" else ""}${roll.modifier}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Show the encounter round and when the roll was recorded.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Older or missing round values default to round 1.
                Text(
                    text = "Round ${roll.roundNumber ?: 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Converts a stored Unix timestamp in milliseconds into a readable date.
 *
 * Locale.getDefault() ensures that date formatting follows the device's
 * regional settings.
 */
@Composable
private fun rememberFormattedTimestamp(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy, HH:mm",
        Locale.getDefault()
    )

    return formatter.format(Date(timestamp))
}

/**
 * Converts the JSON dice selection data into a readable dice expression.
 *
 * The JSON stores the quantity of each dice type, for example:
 * {"D6": 2, "D20": 1}
 *
 * The result becomes "2d6 + 1d20".
 *
 * Dice types are checked in a fixed order so the displayed expression
 * remains consistent between history entries.
 *
 * If the JSON is invalid or contains no recognised dice selections,
 * a generic "Dice roll" description is returned instead.
 */
private fun formatDiceExpression(diceSelectionsJson: String): String {
    return try {
        // Parse the stored JSON string into an object that can be queried
        // for the quantity associated with each dice type.
        val selections = JSONObject(diceSelectionsJson)

        // Collect the readable expressions for dice with quantities above zero.
        val expressions = mutableListOf<String>()

        // Define the supported dice types in the order they should appear.
        val diceTypes = listOf("D4", "D6", "D8", "D10", "D12", "D20", "D100")

        diceTypes.forEach { diceType ->
            // optInt returns the supplied default of zero if the key
            // is missing or cannot be read as an integer.
            val quantity = selections.optInt(diceType, 0)

            // Ignore dice types that were not selected.
            if (quantity > 0) {
                // Convert the dice name to lowercase for standard notation,
                // e.g. D6 becomes d6.
                expressions.add("${quantity}${diceType.lowercase()}")
            }
        }

        // Join individual dice groups using a plus sign.
        // If no dice were found, display the generic fallback description.
        expressions.joinToString(" + ").ifBlank {
            "Dice roll"
        }
    } catch (exception: Exception) {
        // Malformed or unexpected JSON should not prevent the history
        // screen from displaying the rest of the recorded roll details.
        "Dice roll"
    }
}
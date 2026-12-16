package ie.daniel.dndcampaigncompanion.feature.dice.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import org.json.JSONArray
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Shared colours used throughout the encounter history.
private val Gold = Color(0xFFFFD98A)
private val GoldMuted = Color(0xFFB88A49)
private val Ivory = Color(0xFFFFF0D2)
private val Panel = Color(0xFF211317)

/**
 * Displays dice rolls saved for a particular encounter combatant.
 *
 * Unlike personal roll history, these records are loaded from Room
 * and include the encounter information saved with each roll.
 */
@Composable
fun EncounterRollHistory(
    history: List<DiceRollEntity>
) {
    if (history.isEmpty()) {
        Text(
            text = "No encounter rolls recorded yet.",
            color = GoldMuted,
            fontSize = 13.sp
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        history.forEach { roll ->
            EncounterRollHistoryCard(roll = roll)
        }
    }
}

/**
 * Displays one saved encounter roll.
 */
@Composable
private fun EncounterRollHistoryCard(
    roll: DiceRollEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        ),
        border = BorderStroke(1.dp, GoldMuted)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Show the combatant and the final roll total.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = roll.combatantName ?: "Unknown Combatant",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Text(
                        text = roll.rollPurpose ?: "Other",
                        color = Ivory,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = roll.total.toString(),
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }

            HorizontalDivider(color = GoldMuted)

            // Display the individual dice results.
            Text(
                text = formatIndividualResults(roll.individualResultsJson),
                color = Ivory,
                fontSize = 13.sp
            )

            // Display the dice expression used for this roll.
            Text(
                text = "Dice: ${formatDiceExpression(roll.diceSelectionsJson)}",
                color = GoldMuted,
                fontSize = 12.sp
            )

            // Display the subtotal and modifier.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Subtotal: ${roll.subtotal}",
                    color = GoldMuted,
                    fontSize = 12.sp
                )

                Text(
                    text = "Modifier: ${
                        if (roll.modifier >= 0) "+" else ""
                    }${roll.modifier}",
                    color = GoldMuted,
                    fontSize = 12.sp
                )
            }

            // Display the encounter round and the time of the roll.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Round ${roll.roundNumber ?: "—"}",
                    color = GoldMuted,
                    fontSize = 12.sp
                )

                Text(
                    text = formatRollTimestamp(roll.rolledAt),
                    color = GoldMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

/**
 * Converts the saved dice selection JSON into a readable expression.
 *
 * For example, two D6 dice and one D20 become "2D6 + 1D20".
 */
private fun formatDiceExpression(json: String): String {
    return try {
        val selections = JSONArray(json)

        (0 until selections.length()).mapNotNull { index ->
            val selection = selections.optJSONObject(index)
                ?: return@mapNotNull null

            val quantity = selection.optInt("quantity", 0)
            val sides = selection.optInt("sides", 0)

            if (quantity <= 0 || sides <= 0) {
                null
            } else {
                "${quantity}D$sides"
            }
        }.joinToString(" + ").ifBlank { "Unknown dice" }
    } catch (_: Exception) {
        "Unknown dice"
    }
}

/**
 * Converts the saved individual dice results into readable text.
 *
 * For example, "D6: 4 + D20: 16".
 */
private fun formatIndividualResults(json: String): String {
    return try {
        val results = JSONArray(json)

        (0 until results.length()).mapNotNull { index ->
            val result = results.optJSONObject(index)
                ?: return@mapNotNull null

            val diceType = result.optString("diceType", "")
            val value = result.optInt("value", -1)

            if (diceType.isBlank() || value < 0) {
                null
            } else {
                "$diceType: $value"
            }
        }.joinToString("  +  ").ifBlank { "No individual results" }
    } catch (_: Exception) {
        "No individual results"
    }
}

/**
 * Converts the saved timestamp into the device's local date and time.
 */
private fun formatRollTimestamp(timestamp: Long): String {
    return try {
        val formatter = DateTimeFormatter.ofPattern("dd MMM, HH:mm")

        Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(formatter)
    } catch (_: Exception) {
        "Unknown time"
    }
}

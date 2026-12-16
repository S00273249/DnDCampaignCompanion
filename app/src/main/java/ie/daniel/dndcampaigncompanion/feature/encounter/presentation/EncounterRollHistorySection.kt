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

@Composable
fun EncounterRollHistorySection(
    rolls: List<DiceRollEntity>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Encounter Roll History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary
        )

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
            rolls.forEach { roll ->
                EncounterRollHistoryCard(roll = roll)
            }
        }
    }
}

@Composable
private fun EncounterRollHistoryCard(
    roll: DiceRollEntity
) {
    val diceExpression = formatDiceExpression(roll.diceSelectionsJson)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = roll.combatantName ?: "Unknown Combatant",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = roll.rollPurpose ?: "Other",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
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

            Text(
                text = diceExpression,
                style = MaterialTheme.typography.bodyMedium
            )

            if (roll.modifier != 0) {
                Text(
                    text = "Modifier: ${if (roll.modifier > 0) "+" else ""}${roll.modifier}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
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

@Composable
private fun rememberFormattedTimestamp(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy, HH:mm",
        Locale.getDefault()
    )

    return formatter.format(Date(timestamp))
}

private fun formatDiceExpression(diceSelectionsJson: String): String {
    return try {
        val selections = JSONObject(diceSelectionsJson)
        val expressions = mutableListOf<String>()

        val diceTypes = listOf("D4", "D6", "D8", "D10", "D12", "D20", "D100")

        diceTypes.forEach { diceType ->
            val quantity = selections.optInt(diceType, 0)

            if (quantity > 0) {
                expressions.add("${quantity}${diceType.lowercase()}")
            }
        }

        expressions.joinToString(" + ").ifBlank {
            "Dice roll"
        }
    } catch (exception: Exception) {
        "Dice roll"
    }
}
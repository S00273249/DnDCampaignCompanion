package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.DiceRollEntity
import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollResult
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.components.EncounterRollHistory
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays the completed dice roll, individual results and roll history.
 *
 * The parent screen supplies the dice showcase and the callbacks
 * used to handle user interactions.
 */
@Composable
fun DiceResultsContent(
    latestResult: RollResult?,
    history: List<RollResult>,
    onRollAgain: () -> Unit,
    onClearHistory: () -> Unit,
    diceShowcase: @Composable () -> Unit,
    encounterHistory: List<DiceRollEntity> = emptyList(),
    isEncounterMode: Boolean = false
) {
    // Get the current theme's colours so the results screen follows the app-wide design system.
    val accentColor = themedAccentColor()
    val cardColor = themedCardContainerColor()
    val cardOutline = themedCardOutlineColor()
    val primaryActionColor = themedPrimaryActionColor()
    val primaryActionContentColor = themedPrimaryActionContentColor()

    // Determine whether the current theme is light or dark using the background's brightness.
    // The corresponding artwork provides a different visual texture for each theme.
    val isLightTheme =
        MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // The Box layers the background artwork behind the scrollable results content.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // The entire screen scrolls vertically so result details and history remain
        // accessible on smaller displays and when the content grows.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // RESULTS HEADING
            // Displays a decorative heading and gradient divider to mark the completed roll.
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "✦  ROLL COMPLETE  ✦",
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )

                // A horizontal gradient fades at both ends while highlighting the centre.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    cardOutline,
                                    accentColor,
                                    cardOutline,
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // 3D DICE SHOWCASE
            // The parent composable provides the dice visuals, keeping their implementation
            // separate from the layout and result information displayed on this screen.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                contentAlignment = Alignment.Center
            ) {
                diceShowcase()
            }

            // MAIN RESULT PANEL
            // The result is nullable because this content can be displayed before a roll exists.
            // Only show the detailed result panel when a completed roll is available.
            latestResult?.let { result ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        // A vertical gradient adds depth while using colours from the current theme.
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    cardColor,
                                    MaterialTheme.colorScheme.surface
                                )
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "ROLL RESULT",
                        modifier = Modifier.fillMaxWidth(),
                        color = accentColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        letterSpacing = 2.sp
                    )

                    HorizontalDivider(color = cardOutline)

                    // Display each individual die result before showing the calculated total.
                    result.individualResults.forEach { diceResult ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = diceResult.diceType.displayName,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp
                            )

                            Text(
                                text = diceResult.value.toString(),
                                color = accentColor,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = cardOutline)

                    // Subtotal is the sum of the individual dice, before applying the modifier.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Subtotal",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )

                        Text(
                            result.subtotal.toString(),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )
                    }

                    // Display positive modifiers with a '+' sign and negative modifiers as-is.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Modifier",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )

                        Text(
                            text = if (result.modifier >= 0) {
                                "+${result.modifier}"
                            } else {
                                result.modifier.toString()
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )
                    }

                    HorizontalDivider(color = cardOutline)

                    // The final total receives the strongest visual emphasis in the result panel.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL",
                            color = accentColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )

                        Text(
                            text = result.total.toString(),
                            color = accentColor,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // ROLL AGAIN BUTTON
            // The callback lets the parent screen decide how to initiate the next roll.
            Button(
                onClick = onRollAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryActionColor,
                    contentColor = primaryActionContentColor
                ),
                border = BorderStroke(1.dp, cardOutline)
            ) {
                Text(
                    text = "✦  ROLL AGAIN  ✦",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            // ROLL HISTORY
            // Encounter mode displays rolls saved for the active encounter.
            // Standard mode displays the user's personal dice roll history instead.
            if (isEncounterMode) {

                Text(
                    text = "ENCOUNTER ROLL HISTORY",
                    color = accentColor,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                // A separate composable handles the layout of saved encounter rolls.
                EncounterRollHistory(history = encounterHistory)

            } else if (history.isNotEmpty()) {

                // Personal history is only displayed when there are previous rolls to show.
                // The Clear button delegates history management to the parent screen.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ROLL HISTORY",
                        color = accentColor,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    OutlinedButton(
                        onClick = onClearHistory,
                        border = BorderStroke(1.dp, cardOutline)
                    ) {
                        Text(
                            text = "Clear",
                            color = accentColor
                        )
                    }
                }

                // Display previous results in cards, numbering them from newest to oldest.
                // The index is used to calculate the displayed roll number.
                history.forEachIndexed { index, result ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = cardColor
                        ),
                        border = BorderStroke(1.dp, cardOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ROLL ${history.size - index}",
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )

                                Text(
                                    text = result.total.toString(),
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )
                            }

                            // Join the individual die results into a single readable summary.
                            Text(
                                text = result.individualResults.joinToString("  +  ") {
                                    "${it.diceType.displayName}: ${it.value}"
                                },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )

                            // Show the subtotal and modifier separately to explain how the total was formed.
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Subtotal: ${result.subtotal}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )

                                Text(
                                    text = "Modifier: ${
                                        if (result.modifier >= 0) "+" else ""
                                    }${result.modifier}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Adds a little extra space at the bottom so the final item is not tight against the edge.
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
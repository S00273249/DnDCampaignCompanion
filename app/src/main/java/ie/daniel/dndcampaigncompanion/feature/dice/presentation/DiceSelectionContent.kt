package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceType
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

@Composable
fun DiceSelectionContent(
    modifier: Modifier = Modifier,
    diceQuantities: Map<DiceType, Int>,
    modifierValue: Int,
    totalDice: Int,
    canRoll: Boolean,
    onDiceQuantityChange: (DiceType, Int) -> Unit,
    onModifierChange: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onConfirmSelection: () -> Unit
) {
    val selectedDice = DiceType.entries.filter {
        (diceQuantities[it] ?: 0) > 0
    }

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val accentColor = themedAccentColor()
    val cardColor = themedCardContainerColor()
    val cardOutline = themedCardOutlineColor()
    val primaryActionColor = themedPrimaryActionColor()
    val primaryActionContentColor = themedPrimaryActionContentColor()

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Keep the background fixed while the dice selection content scrolls.
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // The entire dice selection screen can scroll in landscape.
        // This prevents the lower controls and Ready to Roll button
        // from being clipped when the available screen height is limited.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 10.dp,
                    vertical = 4.dp
                ),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "❖",
                        color = accentColor,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.size(6.dp))

                    Text(
                        text = "Dice Roller",
                        color = accentColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(2.dp))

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

            Text(
                text = "Select Dice",
                color = accentColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            DiceType.entries.chunked(4).forEach { diceRow ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    diceRow.forEach { diceType ->
                        val quantity = diceQuantities[diceType] ?: 0

                        DiceTypeTile(
                            diceType = diceType,
                            selected = quantity > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(70.dp),
                            onClick = {
                                onDiceQuantityChange(
                                    diceType,
                                    quantity + 1
                                )
                            }
                        )
                    }

                    repeat(4 - diceRow.size) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .height(70.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Selected Dice",
                    color = accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                TextButton(
                    onClick = onClearSelection,
                    enabled = selectedDice.isNotEmpty()
                ) {
                    Text(
                        text = "Clear",
                        color = if (selectedDice.isNotEmpty()) {
                            accentColor
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = cardColor,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, cardOutline)
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 5.dp,
                        vertical = 3.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (selectedDice.isEmpty()) {
                        Text(
                            text = "Tap a die above to add it",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        selectedDice.chunked(4).forEach { selectedRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                selectedRow.forEach { diceType ->
                                    val quantity = diceQuantities[diceType] ?: 0

                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = diceType.displayName,
                                            color = accentColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )

                                        Text(
                                            text = "−",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 16.sp,
                                            modifier = Modifier
                                                .clickable {
                                                    onDiceQuantityChange(
                                                        diceType,
                                                        quantity - 1
                                                    )
                                                }
                                                .padding(horizontal = 2.dp)
                                        )

                                        Text(
                                            text = quantity.toString(),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 11.sp
                                        )

                                        Text(
                                            text = "+",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 16.sp,
                                            modifier = Modifier
                                                .clickable {
                                                    onDiceQuantityChange(
                                                        diceType,
                                                        quantity + 1
                                                    )
                                                }
                                                .padding(horizontal = 2.dp)
                                        )
                                    }
                                }

                                repeat(4 - selectedRow.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Modifier",
                color = accentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = cardColor,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, cardOutline)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 3.dp
                    ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantityButton(
                        label = "−",
                        onClick = {
                            onModifierChange(modifierValue - 1)
                        }
                    )

                    Text(
                        text = if (modifierValue > 0) {
                            "+$modifierValue"
                        } else {
                            modifierValue.toString()
                        },
                        color = accentColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    QuantityButton(
                        label = "+",
                        onClick = {
                            onModifierChange(modifierValue + 1)
                        }
                    )
                }
            }

            Text(
                text = "Total dice: $totalDice",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onConfirmSelection,
                enabled = canRoll,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryActionColor,
                    contentColor = primaryActionContentColor,
                    disabledContainerColor = cardColor,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(1.5.dp, cardOutline)
            ) {
                Text(
                    text = "♧  READY TO ROLL",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun DiceTypeTile(
    diceType: DiceType,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accentColor = themedAccentColor()
    val cardColor = themedCardContainerColor()
    val cardOutline = themedCardOutlineColor()

    val background = if (selected) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.secondaryContainer,
                cardColor
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                cardColor,
                MaterialTheme.colorScheme.surface
            )
        )
    }

    Column(
        modifier = modifier
            .background(background, RoundedCornerShape(10.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentColor else cardOutline,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = diceSymbol(diceType),
            color = accentColor,
            fontSize = 25.sp,
            fontWeight = FontWeight.Light
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = diceType.displayName,
            color = accentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun QuantityButton(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 36.dp, height = 30.dp)
            .clickable(enabled = enabled, onClick = onClick),
        color = if (enabled) {
            themedPrimaryActionColor()
        } else {
            themedCardContainerColor()
        },
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            themedCardOutlineColor()
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (enabled) {
                    themedPrimaryActionContentColor()
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun diceSymbol(diceType: DiceType): String =
    when (diceType) {
        DiceType.D4 -> "△"
        DiceType.D6 -> "◇"
        DiceType.D8 -> "✧"
        DiceType.D10 -> "◈"
        DiceType.D12 -> "⬡"
        DiceType.D20 -> "✥"
        DiceType.D100 -> "⑩"
    }
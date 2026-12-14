package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceType

private val Gold = Color(0xFFFFD98A)
private val GoldMuted = Color(0xFFB88A49)
private val Ruby = Color(0xFF9D1830)
private val RubyBright = Color(0xFFCC3045)
private val Panel = Color(0xFF211317)
private val PanelLight = Color(0xFF32191F)
private val Ivory = Color(0xFFFFF0D2)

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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF171014),
                        Color(0xFF26191B),
                        Color(0xFF120D11)
                    )
                )
            )
            .padding(
                horizontal = 14.dp,
                vertical = 8.dp
            ),
        verticalArrangement = Arrangement.spacedBy(7.dp)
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
                    color = RubyBright,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.size(8.dp))

                Text(
                    text = "Dice Roller",
                    color = Gold,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                GoldMuted,
                                Gold,
                                GoldMuted,
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Text(
            text = "Select Dice",
            color = Gold,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        DiceType.entries.chunked(4).forEach { diceRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                diceRow.forEach { diceType ->
                    val quantity = diceQuantities[diceType] ?: 0

                    DiceTypeTile(
                        diceType = diceType,
                        selected = quantity > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(82.dp),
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
                            .height(82.dp)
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
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            TextButton(
                onClick = onClearSelection,
                enabled = selectedDice.isNotEmpty()
            ) {
                Text(
                    text = "Clear",
                    color = if (selectedDice.isNotEmpty()) {
                        RubyBright
                    } else {
                        GoldMuted
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Panel,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldMuted.copy(alpha = 0.8f))
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 7.dp,
                    vertical = 6.dp
                ),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (selectedDice.isEmpty()) {
                    Text(
                        text = "Tap a die above to add it",
                        color = Ivory.copy(alpha = 0.65f),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    selectedDice.chunked(4).forEach { selectedRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                        color = Gold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(
                                        text = "−",
                                        color = Ivory,
                                        fontSize = 17.sp,
                                        modifier = Modifier
                                            .clickable {
                                                onDiceQuantityChange(
                                                    diceType,
                                                    quantity - 1
                                                )
                                            }
                                            .padding(horizontal = 3.dp)
                                    )

                                    Text(
                                        text = quantity.toString(),
                                        color = Ivory,
                                        fontSize = 12.sp
                                    )

                                    Text(
                                        text = "+",
                                        color = Ivory,
                                        fontSize = 17.sp,
                                        modifier = Modifier
                                            .clickable {
                                                onDiceQuantityChange(
                                                    diceType,
                                                    quantity + 1
                                                )
                                            }
                                            .padding(horizontal = 3.dp)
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
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Panel,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldMuted)
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 5.dp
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
                    color = Gold,
                    fontSize = 25.sp,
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
            color = Ivory.copy(alpha = 0.8f),
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onConfirmSelection,
            enabled = canRoll,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ruby,
                contentColor = Gold,
                disabledContainerColor = PanelLight,
                disabledContentColor = GoldMuted
            ),
            border = BorderStroke(1.5.dp, Gold)
        ) {
            Text(
                text = "♧  READY TO ROLL",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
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
    val background = if (selected) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF5B2028),
                Color(0xFF291318)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFF351B20),
                Color(0xFF201317)
            )
        )
    }

    Column(
        modifier = modifier
            .background(background, RoundedCornerShape(12.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Gold else GoldMuted,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = diceSymbol(diceType),
            color = Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Light
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = diceType.displayName,
            color = Gold,
            fontSize = 15.sp,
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
            .size(width = 38.dp, height = 32.dp)
            .clickable(enabled = enabled, onClick = onClick),
        color = if (enabled) Ruby else PanelLight,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(
            1.dp,
            GoldMuted.copy(alpha = if (enabled) 0.8f else 0.3f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (enabled) Gold else GoldMuted,
                fontSize = 22.sp,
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

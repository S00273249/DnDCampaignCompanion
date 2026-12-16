package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceAnimationController
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceFramingMode
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceInstanceFactory
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceRollingBackground
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceRollingScene
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.ShakeDetector

@Composable
fun DiceRollScreen(
    viewModel: DiceRollViewModel,
    onBack: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()

    var hasAccelerometer by remember {
        mutableStateOf<Boolean?>(null)
    }

    val onShakeDetected = remember(viewModel) {
        {
            viewModel.onShakeDetected()
        }
    }

    val onAccelerometerAvailabilityChanged = remember {
        { available: Boolean ->
            hasAccelerometer = available
        }
    }

    ShakeDetector(
        enabled = uiState.stage == DiceRollStage.AWAITING_SHAKE,
        onShakeDetected = onShakeDetected,
        onAccelerometerAvailabilityChanged = onAccelerometerAvailabilityChanged
    )

    val animationProgress = remember {
        Animatable(1f)
    }

    val animationController = remember {
        DiceAnimationController()
    }

    LaunchedEffect(uiState.stage, uiState.pendingResult) {
        if (
            uiState.stage == DiceRollStage.ROLLING &&
            uiState.pendingResult != null
        ) {
            animationController.play(animationProgress) {
                viewModel.completeRollAnimation()
            }
        }
    }

    val previewInstances = remember(uiState.diceQuantities) {
        DiceInstanceFactory.createPreviewInstances(
            uiState.diceQuantities
        )
    }

    val rollingInstances = remember(uiState.pendingResult) {
        uiState.pendingResult?.let {
            DiceInstanceFactory.createInstances(it)
        } ?: emptyList()
    }

    val resultInstances = remember(uiState.latestResult) {
        uiState.latestResult?.let {
            DiceInstanceFactory.createInstances(it)
        } ?: emptyList()
    }

    val sceneInstances = when (uiState.stage) {
        DiceRollStage.AWAITING_SHAKE -> previewInstances
        DiceRollStage.ROLLING -> rollingInstances
        else -> emptyList()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (
            uiState.stage == DiceRollStage.AWAITING_SHAKE ||
            uiState.stage == DiceRollStage.ROLLING
        ) {
            DiceRollingBackground(
                modifier = Modifier.fillMaxSize()
            )

            DiceRollingScene(
                instances = sceneInstances,
                animationProgress = if (
                    uiState.stage == DiceRollStage.ROLLING
                ) {
                    animationProgress.value
                } else {
                    1f
                },
                modifier = Modifier.fillMaxSize(),
                framingMode = DiceFramingMode.ROLLING
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 32.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (
                        uiState.stage == DiceRollStage.ROLLING
                    ) {
                        "ROLLING..."
                    } else if (hasAccelerometer == false) {
                        "ROLL DICE"
                    } else {
                        "SHAKE TO ROLL"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFFFD98A)
                )

                if (uiState.stage == DiceRollStage.AWAITING_SHAKE) {
                    Text(
                        text = "${uiState.totalDice} dice  |  Modifier: ${
                            if (uiState.modifier >= 0) "+" else ""
                        }${uiState.modifier}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFFF0D2)
                    )

                    if (hasAccelerometer == false) {
                        OutlinedButton(
                            onClick = onShakeDetected,
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF302315),
                                contentColor = Color(0xFFFFD98A)
                            ),
                            border = BorderStroke(
                                1.dp,
                                Color(0xFFFFD98A)
                            )
                        ) {
                            Text(
                                text = "Roll Dice",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.returnToSelection()
                        }
                    ) {
                        Text("Back to Selection")
                    }
                }
            }
        } else if (uiState.stage == DiceRollStage.SELECTION) {
            DiceSelectionContent(
                modifier = Modifier.fillMaxSize(),
                diceQuantities = uiState.diceQuantities,
                modifierValue = uiState.modifier,
                totalDice = uiState.totalDice,
                canRoll = uiState.canRoll,
                onDiceQuantityChange = { diceType, quantity ->
                    viewModel.updateDiceQuantity(
                        diceType,
                        quantity
                    )
                },
                onModifierChange = { modifier ->
                    viewModel.updateModifier(modifier)
                },
                onClearSelection = {
                    viewModel.resetConfiguration()
                },
                onConfirmSelection = {
                    viewModel.confirmSelection()
                }
            )
        } else if (uiState.stage == DiceRollStage.RESULTS) {
            DiceResultsContent(
                latestResult = uiState.latestResult,
                history = uiState.rollHistory,
                onRollAgain = {
                    viewModel.returnToSelection()
                },
                onClearHistory = {
                    viewModel.clearHistory()
                },
                diceShowcase = {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        DiceRollingBackground(
                            modifier = Modifier.fillMaxSize()
                        )

                        DiceRollingScene(
                            instances = resultInstances,
                            animationProgress = 1f,
                            modifier = Modifier.fillMaxSize(),
                            framingMode = DiceFramingMode.RESULTS
                        )
                    }
                },
                encounterHistory = uiState.encounterHistory,
                isEncounterMode = uiState.encounterContext != null
            )
        }

        // Only encounter rolls display this button.
        if (uiState.encounterContext != null && onBack != null) {
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text("← Back to Encounter")
            }
        }
    }
}

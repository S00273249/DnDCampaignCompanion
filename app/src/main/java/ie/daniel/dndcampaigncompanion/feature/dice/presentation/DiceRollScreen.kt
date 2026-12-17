package ie.daniel.dndcampaigncompanion.feature.dice.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceAnimationController
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceFramingMode
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceInstanceFactory
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceRollingBackground
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.DiceRollingScene
import ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling.ShakeDetector
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor

@Composable
fun DiceRollScreen(
    viewModel: DiceRollViewModel,
    onBack: (() -> Unit)? = null
) {
    // Collect the ViewModel's StateFlow so the screen automatically updates
    // whenever the dice configuration, roll stage or results change.
    val uiState by viewModel.uiState.collectAsState()

    // Sensor availability is initially unknown until ShakeDetector reports whether
    // the device has an accelerometer. Nullable Boolean represents unknown/available/unavailable.
    var hasAccelerometer by remember {
        mutableStateOf<Boolean?>(null)
    }

    // Keep a stable callback for shake detection while this ViewModel remains the same.
    // The detector calls this function when it recognises a shake gesture.
    val onShakeDetected = remember(viewModel) {
        {
            viewModel.onShakeDetected()
        }
    }

    // Store the sensor availability reported by ShakeDetector in Compose state.
    // The UI can then offer a manual roll button when the device has no accelerometer.
    val onAccelerometerAvailabilityChanged = remember {
        { available: Boolean ->
            hasAccelerometer = available
        }
    }

    // Listen for shake gestures only while the user is waiting to roll.
    // Disabling the detector during animation and results prevents unwanted extra rolls.
    ShakeDetector(
        enabled = uiState.stage == DiceRollStage.AWAITING_SHAKE,
        onShakeDetected = onShakeDetected,
        onAccelerometerAvailabilityChanged = onAccelerometerAvailabilityChanged
    )

    // Animatable stores the animation's progress and exposes its current value to Compose.
    // The animation controller updates this value while the dice are rolling.
    val animationProgress = remember {
        Animatable(1f)
    }

    // Keep one animation controller for this screen composition rather than creating
    // a new controller every time the UI recomposes.
    val animationController = remember {
        DiceAnimationController()
    }

    // Start the dice animation when the ViewModel enters the ROLLING stage
    // and has a pending result ready to animate.
    // LaunchedEffect restarts when either key changes and cancels its previous coroutine.
    LaunchedEffect(uiState.stage, uiState.pendingResult) {
        if (
            uiState.stage == DiceRollStage.ROLLING &&
            uiState.pendingResult != null
        ) {
            // Complete the roll in the ViewModel once the visual animation finishes.
            // This separates the animation from the logic that finalises the dice result.
            animationController.play(animationProgress) {
                viewModel.completeRollAnimation()
            }
        }
    }

    // Create preview dice from the current selection.
    // remember avoids rebuilding the preview list unless the quantities actually change.
    val previewInstances = remember(uiState.diceQuantities) {
        DiceInstanceFactory.createPreviewInstances(
            uiState.diceQuantities
        )
    }

    // Create the dice instances used for the pending roll animation.
    // No instances are created when there is no pending result.
    val rollingInstances = remember(uiState.pendingResult) {
        uiState.pendingResult?.let {
            DiceInstanceFactory.createInstances(it)
        } ?: emptyList()
    }

    // Create the dice instances shown after the roll has completed.
    // These are based on the final result rather than the pending animation state.
    val resultInstances = remember(uiState.latestResult) {
        uiState.latestResult?.let {
            DiceInstanceFactory.createInstances(it)
        } ?: emptyList()
    }

    // Choose which dice should appear in the 3D scene based on the current stage.
    // Preview dice are shown while waiting for a shake; rolling dice during animation.
    val sceneInstances = when (uiState.stage) {
        DiceRollStage.AWAITING_SHAKE -> previewInstances
        DiceRollStage.ROLLING -> rollingInstances
        else -> emptyList()
    }

    // Detect the current theme using the background colour's luminance.
    // Light mode uses an image background, while dark mode uses the custom rolling background.
    val isLightTheme =
        MaterialTheme.colorScheme.background.luminance() > 0.5f

    // The Box allows the background, 3D scene, controls and navigation button
    // to be layered in the same full-screen layout.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // The rolling scene and shake controls are only visible during these two stages.
        if (
            uiState.stage == DiceRollStage.AWAITING_SHAKE ||
            uiState.stage == DiceRollStage.ROLLING
        ) {
            // Select the appropriate background artwork for the active theme.
            if (isLightTheme) {
                Image(
                    painter = painterResource(
                        id = R.drawable.dice_rolling_background3
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                DiceRollingBackground(
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Display the 3D dice scene.
            // Animation progress changes during a roll; preview dice remain stationary.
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

            // Position the rolling instructions and buttons near the bottom of the screen,
            // over the dice scene.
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
                // Change the heading depending on whether the dice are rolling,
                // or waiting for the user to shake the device.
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
                    color = themedAccentColor()
                )

                // While waiting to roll, show the selected dice count and modifier.
                if (uiState.stage == DiceRollStage.AWAITING_SHAKE) {
                    Text(
                        text = "${uiState.totalDice} dice  |  Modifier: ${
                            if (uiState.modifier >= 0) "+" else ""
                        }${uiState.modifier}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // If the device has no accelerometer, provide a button as an alternative
                    // to the shake gesture so the user can still roll their dice.
                    if (hasAccelerometer == false) {
                        OutlinedButton(
                            onClick = onShakeDetected,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = themedCardContainerColor(),
                                contentColor = themedAccentColor()
                            ),
                            border = BorderStroke(
                                1.dp,
                                themedAccentColor()
                            )
                        ) {
                            Text(
                                text = "Roll Dice",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    // Return to the dice configuration screen without rolling.
                    OutlinedButton(
                        onClick = {
                            viewModel.returnToSelection()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = themedAccentColor()
                        ),
                        border = BorderStroke(
                            1.dp,
                            themedCardOutlineColor()
                        )
                    ) {
                        Text("Back to Selection")
                    }
                }
            }
        } else if (uiState.stage == DiceRollStage.SELECTION) {
            // Delegate the dice configuration UI to DiceSelectionContent.
            // The screen receives the current values and callbacks that update the ViewModel.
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
            // Display the completed roll and its history.
            // DiceResultsContent handles the result details and history presentation.
            DiceResultsContent(
                latestResult = uiState.latestResult,
                history = uiState.rollHistory,
                onRollAgain = {
                    // Return to configuration so the user can change the dice before rolling again.
                    viewModel.returnToSelection()
                },
                onClearHistory = {
                    viewModel.clearHistory()
                },
                // Supply the completed dice scene as a composable slot.
                // This lets DiceResultsContent position the 3D dice independently of its layout.
                diceShowcase = {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Reuse the rolling screen's theme-specific background behind the results dice.
                        if (isLightTheme) {
                            Image(
                                painter = painterResource(
                                    id = R.drawable.dice_rolling_background3
                                ),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            DiceRollingBackground(
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Show the final dice arrangement with completed animation progress.
                        // RESULTS framing mode positions the dice for the result showcase.
                        DiceRollingScene(
                            instances = resultInstances,
                            animationProgress = 1f,
                            modifier = Modifier.fillMaxSize(),
                            framingMode = DiceFramingMode.RESULTS
                        )
                    }
                },
                // Encounter mode displays encounter-specific history instead of personal roll history.
                encounterHistory = uiState.encounterHistory,
                isEncounterMode = uiState.encounterContext != null
            )
        }

        // Only encounter rolls display this button.
        // The nullable callback allows the parent screen to control whether back navigation is available.
        if (uiState.encounterContext != null && onBack != null) {
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = themedAccentColor()
                )
            ) {
                Text("← Back to Encounter")
            }
        }
    }
}
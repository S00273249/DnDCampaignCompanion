package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Displays the form used to create a new campaign.
 *
 * The user enters the campaign details, chooses a starting date
 * and sets the maximum number of players.
 *
 * The form keeps temporary input state locally, while the ViewModel
 * handles campaign creation and reports its current status.
 *
 * onCampaignCreated is called after successful creation so the
 * navigation layer can decide where to go next.
 *
 * onBack allows the user to leave the screen without creating a campaign.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignCreationScreen(
    campaignViewModel: CampaignViewModel,
    onCampaignCreated: () -> Unit,
    onBack: () -> Unit
) {
    // remember keeps the form values while Compose recomposes this screen.
    // These values are temporary form state and are not the saved campaign itself.
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var setting by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var maxPlayers by remember { mutableIntStateOf(6) }
    var startingDate by remember { mutableLongStateOf(0L) }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Observe the ViewModel's creation state.
    // Compose automatically recomposes the screen when this state changes.
    // It is used to show progress, display errors and disable the form during creation.
    val creationState by campaignViewModel.creationUiState.collectAsState()

    // Check the background brightness so the correct background artwork
    // can be selected for the active light or dark theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Light mode uses a parchment background, while dark mode uses leather.
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // remember avoids recreating the date formatter during every recomposition.
    // The formatter converts the selected date into a readable format.
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("dd MMMM yyyy")
    }

    // The date picker stores the selected date as milliseconds.
    // Convert it into a readable date for display in the form.
    // A value of 0 means the user has not selected a starting date yet.
    val formattedDate = if (startingDate > 0L) {
        Instant.ofEpochMilli(startingDate)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(dateFormatter)
    } else {
        "Select starting date"
    }

    // Box allows the background image and form content to occupy
    // the same screen, with the form displayed above the image.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background artwork changes according to the active theme.
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Reduce the image opacity so the screen content
                    // remains easier to read against the background.
                    alpha = 0.85f
                },
            contentScale = ContentScale.Crop
        )

        // The form is vertically scrollable so its contents remain
        // accessible on smaller screens and in landscape orientation.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Create Campaign",
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

            // Campaign name is required.
            // Changing it clears the current validation error so the user
            // can correct the problem without seeing a stale message.
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    validationError = null
                },
                label = { Text("Campaign name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creationState.isCreating
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                enabled = !creationState.isCreating
            )

            OutlinedTextField(
                value = setting,
                onValueChange = { setting = it },
                label = { Text("Setting / World (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creationState.isCreating
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creationState.isCreating
            )

            Text(
                text = "Starting date *",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            // The date is displayed in a read-only field.
            // The separate button below opens the date picker to change it.
            OutlinedTextField(
                value = formattedDate,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !creationState.isCreating
            )

            TextButton(
                onClick = { showDatePicker = true },
                enabled = !creationState.isCreating
            ) {
                Text(
                    text = "Choose date",
                    color = themedAccentColor()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Display the current player limit above the slider.
            Text(
                text = "Maximum players: $maxPlayers",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            // The slider allows the player limit to be adjusted between 1 and 12.
            // The selected float value is converted to an integer for storage.
            Slider(
                value = maxPlayers.toFloat(),
                onValueChange = {
                    maxPlayers = it.toInt().coerceIn(1, 12)
                },
                valueRange = 1f..12f,
                steps = 10,
                enabled = !creationState.isCreating
            )

            // Show the minimum and maximum values to make the slider easier to understand.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 player", color = MaterialTheme.colorScheme.onSurface)
                Text("12 players", color = MaterialTheme.colorScheme.onSurface)
            }

            // Display validation errors produced by the form itself.
            validationError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Display errors returned by the ViewModel during campaign creation.
            creationState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    // Remove leading and trailing spaces before validating
                    // and sending the campaign name to the ViewModel.
                    val trimmedName = name.trim()

                    // Check the required fields before attempting creation.
                    when {
                        trimmedName.isEmpty() -> {
                            validationError = "Please enter a campaign name."
                        }

                        startingDate <= 0L -> {
                            validationError = "Please select a starting date."
                        }

                        else -> {
                            validationError = null

                            // The ViewModel handles creating and saving the campaign.
                            // The success callback is used to leave this screen
                            // only after creation has completed successfully.
                            campaignViewModel.createCampaign(
                                name = trimmedName,
                                description = description,
                                setting = setting,
                                location = location,
                                startingDate = startingDate,
                                maxPlayers = maxPlayers,
                                onSuccess = {
                                    onCampaignCreated()
                                }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                // Prevent another submission while a campaign is being created.
                enabled = !creationState.isCreating,
                // Use theme helper functions so the button colours
                // automatically adapt to the current theme.
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                // Change the button text to give feedback while creation is running.
                Text(
                    if (creationState.isCreating) {
                        "Creating campaign..."
                    } else {
                        "Create Campaign"
                    }
                )
            }

            // Return to the previous screen without creating a campaign.
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !creationState.isCreating
            ) {
                Text(
                    text = "Cancel",
                    color = themedAccentColor()
                )
            }
        }
    }

    // Only display the date picker when the user requests it.
    if (showDatePicker) {
        // Restore the currently selected date when reopening the picker.
        // If no date has been selected yet, the picker starts without one.
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (startingDate > 0L) {
                startingDate
            } else {
                null
            }
        )

        DatePickerDialog(
            // Close the dialog if the user dismisses it without confirming.
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Only update the form if a date was actually selected.
                        datePickerState.selectedDateMillis?.let {
                            startingDate = it
                            validationError = null
                        }

                        // Close the picker after confirming the selection.
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "Confirm",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        // Close the picker without applying a new date.
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = themedAccentColor()
                    )
                }
            }
        ) {
            // Material 3 date picker displayed inside the dialog.
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}
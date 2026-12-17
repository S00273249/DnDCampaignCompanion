package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Displays a form allowing the Dungeon Master to create a planned session.
 *
 * The session title, date and time are required.
 * A description can optionally be provided.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionCreationScreen(
    sessionViewModel: SessionViewModel,
    campaignId: String,
    onSessionCreated: () -> Unit,
    onBack: () -> Unit
) {
    // Local Compose state stores the values currently being entered.
    // These are form values, not yet a saved session in the database.
    var sessionTitle by remember { mutableStateOf("") }
    var sessionDescription by remember { mutableStateOf("") }

    // Date and time are stored separately until the user has selected
    // all required values and the form combines them into a DateTime.
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }
    var selectedMinute by remember { mutableStateOf<Int?>(null) }

    // These flags control whether the date and time picker dialogs appear.
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // Collect the ViewModel's StateFlow as Compose state.
    // Changes to the creation status or error message automatically
    // trigger recomposition of the screen.
    val creationState by sessionViewModel.sessionCreationUiState.collectAsState()

    // Determine which decorative background suits the active theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Format the selected date and time for display in the buttons.
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    // Box allows the background image to sit behind the form content.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Create Session",
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

            // Required session title entered by the Dungeon Master.
            OutlinedTextField(
                value = sessionTitle,
                onValueChange = { sessionTitle = it },
                label = {
                    Text("Session Title")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Opens the date picker rather than requiring manual date input.
            // The button displays the selected date once one has been chosen.
            Button(
                onClick = {
                    showDatePicker = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text(
                    text = selectedDate?.format(dateFormatter)
                        ?: "Select Date"
                )
            }

            // Opens the time picker.
            // The selected hour and minute are formatted as 24-hour time.
            Button(
                onClick = {
                    showTimePicker = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text(
                    text = if (selectedHour != null && selectedMinute != null) {
                        LocalTime.of(
                            selectedHour!!,
                            selectedMinute!!
                        ).format(timeFormatter)
                    } else {
                        "Select Time"
                    }
                )
            }

            // Optional session description.
            // Allow multiple lines so the Dungeon Master can enter more detail.
            OutlinedTextField(
                value = sessionDescription,
                onValueChange = { sessionDescription = it },
                label = {
                    Text("Description (Optional)")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            // Display errors reported by the ViewModel, such as a failure
            // to create the session or a validation error.
            creationState.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Create the session only when the required form values exist.
            Button(
                onClick = {
                    if (
                        sessionTitle.isNotBlank() &&
                        selectedDate != null &&
                        selectedHour != null &&
                        selectedMinute != null
                    ) {
                        // Combine the separately selected date and time
                        // into one LocalDateTime value.
                        val scheduledDateTime = LocalDateTime.of(
                            selectedDate!!,
                            LocalTime.of(
                                selectedHour!!,
                                selectedMinute!!
                            )
                        )

                        // Convert the selected local date and time into a
                        // Unix timestamp in milliseconds for storage.
                        //
                        // atZone() applies the device's local time zone
                        // before converting the value to an absolute instant.
                        val scheduledAt = scheduledDateTime
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli()

                        // Pass the form data to the ViewModel.
                        // The ViewModel handles creation through the repository
                        // and invokes onSessionCreated when successful.
                        sessionViewModel.createSession(
                            campaignId = campaignId,
                            title = sessionTitle,
                            scheduledAt = scheduledAt,
                            description = sessionDescription,
                            onSuccess = onSessionCreated
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),

                // Prevent submission while creating and until every
                // required form field has a valid selection.
                enabled = !creationState.isCreating &&
                        sessionTitle.isNotBlank() &&
                        selectedDate != null &&
                        selectedHour != null &&
                        selectedMinute != null,

                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                // Update the button label to communicate progress.
                Text(
                    text = if (creationState.isCreating) {
                        "Creating Session..."
                    } else {
                        "Create Session"
                    }
                )
            }

            // Return to the previous screen without creating a session.
            // Disable cancellation while the creation operation is running.
            OutlinedButton(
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

    // Display the date picker as a dialog when requested.
    if (showDatePicker) {

        // rememberDatePickerState holds the date currently selected
        // inside the Material date picker.
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = {
                // Close the dialog when dismissed without confirming.
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // The picker provides its selected date as
                        // milliseconds. Convert it back into a LocalDate.
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }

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
                        // Close without updating the form's selected date.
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
            DatePicker(
                state = datePickerState
            )
        }
    }

    // Display the time picker as a dialog when requested.
    if (showTimePicker) {

        // Reopen the picker using the previously selected time if available.
        // Otherwise, default to midday.
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour ?: 12,
            initialMinute = selectedMinute ?: 0,
            is24Hour = true
        )

        TimePickerDialog(
            onDismissRequest = {
                showTimePicker = false
            },
            title = {
                Text("Select Time")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Copy the chosen time from the dialog into the
                        // screen's form state when the user confirms.
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        showTimePicker = false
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
                        // Close without applying the newly chosen time.
                        showTimePicker = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = themedAccentColor()
                    )
                }
            }
        ) {
            TimePicker(
                state = timePickerState
            )
        }
    }
}
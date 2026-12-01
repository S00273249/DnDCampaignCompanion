package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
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
){
    var sessionTitle by remember { mutableStateOf("") }
    var sessionDescription by remember { mutableStateOf("") }

    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }
    var selectedMinute by remember { mutableStateOf<Int?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val creationState by sessionViewModel.sessionCreationUiState.collectAsState()

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Create Session",
            style = MaterialTheme.typography.headlineMedium
        )

        // Allows the Dungeon Master to enter the session title.
        OutlinedTextField(
            value = sessionTitle,
            onValueChange = { sessionTitle = it },
            label = {
                Text("Session Title")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Opens the date picker to select the session date.
        Button(
            onClick = {
                showDatePicker = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = selectedDate?.format(dateFormatter)
                    ?: "Select Date"
            )
        }

        // Opens the time picker to select the session start time.
        Button(
            onClick = {
                showTimePicker = true
            },
            modifier = Modifier.fillMaxWidth()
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

        // Allows the Dungeon Master to provide additional session details.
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

        // Displays any errors returned during session creation.
        creationState.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Creates the session using the SessionViewModel.
        Button(
            onClick = {
                if (
                    sessionTitle.isNotBlank() &&
                    selectedDate != null &&
                    selectedHour != null &&
                    selectedMinute != null
                ) {
                    val scheduledDateTime = LocalDateTime.of(
                        selectedDate!!,
                        LocalTime.of(
                            selectedHour!!,
                            selectedMinute!!
                        )
                    )

                    val scheduledAt = scheduledDateTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()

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
            enabled = !creationState.isCreating &&
                    sessionTitle.isNotBlank() &&
                    selectedDate != null &&
                    selectedHour != null &&
                    selectedMinute != null
        ) {
            Text(
                text = if (creationState.isCreating) {
                    "Creating Session..."
                } else {
                    "Create Session"
                }
            )
        }

        // Returns to the sessions list without creating a session.
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !creationState.isCreating
        ) {
            Text("Cancel")
        }
    }

    // Displays the date selection dialog.
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                state = datePickerState
            )
        }
    }

    // Displays the time selection dialog.
    if (showTimePicker) {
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
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        showTimePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTimePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            TimePicker(
                state = timePickerState
            )
        }
    }
}
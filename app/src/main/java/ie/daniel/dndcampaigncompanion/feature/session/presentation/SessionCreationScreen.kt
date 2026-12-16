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
    var sessionTitle by remember { mutableStateOf("") }
    var sessionDescription by remember { mutableStateOf("") }

    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }
    var selectedMinute by remember { mutableStateOf<Int?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val creationState by sessionViewModel.sessionCreationUiState.collectAsState()

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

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

            OutlinedTextField(
                value = sessionTitle,
                onValueChange = { sessionTitle = it },
                label = {
                    Text("Session Title")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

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

            creationState.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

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
                        selectedMinute != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text(
                    text = if (creationState.isCreating) {
                        "Creating Session..."
                    } else {
                        "Create Session"
                    }
                )
            }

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
                    Text(
                        text = "Confirm",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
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
                    Text(
                        text = "Confirm",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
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
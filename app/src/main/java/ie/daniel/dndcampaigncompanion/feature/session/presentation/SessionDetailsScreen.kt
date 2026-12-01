package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Displays the details of a selected campaign session.
 *
 * Loads the session from the SessionViewModel and displays its information
 * based on its current status.
 */
@Composable
fun SessionDetailsScreen(
    sessionViewModel: SessionViewModel,
    sessionId: String,
    onBack: () -> Unit,
    onStartSession: () -> Unit,
    onEnterSession: () -> Unit
){
    // Tracks whether the cancellation confirmation dialog is visible.
    var showCancelDialog by remember { mutableStateOf(false) }

    // Loads the selected session when the screen is opened.
    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    // Observes the session information from the ViewModel.
    val uiState by sessionViewModel.uiState.collectAsState()

    // Observes the state of session operations such as starting or cancelling a session.
    val operationState by sessionViewModel.operationUiState.collectAsState()

    // Displays a loading indicator while the session is being loaded.
    if (uiState.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Displays an error if the session could not be loaded.
    if (uiState.errorMessage != null || uiState.session == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = uiState.errorMessage ?: "Session not found.",
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onBack
            ) {
                Text("Back")
            }
        }
        return
    }

    val session = uiState.session!!

    // Defines the formats used to display session dates and times.
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")

    val zoneId = ZoneId.systemDefault()

    // Converts the scheduled timestamp into the user's local date and time.
    val scheduledDateTime = Instant.ofEpochMilli(session.scheduledAt)
        .atZone(zoneId)

    // Converts the actual start timestamp if the session has started.
    val startedDateTime = session.startedAt?.let {
        Instant.ofEpochMilli(it).atZone(zoneId)
    }

    // Converts the completion timestamp if the session has finished.
    val completedDateTime = session.completedAt?.let {
        Instant.ofEpochMilli(it).atZone(zoneId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Displays the session title.
        Text(
            text = session.title,
            style = MaterialTheme.typography.headlineMedium
        )

        // Displays the current session status.
        Text(
            text = when (session.status) {
                SessionStatus.PLANNED -> "Planned"
                SessionStatus.IN_PROGRESS -> "In Progress"
                SessionStatus.COMPLETED -> "Completed"
                SessionStatus.CANCELLED -> "Cancelled"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Displays the scheduled session date.
        SessionDetailItem(
            label = "Scheduled Date",
            value = scheduledDateTime.format(dateFormatter)
        )

        // Displays the scheduled session time.
        SessionDetailItem(
            label = "Scheduled Time",
            value = scheduledDateTime.format(timeFormatter)
        )

        // Displays the optional session description when provided.
        session.description?.takeIf { it.isNotBlank() }?.let {
            SessionDetailItem(
                label = "Description",
                value = it
            )
        }

        // Displays the actual start time if the session has started.
        if (startedDateTime != null) {
            SessionDetailItem(
                label = "Started",
                value = startedDateTime.format(dateTimeFormatter)
            )
        }

        // Displays the completion time if the session has finished.
        if (completedDateTime != null) {
            SessionDetailItem(
                label = "Completed",
                value = completedDateTime.format(dateTimeFormatter)
            )
        }

        // Displays errors encountered while performing session operations.
        operationState.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Provides the appropriate action depending on the session status.
        when (session.status) {
            SessionStatus.PLANNED -> {
                // Starts the planned session.
                Button(
                    onClick = {
                        sessionViewModel.startSession(session.id) {
                            onStartSession()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !operationState.isProcessing
                ) {
                    Text(
                        text = if (operationState.isProcessing) {
                            "Starting Session..."
                        } else {
                            "Start Session"
                        }
                    )
                }

                // Allows the Dungeon Master to cancel a planned session.
                OutlinedButton(
                    onClick = {
                        showCancelDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !operationState.isProcessing
                ) {
                    Text("Cancel Session")
                }
            }

            SessionStatus.IN_PROGRESS -> {
                // Enters the active session.
                Button(
                    onClick = onEnterSession,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enter Session")
                }
            }

            SessionStatus.COMPLETED -> {
                Text(
                    text = "This session has been completed.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SessionStatus.CANCELLED -> {
                Text(
                    text = "This session has been cancelled.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Returns to the previous screen.
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !operationState.isProcessing
        ) {
            Text("Back")
        }
    }

    // Displays a confirmation dialog before cancelling the session.
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!operationState.isProcessing) {
                    showCancelDialog = false
                }
            },
            title = {
                Text("Cancel Session?")
            },
            text = {
                Text(
                    "Are you sure you want to cancel \"${session.title}\"? " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        sessionViewModel.cancelSession(session.id) {
                            showCancelDialog = false
                            sessionViewModel.loadSession(sessionId)
                        }
                    },
                    enabled = !operationState.isProcessing
                ) {
                    Text(
                        if (operationState.isProcessing) {
                            "Cancelling..."
                        } else {
                            "Yes, Cancel Session"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                    },
                    enabled = !operationState.isProcessing
                ) {
                    Text("Keep Session")
                }
            }
        )
    }
}

/**
 * Displays an individual session detail using a label and its value.
 */
@Composable
private fun SessionDetailItem(
    label: String,
    value: String
){
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

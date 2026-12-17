package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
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
) {
    // Controls whether the user is asked to confirm session cancellation.
    var showCancelDialog by remember { mutableStateOf(false) }

    // Load the selected session whenever the sessionId changes.
    // LaunchedEffect runs this operation when the composable enters
    // composition and restarts it if the sessionId changes.
    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    // Collect the ViewModel's StateFlows as Compose state.
    // Changes to the session data or operation status automatically
    // trigger recomposition of the screen.
    val uiState by sessionViewModel.uiState.collectAsState()
    val operationState by sessionViewModel.operationUiState.collectAsState()

    // Select the appropriate decorative background for the active theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Box allows the background image to remain behind the screen content.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Theme-specific background texture behind the screen content.
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Display a loading indicator while the ViewModel retrieves the session.
        if (uiState.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
            return@Box
        }

        // If loading failed or no session was found, display an error
        // and allow the user to return to the previous screen.
        if (uiState.errorMessage != null || uiState.session == null) {
            // The error message and Back button can scroll together if needed.
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = uiState.errorMessage ?: "Session not found.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                item {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back")
                    }
                }
            }
            return@Box
        }

        // The session is available at this point, so the non-null assertion
        // is safe following the loading/error checks above.
        val session = uiState.session!!

        // Formatters control how the stored timestamps are displayed.
        val dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")

        // Convert stored Unix timestamps into the device's local time zone.
        val zoneId = ZoneId.systemDefault()

        val scheduledDateTime = Instant.ofEpochMilli(session.scheduledAt)
            .atZone(zoneId)

        // These timestamps are nullable because a session may not
        // have started or completed yet.
        val startedDateTime = session.startedAt?.let {
            Instant.ofEpochMilli(it).atZone(zoneId)
        }

        val completedDateTime = session.completedAt?.let {
            Instant.ofEpochMilli(it).atZone(zoneId)
        }

        // The entire page is placed inside one scrollable list.
        // This allows the session information and action buttons to scroll together.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Session title.
            item {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = themedAccentColor()
                )
            }

            // Convert the stored enum status into a readable label.
            item {
                Text(
                    text = when (session.status) {
                        SessionStatus.PLANNED -> "Planned"
                        SessionStatus.IN_PROGRESS -> "In Progress"
                        SessionStatus.COMPLETED -> "Completed"
                        SessionStatus.CANCELLED -> "Cancelled"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = themedAccentColor()
                )
            }

            // Scheduled date and time are always available for the session.
            item {
                SessionDetailItem(
                    label = "Scheduled Date",
                    value = scheduledDateTime.format(dateFormatter)
                )
            }

            item {
                SessionDetailItem(
                    label = "Scheduled Time",
                    value = scheduledDateTime.format(timeFormatter)
                )
            }

            // Only display the description if it exists and is not blank.
            session.description?.takeIf { it.isNotBlank() }?.let {
                item {
                    SessionDetailItem(
                        label = "Description",
                        value = it
                    )
                }
            }

            // Show the actual start time once the session has started.
            if (startedDateTime != null) {
                item {
                    SessionDetailItem(
                        label = "Started",
                        value = startedDateTime.format(dateTimeFormatter)
                    )
                }
            }

            // Show the completion time once the session has finished.
            if (completedDateTime != null) {
                item {
                    SessionDetailItem(
                        label = "Completed",
                        value = completedDateTime.format(dateTimeFormatter)
                    )
                }
            }

            // Display any error returned by a session operation,
            // such as failing to start or cancel the session.
            operationState.errorMessage?.let { error ->
                item {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // The available actions depend on the session's current status.
            // Each status exposes different actions and information.
            when (session.status) {
                SessionStatus.PLANNED -> {
                    // A planned session can be started.
                    item {
                        Button(
                            onClick = {
                                // Ask the ViewModel to start the session.
                                // Navigate to the active session only after
                                // the ViewModel reports a successful operation.
                                sessionViewModel.startSession(session.id) {
                                    onStartSession()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !operationState.isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            // Update the button label while the operation runs.
                            Text(
                                text = if (operationState.isProcessing) {
                                    "Starting Session..."
                                } else {
                                    "Start Session"
                                }
                            )
                        }
                    }

                    // Cancellation requires confirmation before proceeding.
                    item {
                        OutlinedButton(
                            onClick = {
                                showCancelDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !operationState.isProcessing
                        ) {
                            Text(
                                text = "Cancel Session",
                                color = themedAccentColor()
                            )
                        }
                    }
                }

                SessionStatus.IN_PROGRESS -> {
                    // An already started session can be entered directly.
                    item {
                        Button(
                            onClick = onEnterSession,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            Text("Enter Session")
                        }
                    }
                }

                SessionStatus.COMPLETED -> {
                    // Completed sessions display a status message
                    // instead of offering start or cancel actions.
                    item {
                        Text(
                            text = "This session has been completed.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                SessionStatus.CANCELLED -> {
                    // Cancelled sessions display their final status.
                    item {
                        Text(
                            text = "This session has been cancelled.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Returns the user to the previous screen.
            item {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !operationState.isProcessing
                ) {
                    Text(
                        text = "Back",
                        color = themedAccentColor()
                    )
                }
            }
        }

        // Confirmation dialog remains fixed above the scrollable page.
        if (showCancelDialog) {
            AlertDialog(
                onDismissRequest = {
                    // Prevent dismissing the dialog while cancellation
                    // is being processed to avoid interrupting the operation.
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
                            // Cancel the session through the ViewModel.
                            // On success, close the dialog and reload the
                            // session so the updated status is displayed.
                            sessionViewModel.cancelSession(session.id) {
                                showCancelDialog = false
                                sessionViewModel.loadSession(sessionId)
                            }
                        },
                        enabled = !operationState.isProcessing
                    ) {
                        Text(
                            text = if (operationState.isProcessing) {
                                "Cancelling..."
                            } else {
                                "Yes, Cancel Session"
                            },
                            color = themedAccentColor()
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
                        Text(
                            text = "Keep Session",
                            color = themedAccentColor()
                        )
                    }
                }
            )
        }
    }
}

/**
 * Displays an individual session detail using a label and its value.
 *
 * This reusable composable keeps the layout and styling of session
 * information consistent throughout the details screen.
 */
@Composable
private fun SessionDetailItem(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // The label uses the theme accent to distinguish it from its value.
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = themedAccentColor()
        )

        // Uses a theme-aware colour so session information remains readable in both themes.
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
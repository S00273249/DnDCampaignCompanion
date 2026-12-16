package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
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
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    val uiState by sessionViewModel.uiState.collectAsState()
    val operationState by sessionViewModel.operationUiState.collectAsState()

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (uiState.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
            return@Box
        }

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
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back")
                }
            }
            return@Box
        }

        val session = uiState.session!!

        val dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")

        val zoneId = ZoneId.systemDefault()

        val scheduledDateTime = Instant.ofEpochMilli(session.scheduledAt)
            .atZone(zoneId)

        val startedDateTime = session.startedAt?.let {
            Instant.ofEpochMilli(it).atZone(zoneId)
        }

        val completedDateTime = session.completedAt?.let {
            Instant.ofEpochMilli(it).atZone(zoneId)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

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

            Spacer(modifier = Modifier.height(8.dp))

            SessionDetailItem(
                label = "Scheduled Date",
                value = scheduledDateTime.format(dateFormatter)
            )

            SessionDetailItem(
                label = "Scheduled Time",
                value = scheduledDateTime.format(timeFormatter)
            )

            session.description?.takeIf { it.isNotBlank() }?.let {
                SessionDetailItem(
                    label = "Description",
                    value = it
                )
            }

            if (startedDateTime != null) {
                SessionDetailItem(
                    label = "Started",
                    value = startedDateTime.format(dateTimeFormatter)
                )
            }

            if (completedDateTime != null) {
                SessionDetailItem(
                    label = "Completed",
                    value = completedDateTime.format(dateTimeFormatter)
                )
            }

            operationState.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (session.status) {
                SessionStatus.PLANNED -> {
                    Button(
                        onClick = {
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
                        Text(
                            text = if (operationState.isProcessing) {
                                "Starting Session..."
                            } else {
                                "Start Session"
                            }
                        )
                    }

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

                SessionStatus.IN_PROGRESS -> {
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
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = themedAccentColor()
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
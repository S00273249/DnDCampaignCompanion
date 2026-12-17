package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionEntity
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays the Dungeon Master's workspace for a campaign session.
 *
 * Shows session information, status, scheduled and actual timings,
 * duration, operation errors and the option to complete an active session.
 *
 * The session itself and its operation state are supplied by the parent.
 * This screen displays the information and invokes callbacks for actions,
 * leaving session persistence and business logic to the ViewModel.
 */
@Composable
fun DmSessionScreen(
    session: SessionEntity,
    operationState: SessionOperationUiState,
    onCompleteSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Controls whether the session completion confirmation dialog is visible.
    // This is local UI state because it only affects the display of the dialog.
    var showCompleteDialog by remember {
        mutableStateOf(false)
    }

    // Determines whether the current Material theme is light or dark.
    // Luminance measures how bright a colour is, allowing the screen
    // to select a suitable background texture for the active theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Uses the parchment background for light mode and the leather texture for dark mode.
    val backgroundTexture = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Gets the shared theme accent colour used for headings and actions.
    val accentColor = themedAccentColor()

    // Creates a consistent colour configuration for the primary completion button.
    // Both the button background and its text colour come from the theme helpers.
    val completeButtonColors = ButtonDefaults.buttonColors(
        containerColor = themedPrimaryActionColor(),
        contentColor = themedPrimaryActionContentColor()
    )

    // Creates date and time formatters using the device's locale.
    // remember avoids recreating these formatter objects during every recomposition.
    val dateFormatter = remember {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
    }

    val timeFormatter = remember {
        SimpleDateFormat("h:mm a", Locale.getDefault())
    }

    // Calculates how long the session has been running.
    // If it has already finished, the completion time is used instead.
    // remember recalculates the duration only when the start or completion time changes.
    val duration = remember(session.startedAt, session.completedAt) {
        val startTime = session.startedAt
        val endTime = session.completedAt ?: System.currentTimeMillis()

        // A session without a start time does not have a meaningful duration yet.
        if (startTime == null) {
            null
        } else {
            // Converts the difference between the timestamps from milliseconds to minutes.
            // coerceAtLeast prevents a negative duration if the timestamps are out of order.
            val totalMinutes = ((endTime - startTime).coerceAtLeast(0L)) / 60_000
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60

            // Displays the duration in hours and minutes when necessary.
            when {
                hours > 0 -> "${hours}h ${minutes}m"
                else -> "${minutes}m"
            }
        }
    }

    // Box allows the background image and foreground content to occupy the same space.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Draws the selected theme texture behind the session workspace.
        Image(
            painter = painterResource(id = backgroundTexture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )

        // Makes the workspace vertically scrollable so its content can fit
        // on smaller displays and in landscape orientation.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Displays the workspace heading and a short explanation of its purpose.
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Session Workspace",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )

                Text(
                    text = "Manage the current campaign session.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Displays the main session information inside a themed card.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = themedCardContainerColor()
                ),
                border = BorderStroke(
                    1.dp,
                    themedCardOutlineColor()
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Displays the session's title.
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Converts the stored session status enum into readable text.
                    // This keeps internal enum values separate from the UI labels.
                    val statusText = when (session.status) {
                        SessionStatus.PLANNED -> "Planned"
                        SessionStatus.IN_PROGRESS -> "In Progress"
                        SessionStatus.COMPLETED -> "Completed"
                        SessionStatus.CANCELLED -> "Cancelled"
                    }

                    // Displays the session status using a background colour
                    // appropriate to its current state.
                    Surface(
                        color = when (session.status) {
                            SessionStatus.IN_PROGRESS ->
                                MaterialTheme.colorScheme.primaryContainer

                            SessionStatus.COMPLETED ->
                                MaterialTheme.colorScheme.tertiaryContainer

                            else ->
                                MaterialTheme.colorScheme.surfaceVariant
                        },
                        // Selects a matching text colour to maintain readability.
                        contentColor = when (session.status) {
                            SessionStatus.IN_PROGRESS ->
                                MaterialTheme.colorScheme.onPrimaryContainer

                            SessionStatus.COMPLETED ->
                                MaterialTheme.colorScheme.onTertiaryContainer

                            else ->
                                MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = statusText,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Displays the optional session description when it contains text.
                    if (!session.description.isNullOrBlank()) {
                        Text(
                            text = session.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Displays the session's scheduled time, actual start time,
            // calculated duration and completion time when available.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = themedCardContainerColor()
                ),
                border = BorderStroke(
                    1.dp,
                    themedCardOutlineColor()
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Session Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )

                    // scheduledAt is stored as a timestamp and formatted
                    // into a readable date and time for display.
                    SessionDetailRow(
                        label = "Scheduled",
                        value = "${dateFormatter.format(Date(session.scheduledAt))} " +
                                "at ${timeFormatter.format(Date(session.scheduledAt))}"
                    )

                    // Displays the actual start time if the session has started.
                    // A null start time means the session has not started yet.
                    SessionDetailRow(
                        label = "Started",
                        value = session.startedAt?.let {
                            "${dateFormatter.format(Date(it))} at " +
                                    timeFormatter.format(Date(it))
                        } ?: "Not started"
                    )

                    // Displays the calculated duration or a fallback
                    // when the session does not have a start time.
                    SessionDetailRow(
                        label = "Duration",
                        value = duration ?: "Not available"
                    )

                    // The completion timestamp only exists once the session has finished.
                    if (session.completedAt != null) {
                        SessionDetailRow(
                            label = "Completed",
                            value = "${dateFormatter.format(Date(session.completedAt))} " +
                                    "at ${timeFormatter.format(Date(session.completedAt))}"
                        )
                    }
                }
            }

            // Displays an operation error returned by the ViewModel.
            // The error is shown separately from the session details.
            if (operationState.errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = operationState.errorMessage,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Only allows the DM to complete a session that is currently in progress.
            if (session.status == SessionStatus.IN_PROGRESS) {
                Button(
                    // Opens the confirmation dialog rather than completing immediately.
                    onClick = {
                        showCompleteDialog = true
                    },
                    // Prevents another completion request while an operation is processing.
                    enabled = !operationState.isProcessing,
                    modifier = Modifier.fillMaxWidth(),
                    colors = completeButtonColors
                ) {
                    // Displays progress feedback while the completion operation is running.
                    if (operationState.isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .width(18.dp)
                                .height(18.dp),
                            strokeWidth = 2.dp,
                            color = themedPrimaryActionContentColor()
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text("Completing...")
                    } else {
                        Text("Complete Session")
                    }
                }
            } else if (session.status == SessionStatus.COMPLETED) {
                // Displays a confirmation message instead of the completion button
                // when the session has already been completed.
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "This session has been completed.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    // Shows a confirmation dialog before completing the session.
    // This gives the DM a chance to cancel the action before it is submitted.
    if (showCompleteDialog) {
        AlertDialog(
            // Prevents dismissal while the completion operation is processing.
            onDismissRequest = {
                if (!operationState.isProcessing) {
                    showCompleteDialog = false
                }
            },
            containerColor = themedCardContainerColor(),
            titleContentColor = accentColor,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = {
                Text(
                    text = "Complete session?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to complete this session? " +
                            "You will no longer be able to continue it."
                )
            },
            confirmButton = {
                TextButton(
                    // Prevents confirming while another completion operation is running.
                    enabled = !operationState.isProcessing,
                    onClick = {
                        // Invokes the callback supplied by the parent screen.
                        // The ViewModel or parent handles the actual completion operation.
                        onCompleteSession()

                        // Closes the dialog after submitting the action.
                        showCompleteDialog = false
                    }
                ) {
                    Text(
                        "Complete Session",
                        color = accentColor
                    )
                }
            },
            dismissButton = {
                TextButton(
                    // The cancel action is also disabled during processing.
                    enabled = !operationState.isProcessing,
                    onClick = {
                        showCompleteDialog = false
                    }
                ) {
                    Text(
                        "Cancel",
                        color = accentColor
                    )
                }
            }
        )
    }
}

/**
 * Displays one piece of session information as a label/value row.
 *
 * Reusing this composable keeps the scheduled time, start time,
 * duration and completion time rows consistent.
 */
@Composable
private fun SessionDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Displays the name of the detail using the secondary text colour.
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Adds spacing between the label and its value.
        Spacer(modifier = Modifier.width(16.dp))

        // Displays the detail value with slightly stronger text emphasis.
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
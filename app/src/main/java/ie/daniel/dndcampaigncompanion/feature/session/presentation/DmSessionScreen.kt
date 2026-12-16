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

@Composable
fun DmSessionScreen(
    session: SessionEntity,
    operationState: SessionOperationUiState,
    onCompleteSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCompleteDialog by remember {
        mutableStateOf(false)
    }

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundTexture = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val accentColor = themedAccentColor()

    val completeButtonColors = ButtonDefaults.buttonColors(
        containerColor = themedPrimaryActionColor(),
        contentColor = themedPrimaryActionContentColor()
    )

    val dateFormatter = remember {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
    }

    val timeFormatter = remember {
        SimpleDateFormat("h:mm a", Locale.getDefault())
    }

    // Calculates how long the session has been running.
    // If it has already finished, the completion time is used instead.
    val duration = remember(session.startedAt, session.completedAt) {
        val startTime = session.startedAt
        val endTime = session.completedAt ?: System.currentTimeMillis()

        if (startTime == null) {
            null
        } else {
            val totalMinutes = ((endTime - startTime).coerceAtLeast(0L)) / 60_000
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60

            when {
                hours > 0 -> "${hours}h ${minutes}m"
                else -> "${minutes}m"
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundTexture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    val statusText = when (session.status) {
                        SessionStatus.PLANNED -> "Planned"
                        SessionStatus.IN_PROGRESS -> "In Progress"
                        SessionStatus.COMPLETED -> "Completed"
                        SessionStatus.CANCELLED -> "Cancelled"
                    }

                    Surface(
                        color = when (session.status) {
                            SessionStatus.IN_PROGRESS ->
                                MaterialTheme.colorScheme.primaryContainer

                            SessionStatus.COMPLETED ->
                                MaterialTheme.colorScheme.tertiaryContainer

                            else ->
                                MaterialTheme.colorScheme.surfaceVariant
                        },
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

                    if (!session.description.isNullOrBlank()) {
                        Text(
                            text = session.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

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

                    SessionDetailRow(
                        label = "Scheduled",
                        value = "${dateFormatter.format(Date(session.scheduledAt))} " +
                                "at ${timeFormatter.format(Date(session.scheduledAt))}"
                    )

                    SessionDetailRow(
                        label = "Started",
                        value = session.startedAt?.let {
                            "${dateFormatter.format(Date(it))} at " +
                                    timeFormatter.format(Date(it))
                        } ?: "Not started"
                    )

                    SessionDetailRow(
                        label = "Duration",
                        value = duration ?: "Not available"
                    )

                    if (session.completedAt != null) {
                        SessionDetailRow(
                            label = "Completed",
                            value = "${dateFormatter.format(Date(session.completedAt))} " +
                                    "at ${timeFormatter.format(Date(session.completedAt))}"
                        )
                    }
                }
            }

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

            if (session.status == SessionStatus.IN_PROGRESS) {
                Button(
                    onClick = {
                        showCompleteDialog = true
                    },
                    enabled = !operationState.isProcessing,
                    modifier = Modifier.fillMaxWidth(),
                    colors = completeButtonColors
                ) {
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

    if (showCompleteDialog) {
        AlertDialog(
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
                    enabled = !operationState.isProcessing,
                    onClick = {
                        onCompleteSession()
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
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus

/**
 * Displays the sessions belonging to a selected campaign.
 *
 * Sessions are grouped according to their current status, allowing
 * users to distinguish active, planned, completed and cancelled sessions.
 */
@Composable
fun SessionsScreen(
    sessionViewModel: SessionViewModel,
    campaignId: String,
    isDungeonMaster: Boolean,
    onBack: () -> Unit,
    onSessionSelected: (String) -> Unit,
    onCreateSession: () -> Unit
){
    val sessionsState by sessionViewModel.sessionsUiState.collectAsState()

    // Loads the sessions belonging to the selected campaign.
    LaunchedEffect(campaignId) {
        sessionViewModel.loadCampaignSessions(campaignId)
    }

    // Groups sessions according to their current status.
    val inProgressSessions = sessionsState.sessions.filter {
        it.status == SessionStatus.IN_PROGRESS
    }

    val upcomingSessions = sessionsState.sessions.filter {
        it.status == SessionStatus.PLANNED
    }

    val completedSessions = sessionsState.sessions.filter {
        it.status == SessionStatus.COMPLETED
    }

    val cancelledSessions = sessionsState.sessions.filter {
        it.status == SessionStatus.CANCELLED
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Returns to the campaign details screen.
        Button(
            onClick = onBack
        ) {
            Text("Back to Campaign")
        }

        Text(
            text = "Sessions",
            style = MaterialTheme.typography.headlineMedium
        )

        // Only the Dungeon Master can create sessions.
        if (isDungeonMaster) {
            Button(
                onClick = onCreateSession,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Session")
            }
        }

        when {
            sessionsState.isLoading -> {
                // Displays a loading indicator while sessions are retrieved.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text("Loading sessions...")
                }
            }

            sessionsState.errorMessage != null -> {
                // Displays an error if sessions could not be retrieved.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = sessionsState.errorMessage
                            ?: "Unable to load sessions.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            sessionsState.sessions.isEmpty() -> {
                // Displayed when the campaign has no sessions yet.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No sessions yet.",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Sessions created for this campaign will appear here.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            else -> {
                // Displays sessions grouped by status.
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (inProgressSessions.isNotEmpty()) {
                        item {
                            SessionSectionHeader("In Progress")
                        }

                        items(inProgressSessions) { session ->
                            SessionCard(
                                sessionTitle = session.title,
                                sessionDescription = session.description,
                                sessionStatus = "In Progress",
                                onClick = {
                                    onSessionSelected(session.id)
                                }
                            )
                        }
                    }

                    if (upcomingSessions.isNotEmpty()) {
                        item {
                            SessionSectionHeader("Upcoming")
                        }

                        items(upcomingSessions) { session ->
                            SessionCard(
                                sessionTitle = session.title,
                                sessionDescription = session.description,
                                sessionStatus = "Planned",
                                onClick = {
                                    onSessionSelected(session.id)
                                }
                            )
                        }
                    }

                    if (completedSessions.isNotEmpty()) {
                        item {
                            SessionSectionHeader("Completed")
                        }

                        items(completedSessions) { session ->
                            SessionCard(
                                sessionTitle = session.title,
                                sessionDescription = session.description,
                                sessionStatus = "Completed",
                                onClick = {
                                    onSessionSelected(session.id)
                                }
                            )
                        }
                    }

                    if (cancelledSessions.isNotEmpty()) {
                        item {
                            SessionSectionHeader("Cancelled")
                        }

                        items(cancelledSessions) { session ->
                            SessionCard(
                                sessionTitle = session.title,
                                sessionDescription = session.description,
                                sessionStatus = "Cancelled",
                                onClick = {
                                    onSessionSelected(session.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Displays a heading separating sessions into their different categories.
 */
@Composable
private fun SessionSectionHeader(
    title: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )

        HorizontalDivider()
    }
}

/**
 * Displays an individual session and allows the user to open its details.
 */
@Composable
private fun SessionCard(
    sessionTitle: String,
    sessionDescription: String?,
    sessionStatus: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = sessionTitle,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = sessionStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            sessionDescription?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Session")
            }
        }
    }
}
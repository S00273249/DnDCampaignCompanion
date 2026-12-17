package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionStatus
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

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
) {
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

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Theme-specific background texture behind the screen content.
            Image(
                painter = painterResource(
                    id = if (isLightTheme) {
                        R.drawable.arcane_handmade_paper_background
                    } else {
                        R.drawable.ember_leather_background
                    }
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // The entire page is placed inside one scrollable list.
            // This allows the heading, buttons and session groups to scroll together.
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Returns to the campaign details screen.
                item {
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themedPrimaryActionColor(),
                            contentColor = themedPrimaryActionContentColor()
                        )
                    ) {
                        Text("Back to Campaign")
                    }
                }

                // Screen heading.
                item {
                    Text(
                        text = "Sessions",
                        style = MaterialTheme.typography.headlineMedium,
                        color = themedAccentColor()
                    )
                }

                // Only the Dungeon Master can create sessions.
                if (isDungeonMaster) {
                    item {
                        Button(
                            onClick = onCreateSession,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themedPrimaryActionColor(),
                                contentColor = themedPrimaryActionContentColor()
                            )
                        ) {
                            Text("Create Session")
                        }
                    }
                }

                when {
                    sessionsState.isLoading -> {
                        // Displays a loading indicator while sessions are retrieved.
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = themedAccentColor()
                                )

                                Text("Loading sessions...")
                            }
                        }
                    }

                    sessionsState.errorMessage != null -> {
                        // Displays an error if sessions could not be retrieved.
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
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
                    }

                    sessionsState.sessions.isEmpty() -> {
                        // Displayed when the campaign has no sessions yet.
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "No sessions yet.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = themedAccentColor()
                                )

                                Text(
                                    text = "Sessions created for this campaign will appear here.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    else -> {
                        // Displays sessions grouped by status.
                        // Each group and session card is part of the same scrollable page.
                        if (inProgressSessions.isNotEmpty()) {
                            item {
                                SessionSectionHeader("In Progress")
                            }

                            items(
                                items = inProgressSessions,
                                key = { session -> session.id }
                            ) { session ->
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

                            items(
                                items = upcomingSessions,
                                key = { session -> session.id }
                            ) { session ->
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

                            items(
                                items = completedSessions,
                                key = { session -> session.id }
                            ) { session ->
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

                            items(
                                items = cancelledSessions,
                                key = { session -> session.id }
                            ) { session ->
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
            style = MaterialTheme.typography.titleLarge,
            color = themedAccentColor()
        )

        HorizontalDivider(
            color = themedCardOutlineColor()
        )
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = sessionTitle,
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            Text(
                text = sessionStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = themedAccentColor()
            )

            sessionDescription?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                Text("View Session")
            }
        }
    }
}
package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.feature.campaign.presentation.CampaignViewModel

/**
 * Represents the different destinations available during an active session.
 */
private enum class ActiveSessionDestination(
    val label: String,
    val icon: String
) {
    // Player destinations
    CHARACTER("Character", "👤"),
    NOTES("Notes", "📝"),
    DICE("Dice", "🎲"),
    GALLERY("Camera & Gallery", "🖼️"),

    // Dungeon Master destinations
    SESSION("Session", "🗺️"),
    PARTY("Party", "👥"),
    TOOLS("Tools", "🎲"),
    DM_GALLERY("Gallery", "🖼️")
}

/**
 * Displays the active-session environment.
 *
 * The available destinations depend on the active profile's
 * membership role in the campaign associated with the session.
 */
@Composable
fun ActiveSessionScreen(
    sessionId: String,
    sessionViewModel: SessionViewModel,
    campaignViewModel: CampaignViewModel,
    onExitSession: () -> Unit
) {
    // Loads the selected session when the screen is opened.
    LaunchedEffect(sessionId) {
        sessionViewModel.loadSession(sessionId)
    }

    // Observes the selected session and campaign memberships.
    val sessionState by sessionViewModel.uiState.collectAsState()
    val campaignState by campaignViewModel.uiState.collectAsState()

    val session = sessionState.session

    // Determines the active user's role in the session's campaign.
    val campaignMembership = session?.let { currentSession ->
        campaignState.campaigns.firstOrNull {
            it.campaign.id == currentSession.campaignId
        }?.membership
    }

    val isDungeonMaster = campaignMembership?.role == CampaignRole.DM
    val isPlayer = campaignMembership?.role == CampaignRole.PLAYER

    // Defines the destinations available to each role.
    val destinations = when {
        isDungeonMaster -> listOf(
            ActiveSessionDestination.SESSION,
            ActiveSessionDestination.PARTY,
            ActiveSessionDestination.NOTES,
            ActiveSessionDestination.TOOLS,
            ActiveSessionDestination.DM_GALLERY
        )

        isPlayer -> listOf(
            ActiveSessionDestination.CHARACTER,
            ActiveSessionDestination.NOTES,
            ActiveSessionDestination.DICE,
            ActiveSessionDestination.GALLERY
        )

        else -> emptyList()
    }

    // Tracks the currently selected destination.
    var selectedDestination by remember(sessionId) {
        mutableStateOf(ActiveSessionDestination.CHARACTER)
    }

    // Changes the selected destination when the role is resolved.
    LaunchedEffect(isDungeonMaster, isPlayer) {
        if (isDungeonMaster) {
            selectedDestination = ActiveSessionDestination.SESSION
        } else if (isPlayer) {
            selectedDestination = ActiveSessionDestination.CHARACTER
        }
    }

    Scaffold(
        bottomBar = {
            if (destinations.isNotEmpty()) {
                NavigationBar {
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = selectedDestination == destination,
                            onClick = {
                                selectedDestination = destination
                            },
                            icon = {
                                Text(destination.icon)
                            },
                            label = {
                                Text(destination.label)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Provides a way to leave the active session without ending it.
            TextButton(
                onClick = onExitSession,
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text("← Exit Session")
            }

            when {
                sessionState.isLoading || campaignState.isLoading -> {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading session...",
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                session == null -> {
                    Text(
                        text = "Session not found",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                campaignMembership == null -> {
                    Text(
                        text = "Campaign membership not found",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "Unable to determine your role in this session.",
                        modifier = Modifier.padding(top = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }

                else -> {
                    // Displays the currently selected destination.
                    Text(
                        text = selectedDestination.label,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = if (isDungeonMaster) {
                            "Dungeon Master Session"
                        } else {
                            "Player Session"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp),
                        textAlign = TextAlign.Center
                    )

                    // Displays temporary content until each feature is implemented.
                    Text(
                        text = when (selectedDestination) {
                            ActiveSessionDestination.CHARACTER ->
                                "Character information will appear here."

                            ActiveSessionDestination.NOTES ->
                                "Session notes will appear here."

                            ActiveSessionDestination.DICE,
                            ActiveSessionDestination.TOOLS ->
                                "Session tools will appear here."

                            ActiveSessionDestination.GALLERY,
                            ActiveSessionDestination.DM_GALLERY ->
                                "Session camera and gallery will appear here."

                            ActiveSessionDestination.SESSION ->
                                "Session overview and controls will appear here."

                            ActiveSessionDestination.PARTY ->
                                "Party members and characters will appear here."
                        },
                        modifier = Modifier.padding(top = 24.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
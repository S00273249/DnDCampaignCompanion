package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.feature.session.presentation.ActiveSessionDestination

@Composable
fun ActiveSessionPlaceholder(
    destination: ActiveSessionDestination
) {
    val description = when (destination) {
        ActiveSessionDestination.CHARACTER ->
            "Character information will appear here."

        ActiveSessionDestination.JOURNAL ->
            "Journal entries will appear here."

        ActiveSessionDestination.NOTES ->
            "Dungeon Master session notes will appear here."

        ActiveSessionDestination.DICE ->
            "Dice roller will appear here."

        ActiveSessionDestination.GALLERY ->
            "Session camera and gallery will appear here."

        ActiveSessionDestination.SESSION ->
            "Session overview and controls will appear here."

        ActiveSessionDestination.PARTY ->
            "Party members and characters will appear here."

        ActiveSessionDestination.TOOLS ->
            "Session tools will appear here."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Temporary content until each feature is implemented.
        Text(
            text = destination.label,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = description,
            modifier = Modifier.padding(top = 16.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
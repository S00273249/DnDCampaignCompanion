package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Displays a status message while the Active Session screen is loading
 * or when it needs to communicate a message to the user.
 *
 * This reusable composable handles both loading and non-loading states,
 * allowing parent screens to display consistent status layouts.
 *
 * @param message Main status message displayed to the user.
 * @param isLoading Determines whether a loading indicator should be shown.
 * @param description Optional additional information shown when not loading.
 */
@Composable
fun ActiveSessionStatus(
    message: String,
    isLoading: Boolean = false,
    description: String? = null
) {
    // Centre the status content horizontally and vertically within
    // the available screen space.
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isLoading) {
            // Show a progress indicator while the parent screen is loading data.
            CircularProgressIndicator()

            // Display the loading message beneath the indicator.
            Text(
                text = message,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            // Display the main message as a prominent heading when
            // the screen is not in a loading state.
            Text(
                text = message,
                style = MaterialTheme.typography.headlineMedium
            )

            // Only display the additional description if one was provided.
            description?.let {
                Text(
                    text = it,
                    modifier = Modifier.padding(top = 12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
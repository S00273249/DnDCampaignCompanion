package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor

/**
 * Displays a compact header specifically for landscape orientation.
 *
 * Keeps the session title, current campaign role, profile selector
 * and Exit button visible while using less vertical screen space.
 */
@Composable
fun ActiveSessionLandscapeHeader(
    sessionTitle: String,
    selectedSessionRole: CampaignRole?,
    selectedUsername: String,
    profiles: List<SessionProfileOption>,
    onProfileSelected: (String) -> Unit,
    onExitSession: () -> Unit
) {
    // Detects the active theme to select the appropriate header texture.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Selects the appropriate decorative header for the active theme.
    val headerImage = if (isLightTheme) {
        R.drawable.ornate_antique_parchment_banner
    } else {
        R.drawable.ornate_burgundy_leather_header
    }

    // Uses a fixed height instead of a wide aspect ratio to save space in landscape.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
    ) {
        // Displays the decorative background behind the header content.
        Image(
            painter = painterResource(id = headerImage),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            contentScale = ContentScale.FillBounds
        )

        // Keeps the session information, profile selector and Exit button in one row.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Displays the session title and the selected user's campaign role.
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = sessionTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )

                Text(
                    text = when (selectedSessionRole) {
                        CampaignRole.DM -> "Dungeon Master"
                        CampaignRole.PLAYER -> "Player"
                        null -> "Active Session"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = themedAccentColor(),
                    maxLines = 1
                )
            }

            // Keeps profile switching available in landscape orientation.
            SessionProfileSwitcher(
                selectedUsername = selectedUsername,
                profiles = profiles,
                onProfileSelected = onProfileSelected
            )

            // Allows the user to leave the active session without changing navigation.
            TextButton(
                onClick = onExitSession,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 6.dp,
                    vertical = 0.dp
                )
            ) {
                Text(
                    text = "← Exit",
                    color = themedAccentColor()
                )
            }
        }
    }
}

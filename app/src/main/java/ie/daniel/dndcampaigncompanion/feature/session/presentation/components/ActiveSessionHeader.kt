package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor

/**
 * Displays the shared header for the active session.
 *
 * Shows the session title, the current user's campaign role,
 * the profile selector and a button for exiting the active session.
 */
@Composable
fun ActiveSessionHeader(
    sessionTitle: String,
    selectedSessionRole: CampaignRole?,
    selectedUsername: String,
    profiles: List<SessionProfileOption>,
    onProfileSelected: (String) -> Unit,
    onExitSession: () -> Unit
) {
    // Determines whether the device is currently in landscape orientation.
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    // Detects the active theme to select the appropriate header texture.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Selects the appropriate decorative header for the active theme.
    val headerImage = if (isLightTheme) {
        R.drawable.ornate_antique_parchment_banner
    } else {
        R.drawable.ornate_burgundy_leather_header
    }

    // Uses the banner's wide aspect ratio to preserve its decorative proportions.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f)
    ) {
        Image(
            painter = painterResource(id = headerImage),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillBounds
        )

        // Keeps the interactive header content above the decorative divider.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isLandscape) 58.dp else 66.dp)
                .align(Alignment.TopCenter)
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Displays the session title and the selected user's campaign role.
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = sessionTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = if (isLandscape) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.titleLarge
                    }
                )

                Text(
                    text = when (selectedSessionRole) {
                        CampaignRole.DM -> "Dungeon Master"
                        CampaignRole.PLAYER -> "Player"
                        null -> "Active Session"
                    },
                    style = if (isLandscape) {
                        MaterialTheme.typography.labelSmall
                    } else {
                        MaterialTheme.typography.labelMedium
                    },
                    color = themedAccentColor()
                )
            }

            // Keeps the profile selector beside the Exit button.
            SessionProfileSwitcher(
                selectedUsername = selectedUsername,
                profiles = profiles,
                onProfileSelected = onProfileSelected
            )

            TextButton(
                onClick = onExitSession,
                contentPadding = if (isLandscape) {
                    PaddingValues(
                        horizontal = 6.dp,
                        vertical = 0.dp
                    )
                } else {
                    PaddingValues(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
                }
            ) {
                Text(
                    text = "← Exit",
                    color = themedAccentColor()
                )
            }
        }
    }
}
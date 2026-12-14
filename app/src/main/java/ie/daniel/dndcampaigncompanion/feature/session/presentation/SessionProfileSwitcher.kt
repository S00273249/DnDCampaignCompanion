package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignRole

data class SessionProfileOption(
    val userId: String,
    val username: String,
    val characterName: String?,
    val role: CampaignRole
)

@Composable
fun SessionProfileSwitcher(
    selectedProfileName: String,
    profiles: List<SessionProfileOption>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onProfileSelected: (String) -> Unit
) {
    TextButton(onClick = { onExpandedChange(true) }) {
        Text(selectedProfileName)
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { onExpandedChange(false) }
    ) {
        profiles.forEach { profile ->
            DropdownMenuItem(
                text = {
                    Text(
                        buildString {
                            append(profile.username)

                            profile.characterName?.let {
                                append(" ($it)")
                            }

                            append(" - ${profile.role}")
                        }
                    )
                },
                onClick = {
                    onProfileSelected(profile.userId)
                    onExpandedChange(false)
                }
            )
        }
    }
}
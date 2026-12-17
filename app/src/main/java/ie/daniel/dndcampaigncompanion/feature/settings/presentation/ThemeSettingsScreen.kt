package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.ThemePreference
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays the application theme settings.
 *
 * Users can choose between automatic theme selection,
 * light mode and dark mode. Their preference is saved globally.
 */
@Composable
fun ThemeSettingsScreen(
    viewModel: ThemeSettingsViewModel,
    onBack: () -> Unit
) {
    // Observes the saved theme preference from the ViewModel.
    // The selected option updates automatically when the preference changes.
    val themePreference by viewModel.themePreference.collectAsState()

    // Determines whether the current Material theme is light or dark
    // so the appropriate background texture can be displayed.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Scaffold provides the screen's layout structure and content padding.
    // A transparent container allows the background image to remain visible.
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent
    ) { innerPadding ->
        Box(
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
            // This allows the heading, theme options and Back button to scroll together.
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Screen heading.
                item {
                    Text(
                        text = "Theme Preference",
                        style = MaterialTheme.typography.headlineMedium,
                        color = themedAccentColor()
                    )
                }

                // Explains how theme selection works.
                item {
                    Text(
                        text = "Choose how the appearance of the application should be controlled.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Automatically selects the theme based on ambient lighting.
                item {
                    ThemePreferenceOption(
                        title = "Automatic",
                        description = "Automatically switches between light and dark themes based on the surrounding light.",
                        selected = themePreference == ThemePreference.AUTOMATIC,
                        onClick = {
                            // Updates the preference through the ViewModel.
                            // The ViewModel handles saving it to DataStore.
                            viewModel.setThemePreference(ThemePreference.AUTOMATIC)
                        }
                    )
                }

                // Always displays the Arcane light theme.
                item {
                    ThemePreferenceOption(
                        title = "Light Mode",
                        description = "Always use the light Arcane theme, with warm parchment colours and burgundy accents.",
                        selected = themePreference == ThemePreference.LIGHT,
                        onClick = {
                            viewModel.setThemePreference(ThemePreference.LIGHT)
                        }
                    )
                }

                // Always displays the Ember dark theme.
                item {
                    ThemePreferenceOption(
                        title = "Dark Mode",
                        description = "Always use the dark Ember theme, with deep burgundy colours, charcoal surfaces and muted gold accents.",
                        selected = themePreference == ThemePreference.DARK,
                        onClick = {
                            viewModel.setThemePreference(ThemePreference.DARK)
                        }
                    )
                }

                // Returns the user to the previous screen.
                item {
                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themedPrimaryActionColor(),
                            contentColor = themedPrimaryActionContentColor()
                        )
                    ) {
                        Text("Back")
                    }
                }
            }
        }
    }
}

/**
 * Displays an individual theme preference option.
 *
 * The entire card is clickable, allowing users to select
 * an option without needing to tap directly on the radio button.
 *
 * Receives the selected state and click callback from the parent screen,
 * keeping the saved preference managed by the ViewModel.
 */
@Composable
private fun ThemePreferenceOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    // Uses shared theme helpers so the card's appearance
    // remains consistent with other screens in light and dark mode.
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = themedCardContainerColor()
        ),
        border = BorderStroke(
            1.dp,
            themedCardOutlineColor()
        )
    ) {
        // Places the descriptive text on the left and the radio
        // button on the right, keeping the option easy to select.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Displays the option title and its explanation.
            // weight(1f) allows the text to use the available width
            // while leaving space for the radio button.
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = themedAccentColor()
                )

                // Adds a small gap between the title and description.
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Indicates which theme preference is currently selected.
            // Clicking it invokes the same callback as clicking the card.
            RadioButton(
                selected = selected,
                onClick = onClick
            )
        }
    }
}
package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays the notification settings for upcoming campaign sessions.
 *
 * Users can independently enable or disable each reminder interval.
 * These preferences apply to all planned sessions across every campaign.
 */
@Composable
fun NotificationSettingsScreen(
    viewModel: NotificationSettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // Observes the saved notification preferences from the ViewModel.
    // The UI automatically updates whenever a preference changes.
    val reminderPreferences by
    viewModel.reminderPreferences.collectAsState()

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Tracks whether notification permission has been granted.
    var notificationPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Requests notification permission when the user opens this screen.
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            notificationPermissionGranted = isGranted
        }

    // Requests permission automatically on Android 13 and newer.
    LaunchedEffect(Unit) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !notificationPermissionGranted
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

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
            // This allows the heading, settings and Back button to scroll together.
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
                        text = "Notification Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = themedAccentColor()
                    )
                }

                // Explains how the notification preferences work.
                item {
                    Text(
                        text = "Manage reminders for upcoming campaign sessions. " +
                                "These settings apply to all campaigns on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Explains when notification permission is required.
                if (!notificationPermissionGranted) {
                    item {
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
                                    text = "Notifications are disabled",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = themedAccentColor()
                                )

                                Text(
                                    text = "Allow notifications to receive reminders " +
                                            "about upcoming campaign sessions.",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                // Opens the application's notification settings in Android.
                                Button(
                                    onClick = {
                                        val intent = Intent(
                                            Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                        ).apply {
                                            putExtra(
                                                Settings.EXTRA_APP_PACKAGE,
                                                context.packageName
                                            )
                                        }

                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = themedPrimaryActionColor(),
                                        contentColor = themedPrimaryActionContentColor()
                                    )
                                ) {
                                    Text("Open Notification Settings")
                                }
                            }
                        }
                    }
                }

                // Reminder sent 24 hours before the session.
                item {
                    ReminderSetting(
                        title = "24 hours before",
                        description = "Receive a reminder one day before a session.",
                        checked = reminderPreferences.reminder24Hours,
                        onCheckedChange = viewModel::setReminder24Hours
                    )
                }

                // Reminder sent 3 hours before the session.
                item {
                    ReminderSetting(
                        title = "3 hours before",
                        description = "Receive a reminder three hours before a session.",
                        checked = reminderPreferences.reminder3Hours,
                        onCheckedChange = viewModel::setReminder3Hours
                    )
                }

                // Reminder sent 1 hour before the session.
                item {
                    ReminderSetting(
                        title = "1 hour before",
                        description = "Receive a reminder one hour before a session.",
                        checked = reminderPreferences.reminder1Hour,
                        onCheckedChange = viewModel::setReminder1Hour
                    )
                }

                // Reminder sent 15 minutes before the session.
                item {
                    ReminderSetting(
                        title = "15 minutes before",
                        description = "Receive a final reminder shortly before a session.",
                        checked = reminderPreferences.reminder15Minutes,
                        onCheckedChange = viewModel::setReminder15Minutes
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
 * Displays an individual notification preference.
 *
 * Each setting contains a title, description and switch.
 */
@Composable
private fun ReminderSetting(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Displays the reminder title and its description.
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = themedAccentColor()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Allows the user to enable or disable this reminder.
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
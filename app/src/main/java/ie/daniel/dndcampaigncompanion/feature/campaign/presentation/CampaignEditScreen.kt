package ie.daniel.dndcampaigncompanion.feature.campaign.presentation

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignEditScreen(
    campaignId: String,
    campaignViewModel: CampaignViewModel,
    onCampaignUpdated: () -> Unit,
    onBack: () -> Unit
) {
    // Collect the ViewModel's state so the screen automatically updates
    // when campaign details load or a campaign update finishes.
    val detailsState by campaignViewModel.detailsUiState.collectAsState()
    val updateState by campaignViewModel.updateUiState.collectAsState()

    // The campaign currently loaded by the ViewModel.
    val campaign = detailsState.campaign

    // Form values are held in Compose state so user edits immediately appear
    // in the UI. Keying them to campaignId resets the form when another
    // campaign is opened for editing.
    var name by remember(campaignId) { mutableStateOf("") }
    var description by remember(campaignId) { mutableStateOf("") }
    var setting by remember(campaignId) { mutableStateOf("") }
    var location by remember(campaignId) { mutableStateOf("") }
    var maxPlayers by remember(campaignId) { mutableIntStateOf(6) }
    var startingDate by remember(campaignId) { mutableLongStateOf(0L) }

    // Controls whether the date picker is visible and stores any form
    // validation message that needs to be shown to the user.
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Prevents campaign data from overwriting the form after the user
    // has started editing it. This resets when the campaign ID changes.
    var formInitialised by remember(campaignId) {
        mutableStateOf(false)
    }

    // Request campaign details whenever the screen is opened for a
    // different campaign. LaunchedEffect runs when its key changes.
    LaunchedEffect(campaignId) {
        campaignViewModel.loadCampaignDetails(campaignId)
    }

    // Once campaign details are available, copy the saved values into
    // the form. The initialisation flag ensures this happens only once
    // for the current campaign, preserving any edits made afterwards.
    LaunchedEffect(campaign) {
        if (campaign != null && !formInitialised) {
            name = campaign.name
            description = campaign.description.orEmpty()
            setting = campaign.setting.orEmpty()
            location = campaign.location.orEmpty()
            maxPlayers = campaign.maxPlayers
            startingDate = campaign.startingDate
            formInitialised = true
        }
    }

    // Reuse the formatter rather than creating one on every recomposition.
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("dd MMMM yyyy")
    }

    // Convert the stored timestamp into a readable date for the form.
    // A value of zero means that no starting date has been selected.
    val formattedDate = if (startingDate > 0L) {
        Instant.ofEpochMilli(startingDate)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(dateFormatter)
    } else {
        "Select starting date"
    }

    // Disable form actions while the ViewModel is saving changes
    // to prevent multiple update requests.
    val isSaving = updateState.isUpdating

    // Determine which background artwork to use from the current theme.
    // The luminance check distinguishes the light parchment theme
    // from the darker leather theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Show a loading screen while the campaign is being retrieved
    // or while its values have not yet been copied into the form.
    if (detailsState.isLoading || !formInitialised) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = backgroundImage),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 0.85f
                    },
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Loading campaign details...",
                    color = themedAccentColor()
                )
            }
        }
        return
    }

    // If the campaign could not be loaded, show the error and allow
    // the user to return to the previous screen.
    if (campaign == null) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = backgroundImage),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 0.85f
                    },
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = detailsState.errorMessage
                        ?: "Campaign could not be found.",
                    color = MaterialTheme.colorScheme.error
                )

                TextButton(
                    onClick = onBack
                ) {
                    Text(
                        text = "Back",
                        color = themedAccentColor()
                    )
                }
            }
        }
        return
    }

    // Main edit form. The background image fills the screen while
    // the form scrolls vertically if its content exceeds available space.
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.85f
                },
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Edit Campaign",
                style = MaterialTheme.typography.headlineMedium,
                color = themedAccentColor()
            )

            // Required campaign name. Changing it clears any previous
            // validation message so the user can correct the input.
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    validationError = null
                },
                label = { Text("Campaign name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

            // Optional campaign description.
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                enabled = !isSaving
            )

            // Optional world or setting information.
            OutlinedTextField(
                value = setting,
                onValueChange = { setting = it },
                label = { Text("Setting / World (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

            // Optional location associated with the campaign.
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

            // The date is displayed as text rather than allowing
            // direct typing, because it is selected through a date picker.
            Text(
                text = "Starting date *",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            OutlinedTextField(
                value = formattedDate,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            )

            // Open the date picker to choose the campaign's starting date.
            TextButton(
                onClick = { showDatePicker = true },
                enabled = !isSaving
            ) {
                Text(
                    text = "Choose date",
                    color = themedAccentColor()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Display the current player limit alongside the slider.
            Text(
                text = "Maximum players: $maxPlayers",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            // Allow the player limit to be adjusted between 1 and 12.
            // The integer conversion keeps the selected value whole.
            Slider(
                value = maxPlayers.toFloat(),
                onValueChange = {
                    maxPlayers = it.toInt().coerceIn(1, 12)
                },
                valueRange = 1f..12f,
                steps = 10,
                enabled = !isSaving
            )

            // Show the minimum and maximum values at the slider ends.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 player", color = MaterialTheme.colorScheme.onSurface)
                Text("12 players", color = MaterialTheme.colorScheme.onSurface)
            }

            // Display form validation errors separately from errors
            // reported by the ViewModel during the update operation.
            validationError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            updateState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Validate required fields before asking the ViewModel
            // to update the campaign in the data layer.
            Button(
                onClick = {
                    val trimmedName = name.trim()

                    when {
                        trimmedName.isEmpty() -> {
                            validationError = "Please enter a campaign name."
                        }

                        startingDate <= 0L -> {
                            validationError = "Please select a starting date."
                        }

                        else -> {
                            validationError = null

                            // Pass the edited values to the ViewModel.
                            // The success callback handles what happens
                            // after the update has completed successfully.
                            campaignViewModel.updateCampaign(
                                campaignId = campaignId,
                                name = trimmedName,
                                description = description,
                                setting = setting,
                                location = location,
                                startingDate = startingDate,
                                maxPlayers = maxPlayers,
                                onSuccess = onCampaignUpdated
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = themedPrimaryActionColor(),
                    contentColor = themedPrimaryActionContentColor()
                )
            ) {
                // Change the button label while the update is in progress.
                Text(
                    if (isSaving) {
                        "Saving changes..."
                    } else {
                        "Save Changes"
                    }
                )
            }

            // Return to the previous screen without saving the form.
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                Text(
                    text = "Cancel",
                    color = themedAccentColor()
                )
            }
        }
    }

    // Display the date picker as a dialog when requested.
    // If a date already exists, initialise the picker with that value.
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (startingDate > 0L) {
                startingDate
            } else {
                null
            }
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Only update the form if the user selected a date.
                        // Confirming without a selection leaves the old value intact.
                        datePickerState.selectedDateMillis?.let {
                            startingDate = it
                            validationError = null
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "Confirm",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                // Close the dialog without changing the selected date.
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = themedAccentColor()
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}
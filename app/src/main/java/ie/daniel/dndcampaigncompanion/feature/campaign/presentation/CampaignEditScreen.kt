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
    val detailsState by campaignViewModel.detailsUiState.collectAsState()
    val updateState by campaignViewModel.updateUiState.collectAsState()

    val campaign = detailsState.campaign

    var name by remember(campaignId) { mutableStateOf("") }
    var description by remember(campaignId) { mutableStateOf("") }
    var setting by remember(campaignId) { mutableStateOf("") }
    var location by remember(campaignId) { mutableStateOf("") }
    var maxPlayers by remember(campaignId) { mutableIntStateOf(6) }
    var startingDate by remember(campaignId) { mutableLongStateOf(0L) }

    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var formInitialised by remember(campaignId) {
        mutableStateOf(false)
    }

    LaunchedEffect(campaignId) {
        campaignViewModel.loadCampaignDetails(campaignId)
    }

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

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("dd MMMM yyyy")
    }

    val formattedDate = if (startingDate > 0L) {
        Instant.ofEpochMilli(startingDate)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(dateFormatter)
    } else {
        "Select starting date"
    }

    val isSaving = updateState.isUpdating

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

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

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                enabled = !isSaving
            )

            OutlinedTextField(
                value = setting,
                onValueChange = { setting = it },
                label = { Text("Setting / World (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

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

            Text(
                text = "Maximum players: $maxPlayers",
                style = MaterialTheme.typography.titleMedium,
                color = themedAccentColor()
            )

            Slider(
                value = maxPlayers.toFloat(),
                onValueChange = {
                    maxPlayers = it.toInt().coerceIn(1, 12)
                },
                valueRange = 1f..12f,
                steps = 10,
                enabled = !isSaving
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 player", color = MaterialTheme.colorScheme.onSurface)
                Text("12 players", color = MaterialTheme.colorScheme.onSurface)
            }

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
                Text(
                    if (isSaving) {
                        "Saving changes..."
                    } else {
                        "Save Changes"
                    }
                )
            }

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
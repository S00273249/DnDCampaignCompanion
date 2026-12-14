package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import ie.daniel.dndcampaigncompanion.data.local.PhotoStorageManager
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity
import ie.daniel.dndcampaigncompanion.feature.session.presentation.ActiveSessionDestination

@Composable
fun ActiveSessionContent(
    isLoading: Boolean,
    sessionExists: Boolean,
    hasSelectedMember: Boolean,
    selectedDestination: ActiveSessionDestination,
    isDungeonMaster: Boolean,
    currentUserId: String,
    campaignPhotos: List<CampaignPhotoEntity>,
    photosLoading: Boolean,
    photoErrorMessage: String?,
    onPhotoCaptured: (Uri) -> Unit,
    onPhotoImported: (Uri) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val photoStorageManager = remember {
        PhotoStorageManager(context)
    }

    var showAddPhotoOptions by remember {
        mutableStateOf(false)
    }

    // Opens Android's photo picker when the user chooses to import an image.
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                // Copies the selected image into permanent app storage.
                val savedUri = photoStorageManager.saveImage(uri)
                onPhotoImported(savedUri)
            } catch (exception: Exception) {
                Toast.makeText(
                    context,
                    exception.message ?: "Unable to import photo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Displays the available options when the user taps the gallery's plus button.
    if (showAddPhotoOptions) {
        AlertDialog(
            onDismissRequest = {
                showAddPhotoOptions = false
            },
            title = {
                Text("Add Photo")
            },
            text = {
                Text("How would you like to add a photo?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAddPhotoOptions = false
                        onOpenCamera()
                    }
                ) {
                    Text("Take Photo")
                }
            },
            dismissButton = {
                androidx.compose.foundation.layout.Column {
                    TextButton(
                        onClick = {
                            showAddPhotoOptions = false

                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    ) {
                        Text("Import Photo")
                    }

                    TextButton(
                        onClick = {
                            showAddPhotoOptions = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    when {
        isLoading -> {
            ActiveSessionStatus(
                message = "Loading session...",
                isLoading = true
            )
        }

        !sessionExists -> {
            ActiveSessionStatus(
                message = "Session not found"
            )
        }

        !hasSelectedMember -> {
            ActiveSessionStatus(
                message = "Campaign member not found",
                description = "Select a valid campaign profile to continue."
            )
        }

        selectedDestination == ActiveSessionDestination.GALLERY -> {
            CampaignGalleryScreen(
                photos = campaignPhotos,
                isLoading = photosLoading,
                errorMessage = photoErrorMessage,
                currentUserId = currentUserId,
                isDungeonMaster = isDungeonMaster,
                onDeletePhoto = onDeletePhoto,
                onAddPhotoClick = {
                    showAddPhotoOptions = true
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        else -> {
            ActiveSessionPlaceholder(
                destination = selectedDestination
            )
        }
    }
}

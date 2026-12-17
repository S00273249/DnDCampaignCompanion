package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedAccentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor

/**
 * Displays the campaign photo gallery.
 *
 * Supports viewing individual photos, displaying upload details,
 * and deleting photos when the current user has permission.
 *
 * The layout adapts to portrait and landscape orientations and uses
 * the application's shared light and dark theme styling.
 *
 * @param photos Campaign photos currently available for display.
 * @param uploaderUsernames Maps uploader profile IDs to their usernames.
 * @param isLoading Indicates whether the gallery is loading its data.
 * @param errorMessage Optional error message displayed when loading fails.
 * @param currentUserId ID of the currently active profile.
 * @param isDungeonMaster Determines whether the current user has DM privileges.
 * @param onDeletePhoto Callback requesting deletion of a photo by its ID.
 * @param onAddPhotoClick Callback used to open the photo capture/import flow.
 * @param modifier Modifier supplied by the parent screen.
 */
@Composable
fun CampaignGalleryScreen(
    photos: List<CampaignPhotoEntity>,
    uploaderUsernames: Map<String, String>,
    isLoading: Boolean,
    errorMessage: String?,
    currentUserId: String,
    isDungeonMaster: Boolean,
    onDeletePhoto: (String) -> Unit,
    onAddPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Stores the photo currently selected for viewing in the details dialog.
    // Local Compose state controls which dialog is displayed.
    var selectedPhoto by remember {
        mutableStateOf<CampaignPhotoEntity?>(null)
    }

    // Stores the photo awaiting deletion confirmation.
    // Deletion is not requested until the user confirms the dialog.
    var photoToDelete by remember {
        mutableStateOf<CampaignPhotoEntity?>(null)
    }

    // Retrieve the current window's actual dimensions.
    // LocalWindowInfo provides the container size in pixels rather than
    // using Configuration's screen dimensions.
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current

    // Convert the window dimensions from pixels to Dp before comparing them.
    // This determines whether the available window space is landscape.
    val isLandscape = with(density) {
        windowInfo.containerSize.width.toDp() >
                windowInfo.containerSize.height.toDp()
    }

    // Select the appropriate background texture for the active theme.
    // Luminance helps identify whether the current background is light or dark.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Use shared theme helpers so gallery cards have consistent colours
    // and outlines across the application's different screens.
    val galleryCardColor = themedCardContainerColor()
    val galleryCardOutline = themedCardOutlineColor()

    // Place the background texture behind the gallery content.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Adjust the heading size and alignment for landscape.
            Text(
                text = "Campaign Gallery",
                style = if (isLandscape) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                color = themedAccentColor(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                        top = 4.dp,
                        bottom = 8.dp
                    ),
                textAlign = if (isLandscape) {
                    androidx.compose.ui.text.style.TextAlign.Start
                } else {
                    androidx.compose.ui.text.style.TextAlign.Center
                }
            )

            if (isLandscape) {
                // In landscape, place the add-photo button beside the gallery
                // instead of using valuable vertical space beneath the grid.
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CampaignGalleryPhotosContent(
                        photos = photos,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onPhotoClick = { selectedPhoto = it },
                        isLandscape = true,
                        galleryCardColor = galleryCardColor,
                        galleryCardOutline = galleryCardOutline,
                        modifier = Modifier.weight(1f)
                    )

                    // Opens the parent screen's photo capture/import workflow.
                    IconButton(
                        onClick = onAddPhotoClick,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.headlineLarge,
                            color = themedAccentColor()
                        )
                    }
                }
            } else {
                // Portrait keeps the gallery grid above the add-photo button.
                CampaignGalleryPhotosContent(
                    photos = photos,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onPhotoClick = { selectedPhoto = it },
                    isLandscape = false,
                    galleryCardColor = galleryCardColor,
                    galleryCardOutline = galleryCardOutline,
                    modifier = Modifier.weight(1f)
                )

                // Centre the add-photo button beneath the gallery.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onAddPhotoClick
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.headlineLarge,
                            color = themedAccentColor()
                        )
                    }
                }
            }
        }
    }

    // Display details for the photo selected from the gallery.
    selectedPhoto?.let { photo ->

        // Resolve the uploader's username using their profile ID.
        // Fall back to a readable label if their username is unavailable.
        val uploaderName = uploaderUsernames[photo.uploadedByUserId]
            ?: "Unknown User"

        AlertDialog(
            onDismissRequest = {
                selectedPhoto = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Use the caption as the dialog heading when available.
                    Text(
                        text = photo.caption?.takeIf { it.isNotBlank() }
                            ?: "Campaign Photo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = themedAccentColor()
                    )

                    Text(
                        text = "Photo details",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Display the full image without cropping it.
                    // A maximum height keeps large photos from overwhelming
                    // the dialog, particularly in landscape orientation.
                    AsyncImage(
                        model = photo.imageUri,
                        contentDescription = photo.caption
                            ?: "Campaign photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Fit
                    )

                    // Group the photo metadata inside a themed surface
                    // to visually separate it from the image.
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = themedCardContainerColor(),
                        border = BorderStroke(
                            1.dp,
                            themedCardOutlineColor()
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Campaign associated with this photo.
                            PhotoDetail(
                                label = "Campaign",
                                value = photo.campaignName
                            )

                            // Session is optional because campaign photos
                            // may not always be associated with a session.
                            photo.sessionName?.let { sessionName ->
                                PhotoDetail(
                                    label = "Session",
                                    value = sessionName
                                )
                            }

                            // Only display the caption if it contains text.
                            if (!photo.caption.isNullOrBlank()) {
                                PhotoDetail(
                                    label = "Caption",
                                    value = photo.caption
                                )
                            }

                            // Display the uploader's resolved username.
                            PhotoDetail(
                                label = "Uploaded by",
                                value = uploaderName
                            )
                        }
                    }
                }
            },
            confirmButton = {
                // Close the details dialog without changing the photo.
                TextButton(
                    onClick = {
                        selectedPhoto = null
                    }
                ) {
                    Text(
                        text = "Close",
                        color = themedAccentColor()
                    )
                }
            },
            dismissButton = {
                // Only the uploader or Dungeon Master can request deletion.
                // This is a UI permission check; the parent callback handles
                // the actual deletion operation.
                if (photo.uploadedByUserId == currentUserId || isDungeonMaster) {
                    TextButton(
                        onClick = {
                            // Close the details dialog and open confirmation.
                            photoToDelete = photo
                            selectedPhoto = null
                        }
                    ) {
                        Text(
                            text = "Delete",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        )
    }

    // Show a separate confirmation dialog for the photo awaiting deletion.
    photoToDelete?.let { photo ->
        AlertDialog(
            onDismissRequest = {
                // Dismiss confirmation without deleting the photo.
                photoToDelete = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Delete Photo?",
                    color = themedAccentColor()
                )
            },
            text = {
                // Warn the user that deletion cannot be undone.
                Text(
                    text = "Are you sure you want to delete this campaign photo? This action cannot be undone.",
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Request deletion through the parent screen,
                        // which is responsible for handling the data operation.
                        onDeletePhoto(photo.id)

                        // Close the dialog once the deletion is requested.
                        photoToDelete = null
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = themedPrimaryActionColor(),
                        contentColor = themedPrimaryActionContentColor()
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                // Allow the user to cancel the deletion request.
                OutlinedButton(
                    onClick = {
                        photoToDelete = null
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = themedAccentColor()
                    )
                }
            }
        )
    }
}

/**
 * Displays one piece of photo metadata using a label and its value.
 *
 * Reusable by the photo details dialog to keep information consistently
 * spaced and styled.
 */
@Composable
private fun PhotoDetail(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Smaller label identifies the information displayed underneath.
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Display the actual metadata value using the main body text style.
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Displays the gallery's loading, error, empty or populated state.
 *
 * Keeping these states in a separate composable simplifies the main gallery
 * screen and allows it to reuse the same content area in both orientations.
 *
 * @param photos Photos to display when loading has completed successfully.
 * @param isLoading Indicates whether gallery data is still being loaded.
 * @param errorMessage Optional error displayed if loading fails.
 * @param onPhotoClick Callback invoked when a gallery photo is selected.
 * @param isLandscape Determines how many grid columns are displayed.
 * @param galleryCardColor Shared theme colour used by gallery cards.
 * @param galleryCardOutline Shared theme outline colour used by gallery cards.
 * @param modifier Modifier supplied by the parent gallery layout.
 */
@Composable
private fun CampaignGalleryPhotosContent(
    photos: List<CampaignPhotoEntity>,
    isLoading: Boolean,
    errorMessage: String?,
    onPhotoClick: (CampaignPhotoEntity) -> Unit,
    isLandscape: Boolean,
    galleryCardColor: androidx.compose.ui.graphics.Color,
    galleryCardOutline: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    // Display the appropriate content based on the gallery's current state.
    when {
        isLoading -> {
            // Show a progress indicator while the photos are being loaded.
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = themedAccentColor()
                )
            }
        }

        errorMessage != null -> {
            // Display the loading error inside a themed card.
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = galleryCardColor
                    ),
                    border = BorderStroke(
                        1.dp,
                        galleryCardOutline
                    )
                ) {
                    Text(
                        text = errorMessage,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        photos.isEmpty() -> {
            // Explain that the gallery is empty and encourage the user
            // to add photos through the add-photo button.
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = galleryCardColor
                    ),
                    border = BorderStroke(
                        1.dp,
                        galleryCardOutline
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "📷",
                            style = MaterialTheme.typography.displayMedium
                        )

                        Text(
                            text = "No photos yet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = themedAccentColor()
                        )

                        Text(
                            text = "Add photos to capture memorable moments from your campaign.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        else -> {
            // Use two columns in portrait and four in landscape.
            // A staggered grid allows photos with different dimensions
            // to occupy their natural image heights.
            LazyVerticalStaggeredGrid(
                columns = if (isLandscape) {
                    StaggeredGridCells.Fixed(4)
                } else {
                    StaggeredGridCells.Fixed(2)
                },
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalItemSpacing = 8.dp
            ) {
                // Use each photo's database ID as a stable key.
                // Compose can use these keys to track items efficiently
                // when the gallery list changes.
                items(
                    items = photos,
                    key = { photo -> photo.id }
                ) { photo ->
                    // Each photo occupies one grid cell and opens its
                    // details dialog when the user taps the card.
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onPhotoClick(photo)
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = galleryCardColor
                        ),
                        border = BorderStroke(
                            1.dp,
                            galleryCardOutline
                        )
                    ) {
                        Column {
                            // Display the full photo without cropping,
                            // preserving its original aspect ratio.
                            AsyncImage(
                                model = photo.imageUri,
                                contentDescription = photo.caption
                                    ?: "Campaign photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                contentScale = ContentScale.Fit
                            )

                            // Only display a caption when one exists.
                            // Limit its height to keep cards compact.
                            if (!photo.caption.isNullOrBlank()) {
                                Text(
                                    text = photo.caption,
                                    modifier = Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
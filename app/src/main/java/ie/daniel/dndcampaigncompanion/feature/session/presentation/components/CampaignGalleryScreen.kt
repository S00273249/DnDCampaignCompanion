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
import androidx.compose.ui.platform.LocalConfiguration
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
    var selectedPhoto by remember {
        mutableStateOf<CampaignPhotoEntity?>(null)
    }

    var photoToDelete by remember {
        mutableStateOf<CampaignPhotoEntity?>(null)
    }

    // Determines the layout based on the device orientation.
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    // Selects the appropriate background texture for the active theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Uses the shared ThemeHelpers card colours and outline for consistency.
    val galleryCardColor = themedCardContainerColor()
    val galleryCardOutline = themedCardOutlineColor()

    // Places the background texture behind all existing Gallery content.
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
                // Places the add button beside the images in landscape orientation.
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
                // Keeps the original portrait gallery layout.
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

                // Places the add button at the bottom centre in portrait orientation.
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

    selectedPhoto?.let { photo ->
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
                    // Displays the image with rounded corners without cropping it.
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

                    // Groups the photo information into a separate themed surface.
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
                            PhotoDetail(
                                label = "Campaign",
                                value = photo.campaignName
                            )

                            photo.sessionName?.let { sessionName ->
                                PhotoDetail(
                                    label = "Session",
                                    value = sessionName
                                )
                            }

                            if (!photo.caption.isNullOrBlank()) {
                                PhotoDetail(
                                    label = "Caption",
                                    value = photo.caption
                                )
                            }

                            PhotoDetail(
                                label = "Uploaded by",
                                value = uploaderName
                            )
                        }
                    }
                }
            },
            confirmButton = {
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
                if (photo.uploadedByUserId == currentUserId || isDungeonMaster) {
                    TextButton(
                        onClick = {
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

    photoToDelete?.let { photo ->
        AlertDialog(
            onDismissRequest = {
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
                Text(
                    text = "Are you sure you want to delete this campaign photo? This action cannot be undone.",
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePhoto(photo.id)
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

@Composable
private fun PhotoDetail(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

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
    when {
        isLoading -> {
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
            // Uses two columns in portrait and four columns in landscape.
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
                items(
                    items = photos,
                    key = { photo -> photo.id }
                ) { photo ->
                    // Each photo fills its grid column while retaining its original aspect ratio.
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
                            AsyncImage(
                                model = photo.imageUri,
                                contentDescription = photo.caption
                                    ?: "Campaign photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                contentScale = ContentScale.Fit
                            )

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
package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity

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

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = "Campaign Gallery",
            style = if (isLandscape) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.headlineSmall
            },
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
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onAddPhotoClick,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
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
                        color = MaterialTheme.colorScheme.primary
                    )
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
                        fontWeight = FontWeight.SemiBold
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

                    // Groups the photo information into a separate surface.
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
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
                    Text("Close")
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
            title = {
                Text("Delete Photo?")
            },
            text = {
                Text("Are you sure you want to delete this campaign photo? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePhoto(photo.id)
                        photoToDelete = null
                    }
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
                    Text("Cancel")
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
    modifier: Modifier = Modifier
) {
    when {
        isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        errorMessage != null -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        photos.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No photos have been added to this campaign yet.",
                    style = MaterialTheme.typography.bodyLarge
                )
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
                            }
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

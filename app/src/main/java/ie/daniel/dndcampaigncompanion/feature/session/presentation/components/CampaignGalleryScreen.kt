
package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import ie.daniel.dndcampaigncompanion.data.local.entity.CampaignPhotoEntity

@Composable
fun CampaignGalleryScreen(
    photos: List<CampaignPhotoEntity>,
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

    // Stores the actual rendered portrait dimensions for each photo.
    val imageSizeSaver = remember {
        listSaver<Map<String, IntSize>, Any>(
            save = { sizes ->
                sizes.flatMap { (id, size) ->
                    listOf(id, size.width, size.height)
                }
            },
            restore = { savedSizes ->
                savedSizes.chunked(3).associate { values ->
                    (values[0] as String) to IntSize(
                        values[1] as Int,
                        values[2] as Int
                    )
                }
            }
        )
    }

    var portraitImageSizes by rememberSaveable(
        stateSaver = imageSizeSaver
    ) {
        mutableStateOf(emptyMap<String, IntSize>())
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
                    portraitImageSizes = portraitImageSizes,
                    onPortraitImageMeasured = { photoId, size ->
                        portraitImageSizes = portraitImageSizes + (photoId to size)
                    },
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
                portraitImageSizes = portraitImageSizes,
                onPortraitImageMeasured = { photoId, size ->
                    portraitImageSizes = portraitImageSizes + (photoId to size)
                },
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
        AlertDialog(
            onDismissRequest = {
                selectedPhoto = null
            },
            title = {
                Text(
                    text = photo.caption?.takeIf { it.isNotBlank() }
                        ?: "Campaign Photo"
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Displays the full photo without forcing a fixed aspect ratio.
                    AsyncImage(
                        model = photo.imageUri,
                        contentDescription = photo.caption
                            ?: "Campaign photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "Campaign: ${photo.campaignName}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    photo.sessionName?.let { sessionName ->
                        Text(
                            text = "Session: $sessionName",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (!photo.caption.isNullOrBlank()) {
                        Text(
                            text = photo.caption,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Text(
                        text = "Uploaded by: ${photo.uploadedByUserId}",
                        style = MaterialTheme.typography.bodySmall
                    )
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
private fun CampaignGalleryPhotosContent(
    photos: List<CampaignPhotoEntity>,
    isLoading: Boolean,
    errorMessage: String?,
    onPhotoClick: (CampaignPhotoEntity) -> Unit,
    isLandscape: Boolean,
    portraitImageSizes: Map<String, IntSize>,
    onPortraitImageMeasured: (String, IntSize) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    // Fallback dimensions are used if the gallery opens directly in landscape.
    val configuration = LocalConfiguration.current
    val fallbackPortraitImageWidth =
        (configuration.screenHeightDp.dp - 56.dp) / 2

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
                    if (isLandscape) {
                        // Uses the dimensions measured when this photo was displayed in portrait.
                        val originalSize = portraitImageSizes[photo.id]

                        // Scales the original portrait width down by exactly 50%.
                        val imageWidth = originalSize?.let {
                            with(density) { (it.width * 0.5f).toDp() }
                        } ?: (fallbackPortraitImageWidth * 0.5f)

                        // Retains the original aspect ratio, including when no portrait measurement exists.
                        val painter = rememberAsyncImagePainter(photo.imageUri)
                        val painterSize = painter.intrinsicSize

                        val aspectRatio = originalSize?.let {
                            it.width.toFloat() / it.height.toFloat()
                        } ?: if (
                            painterSize.width > 0f && painterSize.height > 0f
                        ) {
                            painterSize.width / painterSize.height
                        } else {
                            1f
                        }

                        // The clickable container wraps the image without adding a card background.
                        Box(
                            modifier = Modifier
                                .width(imageWidth)
                                .wrapContentHeight()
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
                                        .width(imageWidth)
                                        .aspectRatio(aspectRatio),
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
                    } else {
                        // Preserves the original portrait image sizing and card layout.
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
                                        .wrapContentHeight()
                                        .onSizeChanged { size ->
                                            if (size.width > 0 && size.height > 0) {
                                                onPortraitImageMeasured(photo.id, size)
                                            }
                                        },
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
}

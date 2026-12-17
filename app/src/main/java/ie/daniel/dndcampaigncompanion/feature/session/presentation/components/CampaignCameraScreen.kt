package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import ie.daniel.dndcampaigncompanion.data.local.PhotoStorageManager

/**
 * Shows the camera preview and lets the user take campaign photographs.
 *
 * Photos are saved using PhotoStorageManager, and their saved URI is
 * sent back to the screen that opened the camera.
 *
 * The camera fills the screen in both portrait and landscape.
 * The buttons are placed on top of the camera preview so they
 * do not take up separate space and make the camera smaller.
 *
 * @param onPhotoCaptured Called when a photo has been saved successfully.
 * @param onPhotoImported Callback for imported photographs.
 * @param onBack Called when the user leaves the camera screen.
 */
@Composable
fun CampaignCameraScreen(
    onPhotoCaptured: (Uri) -> Unit,
    onPhotoImported: (Uri) -> Unit,
    onBack: () -> Unit
) {
    // Gives us access to Android features and the current screen lifecycle.
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Create the storage manager once and keep using the same instance.
    // It handles saving photos and removing temporary camera files.
    val photoStorageManager = remember {
        PhotoStorageManager(context)
    }

    // Check whether the app already has permission to use the camera.
    // Compose remembers this value and updates the screen when it changes.
    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Holds messages that we want to show the user, such as errors.
    var message by remember {
        mutableStateOf("")
    }

    // Tracks whether a photo is currently being saved.
    // This stops the user from starting another capture at the same time.
    var isCapturing by remember {
        mutableStateOf(false)
    }

    // Create the camera controller once and select the rear camera.
    // The controller manages the camera and handles taking photographs.
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    // Opens Android's camera permission request.
    // When the user responds, we update the permission state.
    // If permission is denied, we show a message.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermissionGranted = granted

        if (!granted) {
            message = "Camera permission denied."
        }
    }

    // Connect the camera to the current screen when permission is granted.
    // This allows Android to manage the camera as the screen opens and closes.
    LaunchedEffect(cameraPermissionGranted, lifecycleOwner) {
        if (cameraPermissionGranted) {
            try {
                cameraController.bindToLifecycle(lifecycleOwner)
            } catch (exception: Exception) {
                // Show a message if the camera cannot be opened.
                message = "Camera unavailable."
            }
        }
    }

    // CameraX uses a normal Android view to display the camera feed.
    // AndroidView lets us place that view inside our Compose screen.
    val cameraPreview: @Composable (Modifier) -> Unit = { previewModifier ->
        AndroidView(
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    // Use a preview mode that works on a wider range of devices.
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE

                    // Make the camera image fill the preview area.
                    // If the shapes do not match, part of the image is cropped
                    // instead of leaving empty space around the preview.
                    scaleType = PreviewView.ScaleType.FILL_CENTER

                    // Connect this view to the camera controller.
                    controller = cameraController
                }
            },
            modifier = previewModifier
        )
    }

    // Take a photograph, save it and send its URI back to the parent screen.
    // CameraX performs the capture in the background and calls us when finished.
    val takePhoto = {
        if (!isCapturing) {
            // Clear any old message and show that a photo is being saved.
            message = ""
            isCapturing = true

            // Create a temporary file for CameraX to write the photograph into.
            val temporaryFile = photoStorageManager.createTemporaryCameraFile()

            // Tell CameraX where to save the captured image.
            val outputOptions = ImageCapture.OutputFileOptions.Builder(
                temporaryFile
            ).build()

            // Take the photo and run the result callbacks on the main thread.
            // This is where we update the screen and call the parent screen.
            cameraController.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {

                    // Called when CameraX has successfully captured the photo.
                    override fun onImageSaved(
                        outputFileResults: ImageCapture.OutputFileResults
                    ) {
                        try {
                            // Save the temporary image in the app's permanent storage.
                            // The returned URI tells the app where the saved photo is.
                            val savedUri = photoStorageManager.saveImage(
                                Uri.fromFile(temporaryFile)
                            )

                            // Remove the temporary file because we no longer need it.
                            photoStorageManager.deleteTemporaryCameraFile(
                                temporaryFile
                            )

                            // The photo is saved, so allow another capture.
                            // Send the saved photo URI back to the parent screen.
                            isCapturing = false
                            onPhotoCaptured(savedUri)
                        } catch (exception: Exception) {
                            // If saving failed, remove the temporary file.
                            photoStorageManager.deleteTemporaryCameraFile(
                                temporaryFile
                            )

                            // Allow another attempt and show an error.
                            isCapturing = false
                            message = "Unable to save photograph."
                        }
                    }

                    // Called if CameraX fails to capture or save the photo.
                    override fun onError(
                        exception: ImageCaptureException
                    ) {
                        // Remove the temporary file because the capture failed.
                        photoStorageManager.deleteTemporaryCameraFile(
                            temporaryFile
                        )

                        // Allow another attempt and show an error.
                        isCapturing = false
                        message = "Photo capture failed."
                    }
                }
            )
        }
    }

    // Get the available screen width and height so we can choose a layout.
    // This lets us use different button positions in portrait and landscape.
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // If the screen is wider than it is tall, use the landscape layout.
        val isLandscape = maxWidth > maxHeight

        if (cameraPermissionGranted) {
            // This Box lets the camera and buttons sit on top of each other.
            // Everything inside it can use the same available screen space.
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // Fill the entire screen with the camera preview.
                // The image is cropped if necessary so there are no empty gaps.
                cameraPreview(
                    Modifier.fillMaxSize()
                )

                if (isLandscape) {
                    // In landscape, place the buttons on the right side.
                    // They sit on top of the camera instead of taking up
                    // a separate section of the screen.
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(150.dp)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Disable the button while the photo is being saved.
                        Button(
                            onClick = takePhoto,
                            enabled = !isCapturing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isCapturing) "Saving..." else "Take Photo")
                        }

                        // Return to the previous screen.
                        Button(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back")
                        }

                        // Show any camera or photo saving errors.
                        if (message.isNotEmpty()) {
                            Text(
                                text = message,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    // In portrait, place the Back button at the top.
                    // It sits on top of the camera preview.
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                    ) {
                        Text("Back")
                    }

                    // Place the capture button at the bottom of the screen.
                    // The camera preview remains visible behind the controls.
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Show any camera or photo saving errors.
                        if (message.isNotEmpty()) {
                            Text(
                                text = message,
                                color = Color.White
                            )
                        }

                        // Disable the button while the photo is being saved.
                        Button(
                            onClick = takePhoto,
                            enabled = !isCapturing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isCapturing) "Saving..." else "Take Photo")
                        }
                    }
                }
            }
        } else {
            // If permission has not been granted, explain why it is needed.
            // The user can then request permission or return to the previous screen.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Camera permission is required to take photographs.",
                    color = Color.White
                )

                // Ask Android to show the camera permission request.
                Button(
                    onClick = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Allow Camera")
                }

                // Show any permission-related error messages.
                if (message.isNotEmpty()) {
                    Text(
                        text = message,
                        color = Color.White
                    )
                }

                // Return to the previous screen.
                Button(
                    onClick = onBack
                ) {
                    Text("Back")
                }
            }
        }
    }
}

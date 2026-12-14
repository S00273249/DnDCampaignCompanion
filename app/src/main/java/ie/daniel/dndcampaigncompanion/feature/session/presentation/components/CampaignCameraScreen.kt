package ie.daniel.dndcampaigncompanion.feature.session.presentation.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.view.Surface
import android.view.WindowManager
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
 * Displays the device camera and allows the user to capture campaign photos.
 *
 * Captured photographs are saved permanently using PhotoStorageManager.
 * The saved image URI is returned through the onPhotoCaptured callback.
 */
@Composable
fun CampaignCameraScreen(
    onPhotoCaptured: (Uri) -> Unit,
    onPhotoImported: (Uri) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Handles permanent storage of captured photographs.
    val photoStorageManager = remember {
        PhotoStorageManager(context)
    }

    // Checks whether the application already has camera permission.
    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Stores messages displayed when camera operations fail.
    var message by remember {
        mutableStateOf("")
    }

    // Prevents the user from taking multiple photographs at once.
    var isCapturing by remember {
        mutableStateOf(false)
    }

    // Creates the CameraX controller used for preview and capture.
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    // Requests camera permission when the user chooses to allow access.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermissionGranted = granted

        if (!granted) {
            message = "Camera permission denied."
        }
    }

    // Connects the camera controller to the screen lifecycle.
    LaunchedEffect(cameraPermissionGranted, lifecycleOwner) {
        if (cameraPermissionGranted) {
            try {
                // Connects the camera controller to the screen lifecycle.
                cameraController.bindToLifecycle(lifecycleOwner)
            } catch (exception: Exception) {
                message = "Camera unavailable."
            }
        }
    }

    // Creates the camera preview view.
    val cameraPreview: @Composable (Modifier) -> Unit = { previewModifier ->
        AndroidView(
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    controller = cameraController
                }
            },
            modifier = previewModifier
        )
    }

    // Captures a photograph and saves it permanently.
    val takePhoto = {
        if (!isCapturing) {
            message = ""
            isCapturing = true

            val temporaryFile = photoStorageManager.createTemporaryCameraFile()

            val outputOptions = ImageCapture.OutputFileOptions.Builder(
                temporaryFile
            ).build()

            cameraController.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {

                    override fun onImageSaved(
                        outputFileResults: ImageCapture.OutputFileResults
                    ) {
                        try {
                            // Copies the captured image into permanent storage.
                            val savedUri = photoStorageManager.saveImage(
                                Uri.fromFile(temporaryFile)
                            )

                            // Removes the temporary camera image.
                            photoStorageManager.deleteTemporaryCameraFile(
                                temporaryFile
                            )

                            isCapturing = false
                            onPhotoCaptured(savedUri)
                        } catch (exception: Exception) {
                            photoStorageManager.deleteTemporaryCameraFile(
                                temporaryFile
                            )
                            isCapturing = false
                            message = "Unable to save photograph."
                        }
                    }

                    override fun onError(
                        exception: ImageCaptureException
                    ) {
                        photoStorageManager.deleteTemporaryCameraFile(
                            temporaryFile
                        )
                        isCapturing = false
                        message = "Photo capture failed."
                    }
                }
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val isLandscape = maxWidth > maxHeight

        if (cameraPermissionGranted) {
            if (isLandscape) {
                // Displays the camera preview beside the controls in landscape.
                Row(
                    modifier = Modifier.fillMaxSize()
                ) {
                    cameraPreview(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    Column(
                        modifier = Modifier
                            .width(150.dp)
                            .fillMaxHeight()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = takePhoto,
                            enabled = !isCapturing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isCapturing) "Saving..." else "Take Photo")
                        }

                        Button(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back")
                        }

                        if (message.isNotEmpty()) {
                            Text(
                                text = message,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Uses the full screen for the preview in portrait.
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    cameraPreview(
                        Modifier.fillMaxSize()
                    )

                    // Keeps the back button accessible at the top of the screen.
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                    ) {
                        Text("Back")
                    }

                    // Places the shutter button at the bottom of the screen.
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (message.isNotEmpty()) {
                            Text(
                                text = message,
                                color = Color.White
                            )
                        }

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
            // Displays permission controls if camera access has not been granted.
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

                Button(
                    onClick = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Allow Camera")
                }

                if (message.isNotEmpty()) {
                    Text(
                        text = message,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onBack
                ) {
                    Text("Back")
                }
            }
        }
    }
}

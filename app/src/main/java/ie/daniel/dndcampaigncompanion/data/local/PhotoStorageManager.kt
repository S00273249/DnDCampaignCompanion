package ie.daniel.dndcampaigncompanion.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

/**
 * Handles storing and deleting campaign photo files on the device.
 *
 * Images are stored in the application's private files directory rather
 * than directly inside the Room database.
 */
class PhotoStorageManager(private val context: Context) {

    // Creates the directory used to store permanent campaign photos.
    private fun getPhotoDirectory(): File {
        return File(context.filesDir, "campaign_photos").apply {
            if (!exists()) {
                mkdirs()
            }
        }
    }

    // Creates a temporary image file for the camera to write to.
    fun createTemporaryCameraFile(): File {
        val cameraDirectory = File(context.cacheDir, "camera_photos")

        if (!cameraDirectory.exists()) {
            cameraDirectory.mkdirs()
        }

        return File(
            cameraDirectory,
            "${UUID.randomUUID()}.jpg"
        )
    }

    // Creates a URI that allows the camera app to access the temporary image file.
    fun getCameraUri(file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    // Copies an image into permanent application storage.
    // This ensures the app can continue accessing the image after it is imported.
    fun saveImage(sourceUri: Uri): Uri {
        val extension = getImageExtension(sourceUri)
        val fileName = "${UUID.randomUUID()}.$extension"
        val destinationFile = File(getPhotoDirectory(), fileName)

        // Opens the image using the appropriate method for its URI type.
        val inputStream = when (sourceUri.scheme) {
            "file" -> {
                val sourceFile = File(
                    sourceUri.path ?: throw IllegalArgumentException("Invalid image path.")
                )
                FileInputStream(sourceFile)
            }

            else -> {
                context.contentResolver.openInputStream(sourceUri)
                    ?: throw IllegalArgumentException("Unable to open the selected image.")
            }
        }

        // Copies the image into the application's permanent photo directory.
        inputStream.use { input ->
            FileOutputStream(destinationFile).use { output ->
                input.copyTo(output)
            }
        }

        // Returns the URI of the permanently stored image.
        return Uri.fromFile(destinationFile)
    }

    // Determines the image file extension using its MIME type.
    // JPEG is used as a fallback if the MIME type cannot be identified.
    private fun getImageExtension(uri: Uri): String {
        val mimeType = context.contentResolver.getType(uri)

        return when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "image/heic" -> "heic"
            "image/heif" -> "heif"
            else -> {
                val extension = uri.path
                    ?.substringAfterLast('.')
                    ?.lowercase()

                if (extension != null && extension in listOf(
                        "jpg", "jpeg", "png", "webp", "gif", "heic", "heif"
                    )
                ) {
                    extension
                } else {
                    "jpg"
                }
            }
        }
    }

    // Deletes a permanently stored image using its saved URI.
    fun deleteImage(imageUri: String): Boolean {
        val uri = Uri.parse(imageUri)

        if (uri.scheme != "file") {
            return false
        }

        val file = File(uri.path ?: return false)

        // Only deletes files belonging to the campaign photo directory.
        val photoDirectory = getPhotoDirectory().canonicalFile
        val imageFile = file.canonicalFile

        if (!imageFile.path.startsWith(photoDirectory.path + File.separator)) {
            return false
        }

        return !imageFile.exists() || imageFile.delete()
    }

    // Removes a temporary camera file after its image has been saved permanently.
    fun deleteTemporaryCameraFile(file: File) {
        file.delete()
    }
}

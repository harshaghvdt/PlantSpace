package `in`.theplantsprouts.plantspace.data.repository

import android.net.Uri
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Repository for handling image uploads
 */
class ImageRepository {

    private val storage = FirebaseConfig.storage

    /**
     * Upload an image to Firebase Storage
     * @param uri The local URI of the image
     * @param path The storage path where the image should be saved
     * @return Result containing the download URL of the uploaded image
     */
    suspend fun uploadImage(uri: Uri, path: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val ref = storage.reference.child(path)
            val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build()
            
            ref.putFile(uri, metadata).await()
            val downloadUrl = ref.downloadUrl.await()
            Result.Success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Generate a unique path for post images
     */
    fun generatePostImagePath(userId: String, postId: String): String {
        val filename = "${UUID.randomUUID()}.jpg"
        return "posts/$userId/$postId/$filename"
    }
    
    /**
     * Generate a path for profile images
     */
    fun generateProfileImagePath(userId: String): String {
        val filename = "profile_${System.currentTimeMillis()}.jpg"
        return "users/$userId/profile/$filename"
    }
}

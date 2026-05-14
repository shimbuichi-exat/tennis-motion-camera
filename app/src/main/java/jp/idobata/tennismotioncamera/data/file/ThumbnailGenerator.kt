package jp.idobata.tennismotioncamera.data.file

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import jp.idobata.tennismotioncamera.core.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class VideoMetadata(
    val durationMs: Long,
    val widthPx: Int,
    val heightPx: Int,
    val capturedAt: Long?
)

// FR-101: 動画インポート — サムネイル生成とメタデータ抽出
@Singleton
class ThumbnailGenerator @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val thumbnailsDir: File
        get() = File(context.filesDir, "thumbnails").also { it.mkdirs() }

    suspend fun generate(videoFilePath: String): String? = withContext(ioDispatcher) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(videoFilePath)
            val bitmap = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: return@withContext null

            val thumbFile = File(thumbnailsDir, "${UUID.randomUUID()}.jpg")
            thumbFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            bitmap.recycle()
            Timber.d("Thumbnail generated: ${thumbFile.absolutePath}")
            thumbFile.absolutePath
        } catch (e: Exception) {
            Timber.e(e, "Failed to generate thumbnail")
            null
        } finally {
            retriever.release()
        }
    }

    suspend fun extractMetadata(videoFilePath: String): VideoMetadata =
        withContext(ioDispatcher) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(videoFilePath)

                val duration = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                )?.toLongOrNull() ?: 0L

                val width = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
                )?.toIntOrNull() ?: 0

                val height = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
                )?.toIntOrNull() ?: 0

                val dateStr = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DATE
                )
                val capturedAt = parseDateToMillis(dateStr)

                VideoMetadata(duration, width, height, capturedAt)
            } finally {
                retriever.release()
            }
        }

    suspend fun extractMetadataFromUri(uri: Uri): VideoMetadata =
        withContext(ioDispatcher) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)

                val duration = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                )?.toLongOrNull() ?: 0L

                val width = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
                )?.toIntOrNull() ?: 0

                val height = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
                )?.toIntOrNull() ?: 0

                val dateStr = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DATE
                )
                val capturedAt = parseDateToMillis(dateStr)

                VideoMetadata(duration, width, height, capturedAt)
            } finally {
                retriever.release()
            }
        }

    fun deleteThumbnail(thumbnailPath: String): Boolean = File(thumbnailPath).delete()

    private fun parseDateToMillis(dateStr: String?): Long? {
        if (dateStr.isNullOrBlank()) return null
        return try {
            val format = java.text.SimpleDateFormat("yyyyMMdd'T'HHmmss.SSS'Z'", java.util.Locale.US)
            format.timeZone = java.util.TimeZone.getTimeZone("UTC")
            format.parse(dateStr)?.time
        } catch (_: Exception) {
            null
        }
    }
}

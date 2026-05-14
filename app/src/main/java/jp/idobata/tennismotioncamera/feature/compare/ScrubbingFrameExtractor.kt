package jp.idobata.tennismotioncamera.feature.compare

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class ScrubbingFrameExtractor(filePath: String) {

    private val retriever = MediaMetadataRetriever()
    private var released = false
    private val previewWidth: Int
    private val previewHeight: Int

    init {
        retriever.setDataSource(filePath)
        val srcW = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
        )?.toIntOrNull() ?: 1920
        val srcH = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
        )?.toIntOrNull() ?: 1080
        val scale = (480f / srcW).coerceAtMost(1f)
        previewWidth = (srcW * scale).toInt().coerceAtLeast(1)
        previewHeight = (srcH * scale).toInt().coerceAtLeast(1)
    }

    suspend fun getFrameAt(timeMs: Long): Bitmap? = withContext(Dispatchers.IO) {
        if (released) return@withContext null
        try {
            retriever.getScaledFrameAtTime(
                timeMs * 1000L,
                MediaMetadataRetriever.OPTION_CLOSEST,
                previewWidth,
                previewHeight
            )
        } catch (e: Exception) {
            Timber.w(e, "Failed to extract scrubbing frame at ${timeMs}ms")
            null
        }
    }

    fun release() {
        if (!released) {
            released = true
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }
}

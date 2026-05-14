package jp.idobata.tennismotioncamera.feature.compare

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

// FR-201: ポーズ推論用フレーム取得
class FrameExtractor(private val filePath: String) {

    private val retriever = MediaMetadataRetriever()
    private var released = false
    val durationMs: Long
    private val targetW: Int
    private val targetH: Int

    init {
        retriever.setDataSource(filePath)
        durationMs = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_DURATION
        )?.toLongOrNull() ?: 0L

        val srcW = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
        )?.toIntOrNull() ?: 1920
        val srcH = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
        )?.toIntOrNull() ?: 1080

        // ML Kit は 480px 程度で十分な精度が出る
        val maxWidth = 480
        val scale = (maxWidth.toFloat() / srcW).coerceAtMost(1f)
        targetW = (srcW * scale).toInt().coerceAtLeast(1)
        targetH = (srcH * scale).toInt().coerceAtLeast(1)
    }

    suspend fun extractFrame(timestampMs: Long): Bitmap? =
        withContext(Dispatchers.IO) {
            if (released) return@withContext null
            try {
                retriever.getScaledFrameAtTime(
                    timestampMs * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    targetW,
                    targetH
                )
            } catch (e: Exception) {
                Timber.w(e, "Failed to extract frame at ${timestampMs}ms")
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

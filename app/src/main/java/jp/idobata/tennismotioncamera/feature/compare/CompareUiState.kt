package jp.idobata.tennismotioncamera.feature.compare

import android.graphics.Bitmap
import jp.idobata.tennismotioncamera.domain.model.Clip

data class CompareUiState(
    val clipA: Clip? = null,
    val clipB: Clip? = null,
    val isPlaying: Boolean = false,
    val syncEnabled: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val positionA: Float = 0f,
    val positionB: Float = 0f,
    val durationA: Long = 0L,
    val durationB: Long = 0L,
    val isAnnotationMode: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    // FR-117: 手動位置合わせ用オフセット（ms）
    val offsetMs: Long = 0L,
    // FR-115: セッション保存済みフラグ
    val sessionSaved: Boolean = false,
    val scrubBitmapA: Bitmap? = null,
    val scrubBitmapB: Bitmap? = null,
    val isScrubbing: Boolean = false,
    // FR-205: 自動ズーム
    val autoZoomEnabled: Boolean = false
)

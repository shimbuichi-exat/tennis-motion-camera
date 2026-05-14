package jp.idobata.tennismotioncamera.feature.compare

import android.graphics.Bitmap
import jp.idobata.tennismotioncamera.domain.model.AxisLines
import jp.idobata.tennismotioncamera.domain.model.BoundingBox
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.JointAngles
import jp.idobata.tennismotioncamera.domain.model.PoseFrame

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
    // FR-201〜207: ポーズ解析関連
    val poseEnabled: Boolean = false,
    val axisEnabled: Boolean = false,
    val angleEnabled: Boolean = false,
    val autoZoomEnabled: Boolean = false,
    val poseAnalysisProgressA: Float? = null,
    val poseAnalysisProgressB: Float? = null,
    val currentPoseA: PoseFrame? = null,
    val currentPoseB: PoseFrame? = null,
    // FR-203: 軸線
    val axisLinesA: AxisLines? = null,
    val axisLinesB: AxisLines? = null,
    // FR-204: 関節角度
    val jointAnglesA: JointAngles? = null,
    val jointAnglesB: JointAngles? = null,
    // FR-205: バウンディングボックス
    val boundingBoxA: BoundingBox? = null,
    val boundingBoxB: BoundingBox? = null
)

package jp.idobata.tennismotioncamera.feature.pose

import jp.idobata.tennismotioncamera.domain.model.AxisLines
import jp.idobata.tennismotioncamera.domain.model.BoundingBox
import jp.idobata.tennismotioncamera.domain.model.JointAngles
import jp.idobata.tennismotioncamera.domain.model.PoseFrame

// 1クリップ分のポーズ表示状態
data class PoseDisplayState(
    val currentPose: PoseFrame? = null,
    val axisLines: AxisLines? = null,
    val jointAngles: JointAngles? = null,
    val boundingBox: BoundingBox? = null,
    val analysisProgress: Float? = null,
    val isAnalyzed: Boolean = false,
    val poseEnabled: Boolean = false,
    val axisEnabled: Boolean = false,
    val angleEnabled: Boolean = false
)

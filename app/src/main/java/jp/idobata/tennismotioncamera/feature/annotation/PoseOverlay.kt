package jp.idobata.tennismotioncamera.feature.annotation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper
import jp.idobata.tennismotioncamera.domain.model.Keypoint
import jp.idobata.tennismotioncamera.domain.model.PoseFrame

private const val MIN_CONFIDENCE = 0.5f
private const val JOINT_RADIUS = 6f
private const val BONE_WIDTH = 4f

private val JOINT_COLOR = Color(0xFF00FF00)
private val BONE_COLOR = Color(0xCC00FF00)

// FR-202: 骨格オーバーレイ描画
@Composable
fun PoseOverlay(
    poseFrame: PoseFrame?,
    modifier: Modifier = Modifier
) {
    if (poseFrame == null) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val keypointMap = poseFrame.keypoints.associateBy { it.type }

        // Draw skeleton connections
        for ((fromType, toType) in PoseDetectorWrapper.SKELETON_CONNECTIONS) {
            val from = keypointMap[fromType] ?: continue
            val to = keypointMap[toType] ?: continue
            if (from.confidence < MIN_CONFIDENCE || to.confidence < MIN_CONFIDENCE) continue

            drawLine(
                color = BONE_COLOR,
                start = Offset(from.x * w, from.y * h),
                end = Offset(to.x * w, to.y * h),
                strokeWidth = BONE_WIDTH,
                cap = StrokeCap.Round
            )
        }

        // Draw joints
        for (kp in poseFrame.keypoints) {
            if (kp.confidence < MIN_CONFIDENCE) continue
            drawCircle(
                color = JOINT_COLOR,
                radius = JOINT_RADIUS,
                center = Offset(kp.x * w, kp.y * h)
            )
        }
    }
}

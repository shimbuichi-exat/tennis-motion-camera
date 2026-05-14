package jp.idobata.tennismotioncamera.feature.annotation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper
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
    isAnalyzed: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (poseFrame != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val keypointMap = poseFrame.keypoints.associateBy { it.type }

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

                for (kp in poseFrame.keypoints) {
                    if (kp.confidence < MIN_CONFIDENCE) continue
                    drawCircle(
                        color = JOINT_COLOR,
                        radius = JOINT_RADIUS,
                        center = Offset(kp.x * w, kp.y * h)
                    )
                }
            }

            // タイムスタンプ表示
            val sec = poseFrame.timestampMs / 1000
            val ms = poseFrame.timestampMs % 1000
            Text(
                text = "%d.%03ds".format(sec, ms),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            )
        } else if (!isAnalyzed) {
            Text(
                text = "解析未実施",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            )
        }
    }
}

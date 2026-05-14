package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.JointAngleEntry
import jp.idobata.tennismotioncamera.domain.model.JointAngles
import jp.idobata.tennismotioncamera.domain.model.Keypoint
import jp.idobata.tennismotioncamera.domain.model.LandmarkType
import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import javax.inject.Inject
import kotlin.math.acos
import kotlin.math.sqrt

// FR-204: 関節角度計算（肘・膝・肩）
class ComputeAngleUseCase @Inject constructor() {

    private val minConfidence = 0.5f

    private data class JointDef(
        val label: String,
        val a: Int,
        val b: Int,
        val c: Int
    )

    private val jointDefs = listOf(
        JointDef("左肘", LandmarkType.LEFT_SHOULDER, LandmarkType.LEFT_ELBOW, LandmarkType.LEFT_WRIST),
        JointDef("右肘", LandmarkType.RIGHT_SHOULDER, LandmarkType.RIGHT_ELBOW, LandmarkType.RIGHT_WRIST),
        JointDef("左膝", LandmarkType.LEFT_HIP, LandmarkType.LEFT_KNEE, LandmarkType.LEFT_ANKLE),
        JointDef("右膝", LandmarkType.RIGHT_HIP, LandmarkType.RIGHT_KNEE, LandmarkType.RIGHT_ANKLE),
        JointDef("左肩", LandmarkType.LEFT_HIP, LandmarkType.LEFT_SHOULDER, LandmarkType.LEFT_ELBOW),
        JointDef("右肩", LandmarkType.RIGHT_HIP, LandmarkType.RIGHT_SHOULDER, LandmarkType.RIGHT_ELBOW),
    )

    operator fun invoke(poseFrame: PoseFrame): JointAngles {
        val kpMap = poseFrame.keypoints.associateBy { it.type }
        val entries = jointDefs.mapNotNull { def ->
            val a = kpMap[def.a]
            val b = kpMap[def.b]
            val c = kpMap[def.c]
            if (a == null || b == null || c == null) return@mapNotNull null
            if (a.confidence < minConfidence || b.confidence < minConfidence || c.confidence < minConfidence) {
                return@mapNotNull null
            }

            val angle = computeAngle(a, b, c)
            JointAngleEntry(
                label = def.label,
                angleDegrees = angle,
                positionX = b.x,
                positionY = b.y
            )
        }
        return JointAngles(entries)
    }

    private fun computeAngle(a: Keypoint, b: Keypoint, c: Keypoint): Float {
        val baX = a.x - b.x
        val baY = a.y - b.y
        val bcX = c.x - b.x
        val bcY = c.y - b.y

        val dot = baX * bcX + baY * bcY
        val magBA = sqrt(baX * baX + baY * baY)
        val magBC = sqrt(bcX * bcX + bcY * bcY)

        if (magBA == 0f || magBC == 0f) return 0f

        val cosAngle = (dot / (magBA * magBC)).coerceIn(-1f, 1f)
        return Math.toDegrees(acos(cosAngle).toDouble()).toFloat()
    }
}

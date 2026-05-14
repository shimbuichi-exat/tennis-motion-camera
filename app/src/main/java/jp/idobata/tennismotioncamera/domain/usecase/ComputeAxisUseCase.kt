package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.AxisLines
import jp.idobata.tennismotioncamera.domain.model.LandmarkType
import jp.idobata.tennismotioncamera.domain.model.LinePair
import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import javax.inject.Inject

// FR-203: 軸線計算（肩ライン・腰ライン・縦軸）
class ComputeAxisUseCase @Inject constructor() {

    private val minConfidence = 0.5f

    operator fun invoke(poseFrame: PoseFrame): AxisLines {
        val kpMap = poseFrame.keypoints.associateBy { it.type }

        val lShoulder = kpMap[LandmarkType.LEFT_SHOULDER]
        val rShoulder = kpMap[LandmarkType.RIGHT_SHOULDER]
        val lHip = kpMap[LandmarkType.LEFT_HIP]
        val rHip = kpMap[LandmarkType.RIGHT_HIP]

        val shoulderLine = if (
            lShoulder != null && rShoulder != null &&
            lShoulder.confidence >= minConfidence && rShoulder.confidence >= minConfidence
        ) {
            LinePair(lShoulder.x, lShoulder.y, rShoulder.x, rShoulder.y)
        } else null

        val hipLine = if (
            lHip != null && rHip != null &&
            lHip.confidence >= minConfidence && rHip.confidence >= minConfidence
        ) {
            LinePair(lHip.x, lHip.y, rHip.x, rHip.y)
        } else null

        val verticalAxis = if (shoulderLine != null && hipLine != null) {
            val shoulderMidX = (lShoulder!!.x + rShoulder!!.x) / 2f
            val shoulderMidY = (lShoulder.y + rShoulder.y) / 2f
            val hipMidX = (lHip!!.x + rHip!!.x) / 2f
            val hipMidY = (lHip.y + rHip.y) / 2f

            val dx = shoulderMidX - hipMidX
            val dy = shoulderMidY - hipMidY
            val extendFactor = 0.3f

            LinePair(
                startX = shoulderMidX + dx * extendFactor,
                startY = shoulderMidY + dy * extendFactor,
                endX = hipMidX - dx * extendFactor,
                endY = hipMidY - dy * extendFactor
            )
        } else null

        return AxisLines(
            shoulderLine = shoulderLine,
            hipLine = hipLine,
            verticalAxis = verticalAxis
        )
    }
}

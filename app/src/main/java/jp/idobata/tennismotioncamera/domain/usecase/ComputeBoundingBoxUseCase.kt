package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.BoundingBox
import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import javax.inject.Inject

// FR-205: キーポイント包絡バウンディングボックス算出
class ComputeBoundingBoxUseCase @Inject constructor() {

    private val minConfidence = 0.3f
    private val padding = 0.05f

    operator fun invoke(poseFrame: PoseFrame): BoundingBox? {
        val validKeypoints = poseFrame.keypoints.filter { it.confidence >= minConfidence }
        if (validKeypoints.isEmpty()) return null

        val minX = (validKeypoints.minOf { it.x } - padding).coerceAtLeast(0f)
        val minY = (validKeypoints.minOf { it.y } - padding).coerceAtLeast(0f)
        val maxX = (validKeypoints.maxOf { it.x } + padding).coerceAtMost(1f)
        val maxY = (validKeypoints.maxOf { it.y } + padding).coerceAtMost(1f)

        return BoundingBox(minX = minX, minY = minY, maxX = maxX, maxY = maxY)
    }
}

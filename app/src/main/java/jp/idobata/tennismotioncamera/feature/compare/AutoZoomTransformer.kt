package jp.idobata.tennismotioncamera.feature.compare

import androidx.compose.ui.graphics.GraphicsLayerScope
import jp.idobata.tennismotioncamera.domain.model.BoundingBox
import jp.idobata.tennismotioncamera.domain.model.LandmarkType
import jp.idobata.tennismotioncamera.domain.model.PoseFrame

// FR-205: 自動ズーム / FR-206: 自動位置合わせ
object AutoZoomTransformer {

    data class TransformParams(
        val scaleX: Float = 1f,
        val scaleY: Float = 1f,
        val translationX: Float = 0f,
        val translationY: Float = 0f
    )

    /**
     * FR-205: 2つのバウンディングボックスから被写体サイズを揃えるスケールを算出。
     * referenceBox を基準に targetBox を拡大/縮小する。
     */
    fun computeZoomParams(
        referenceBox: BoundingBox?,
        targetBox: BoundingBox?,
        viewWidth: Float,
        viewHeight: Float
    ): TransformParams {
        if (referenceBox == null || targetBox == null) return TransformParams()
        if (targetBox.width <= 0f || targetBox.height <= 0f) return TransformParams()

        val scaleX = referenceBox.width / targetBox.width
        val scaleY = referenceBox.height / targetBox.height
        val scale = minOf(scaleX, scaleY).coerceIn(0.5f, 3f)

        val targetCenterX = targetBox.centerX * viewWidth
        val targetCenterY = targetBox.centerY * viewHeight
        val refCenterX = referenceBox.centerX * viewWidth
        val refCenterY = referenceBox.centerY * viewHeight

        val tx = refCenterX - targetCenterX * scale
        val ty = refCenterY - targetCenterY * scale

        return TransformParams(
            scaleX = scale,
            scaleY = scale,
            translationX = tx,
            translationY = ty
        )
    }

    /**
     * FR-206: 腰位置を基準にした自動位置合わせ。
     * referenceFrame の腰中点と targetFrame の腰中点が同じ画面位置に来るよう平行移動。
     */
    fun computeAlignmentOffset(
        referenceFrame: PoseFrame?,
        targetFrame: PoseFrame?,
        viewWidth: Float,
        viewHeight: Float
    ): TransformParams {
        if (referenceFrame == null || targetFrame == null) return TransformParams()

        val refHipCenter = getHipCenter(referenceFrame) ?: return TransformParams()
        val targetHipCenter = getHipCenter(targetFrame) ?: return TransformParams()

        val tx = (refHipCenter.first - targetHipCenter.first) * viewWidth
        val ty = (refHipCenter.second - targetHipCenter.second) * viewHeight

        return TransformParams(translationX = tx, translationY = ty)
    }

    /**
     * ズームと位置合わせを合成
     */
    fun computeCombinedParams(
        referenceBox: BoundingBox?,
        targetBox: BoundingBox?,
        referenceFrame: PoseFrame?,
        targetFrame: PoseFrame?,
        viewWidth: Float,
        viewHeight: Float
    ): TransformParams {
        val zoom = computeZoomParams(referenceBox, targetBox, viewWidth, viewHeight)
        val align = computeAlignmentOffset(referenceFrame, targetFrame, viewWidth, viewHeight)

        return TransformParams(
            scaleX = zoom.scaleX,
            scaleY = zoom.scaleY,
            translationX = zoom.translationX + align.translationX,
            translationY = zoom.translationY + align.translationY
        )
    }

    fun GraphicsLayerScope.applyTransform(params: TransformParams) {
        scaleX = params.scaleX
        scaleY = params.scaleY
        translationX = params.translationX
        translationY = params.translationY
    }

    private fun getHipCenter(frame: PoseFrame): Pair<Float, Float>? {
        val lHip = frame.getKeypoint(LandmarkType.LEFT_HIP)
        val rHip = frame.getKeypoint(LandmarkType.RIGHT_HIP)
        if (lHip == null || rHip == null) return null
        if (lHip.confidence < 0.5f || rHip.confidence < 0.5f) return null
        return Pair((lHip.x + rHip.x) / 2f, (lHip.y + rHip.y) / 2f)
    }
}

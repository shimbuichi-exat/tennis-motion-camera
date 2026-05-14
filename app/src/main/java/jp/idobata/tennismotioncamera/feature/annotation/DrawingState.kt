package jp.idobata.tennismotioncamera.feature.annotation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import jp.idobata.tennismotioncamera.domain.model.NormalizedPoint
import jp.idobata.tennismotioncamera.domain.model.Stroke
import kotlin.math.sqrt

// FR-109: 手描き注釈 — 描画状態管理
class DrawingState {
    val strokes = mutableStateListOf<Stroke>()
    var currentStroke = mutableStateListOf<NormalizedPoint>()
        private set

    var selectedColor by mutableStateOf("#FF0000")
        private set
    var selectedWidth by mutableStateOf(4.0f)
        private set
    var isEraser by mutableStateOf(false)
        private set

    fun setColor(color: String) {
        selectedColor = color
        isEraser = false
    }

    fun setWidth(width: Float) {
        selectedWidth = width
    }

    fun setEraserMode(enabled: Boolean) {
        isEraser = enabled
    }

    fun beginStroke(point: NormalizedPoint) {
        currentStroke.clear()
        currentStroke.add(point)
    }

    fun addPoint(point: NormalizedPoint) {
        currentStroke.add(point)
    }

    fun endStroke() {
        if (currentStroke.isNotEmpty()) {
            if (isEraser) {
                removeIntersectingStrokes()
            } else if (currentStroke.size >= 2) {
                strokes.add(
                    Stroke(
                        color = selectedColor,
                        widthPx = selectedWidth,
                        points = currentStroke.toList()
                    )
                )
            }
        }
        currentStroke.clear()
    }

    /** Erase strokes near a single tap point (no drag required). */
    fun eraseAtPoint(point: NormalizedPoint) {
        if (!isEraser) return
        val toRemove = strokes.filter { stroke ->
            strokeHitsPoint(stroke, point)
        }
        strokes.removeAll(toRemove.toSet())
    }

    fun loadStrokes(existingStrokes: List<Stroke>) {
        strokes.clear()
        strokes.addAll(existingStrokes)
    }

    // FR-111: 注釈クリア
    fun clearAll() {
        strokes.clear()
    }

    fun toStrokeList(): List<Stroke> = strokes.toList()

    private fun removeIntersectingStrokes() {
        if (currentStroke.isEmpty()) return
        val eraserPath = currentStroke.toList()
        val toRemove = strokes.filter { stroke ->
            eraserPath.any { eraserPoint -> strokeHitsPoint(stroke, eraserPoint) }
        }
        strokes.removeAll(toRemove.toSet())
    }

    /**
     * Check if [point] is close enough to any segment of [stroke].
     * Uses point-to-line-segment distance with a generous threshold
     * in normalized coordinate space.
     */
    private fun strokeHitsPoint(stroke: Stroke, point: NormalizedPoint): Boolean {
        if (stroke.points.size < 2) {
            return stroke.points.any { distSq(it, point) < ERASE_THRESHOLD_SQ }
        }
        for (i in 0 until stroke.points.size - 1) {
            val dist = pointToSegmentDistance(point, stroke.points[i], stroke.points[i + 1])
            if (dist < ERASE_THRESHOLD) return true
        }
        return false
    }

    companion object {
        val COLORS = listOf("#FF0000", "#0000FF", "#00FF00", "#FFFF00", "#FFFFFF")

        // ~5% of normalized canvas width — comfortable touch target
        private const val ERASE_THRESHOLD = 0.05f
        private const val ERASE_THRESHOLD_SQ = ERASE_THRESHOLD * ERASE_THRESHOLD

        fun parseColor(hex: String): Color {
            val colorLong = hex.removePrefix("#").toLong(16)
            return Color(0xFF000000 or colorLong)
        }

        private fun distSq(a: NormalizedPoint, b: NormalizedPoint): Float {
            val dx = a.x - b.x
            val dy = a.y - b.y
            return dx * dx + dy * dy
        }

        /** Shortest distance from [p] to the line segment [a]-[b]. */
        private fun pointToSegmentDistance(
            p: NormalizedPoint,
            a: NormalizedPoint,
            b: NormalizedPoint
        ): Float {
            val abx = b.x - a.x
            val aby = b.y - a.y
            val apx = p.x - a.x
            val apy = p.y - a.y
            val abLenSq = abx * abx + aby * aby
            if (abLenSq < 1e-10f) return sqrt(distSq(p, a))
            val t = ((apx * abx + apy * aby) / abLenSq).coerceIn(0f, 1f)
            val projX = a.x + t * abx
            val projY = a.y + t * aby
            val dx = p.x - projX
            val dy = p.y - projY
            return sqrt(dx * dx + dy * dy)
        }
    }
}

package jp.idobata.tennismotioncamera.domain.model

data class Annotation(
    val id: String,
    val clipId: String,
    val timestampMs: Long?,
    val strokes: List<Stroke>,
    val createdAt: Long
)

data class Stroke(
    val color: String,
    val widthPx: Float,
    val points: List<NormalizedPoint>
)

/** Video-relative normalized coordinate (0.0..1.0) */
data class NormalizedPoint(
    val x: Float,
    val y: Float
)

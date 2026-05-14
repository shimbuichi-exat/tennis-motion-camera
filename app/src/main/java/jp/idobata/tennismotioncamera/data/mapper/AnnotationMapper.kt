package jp.idobata.tennismotioncamera.data.mapper

import jp.idobata.tennismotioncamera.data.local.entity.AnnotationEntity
import jp.idobata.tennismotioncamera.domain.model.Annotation
import jp.idobata.tennismotioncamera.domain.model.NormalizedPoint
import jp.idobata.tennismotioncamera.domain.model.Stroke
import org.json.JSONArray
import org.json.JSONObject

fun AnnotationEntity.toDomain(): Annotation = Annotation(
    id = id,
    clipId = clipId,
    timestampMs = timestampMs,
    strokes = parseStrokesJson(strokesJson),
    createdAt = createdAt
)

fun Annotation.toEntity(): AnnotationEntity = AnnotationEntity(
    id = id,
    clipId = clipId,
    timestampMs = timestampMs,
    strokesJson = strokesToJson(strokes),
    createdAt = createdAt
)

private fun parseStrokesJson(json: String): List<Stroke> {
    if (json.isBlank()) return emptyList()
    val array = JSONArray(json)
    return (0 until array.length()).map { i ->
        val obj = array.getJSONObject(i)
        val pointsArray = obj.getJSONArray("points")
        val points = (0 until pointsArray.length()).map { j ->
            val point = pointsArray.getJSONArray(j)
            NormalizedPoint(
                x = point.getDouble(0).toFloat(),
                y = point.getDouble(1).toFloat()
            )
        }
        Stroke(
            color = obj.getString("color"),
            widthPx = obj.getDouble("widthPx").toFloat(),
            points = points
        )
    }
}

private fun strokesToJson(strokes: List<Stroke>): String {
    val array = JSONArray()
    strokes.forEach { stroke ->
        val obj = JSONObject().apply {
            put("color", stroke.color)
            put("widthPx", stroke.widthPx.toDouble())
            val pointsArray = JSONArray()
            stroke.points.forEach { point ->
                pointsArray.put(JSONArray().apply {
                    put(point.x.toDouble())
                    put(point.y.toDouble())
                })
            }
            put("points", pointsArray)
        }
        array.put(obj)
    }
    return array.toString()
}

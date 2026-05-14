package jp.idobata.tennismotioncamera.data.mapper

import jp.idobata.tennismotioncamera.data.local.entity.ClipEntity
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.ShotType
import org.json.JSONArray

fun ClipEntity.toDomain(): Clip = Clip(
    id = id,
    title = title,
    filePath = filePath,
    durationMs = durationMs,
    widthPx = widthPx,
    heightPx = heightPx,
    createdAt = createdAt,
    capturedAt = capturedAt,
    shotType = shotType?.let { runCatching { ShotType.valueOf(it) }.getOrNull() },
    tags = parseTagsJson(tags),
    note = note,
    thumbnailPath = thumbnailPath
)

fun Clip.toEntity(): ClipEntity = ClipEntity(
    id = id,
    title = title,
    filePath = filePath,
    durationMs = durationMs,
    widthPx = widthPx,
    heightPx = heightPx,
    createdAt = createdAt,
    capturedAt = capturedAt,
    shotType = shotType?.name,
    tags = tagsToJson(tags),
    note = note,
    thumbnailPath = thumbnailPath
)

private fun parseTagsJson(json: String): List<String> {
    if (json.isBlank()) return emptyList()
    val array = JSONArray(json)
    return (0 until array.length()).map { array.getString(it) }
}

private fun tagsToJson(tags: List<String>): String = JSONArray(tags).toString()

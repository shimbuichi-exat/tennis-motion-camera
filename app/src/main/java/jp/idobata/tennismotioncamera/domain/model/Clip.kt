package jp.idobata.tennismotioncamera.domain.model

data class Clip(
    val id: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val widthPx: Int,
    val heightPx: Int,
    val createdAt: Long,
    val capturedAt: Long?,
    val shotType: ShotType?,
    val tags: List<String>,
    val note: String?,
    val thumbnailPath: String?
)

enum class ShotType {
    FOREHAND,
    BACKHAND,
    SERVE,
    VOLLEY,
    OTHER
}

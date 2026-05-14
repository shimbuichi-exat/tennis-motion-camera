package jp.idobata.tennismotioncamera.domain.model

data class Memo(
    val id: String,
    val clipId: String,
    val timestampMs: Long,
    val text: String,
    val createdAt: Long
)

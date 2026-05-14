package jp.idobata.tennismotioncamera.domain.model

data class ComparisonSession(
    val id: String,
    val clipAId: String,
    val clipBId: String,
    val offsetMs: Long,
    val createdAt: Long,
    val title: String?
)

package jp.idobata.tennismotioncamera.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clips")
data class ClipEntity(
    @PrimaryKey val id: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val widthPx: Int,
    val heightPx: Int,
    val createdAt: Long,
    val capturedAt: Long?,
    val shotType: String?,
    val tags: String,
    val note: String?,
    val thumbnailPath: String?
)

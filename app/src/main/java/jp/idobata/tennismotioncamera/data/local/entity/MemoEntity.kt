package jp.idobata.tennismotioncamera.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "memos",
    foreignKeys = [ForeignKey(
        entity = ClipEntity::class,
        parentColumns = ["id"],
        childColumns = ["clipId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("clipId")]
)
data class MemoEntity(
    @PrimaryKey val id: String,
    val clipId: String,
    val timestampMs: Long,
    val text: String,
    val createdAt: Long
)

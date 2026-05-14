package jp.idobata.tennismotioncamera.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// FR-207: ポーズ検出結果キャッシュ用エンティティ
@Entity(
    tableName = "pose_frames",
    indices = [Index(value = ["clipId", "timestampMs"], unique = true)]
)
data class PoseFrameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clipId: String,
    val timestampMs: Long,
    val keypointsJson: String
)

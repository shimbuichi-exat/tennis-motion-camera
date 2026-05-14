package jp.idobata.tennismotioncamera.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comparison_sessions")
data class ComparisonSessionEntity(
    @PrimaryKey val id: String,
    val clipAId: String,
    val clipBId: String,
    val offsetMs: Long,
    val createdAt: Long,
    val title: String?
)

package jp.idobata.tennismotioncamera.data.mapper

import jp.idobata.tennismotioncamera.data.local.entity.ComparisonSessionEntity
import jp.idobata.tennismotioncamera.domain.model.ComparisonSession

fun ComparisonSessionEntity.toDomain(): ComparisonSession = ComparisonSession(
    id = id,
    clipAId = clipAId,
    clipBId = clipBId,
    offsetMs = offsetMs,
    createdAt = createdAt,
    title = title
)

fun ComparisonSession.toEntity(): ComparisonSessionEntity = ComparisonSessionEntity(
    id = id,
    clipAId = clipAId,
    clipBId = clipBId,
    offsetMs = offsetMs,
    createdAt = createdAt,
    title = title
)

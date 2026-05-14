package jp.idobata.tennismotioncamera.data.mapper

import jp.idobata.tennismotioncamera.data.local.entity.MemoEntity
import jp.idobata.tennismotioncamera.domain.model.Memo

fun MemoEntity.toDomain(): Memo = Memo(
    id = id,
    clipId = clipId,
    timestampMs = timestampMs,
    text = text,
    createdAt = createdAt
)

fun Memo.toEntity(): MemoEntity = MemoEntity(
    id = id,
    clipId = clipId,
    timestampMs = timestampMs,
    text = text,
    createdAt = createdAt
)

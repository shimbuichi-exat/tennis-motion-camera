package jp.idobata.tennismotioncamera.domain.repository

import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import kotlinx.coroutines.flow.Flow

// FR-207: ポーズ検出結果キャッシュ リポジトリ
interface PoseRepository {
    suspend fun getByClipId(clipId: String): List<PoseFrame>
    fun observeByClipId(clipId: String): Flow<List<PoseFrame>>
    suspend fun getByClipAndTimestamp(clipId: String, timestampMs: Long): PoseFrame?
    suspend fun getNearestFrame(clipId: String, timestampMs: Long): PoseFrame?
    suspend fun save(frames: List<PoseFrame>)
    suspend fun getCachedFrameCount(clipId: String): Int
    suspend fun deleteByClipId(clipId: String)
}

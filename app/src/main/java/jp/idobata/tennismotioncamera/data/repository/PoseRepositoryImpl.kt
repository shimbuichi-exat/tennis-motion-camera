package jp.idobata.tennismotioncamera.data.repository

import jp.idobata.tennismotioncamera.core.di.IoDispatcher
import jp.idobata.tennismotioncamera.data.local.dao.PoseFrameDao
import jp.idobata.tennismotioncamera.data.mapper.PoseFrameMapper
import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import jp.idobata.tennismotioncamera.domain.repository.PoseRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

// FR-207: ポーズ検出結果キャッシュ リポジトリ実装
class PoseRepositoryImpl @Inject constructor(
    private val poseFrameDao: PoseFrameDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : PoseRepository {

    override suspend fun getByClipId(clipId: String): List<PoseFrame> =
        withContext(ioDispatcher) {
            poseFrameDao.getByClipId(clipId).map(PoseFrameMapper::toDomain)
        }

    override fun observeByClipId(clipId: String): Flow<List<PoseFrame>> =
        poseFrameDao.observeByClipId(clipId).map { entities ->
            entities.map(PoseFrameMapper::toDomain)
        }

    override suspend fun getByClipAndTimestamp(clipId: String, timestampMs: Long): PoseFrame? =
        withContext(ioDispatcher) {
            poseFrameDao.getByClipAndTimestamp(clipId, timestampMs)?.let(PoseFrameMapper::toDomain)
        }

    override suspend fun getNearestFrame(clipId: String, timestampMs: Long): PoseFrame? =
        withContext(ioDispatcher) {
            poseFrameDao.getNearestFrame(clipId, timestampMs)?.let(PoseFrameMapper::toDomain)
        }

    override suspend fun save(frames: List<PoseFrame>) = withContext(ioDispatcher) {
        val entities = frames.map(PoseFrameMapper::toEntity)
        poseFrameDao.insertAll(entities)
    }

    override suspend fun getCachedFrameCount(clipId: String): Int =
        withContext(ioDispatcher) {
            poseFrameDao.getFrameCount(clipId)
        }

    override suspend fun deleteByClipId(clipId: String) = withContext(ioDispatcher) {
        poseFrameDao.deleteByClipId(clipId)
    }
}

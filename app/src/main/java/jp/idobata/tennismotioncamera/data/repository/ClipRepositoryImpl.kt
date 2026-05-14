package jp.idobata.tennismotioncamera.data.repository

import jp.idobata.tennismotioncamera.core.di.IoDispatcher
import jp.idobata.tennismotioncamera.data.local.dao.ClipDao
import jp.idobata.tennismotioncamera.data.mapper.toDomain
import jp.idobata.tennismotioncamera.data.mapper.toEntity
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ClipRepositoryImpl @Inject constructor(
    private val clipDao: ClipDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ClipRepository {

    override fun observeAll(): Flow<List<Clip>> =
        clipDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeById(clipId: String): Flow<Clip?> =
        clipDao.observeById(clipId).map { it?.toDomain() }

    override fun observeByShotType(shotType: String): Flow<List<Clip>> =
        clipDao.observeByShotType(shotType).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(clipId: String): Clip? = withContext(ioDispatcher) {
        clipDao.getById(clipId)?.toDomain()
    }

    override suspend fun insert(clip: Clip) = withContext(ioDispatcher) {
        clipDao.insert(clip.toEntity())
    }

    override suspend fun update(clip: Clip) = withContext(ioDispatcher) {
        clipDao.update(clip.toEntity())
    }

    override suspend fun deleteById(clipId: String) = withContext(ioDispatcher) {
        clipDao.deleteById(clipId)
    }
}

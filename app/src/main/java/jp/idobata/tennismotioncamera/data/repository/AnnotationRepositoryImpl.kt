package jp.idobata.tennismotioncamera.data.repository

import jp.idobata.tennismotioncamera.core.di.IoDispatcher
import jp.idobata.tennismotioncamera.data.local.dao.AnnotationDao
import jp.idobata.tennismotioncamera.data.mapper.toDomain
import jp.idobata.tennismotioncamera.data.mapper.toEntity
import jp.idobata.tennismotioncamera.domain.model.Annotation
import jp.idobata.tennismotioncamera.domain.repository.AnnotationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AnnotationRepositoryImpl @Inject constructor(
    private val annotationDao: AnnotationDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AnnotationRepository {

    override fun observeByClipId(clipId: String): Flow<List<Annotation>> =
        annotationDao.observeByClipId(clipId).map { entities -> entities.map { it.toDomain() } }

    override fun observeByClipAndTimestamp(
        clipId: String,
        timestampMs: Long
    ): Flow<List<Annotation>> =
        annotationDao.observeByClipAndTimestamp(clipId, timestampMs)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(annotationId: String): Annotation? =
        withContext(ioDispatcher) {
            annotationDao.getById(annotationId)?.toDomain()
        }

    override suspend fun insert(annotation: Annotation) = withContext(ioDispatcher) {
        annotationDao.insert(annotation.toEntity())
    }

    override suspend fun deleteById(annotationId: String) = withContext(ioDispatcher) {
        annotationDao.deleteById(annotationId)
    }

    override suspend fun deleteByClipId(clipId: String) = withContext(ioDispatcher) {
        annotationDao.deleteByClipId(clipId)
    }
}

package jp.idobata.tennismotioncamera.domain.repository

import jp.idobata.tennismotioncamera.domain.model.Annotation
import kotlinx.coroutines.flow.Flow

interface AnnotationRepository {
    fun observeByClipId(clipId: String): Flow<List<Annotation>>
    fun observeByClipAndTimestamp(clipId: String, timestampMs: Long): Flow<List<Annotation>>
    suspend fun getById(annotationId: String): Annotation?
    suspend fun insert(annotation: Annotation)
    suspend fun deleteById(annotationId: String)
    suspend fun deleteByClipId(clipId: String)
}

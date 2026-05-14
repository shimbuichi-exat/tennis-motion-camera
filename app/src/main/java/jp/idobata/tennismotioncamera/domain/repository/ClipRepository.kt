package jp.idobata.tennismotioncamera.domain.repository

import jp.idobata.tennismotioncamera.domain.model.Clip
import kotlinx.coroutines.flow.Flow

interface ClipRepository {
    fun observeAll(): Flow<List<Clip>>
    fun observeById(clipId: String): Flow<Clip?>
    fun observeByShotType(shotType: String): Flow<List<Clip>>
    suspend fun getById(clipId: String): Clip?
    suspend fun insert(clip: Clip)
    suspend fun update(clip: Clip)
    suspend fun deleteById(clipId: String)
}

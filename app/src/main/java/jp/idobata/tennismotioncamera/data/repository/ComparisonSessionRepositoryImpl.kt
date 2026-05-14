package jp.idobata.tennismotioncamera.data.repository

import jp.idobata.tennismotioncamera.data.local.dao.ComparisonSessionDao
import jp.idobata.tennismotioncamera.data.mapper.toDomain
import jp.idobata.tennismotioncamera.data.mapper.toEntity
import jp.idobata.tennismotioncamera.domain.model.ComparisonSession
import jp.idobata.tennismotioncamera.domain.repository.ComparisonSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// FR-115: 比較セッション保存/復元
class ComparisonSessionRepositoryImpl @Inject constructor(
    private val dao: ComparisonSessionDao
) : ComparisonSessionRepository {

    override fun observeAll(): Flow<List<ComparisonSession>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(sessionId: String): ComparisonSession? =
        dao.getById(sessionId)?.toDomain()

    override suspend fun getByClipPair(clipAId: String, clipBId: String): ComparisonSession? =
        dao.getByClipPair(clipAId, clipBId)?.toDomain()

    override suspend fun save(session: ComparisonSession) =
        dao.insert(session.toEntity())

    override suspend fun deleteById(sessionId: String) =
        dao.deleteById(sessionId)
}

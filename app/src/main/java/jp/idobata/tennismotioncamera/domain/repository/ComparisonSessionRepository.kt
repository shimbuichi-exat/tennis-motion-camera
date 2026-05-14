package jp.idobata.tennismotioncamera.domain.repository

import jp.idobata.tennismotioncamera.domain.model.ComparisonSession
import kotlinx.coroutines.flow.Flow

// FR-115: 比較セッション保存/復元
interface ComparisonSessionRepository {
    fun observeAll(): Flow<List<ComparisonSession>>
    suspend fun getById(sessionId: String): ComparisonSession?
    suspend fun getByClipPair(clipAId: String, clipBId: String): ComparisonSession?
    suspend fun save(session: ComparisonSession)
    suspend fun deleteById(sessionId: String)
}

package jp.idobata.tennismotioncamera.domain.repository

import jp.idobata.tennismotioncamera.domain.model.Memo
import kotlinx.coroutines.flow.Flow

interface MemoRepository {
    fun observeByClipId(clipId: String): Flow<List<Memo>>
    suspend fun getById(memoId: String): Memo?
    suspend fun insert(memo: Memo)
    suspend fun update(memo: Memo)
    suspend fun deleteById(memoId: String)
}

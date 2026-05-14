package jp.idobata.tennismotioncamera.data.repository

import jp.idobata.tennismotioncamera.core.di.IoDispatcher
import jp.idobata.tennismotioncamera.data.local.dao.MemoDao
import jp.idobata.tennismotioncamera.data.mapper.toDomain
import jp.idobata.tennismotioncamera.data.mapper.toEntity
import jp.idobata.tennismotioncamera.domain.model.Memo
import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MemoRepositoryImpl @Inject constructor(
    private val memoDao: MemoDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MemoRepository {

    override fun observeByClipId(clipId: String): Flow<List<Memo>> =
        memoDao.observeByClipId(clipId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(memoId: String): Memo? = withContext(ioDispatcher) {
        memoDao.getById(memoId)?.toDomain()
    }

    override suspend fun insert(memo: Memo) = withContext(ioDispatcher) {
        memoDao.insert(memo.toEntity())
    }

    override suspend fun update(memo: Memo) = withContext(ioDispatcher) {
        memoDao.update(memo.toEntity())
    }

    override suspend fun deleteById(memoId: String) = withContext(ioDispatcher) {
        memoDao.deleteById(memoId)
    }
}

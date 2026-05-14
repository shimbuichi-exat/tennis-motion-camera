package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import timber.log.Timber
import javax.inject.Inject

// FR-112: メモ削除
class DeleteMemoUseCase @Inject constructor(
    private val memoRepository: MemoRepository
) {
    suspend operator fun invoke(memoId: String): Result<Unit> {
        return try {
            memoRepository.deleteById(memoId)
            Timber.d("Memo deleted: $memoId")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to delete memo: $memoId")
            Result.failure(e)
        }
    }
}

package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.Memo
import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

// FR-112: タイムスタンプメモ
class SaveMemoUseCase @Inject constructor(
    private val memoRepository: MemoRepository
) {
    suspend operator fun invoke(
        clipId: String,
        text: String,
        timestampMs: Long
    ): Result<Memo> {
        return try {
            val memo = Memo(
                id = UUID.randomUUID().toString(),
                clipId = clipId,
                timestampMs = timestampMs,
                text = text,
                createdAt = System.currentTimeMillis()
            )
            memoRepository.insert(memo)
            Timber.d("Memo saved: ${memo.id} at ${timestampMs}ms")
            Result.success(memo)
        } catch (e: Exception) {
            Timber.e(e, "Failed to save memo")
            Result.failure(e)
        }
    }
}

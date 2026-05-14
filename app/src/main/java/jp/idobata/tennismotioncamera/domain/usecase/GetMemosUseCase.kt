package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.Memo
import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// FR-112: メモ取得
class GetMemosUseCase @Inject constructor(
    private val memoRepository: MemoRepository
) {
    operator fun invoke(clipId: String): Flow<List<Memo>> =
        memoRepository.observeByClipId(clipId)
}

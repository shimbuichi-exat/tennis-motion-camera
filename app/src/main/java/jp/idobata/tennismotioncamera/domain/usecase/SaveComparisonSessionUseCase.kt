package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.ComparisonSession
import jp.idobata.tennismotioncamera.domain.repository.ComparisonSessionRepository
import java.util.UUID
import javax.inject.Inject

// FR-115: 比較セッション保存
class SaveComparisonSessionUseCase @Inject constructor(
    private val repository: ComparisonSessionRepository
) {
    suspend operator fun invoke(
        clipAId: String,
        clipBId: String,
        offsetMs: Long,
        title: String? = null
    ) {
        val existing = repository.getByClipPair(clipAId, clipBId)
        val session = ComparisonSession(
            id = existing?.id ?: UUID.randomUUID().toString(),
            clipAId = clipAId,
            clipBId = clipBId,
            offsetMs = offsetMs,
            createdAt = System.currentTimeMillis(),
            title = title ?: existing?.title
        )
        repository.save(session)
    }
}

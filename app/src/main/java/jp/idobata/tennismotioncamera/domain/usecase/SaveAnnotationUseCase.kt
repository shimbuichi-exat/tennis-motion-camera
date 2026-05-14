package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.Annotation
import jp.idobata.tennismotioncamera.domain.model.Stroke
import jp.idobata.tennismotioncamera.domain.repository.AnnotationRepository
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

// FR-110: 注釈の保存
class SaveAnnotationUseCase @Inject constructor(
    private val annotationRepository: AnnotationRepository
) {
    suspend operator fun invoke(
        clipId: String,
        timestampMs: Long?,
        strokes: List<Stroke>
    ): Result<Annotation> {
        return try {
            val annotation = Annotation(
                id = UUID.randomUUID().toString(),
                clipId = clipId,
                timestampMs = timestampMs,
                strokes = strokes,
                createdAt = System.currentTimeMillis()
            )
            annotationRepository.insert(annotation)
            Timber.d("Annotation saved: ${annotation.id}")
            Result.success(annotation)
        } catch (e: Exception) {
            Timber.e(e, "Failed to save annotation")
            Result.failure(e)
        }
    }
}

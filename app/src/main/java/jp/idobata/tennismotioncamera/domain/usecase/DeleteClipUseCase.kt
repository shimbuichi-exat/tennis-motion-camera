package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.data.file.ClipFileStore
import jp.idobata.tennismotioncamera.data.file.ThumbnailGenerator
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import timber.log.Timber
import javax.inject.Inject

// FR-113: 動画削除 — DB + ファイル + サムネイル削除
class DeleteClipUseCase @Inject constructor(
    private val clipRepository: ClipRepository,
    private val clipFileStore: ClipFileStore,
    private val thumbnailGenerator: ThumbnailGenerator
) {
    suspend operator fun invoke(clipId: String): Result<Unit> {
        return try {
            val clip = clipRepository.getById(clipId)
            if (clip != null) {
                clipFileStore.delete(clip.filePath)
                clip.thumbnailPath?.let { thumbnailGenerator.deleteThumbnail(it) }
            }
            // CASCADE handles memo/annotation deletion
            clipRepository.deleteById(clipId)
            Timber.d("Clip deleted: $clipId")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to delete clip: $clipId")
            Result.failure(e)
        }
    }
}

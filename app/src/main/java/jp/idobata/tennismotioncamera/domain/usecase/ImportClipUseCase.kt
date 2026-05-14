package jp.idobata.tennismotioncamera.domain.usecase

import android.net.Uri
import jp.idobata.tennismotioncamera.data.file.ClipFileStore
import jp.idobata.tennismotioncamera.data.file.ThumbnailGenerator
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

// FR-101: 動画インポート — URI→ファイルコピー→サムネイル生成→DB保存
class ImportClipUseCase @Inject constructor(
    private val clipFileStore: ClipFileStore,
    private val thumbnailGenerator: ThumbnailGenerator,
    private val clipRepository: ClipRepository
) {
    suspend operator fun invoke(uri: Uri, title: String = ""): Result<Clip> {
        var copiedFilePath: String? = null
        var thumbnailPath: String? = null

        return try {
            val copiedFile = clipFileStore.copyToAppStorage(uri)
            copiedFilePath = copiedFile.absolutePath

            val metadata = thumbnailGenerator.extractMetadata(copiedFile.absolutePath)
            thumbnailPath = thumbnailGenerator.generate(copiedFile.absolutePath)

            val clip = Clip(
                id = UUID.randomUUID().toString(),
                title = title.ifBlank { copiedFile.nameWithoutExtension },
                filePath = copiedFile.absolutePath,
                durationMs = metadata.durationMs,
                widthPx = metadata.widthPx,
                heightPx = metadata.heightPx,
                createdAt = System.currentTimeMillis(),
                capturedAt = metadata.capturedAt,
                shotType = null,
                tags = emptyList(),
                note = null,
                thumbnailPath = thumbnailPath
            )

            clipRepository.insert(clip)
            Timber.d("Clip imported: ${clip.id}")
            Result.success(clip)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import clip")
            copiedFilePath?.let { clipFileStore.delete(it) }
            thumbnailPath?.let { thumbnailGenerator.deleteThumbnail(it) }
            Result.failure(e)
        }
    }
}

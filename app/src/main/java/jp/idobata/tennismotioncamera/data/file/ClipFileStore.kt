package jp.idobata.tennismotioncamera.data.file

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import jp.idobata.tennismotioncamera.core.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// FR-101: 動画インポート — アプリ内ストレージへのファイルコピー
@Singleton
class ClipFileStore @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val clipsDir: File
        get() = File(context.filesDir, "clips").also { it.mkdirs() }

    suspend fun copyToAppStorage(sourceUri: Uri): File = withContext(ioDispatcher) {
        val fileName = "${UUID.randomUUID()}.mp4"
        val destFile = File(clipsDir, fileName)

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output, bufferSize = 8192)
            }
        } ?: throw IllegalArgumentException("Cannot open input stream for URI: $sourceUri")

        Timber.d("Clip copied to ${destFile.absolutePath}")
        destFile
    }

    suspend fun delete(filePath: String): Boolean = withContext(ioDispatcher) {
        val file = File(filePath)
        val deleted = file.delete()
        Timber.d("Clip file deleted: $filePath -> $deleted")
        deleted
    }
}

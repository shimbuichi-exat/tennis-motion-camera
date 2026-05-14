package jp.idobata.tennismotioncamera.feature.compare

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import timber.log.Timber

// FR-107: 2動画並列比較 — デュアルプレーヤーコントローラー
@OptIn(UnstableApi::class)
class DualPlayerController(context: Context) {

    val playerA: ExoPlayer = ExoPlayer.Builder(context)
        .setSeekParameters(SeekParameters.EXACT)
        .build()

    val playerB: ExoPlayer = ExoPlayer.Builder(context)
        .setSeekParameters(SeekParameters.EXACT)
        .build()

    var syncEnabled: Boolean = true
    var offsetMsB: Long = 0L

    fun setFastSeekMode(fast: Boolean) {
        val params = if (fast) SeekParameters.CLOSEST_SYNC else SeekParameters.EXACT
        playerA.setSeekParameters(params)
        playerB.setSeekParameters(params)
    }

    fun setMediaA(filePath: String) {
        playerA.setMediaItem(MediaItem.fromUri(filePath))
        playerA.prepare()
    }

    fun setMediaB(filePath: String) {
        playerB.setMediaItem(MediaItem.fromUri(filePath))
        playerB.prepare()
    }

    // FR-108: 同期再生
    fun playBoth() {
        playerA.play()
        if (syncEnabled) {
            playerB.play()
        }
    }

    fun pauseBoth() {
        playerA.pause()
        playerB.pause()
    }

    fun seekBoth(timestampMs: Long) {
        playerA.seekTo(timestampMs)
        if (syncEnabled) {
            playerB.seekTo((timestampMs + offsetMsB).coerceAtLeast(0))
        }
    }

    fun seekA(timestampMs: Long) {
        playerA.seekTo(timestampMs)
    }

    fun seekB(timestampMs: Long) {
        playerB.seekTo(timestampMs)
    }

    // FR-105: 再生速度切替
    fun setSpeed(speed: Float) {
        playerA.playbackParameters = PlaybackParameters(speed)
        playerB.playbackParameters = PlaybackParameters(speed)
    }

    // FR-106: フレーム送り
    fun stepFrame(delta: Int) {
        val frameMs = 33L * delta
        val posA = playerA.currentPosition + frameMs
        playerA.seekTo(posA.coerceAtLeast(0))

        if (syncEnabled) {
            val posB = playerB.currentPosition + frameMs
            playerB.seekTo(posB.coerceAtLeast(0))
        }
    }

    fun toggleSync(): Boolean {
        syncEnabled = !syncEnabled
        if (syncEnabled) {
            playerB.seekTo((playerA.currentPosition + offsetMsB).coerceAtLeast(0))
            if (playerA.isPlaying) playerB.play() else playerB.pause()
        }
        Timber.d("Sync toggled: $syncEnabled")
        return syncEnabled
    }

    fun release() {
        playerA.release()
        playerB.release()
        Timber.d("DualPlayerController released")
    }
}

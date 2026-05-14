package jp.idobata.tennismotioncamera.feature.detail

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters

// FR-104: 単一動画再生 — ExoPlayer初期化ラッパー
@OptIn(UnstableApi::class)
fun createPlayer(context: Context, filePath: String): ExoPlayer {
    return ExoPlayer.Builder(context)
        .setSeekParameters(SeekParameters.EXACT)
        .build().apply {
            setMediaItem(MediaItem.fromUri(filePath))
            prepare()
        }
}

@OptIn(UnstableApi::class)
@Composable
fun rememberPlayerWithLifecycle(filePath: String): ExoPlayer {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val player = remember(filePath) {
        createPlayer(context, filePath)
    }

    DisposableEffect(player, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player.pause()
                Lifecycle.Event.ON_RESUME -> {}
                Lifecycle.Event.ON_DESTROY -> player.release()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.release()
        }
    }

    return player
}

// FR-106: フレーム送り
@OptIn(UnstableApi::class)
fun Player.stepForward() {
    val currentPos = currentPosition
    val duration = duration
    if (duration <= 0) return
    val frameStep = 33L // ~30fps
    seekTo((currentPos + frameStep).coerceAtMost(duration))
}

@OptIn(UnstableApi::class)
fun Player.stepBackward() {
    val currentPos = currentPosition
    val frameStep = 33L // ~30fps
    seekTo((currentPos - frameStep).coerceAtLeast(0))
}

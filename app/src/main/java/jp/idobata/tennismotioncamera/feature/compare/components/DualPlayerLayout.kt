package jp.idobata.tennismotioncamera.feature.compare.components

import android.content.res.Configuration
import android.graphics.Bitmap
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import jp.idobata.tennismotioncamera.feature.compare.AutoZoomTransformer

// FR-107: 2動画並列比較 — 縦/横スプリットレイアウト
@Composable
fun DualPlayerLayout(
    playerA: Player?,
    playerB: Player?,
    scrubBitmapA: Bitmap?,
    scrubBitmapB: Bitmap?,
    overlayA: @Composable () -> Unit = {},
    overlayB: @Composable () -> Unit = {},
    transformB: AutoZoomTransformer.TransformParams = AutoZoomTransformer.TransformParams(),
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(modifier = modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                PlayerPanel(player = playerA, scrubBitmap = scrubBitmapA, modifier = Modifier.fillMaxSize())
                overlayA()
            }
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                PlayerPanel(
                    player = playerB,
                    scrubBitmap = scrubBitmapB,
                    modifier = Modifier.fillMaxSize(),
                    transform = transformB
                )
                overlayB()
            }
        }
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PlayerPanel(player = playerA, scrubBitmap = scrubBitmapA, modifier = Modifier.fillMaxSize())
                overlayA()
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PlayerPanel(
                    player = playerB,
                    scrubBitmap = scrubBitmapB,
                    modifier = Modifier.fillMaxSize(),
                    transform = transformB
                )
                overlayB()
            }
        }
    }
}

@Composable
private fun PlayerPanel(
    player: Player?,
    scrubBitmap: Bitmap?,
    modifier: Modifier = Modifier,
    transform: AutoZoomTransformer.TransformParams = AutoZoomTransformer.TransformParams()
) {
    val isPreview = LocalInspectionMode.current
    val hasTransform = transform.scaleX != 1f || transform.scaleY != 1f ||
        transform.translationX != 0f || transform.translationY != 0f

    val transformModifier = if (hasTransform) {
        Modifier.graphicsLayer {
            with(AutoZoomTransformer) { applyTransform(transform) }
        }
    } else {
        Modifier
    }

    Box(modifier = modifier) {
        if (isPreview || player == null) {
            Box(modifier = Modifier.fillMaxSize())
        } else {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = false
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view -> view.player = player },
                modifier = Modifier.fillMaxSize().then(transformModifier)
            )
        }

        if (scrubBitmap != null) {
            Image(
                bitmap = scrubBitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .then(transformModifier)
                    .background(Color.Black),
                contentScale = ContentScale.Fit
            )
        }
    }
}

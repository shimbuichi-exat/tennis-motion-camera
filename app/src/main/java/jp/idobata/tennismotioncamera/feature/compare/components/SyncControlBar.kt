package jp.idobata.tennismotioncamera.feature.compare.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import jp.idobata.tennismotioncamera.R

// FR-108: 同期コントロールバー
@Composable
fun SyncControlBar(
    isPlaying: Boolean,
    syncEnabled: Boolean,
    playbackSpeed: Float,
    positionA: Float,
    positionB: Float,
    durationA: Long,
    durationB: Long,
    offsetMs: Long,
    onPlayPause: () -> Unit,
    onSeekStart: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekEnd: (Float) -> Unit,
    onSeekA: (Float) -> Unit,
    onSeekAEnd: (Float) -> Unit,
    onSeekB: (Float) -> Unit,
    onSeekBEnd: (Float) -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onAlignHere: () -> Unit,
    onResetOffset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        if (syncEnabled) {
            // FR-108: 同期モード — 統合シークバー（ドラッグ中は映像追従）
            var isDraggingSync by remember { mutableStateOf(false) }
            var dragSyncPos by remember { mutableFloatStateOf(0f) }

            Slider(
                value = if (isDraggingSync) dragSyncPos else positionA,
                onValueChange = { value ->
                    if (!isDraggingSync) {
                        isDraggingSync = true
                        onSeekStart()
                    }
                    dragSyncPos = value
                    onSeek(value)
                },
                onValueChangeFinished = {
                    onSeekEnd(dragSyncPos)
                    isDraggingSync = false
                },
                modifier = Modifier.fillMaxWidth()
            )

            // FR-117: オフセット表示
            if (offsetMs != 0L) {
                Text(
                    text = stringResource(R.string.compare_offset_label, formatOffsetMs(offsetMs)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        // FR-116: 同期OFFモード — A/B個別シークバー
        AnimatedVisibility(
            visible = !syncEnabled,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column {
                // クリップA シークバー（ドラッグ中は映像追従）
                var isDraggingA by remember { mutableStateOf(false) }
                var dragAPos by remember { mutableFloatStateOf(0f) }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "A",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(20.dp)
                    )
                    Slider(
                        value = if (isDraggingA) dragAPos else positionA,
                        onValueChange = { value ->
                            if (!isDraggingA) {
                                isDraggingA = true
                                onSeekStart()
                            }
                            dragAPos = value
                            onSeekA(value)
                        },
                        onValueChangeFinished = {
                            onSeekAEnd(dragAPos)
                            isDraggingA = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = formatMs(
                            ((if (isDraggingA) dragAPos else positionA) * durationA).toLong()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(52.dp),
                        textAlign = TextAlign.End
                    )
                }

                // クリップB シークバー（ドラッグ中は映像追従）
                var isDraggingB by remember { mutableStateOf(false) }
                var dragBPos by remember { mutableFloatStateOf(0f) }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "B",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.width(20.dp)
                    )
                    Slider(
                        value = if (isDraggingB) dragBPos else positionB,
                        onValueChange = { value ->
                            if (!isDraggingB) {
                                isDraggingB = true
                                onSeekStart()
                            }
                            dragBPos = value
                            onSeekB(value)
                        },
                        onValueChangeFinished = {
                            onSeekBEnd(dragBPos)
                            isDraggingB = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.tertiary,
                            activeTrackColor = MaterialTheme.colorScheme.tertiary
                        )
                    )
                    Text(
                        text = formatMs(
                            ((if (isDraggingB) dragBPos else positionB) * durationB).toLong()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(52.dp),
                        textAlign = TextAlign.End
                    )
                }

                // FR-117: 「ここで揃える」ボタン
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onAlignHere,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text(stringResource(R.string.compare_align_here))
                    }

                    if (offsetMs != 0L) {
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = onResetOffset) {
                            Text(stringResource(R.string.compare_reset_offset))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onStepBackward) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = stringResource(R.string.detail_frame_prev))
                }

                IconButton(onClick = onPlayPause) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                }

                IconButton(onClick = onStepForward) {
                    Icon(Icons.Default.SkipNext, contentDescription = stringResource(R.string.detail_frame_next))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(0.25f, 0.5f, 1.0f).forEach { speed ->
                    FilterChip(
                        selected = playbackSpeed == speed,
                        onClick = { onSpeedChanged(speed) },
                        label = { Text("${speed}x", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}

private fun formatOffsetMs(ms: Long): String {
    val sign = if (ms >= 0) "+" else ""
    val absSec = kotlin.math.abs(ms).toFloat() / 1000f
    return "$sign%.1fs".format(absSec)
}

package jp.idobata.tennismotioncamera.feature.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// FR-105: 再生速度可変 — 0.1x / 0.25x / 0.5x / 1.0x
private val SPEED_OPTIONS = listOf(0.1f, 0.25f, 0.5f, 1.0f)

@Composable
fun SpeedSelector(
    currentSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SPEED_OPTIONS.forEach { speed ->
            FilterChip(
                selected = currentSpeed == speed,
                onClick = { onSpeedSelected(speed) },
                label = { Text("${speed}x") }
            )
        }
    }
}

package jp.idobata.tennismotioncamera.feature.compare.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import jp.idobata.tennismotioncamera.R
import jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper

// FR-207 / NFR-02: ポーズ設定ダイアログ
@Composable
fun PoseSettingsDialog(
    currentMode: PoseDetectorWrapper.DetectionMode,
    currentIntervalMs: Long,
    poseEnabled: Boolean,
    axisEnabled: Boolean,
    angleEnabled: Boolean,
    autoZoomEnabled: Boolean? = null,
    onModeChanged: (PoseDetectorWrapper.DetectionMode) -> Unit,
    onIntervalChanged: (Long) -> Unit,
    onTogglePose: (Boolean) -> Unit,
    onToggleAxis: (Boolean) -> Unit,
    onToggleAngle: (Boolean) -> Unit,
    onToggleAutoZoom: ((Boolean) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(currentMode) }
    var selectedInterval by remember { mutableLongStateOf(currentIntervalMs) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pose_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Display toggles
                Text(
                    text = "表示設定",
                    style = MaterialTheme.typography.titleSmall
                )
                ToggleRow(
                    label = stringResource(R.string.pose_toggle),
                    checked = poseEnabled,
                    onCheckedChange = onTogglePose
                )
                ToggleRow(
                    label = stringResource(R.string.pose_axis_toggle),
                    checked = axisEnabled,
                    onCheckedChange = onToggleAxis
                )
                ToggleRow(
                    label = stringResource(R.string.pose_angle_toggle),
                    checked = angleEnabled,
                    onCheckedChange = onToggleAngle
                )
                if (autoZoomEnabled != null && onToggleAutoZoom != null) {
                    ToggleRow(
                        label = stringResource(R.string.pose_auto_zoom_toggle),
                        checked = autoZoomEnabled,
                        onCheckedChange = onToggleAutoZoom
                    )
                }

                // Detection mode
                Text(
                    text = "検出モード",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
                RadioRow(
                    label = stringResource(R.string.pose_mode_fast),
                    selected = selectedMode == PoseDetectorWrapper.DetectionMode.FAST,
                    onClick = { selectedMode = PoseDetectorWrapper.DetectionMode.FAST }
                )
                RadioRow(
                    label = stringResource(R.string.pose_mode_accurate),
                    selected = selectedMode == PoseDetectorWrapper.DetectionMode.ACCURATE,
                    onClick = { selectedMode = PoseDetectorWrapper.DetectionMode.ACCURATE }
                )

                // Inference interval
                Text(
                    text = stringResource(R.string.pose_interval_label),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
                val intervals = listOf(33L to "33ms (30fps)", 66L to "66ms (15fps)", 100L to "100ms (10fps)")
                intervals.forEach { (ms, label) ->
                    RadioRow(
                        label = label,
                        selected = selectedInterval == ms,
                        onClick = { selectedInterval = ms }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onModeChanged(selectedMode)
                onIntervalChanged(selectedInterval)
                onDismiss()
            }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

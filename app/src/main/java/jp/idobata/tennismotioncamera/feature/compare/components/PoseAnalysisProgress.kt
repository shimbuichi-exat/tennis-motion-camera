package jp.idobata.tennismotioncamera.feature.compare.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import jp.idobata.tennismotioncamera.R

// FR-207: ポーズ推論プログレス表示
@Composable
fun PoseAnalysisProgress(
    progressA: Float?,
    progressB: Float?,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRunning = progressA != null || progressB != null
    if (!isRunning) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.pose_analyzing),
                    style = MaterialTheme.typography.labelMedium
                )
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.cancel))
                }
            }

            if (progressA != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("A:", style = MaterialTheme.typography.labelSmall)
                    LinearProgressIndicator(
                        progress = { progressA },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(progressA * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (progressB != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("B:", style = MaterialTheme.typography.labelSmall)
                    LinearProgressIndicator(
                        progress = { progressB },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(progressB * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            } else if (progressA != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("B:", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "待機中（Aの解析完了後に開始）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

package jp.idobata.tennismotioncamera.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import jp.idobata.tennismotioncamera.R
import jp.idobata.tennismotioncamera.domain.model.ShotType
import jp.idobata.tennismotioncamera.feature.library.SortOrder

// FR-102: タグ・撮影日フィルタ
@Composable
fun FilterBar(
    selectedShotType: ShotType?,
    sortOrder: SortOrder,
    onShotTypeSelected: (ShotType?) -> Unit,
    onSortOrderChanged: (SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedShotType == null,
                    onClick = { onShotTypeSelected(null) },
                    label = { Text(stringResource(R.string.library_filter_all)) }
                )
            }
            items(ShotType.entries.toList()) { shotType ->
                FilterChip(
                    selected = selectedShotType == shotType,
                    onClick = {
                        onShotTypeSelected(if (selectedShotType == shotType) null else shotType)
                    },
                    label = { Text(shotType.displayLabel()) }
                )
            }
        }

        TextButton(
            onClick = {
                onSortOrderChanged(
                    if (sortOrder == SortOrder.CREATED_DESC) SortOrder.CAPTURED_DESC
                    else SortOrder.CREATED_DESC
                )
            }
        ) {
            Text(
                text = when (sortOrder) {
                    SortOrder.CREATED_DESC -> stringResource(R.string.library_sort_created)
                    SortOrder.CAPTURED_DESC -> stringResource(R.string.library_sort_date)
                }
            )
        }
    }
}

private fun ShotType.displayLabel(): String = when (this) {
    ShotType.FOREHAND -> "フォア"
    ShotType.BACKHAND -> "バック"
    ShotType.SERVE -> "サーブ"
    ShotType.VOLLEY -> "ボレー"
    ShotType.OTHER -> "その他"
}

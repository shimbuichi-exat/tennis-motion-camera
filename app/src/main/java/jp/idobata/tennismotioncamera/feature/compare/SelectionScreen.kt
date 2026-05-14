package jp.idobata.tennismotioncamera.feature.compare

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import jp.idobata.tennismotioncamera.R
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.feature.library.LibraryViewModel

// FR-107: 比較画面選択UI
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionScreen(
    onNavigateBack: () -> Unit,
    onStartCompare: (clipAId: String, clipBId: String) -> Unit,
    libraryViewModel: LibraryViewModel = hiltViewModel()
) {
    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    var selectedA by remember { mutableStateOf<Clip?>(null) }
    var selectedB by remember { mutableStateOf<Clip?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.compare_select_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SelectionLabel(
                    label = stringResource(R.string.compare_clip_a),
                    clipTitle = selectedA?.title
                )
                SelectionLabel(
                    label = stringResource(R.string.compare_clip_b),
                    clipTitle = selectedB?.title
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(libraryState.clips, key = { it.id }) { clip ->
                    val isSelectedA = selectedA?.id == clip.id
                    val isSelectedB = selectedB?.id == clip.id

                    ClipSelectionItem(
                        clip = clip,
                        isSelectedA = isSelectedA,
                        isSelectedB = isSelectedB,
                        onClick = {
                            when {
                                isSelectedA -> selectedA = null
                                isSelectedB -> selectedB = null
                                selectedA == null -> selectedA = clip
                                selectedB == null -> selectedB = clip
                                else -> selectedA = clip
                            }
                        }
                    )
                }
            }

            Button(
                onClick = {
                    val a = selectedA ?: return@Button
                    val b = selectedB ?: return@Button
                    onStartCompare(a.id, b.id)
                },
                enabled = selectedA != null && selectedB != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(stringResource(R.string.compare_start))
            }
        }
    }
}

@Composable
private fun SelectionLabel(label: String, clipTitle: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = clipTitle ?: "—",
            style = MaterialTheme.typography.bodyMedium,
            color = if (clipTitle != null) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ClipSelectionItem(
    clip: Clip,
    isSelectedA: Boolean,
    isSelectedB: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isSelectedA -> MaterialTheme.colorScheme.primary
        isSelectedB -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelectedA -> MaterialTheme.colorScheme.primaryContainer
                isSelectedB -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = clip.thumbnailPath,
                contentDescription = clip.title,
                modifier = Modifier
                    .width(100.dp)
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = clip.title, style = MaterialTheme.typography.bodyMedium)
                clip.shotType?.let {
                    Text(
                        text = it.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (isSelectedA || isSelectedB) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = borderColor
                )
            }
        }
    }
}

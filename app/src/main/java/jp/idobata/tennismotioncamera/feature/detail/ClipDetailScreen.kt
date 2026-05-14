package jp.idobata.tennismotioncamera.feature.detail

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import jp.idobata.tennismotioncamera.R
import jp.idobata.tennismotioncamera.feature.detail.components.FrameStepControl
import jp.idobata.tennismotioncamera.feature.detail.components.SpeedSelector
import jp.idobata.tennismotioncamera.feature.memo.MemoListSection
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// FR-104: クリップ詳細・単体再生画面
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: ClipDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clip = uiState.clip ?: return

    val isPreview = LocalInspectionMode.current
    val player = if (!isPreview) {
        rememberPlayerWithLifecycle(clip.filePath)
    } else null

    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }

    LaunchedEffect(player, uiState.playbackSpeed) {
        player?.playbackParameters = player?.playbackParameters?.withSpeed(uiState.playbackSpeed)
            ?: return@LaunchedEffect
    }

    LaunchedEffect(player) {
        while (true) {
            delay(100)
            player?.let {
                if (!isSeeking) {
                    isPlaying = it.isPlaying
                    if (it.duration > 0) {
                        currentPosition = it.currentPosition.toFloat() / it.duration.toFloat()
                    }
                }
            }
        }
    }

    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(clip.title) },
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
            // Video player
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                if (isPreview) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Video Preview")
                    }
                } else {
                    player?.let { exoPlayer ->
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    this.player = exoPlayer
                                    useController = false
                                    layoutParams = FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Play controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Slider(
                    value = currentPosition,
                    onValueChange = { value ->
                        isSeeking = true
                        currentPosition = value
                    },
                    onValueChangeFinished = {
                        player?.let {
                            val seekPos = (currentPosition * it.duration).toLong()
                            it.seekTo(seekPos)
                        }
                        isSeeking = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FrameStepControl(
                        onStepBackward = { player?.stepBackward() },
                        onStepForward = { player?.stepForward() }
                    )

                    IconButton(onClick = {
                        player?.let {
                            if (it.isPlaying) it.pause() else it.play()
                        }
                    }) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                    }

                    SpeedSelector(
                        currentSpeed = uiState.playbackSpeed,
                        onSpeedSelected = viewModel::setPlaybackSpeed
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Tabs: Info / Memo
            TabRow(selectedTabIndex = pagerState.currentPage) {
                Tab(
                    selected = pagerState.currentPage == 0,
                    onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                    text = { Text(stringResource(R.string.detail_tab_info)) }
                )
                Tab(
                    selected = pagerState.currentPage == 1,
                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                    text = { Text(stringResource(R.string.detail_tab_memo)) }
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> ClipInfoTab(clip = clip)
                    1 -> MemoListSection(
                        memos = uiState.memos,
                        onMemoClick = { memo ->
                            player?.seekTo(memo.timestampMs)
                        },
                        onAddMemo = { text ->
                            viewModel.saveMemo(
                                text = text,
                                timestampMs = player?.currentPosition ?: 0L
                            )
                        },
                        onDeleteMemo = { viewModel.deleteMemo(it.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipInfoTab(clip: jp.idobata.tennismotioncamera.domain.model.Clip) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(
                R.string.detail_duration,
                formatDuration(clip.durationMs)
            ),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.detail_resolution, clip.widthPx, clip.heightPx),
            style = MaterialTheme.typography.bodyMedium
        )
        clip.shotType?.let {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = it.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        clip.note?.let { note ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

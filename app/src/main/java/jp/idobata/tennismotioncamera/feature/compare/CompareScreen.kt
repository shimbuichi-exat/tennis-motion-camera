package jp.idobata.tennismotioncamera.feature.compare

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SyncDisabled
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.idobata.tennismotioncamera.R
import jp.idobata.tennismotioncamera.feature.annotation.AngleHud
import jp.idobata.tennismotioncamera.feature.annotation.AnnotationCanvas
import jp.idobata.tennismotioncamera.feature.annotation.AxisOverlay
import jp.idobata.tennismotioncamera.feature.annotation.PoseOverlay
import jp.idobata.tennismotioncamera.feature.compare.components.DualPlayerLayout
import jp.idobata.tennismotioncamera.feature.compare.components.PoseAnalysisProgress
import jp.idobata.tennismotioncamera.feature.compare.components.PoseSettingsDialog
import jp.idobata.tennismotioncamera.feature.compare.components.SyncControlBar

// FR-107: 2動画並列比較画面
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    onNavigateBack: () -> Unit,
    viewModel: CompareViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val annotations by viewModel.annotations.collectAsStateWithLifecycle()
    var showPoseSettings by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.compare_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                actions = {
                    // FR-108: 同期トグル
                    IconButton(onClick = viewModel::toggleSync) {
                        Icon(
                            if (uiState.syncEnabled) Icons.Default.Sync
                            else Icons.Default.SyncDisabled,
                            contentDescription = if (uiState.syncEnabled)
                                stringResource(R.string.compare_sync_on)
                            else stringResource(R.string.compare_sync_off)
                        )
                    }
                    // FR-109: 描画モード切替
                    IconButton(onClick = viewModel::toggleAnnotationMode) {
                        Icon(
                            if (uiState.isAnnotationMode) Icons.Default.PlayCircle
                            else Icons.Default.Draw,
                            contentDescription = if (uiState.isAnnotationMode)
                                stringResource(R.string.annotation_play_mode)
                            else stringResource(R.string.annotation_draw_mode)
                        )
                    }
                    // FR-201: ポーズ解析開始
                    IconButton(onClick = viewModel::startPoseAnalysis) {
                        Icon(
                            Icons.Default.Accessibility,
                            contentDescription = stringResource(R.string.pose_start_analysis)
                        )
                    }
                    // ポーズ設定
                    IconButton(onClick = { showPoseSettings = true }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.pose_settings)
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
            // FR-207: ポーズ解析プログレス
            PoseAnalysisProgress(
                progressA = uiState.poseAnalysisProgressA,
                progressB = uiState.poseAnalysisProgressB,
                onCancel = viewModel::cancelPoseAnalysis
            )

            // FR-205/206: 自動ズーム・位置合わせの変換パラメータ
            val transformB = if (uiState.autoZoomEnabled) {
                AutoZoomTransformer.computeCombinedParams(
                    referenceBox = uiState.boundingBoxA,
                    targetBox = uiState.boundingBoxB,
                    referenceFrame = uiState.currentPoseA,
                    targetFrame = uiState.currentPoseB,
                    viewWidth = 1f,
                    viewHeight = 1f
                )
            } else {
                AutoZoomTransformer.TransformParams()
            }

            // FR-107: デュアルプレーヤーレイアウト
            DualPlayerLayout(
                playerA = viewModel.dualPlayer.playerA,
                playerB = viewModel.dualPlayer.playerB,
                scrubBitmapA = uiState.scrubBitmapA,
                scrubBitmapB = uiState.scrubBitmapB,
                transformB = transformB,
                overlayA = {
                    // FR-202: 骨格オーバーレイ
                    if (uiState.poseEnabled) {
                        PoseOverlay(poseFrame = uiState.currentPoseA)
                    }
                    // FR-203: 軸線オーバーレイ
                    if (uiState.axisEnabled) {
                        AxisOverlay(axisLines = uiState.axisLinesA)
                    }
                    // FR-204: 角度オーバーレイ
                    if (uiState.angleEnabled) {
                        AngleHud(jointAngles = uiState.jointAnglesA)
                    }
                    // FR-109: 注釈オーバーレイ（クリップA）
                    AnnotationCanvas(
                        clipId = uiState.clipA?.id ?: "",
                        existingAnnotations = annotations,
                        isInteractive = uiState.isAnnotationMode,
                        onSave = { strokes ->
                            val clipId = uiState.clipA?.id ?: return@AnnotationCanvas
                            viewModel.saveAnnotation(
                                clipId = clipId,
                                timestampMs = viewModel.dualPlayer.playerA.currentPosition,
                                strokes = strokes
                            )
                        },
                        onClearAll = {
                            val clipId = uiState.clipA?.id ?: return@AnnotationCanvas
                            viewModel.clearAnnotations(clipId)
                        }
                    )
                },
                overlayB = {
                    // FR-202: 骨格オーバーレイ（クリップB）
                    if (uiState.poseEnabled) {
                        PoseOverlay(poseFrame = uiState.currentPoseB)
                    }
                    // FR-203: 軸線オーバーレイ（クリップB）
                    if (uiState.axisEnabled) {
                        AxisOverlay(axisLines = uiState.axisLinesB)
                    }
                    // FR-204: 角度オーバーレイ（クリップB）
                    if (uiState.angleEnabled) {
                        AngleHud(jointAngles = uiState.jointAnglesB)
                    }
                },
                modifier = Modifier.weight(1f)
            )

            // FR-108: 同期コントロールバー
            SyncControlBar(
                isPlaying = uiState.isPlaying,
                syncEnabled = uiState.syncEnabled,
                playbackSpeed = uiState.playbackSpeed,
                positionA = uiState.positionA,
                positionB = uiState.positionB,
                durationA = uiState.durationA,
                durationB = uiState.durationB,
                offsetMs = uiState.offsetMs,
                onPlayPause = viewModel::togglePlayPause,
                onSeekStart = viewModel::onSeekStart,
                onSeek = viewModel::seekTo,
                onSeekEnd = viewModel::onSeekEnd,
                onSeekA = viewModel::seekA,
                onSeekAEnd = viewModel::onSeekAEnd,
                onSeekB = viewModel::seekB,
                onSeekBEnd = viewModel::onSeekBEnd,
                onStepBackward = { viewModel.stepFrame(-1) },
                onStepForward = { viewModel.stepFrame(1) },
                onSpeedChanged = viewModel::setSpeed,
                onAlignHere = viewModel::alignHere,
                onResetOffset = viewModel::resetOffset
            )
        }
    }

    if (showPoseSettings) {
        PoseSettingsDialog(
            currentMode = jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper.DetectionMode.ACCURATE,
            currentIntervalMs = viewModel.analysisIntervalMs,
            poseEnabled = uiState.poseEnabled,
            axisEnabled = uiState.axisEnabled,
            angleEnabled = uiState.angleEnabled,
            autoZoomEnabled = uiState.autoZoomEnabled,
            onModeChanged = viewModel::setDetectionMode,
            onIntervalChanged = viewModel::setAnalysisInterval,
            onTogglePose = { viewModel.togglePose() },
            onToggleAxis = { viewModel.toggleAxis() },
            onToggleAngle = { viewModel.toggleAngle() },
            onToggleAutoZoom = { viewModel.toggleAutoZoom() },
            onDismiss = { showPoseSettings = false }
        )
    }
}

package jp.idobata.tennismotioncamera.feature.compare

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
    val poseA by viewModel.poseStateA.collectAsStateWithLifecycle()
    val poseB by viewModel.poseStateB.collectAsStateWithLifecycle()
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
                    IconButton(onClick = viewModel::toggleSync) {
                        Icon(
                            if (uiState.syncEnabled) Icons.Default.Sync
                            else Icons.Default.SyncDisabled,
                            contentDescription = if (uiState.syncEnabled)
                                stringResource(R.string.compare_sync_on)
                            else stringResource(R.string.compare_sync_off)
                        )
                    }
                    IconButton(onClick = viewModel::toggleAnnotationMode) {
                        Icon(
                            if (uiState.isAnnotationMode) Icons.Default.PlayCircle
                            else Icons.Default.Draw,
                            contentDescription = if (uiState.isAnnotationMode)
                                stringResource(R.string.annotation_play_mode)
                            else stringResource(R.string.annotation_draw_mode)
                        )
                    }
                    IconButton(onClick = viewModel::startPoseAnalysis) {
                        Icon(
                            Icons.Default.Accessibility,
                            contentDescription = stringResource(R.string.pose_start_analysis)
                        )
                    }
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
            PoseAnalysisProgress(
                progressA = poseA.analysisProgress,
                progressB = poseB.analysisProgress,
                onCancel = viewModel::cancelPoseAnalysis
            )

            val transformB = if (uiState.autoZoomEnabled) {
                AutoZoomTransformer.computeCombinedParams(
                    referenceBox = poseA.boundingBox,
                    targetBox = poseB.boundingBox,
                    referenceFrame = poseA.currentPose,
                    targetFrame = poseB.currentPose,
                    viewWidth = 1f,
                    viewHeight = 1f
                )
            } else {
                AutoZoomTransformer.TransformParams()
            }

            DualPlayerLayout(
                playerA = viewModel.dualPlayer.playerA,
                playerB = viewModel.dualPlayer.playerB,
                scrubBitmapA = uiState.scrubBitmapA,
                scrubBitmapB = uiState.scrubBitmapB,
                transformB = transformB,
                overlayA = {
                    if (poseA.poseEnabled) {
                        PoseOverlay(
                            poseFrame = poseA.currentPose,
                            isAnalyzed = poseA.isAnalyzed
                        )
                    }
                    if (poseA.axisEnabled) {
                        AxisOverlay(axisLines = poseA.axisLines)
                    }
                    if (poseA.angleEnabled) {
                        AngleHud(jointAngles = poseA.jointAngles)
                    }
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
                    if (poseB.poseEnabled) {
                        PoseOverlay(
                            poseFrame = poseB.currentPose,
                            isAnalyzed = poseB.isAnalyzed
                        )
                    }
                    if (poseB.axisEnabled) {
                        AxisOverlay(axisLines = poseB.axisLines)
                    }
                    if (poseB.angleEnabled) {
                        AngleHud(jointAngles = poseB.jointAngles)
                    }
                },
                modifier = Modifier.weight(1f)
            )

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
            poseEnabled = poseA.poseEnabled,
            axisEnabled = poseA.axisEnabled,
            angleEnabled = poseA.angleEnabled,
            autoZoomEnabled = uiState.autoZoomEnabled,
            onModeChanged = viewModel::setDetectionMode,
            onIntervalChanged = viewModel::setAnalysisInterval,
            onTogglePose = {
                viewModel.poseManagerA.togglePose()
                viewModel.poseManagerB.togglePose()
            },
            onToggleAxis = {
                viewModel.poseManagerA.toggleAxis()
                viewModel.poseManagerB.toggleAxis()
            },
            onToggleAngle = {
                viewModel.poseManagerA.toggleAngle()
                viewModel.poseManagerB.toggleAngle()
            },
            onToggleAutoZoom = { viewModel.toggleAutoZoom() },
            onDismiss = { showPoseSettings = false }
        )
    }
}

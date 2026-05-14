package jp.idobata.tennismotioncamera.feature.compare

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jp.idobata.tennismotioncamera.data.ml.DetectedKeypoint
import jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper
import jp.idobata.tennismotioncamera.domain.model.Annotation
import jp.idobata.tennismotioncamera.domain.model.Keypoint
import jp.idobata.tennismotioncamera.domain.repository.AnnotationRepository
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import jp.idobata.tennismotioncamera.domain.repository.ComparisonSessionRepository
import jp.idobata.tennismotioncamera.domain.repository.PoseRepository
import jp.idobata.tennismotioncamera.domain.usecase.AnalyzeClipPoseUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeAngleUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeAxisUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeBoundingBoxUseCase
import jp.idobata.tennismotioncamera.domain.usecase.SaveAnnotationUseCase
import jp.idobata.tennismotioncamera.domain.usecase.SaveComparisonSessionUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// FR-107: 2動画並列比較
@HiltViewModel
class CompareViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val clipRepository: ClipRepository,
    private val annotationRepository: AnnotationRepository,
    private val saveAnnotationUseCase: SaveAnnotationUseCase,
    private val sessionRepository: ComparisonSessionRepository,
    private val saveSessionUseCase: SaveComparisonSessionUseCase,
    private val poseRepository: PoseRepository,
    private val poseDetectorWrapper: PoseDetectorWrapper,
    private val analyzeClipPoseUseCase: AnalyzeClipPoseUseCase,
    private val computeAxisUseCase: ComputeAxisUseCase,
    private val computeAngleUseCase: ComputeAngleUseCase,
    private val computeBoundingBoxUseCase: ComputeBoundingBoxUseCase
) : ViewModel() {

    private val clipAId: String = checkNotNull(savedStateHandle["clipAId"])
    private val clipBId: String = checkNotNull(savedStateHandle["clipBId"])

    private val _uiState = MutableStateFlow(CompareUiState())
    val uiState: StateFlow<CompareUiState> = _uiState.asStateFlow()

    private val _annotations = MutableStateFlow<List<Annotation>>(emptyList())
    val annotations: StateFlow<List<Annotation>> = _annotations.asStateFlow()

    val dualPlayer = DualPlayerController(context)

    private var frameExtractorA: ScrubbingFrameExtractor? = null
    private var frameExtractorB: ScrubbingFrameExtractor? = null
    private var poseFrameExtractorA: FrameExtractor? = null
    private var poseFrameExtractorB: FrameExtractor? = null

    private val scrubChannelA = Channel<Long>(Channel.CONFLATED)
    private val scrubChannelB = Channel<Long>(Channel.CONFLATED)

    private var analysisJobA: Job? = null
    private var analysisJobB: Job? = null

    init {
        loadClips()
        observeAnnotations()
        startPositionPolling()
        startScrubWorkers()
    }

    private fun loadClips() {
        viewModelScope.launch {
            val clipA = clipRepository.getById(clipAId)
            val clipB = clipRepository.getById(clipBId)

            if (clipA != null && clipB != null) {
                dualPlayer.setMediaA(clipA.filePath)
                dualPlayer.setMediaB(clipB.filePath)
                frameExtractorA = ScrubbingFrameExtractor(clipA.filePath)
                frameExtractorB = ScrubbingFrameExtractor(clipB.filePath)
                poseFrameExtractorA = FrameExtractor(clipA.filePath)
                poseFrameExtractorB = FrameExtractor(clipB.filePath)

                // FR-115: 既存セッションがあればオフセットを復元
                val existingSession = sessionRepository.getByClipPair(clipAId, clipBId)
                if (existingSession != null) {
                    dualPlayer.offsetMsB = existingSession.offsetMs
                    Timber.d("Restored session offset: ${existingSession.offsetMs}ms")
                }

                _uiState.update {
                    it.copy(
                        clipA = clipA,
                        clipB = clipB,
                        isLoading = false,
                        offsetMs = existingSession?.offsetMs ?: 0L,
                        sessionSaved = existingSession != null
                    )
                }
            } else {
                Timber.e("Clip not found: A=$clipAId, B=$clipBId")
                _uiState.update { it.copy(error = "Clip not found", isLoading = false) }
            }
        }
    }

    private fun observeAnnotations() {
        viewModelScope.launch {
            annotationRepository.observeByClipId(clipAId).collect { list ->
                _annotations.value = list
            }
        }
    }

    private fun startPositionPolling() {
        viewModelScope.launch {
            while (true) {
                delay(100)
                if (_uiState.value.isScrubbing) continue
                val durA = dualPlayer.playerA.duration.coerceAtLeast(1)
                val durB = dualPlayer.playerB.duration.coerceAtLeast(1)
                val posAMs = dualPlayer.playerA.currentPosition
                val posBMs = dualPlayer.playerB.currentPosition
                _uiState.update {
                    it.copy(
                        positionA = posAMs.toFloat() / durA,
                        positionB = posBMs.toFloat() / durB,
                        durationA = durA,
                        durationB = durB,
                        isPlaying = dualPlayer.playerA.isPlaying || dualPlayer.playerB.isPlaying
                    )
                }

                // FR-202: ポーズ表示が有効なら現在位置の最近傍フレームを取得
                if (_uiState.value.poseEnabled) {
                    updateCurrentPose(posAMs, posBMs)
                }
            }
        }
    }

    private suspend fun updateCurrentPose(posAMs: Long, posBMs: Long) {
        val poseA = poseRepository.getNearestFrame(clipAId, posAMs)
        val poseB = poseRepository.getNearestFrame(clipBId, posBMs)

        val state = _uiState.value
        val axisA = if (state.axisEnabled && poseA != null) computeAxisUseCase(poseA) else null
        val axisB = if (state.axisEnabled && poseB != null) computeAxisUseCase(poseB) else null
        val anglesA = if (state.angleEnabled && poseA != null) computeAngleUseCase(poseA) else null
        val anglesB = if (state.angleEnabled && poseB != null) computeAngleUseCase(poseB) else null
        val bboxA = if (state.autoZoomEnabled && poseA != null) computeBoundingBoxUseCase(poseA) else null
        val bboxB = if (state.autoZoomEnabled && poseB != null) computeBoundingBoxUseCase(poseB) else null

        _uiState.update {
            it.copy(
                currentPoseA = poseA,
                currentPoseB = poseB,
                axisLinesA = axisA,
                axisLinesB = axisB,
                jointAnglesA = anglesA,
                jointAnglesB = anglesB,
                boundingBoxA = bboxA,
                boundingBoxB = bboxB
            )
        }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        if (state.syncEnabled) {
            if (dualPlayer.playerA.isPlaying) {
                dualPlayer.pauseBoth()
            } else {
                dualPlayer.playBoth()
            }
        } else {
            // FR-116: 同期OFF時は両方まとめて再生/停止（個別シーク可能のまま）
            if (dualPlayer.playerA.isPlaying || dualPlayer.playerB.isPlaying) {
                dualPlayer.pauseBoth()
            } else {
                dualPlayer.playerA.play()
                dualPlayer.playerB.play()
            }
        }
    }

    private fun startScrubWorkers() {
        viewModelScope.launch {
            for (timeMs in scrubChannelA) {
                val bitmap = frameExtractorA?.getFrameAt(timeMs)
                if (bitmap != null && _uiState.value.isScrubbing) {
                    _uiState.update { it.copy(scrubBitmapA = bitmap) }
                }
            }
        }
        viewModelScope.launch {
            for (timeMs in scrubChannelB) {
                val bitmap = frameExtractorB?.getFrameAt(timeMs)
                if (bitmap != null && _uiState.value.isScrubbing) {
                    _uiState.update { it.copy(scrubBitmapB = bitmap) }
                }
            }
        }
    }

    fun onSeekStart() {
        dualPlayer.pauseBoth()
        _uiState.update { it.copy(isScrubbing = true) }
    }

    fun onSeekEnd(position: Float) {
        _uiState.update { it.copy(isScrubbing = false, scrubBitmapA = null, scrubBitmapB = null) }
        val durA = dualPlayer.playerA.duration
        if (durA > 0) {
            dualPlayer.seekBoth((position * durA).toLong())
        }
    }

    fun onSeekAEnd(position: Float) {
        _uiState.update { it.copy(isScrubbing = false, scrubBitmapA = null) }
        val durA = dualPlayer.playerA.duration
        if (durA > 0) {
            dualPlayer.seekA((position * durA).toLong())
        }
    }

    fun onSeekBEnd(position: Float) {
        _uiState.update { it.copy(isScrubbing = false, scrubBitmapB = null) }
        val durB = dualPlayer.playerB.duration
        if (durB > 0) {
            dualPlayer.seekB((position * durB).toLong())
        }
    }

    // FR-108: 同期シーク
    fun seekTo(position: Float) {
        val durA = dualPlayer.playerA.duration
        if (durA <= 0) return
        val timeAMs = (position * durA).toLong()
        scrubChannelA.trySend(timeAMs)

        if (_uiState.value.syncEnabled) {
            scrubChannelB.trySend((timeAMs + dualPlayer.offsetMsB).coerceAtLeast(0))
        }
    }

    // FR-116: 個別シーク — クリップA
    fun seekA(position: Float) {
        val durA = dualPlayer.playerA.duration
        if (durA <= 0) return
        scrubChannelA.trySend((position * durA).toLong())
    }

    // FR-116: 個別シーク — クリップB
    fun seekB(position: Float) {
        val durB = dualPlayer.playerB.duration
        if (durB <= 0) return
        scrubChannelB.trySend((position * durB).toLong())
    }

    fun setSpeed(speed: Float) {
        dualPlayer.setSpeed(speed)
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun stepFrame(delta: Int) {
        dualPlayer.stepFrame(delta)
    }

    fun toggleSync() {
        val newSync = dualPlayer.toggleSync()
        _uiState.update { it.copy(syncEnabled = newSync) }
    }

    fun toggleAnnotationMode() {
        _uiState.update { it.copy(isAnnotationMode = !it.isAnnotationMode) }
    }

    // FR-117: 手動位置合わせ
    fun alignHere() {
        val posAMs = dualPlayer.playerA.currentPosition
        val posBMs = dualPlayer.playerB.currentPosition
        val offset = posBMs - posAMs

        dualPlayer.offsetMsB = offset

        if (!dualPlayer.syncEnabled) {
            dualPlayer.toggleSync()
        }

        _uiState.update {
            it.copy(
                offsetMs = offset,
                syncEnabled = true,
                sessionSaved = false
            )
        }

        saveSession(offset)
        Timber.d("Aligned: A=${posAMs}ms, B=${posBMs}ms, offset=${offset}ms")
    }

    private fun saveSession(offsetMs: Long) {
        viewModelScope.launch {
            saveSessionUseCase(
                clipAId = clipAId,
                clipBId = clipBId,
                offsetMs = offsetMs
            )
            _uiState.update { it.copy(sessionSaved = true) }
            Timber.d("Session saved: offset=${offsetMs}ms")
        }
    }

    // FR-117: オフセットをリセット
    fun resetOffset() {
        dualPlayer.offsetMsB = 0L
        _uiState.update { it.copy(offsetMs = 0L, sessionSaved = false) }
        saveSession(0L)
        Timber.d("Offset reset to 0")
    }

    fun saveAnnotation(
        clipId: String,
        timestampMs: Long?,
        strokes: List<jp.idobata.tennismotioncamera.domain.model.Stroke>
    ) {
        viewModelScope.launch {
            annotationRepository.deleteByClipId(clipId)
            if (strokes.isNotEmpty()) {
                saveAnnotationUseCase(
                    clipId = clipId,
                    timestampMs = timestampMs,
                    strokes = strokes
                )
            }
        }
    }

    fun clearAnnotations(clipId: String) {
        viewModelScope.launch {
            annotationRepository.deleteByClipId(clipId)
            Timber.d("All annotations cleared for clip: $clipId")
        }
    }

    // FR-202: ポーズ表示切替
    fun togglePose() {
        _uiState.update { it.copy(poseEnabled = !it.poseEnabled) }
    }

    // FR-203: 軸線表示切替
    fun toggleAxis() {
        _uiState.update { it.copy(axisEnabled = !it.axisEnabled) }
    }

    // FR-204: 角度表示切替
    fun toggleAngle() {
        _uiState.update { it.copy(angleEnabled = !it.angleEnabled) }
    }

    // FR-205: 自動ズーム切替
    fun toggleAutoZoom() {
        _uiState.update { it.copy(autoZoomEnabled = !it.autoZoomEnabled) }
    }

    // NFR-02: 検出モード切替
    fun setDetectionMode(mode: PoseDetectorWrapper.DetectionMode) {
        poseDetectorWrapper.switchMode(mode)
    }

    var analysisIntervalMs: Long = 100L
        private set

    fun setAnalysisInterval(intervalMs: Long) {
        analysisIntervalMs = intervalMs
    }

    // FR-207: ポーズ解析開始
    fun startPoseAnalysis() {
        val state = _uiState.value
        val clipA = state.clipA ?: return
        val clipB = state.clipB ?: return

        analysisJobA?.cancel()
        analysisJobB?.cancel()

        analysisJobA = viewModelScope.launch {
            val extractor = poseFrameExtractorA ?: return@launch
            val request = AnalyzeClipPoseUseCase.AnalysisRequest(
                clipId = clipA.id,
                durationMs = extractor.durationMs,
                intervalMs = analysisIntervalMs,
                extractAndDetect = { timestampMs ->
                    val bitmap = extractor.extractFrame(timestampMs) ?: return@AnalysisRequest null
                    poseDetectorWrapper.detect(bitmap).map { it.toKeypoint() }
                }
            )
            analyzeClipPoseUseCase(request).collect { progress ->
                when (progress) {
                    is AnalyzeClipPoseUseCase.AnalysisProgress.InProgress ->
                        _uiState.update { it.copy(poseAnalysisProgressA = progress.fraction) }
                    is AnalyzeClipPoseUseCase.AnalysisProgress.Completed -> {
                        _uiState.update { it.copy(poseAnalysisProgressA = null, poseEnabled = true) }
                        Timber.d("Pose analysis A completed: ${progress.totalFrames} frames")
                    }
                    is AnalyzeClipPoseUseCase.AnalysisProgress.Error ->
                        Timber.e("Pose analysis A error: ${progress.message}")
                }
            }
        }

        analysisJobB = viewModelScope.launch {
            val extractor = poseFrameExtractorB ?: return@launch
            val request = AnalyzeClipPoseUseCase.AnalysisRequest(
                clipId = clipB.id,
                durationMs = extractor.durationMs,
                intervalMs = analysisIntervalMs,
                extractAndDetect = { timestampMs ->
                    val bitmap = extractor.extractFrame(timestampMs) ?: return@AnalysisRequest null
                    poseDetectorWrapper.detect(bitmap).map { it.toKeypoint() }
                }
            )
            analyzeClipPoseUseCase(request).collect { progress ->
                when (progress) {
                    is AnalyzeClipPoseUseCase.AnalysisProgress.InProgress ->
                        _uiState.update { it.copy(poseAnalysisProgressB = progress.fraction) }
                    is AnalyzeClipPoseUseCase.AnalysisProgress.Completed -> {
                        _uiState.update { it.copy(poseAnalysisProgressB = null, poseEnabled = true) }
                        Timber.d("Pose analysis B completed: ${progress.totalFrames} frames")
                    }
                    is AnalyzeClipPoseUseCase.AnalysisProgress.Error ->
                        Timber.e("Pose analysis B error: ${progress.message}")
                }
            }
        }
    }

    fun cancelPoseAnalysis() {
        analysisJobA?.cancel()
        analysisJobB?.cancel()
        _uiState.update {
            it.copy(poseAnalysisProgressA = null, poseAnalysisProgressB = null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        analysisJobA?.cancel()
        analysisJobB?.cancel()
        frameExtractorA?.release()
        frameExtractorB?.release()
        poseFrameExtractorA?.release()
        poseFrameExtractorB?.release()
        dualPlayer.release()
    }
}

private fun DetectedKeypoint.toKeypoint() = Keypoint(
    type = type,
    x = x,
    y = y,
    z = z,
    confidence = confidence
)

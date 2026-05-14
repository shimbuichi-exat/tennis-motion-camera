package jp.idobata.tennismotioncamera.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.Memo
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import jp.idobata.tennismotioncamera.domain.repository.PoseRepository
import jp.idobata.tennismotioncamera.domain.usecase.AnalyzeClipPoseUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeAngleUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeAxisUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeBoundingBoxUseCase
import jp.idobata.tennismotioncamera.domain.usecase.DeleteMemoUseCase
import jp.idobata.tennismotioncamera.domain.usecase.SaveMemoUseCase
import jp.idobata.tennismotioncamera.feature.compare.FrameExtractor
import jp.idobata.tennismotioncamera.feature.pose.PoseAnalysisManager
import jp.idobata.tennismotioncamera.feature.pose.PoseDisplayState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class ClipDetailUiState(
    val clip: Clip? = null,
    val memos: List<Memo> = emptyList(),
    val playbackSpeed: Float = 1.0f,
    val isLoading: Boolean = true,
    val error: String? = null
)

// FR-104: クリップ詳細・単体再生
@HiltViewModel
class ClipDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val clipRepository: ClipRepository,
    private val memoRepository: MemoRepository,
    private val saveMemoUseCase: SaveMemoUseCase,
    private val deleteMemoUseCase: DeleteMemoUseCase,
    private val poseRepository: PoseRepository,
    private val poseDetectorWrapper: PoseDetectorWrapper,
    private val analyzeClipPoseUseCase: AnalyzeClipPoseUseCase,
    private val computeAxisUseCase: ComputeAxisUseCase,
    private val computeAngleUseCase: ComputeAngleUseCase,
    private val computeBoundingBoxUseCase: ComputeBoundingBoxUseCase
) : ViewModel() {

    private val clipId: String = checkNotNull(savedStateHandle["clipId"])

    private val _uiState = MutableStateFlow(ClipDetailUiState())
    val uiState: StateFlow<ClipDetailUiState> = _uiState.asStateFlow()

    val poseManager = PoseAnalysisManager(
        clipId = clipId,
        poseRepository = poseRepository,
        poseDetectorWrapper = poseDetectorWrapper,
        analyzeClipPoseUseCase = analyzeClipPoseUseCase,
        computeAxisUseCase = computeAxisUseCase,
        computeAngleUseCase = computeAngleUseCase,
        computeBoundingBoxUseCase = computeBoundingBoxUseCase
    )

    val poseState: StateFlow<PoseDisplayState> = poseManager.state

    private var poseFrameExtractor: FrameExtractor? = null
    private var analysisJob: Job? = null

    var analysisIntervalMs: Long = 100L
        private set

    init {
        viewModelScope.launch {
            clipRepository.observeById(clipId).collect { clip ->
                _uiState.update { it.copy(clip = clip, isLoading = false) }
                if (clip != null && poseFrameExtractor == null) {
                    poseFrameExtractor = FrameExtractor(clip.filePath)
                    poseManager.loadCacheFromDb()
                }
            }
        }
        viewModelScope.launch {
            memoRepository.observeByClipId(clipId).collect { memos ->
                _uiState.update { it.copy(memos = memos) }
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun saveMemo(text: String, timestampMs: Long) {
        viewModelScope.launch {
            saveMemoUseCase(clipId = clipId, text = text, timestampMs = timestampMs)
        }
    }

    fun deleteMemo(memoId: String) {
        viewModelScope.launch {
            deleteMemoUseCase(memoId)
        }
    }

    fun updatePoseForTimestamp(timestampMs: Long) {
        poseManager.updateForTimestamp(timestampMs)
    }

    fun setDetectionMode(mode: PoseDetectorWrapper.DetectionMode) {
        poseDetectorWrapper.switchMode(mode)
    }

    fun setAnalysisInterval(intervalMs: Long) {
        analysisIntervalMs = intervalMs
    }

    fun startPoseAnalysis() {
        val extractor = poseFrameExtractor ?: return
        analysisJob?.cancel()

        analysisJob = viewModelScope.launch {
            val request = poseManager.buildAnalysisRequest(extractor, analysisIntervalMs)
            analyzeClipPoseUseCase(request).collect { progress ->
                when (progress) {
                    is AnalyzeClipPoseUseCase.AnalysisProgress.InProgress ->
                        poseManager.onAnalysisProgress(progress.fraction)
                    is AnalyzeClipPoseUseCase.AnalysisProgress.Completed -> {
                        poseManager.onAnalysisCompleted()
                        Timber.d("Pose analysis completed: ${progress.totalFrames} frames")
                    }
                    is AnalyzeClipPoseUseCase.AnalysisProgress.Error ->
                        Timber.e("Pose analysis error: ${progress.message}")
                }
            }
            poseManager.refreshCache()
            poseManager.enablePose()
        }
    }

    fun cancelPoseAnalysis() {
        analysisJob?.cancel()
        poseManager.onAnalysisCancelled()
    }

    override fun onCleared() {
        super.onCleared()
        analysisJob?.cancel()
        poseFrameExtractor?.release()
    }
}

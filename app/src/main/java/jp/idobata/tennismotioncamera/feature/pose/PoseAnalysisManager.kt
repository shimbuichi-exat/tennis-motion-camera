package jp.idobata.tennismotioncamera.feature.pose

import jp.idobata.tennismotioncamera.data.ml.DetectedKeypoint
import jp.idobata.tennismotioncamera.data.ml.PoseDetectorWrapper
import jp.idobata.tennismotioncamera.domain.model.Keypoint
import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import jp.idobata.tennismotioncamera.domain.repository.PoseRepository
import jp.idobata.tennismotioncamera.domain.usecase.AnalyzeClipPoseUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeAngleUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeAxisUseCase
import jp.idobata.tennismotioncamera.domain.usecase.ComputeBoundingBoxUseCase
import jp.idobata.tennismotioncamera.feature.compare.FrameExtractor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.util.TreeMap

// 1クリップ分のポーズ解析・キャッシュ・表示計算を管理
class PoseAnalysisManager(
    private val clipId: String,
    private val poseRepository: PoseRepository,
    private val poseDetectorWrapper: PoseDetectorWrapper,
    private val analyzeClipPoseUseCase: AnalyzeClipPoseUseCase,
    private val computeAxisUseCase: ComputeAxisUseCase,
    private val computeAngleUseCase: ComputeAngleUseCase,
    private val computeBoundingBoxUseCase: ComputeBoundingBoxUseCase
) {
    private var poseCache: TreeMap<Long, PoseFrame> = TreeMap()
    private var lastPoseFrameId: Long = -1

    private val _state = MutableStateFlow(PoseDisplayState())
    val state: StateFlow<PoseDisplayState> = _state.asStateFlow()

    var analysisJob: Job? = null
        private set

    companion object {
        private const val MAX_POSE_DISTANCE_MS = 150L
    }

    suspend fun loadCacheFromDb() {
        val frames = poseRepository.getByClipId(clipId)
        poseCache = TreeMap<Long, PoseFrame>().apply {
            frames.forEach { put(it.timestampMs, it) }
        }
        _state.update { it.copy(isAnalyzed = poseCache.isNotEmpty()) }
        if (poseCache.isNotEmpty()) {
            Timber.d("Loaded pose cache for $clipId: ${poseCache.size} frames")
        }
    }

    fun updateForTimestamp(timestampMs: Long) {
        val st = _state.value
        if (!st.poseEnabled) return

        val pose = getNearestFromCache(timestampMs)
        val id = pose?.id ?: -1
        if (id == lastPoseFrameId) return
        lastPoseFrameId = id

        val axis = if (st.axisEnabled && pose != null) computeAxisUseCase(pose) else null
        val angles = if (st.angleEnabled && pose != null) computeAngleUseCase(pose) else null
        val bbox = if (pose != null) computeBoundingBoxUseCase(pose) else null

        _state.update {
            it.copy(
                currentPose = pose,
                axisLines = axis,
                jointAngles = angles,
                boundingBox = bbox
            )
        }
    }

    fun buildAnalysisRequest(
        frameExtractor: FrameExtractor,
        intervalMs: Long
    ): AnalyzeClipPoseUseCase.AnalysisRequest {
        return AnalyzeClipPoseUseCase.AnalysisRequest(
            clipId = clipId,
            durationMs = frameExtractor.durationMs,
            intervalMs = intervalMs,
            extractAndDetect = { timestampMs ->
                val bitmap = frameExtractor.extractFrame(timestampMs) ?: return@AnalysisRequest null
                poseDetectorWrapper.detect(bitmap).map { it.toKeypoint() }
            }
        )
    }

    fun setAnalysisJob(job: Job) {
        analysisJob = job
    }

    fun onAnalysisProgress(fraction: Float) {
        _state.update { it.copy(analysisProgress = fraction) }
    }

    fun onAnalysisCompleted() {
        _state.update { it.copy(analysisProgress = null, isAnalyzed = true) }
    }

    fun onAnalysisCancelled() {
        _state.update { it.copy(analysisProgress = null) }
    }

    suspend fun refreshCache() {
        val frames = poseRepository.getByClipId(clipId)
        poseCache = TreeMap<Long, PoseFrame>().apply {
            frames.forEach { put(it.timestampMs, it) }
        }
    }

    fun togglePose() {
        _state.update { it.copy(poseEnabled = !it.poseEnabled) }
    }

    fun toggleAxis() {
        _state.update { it.copy(axisEnabled = !it.axisEnabled) }
    }

    fun toggleAngle() {
        _state.update { it.copy(angleEnabled = !it.angleEnabled) }
    }

    fun enablePose() {
        _state.update { it.copy(poseEnabled = true) }
    }

    private fun getNearestFromCache(timestampMs: Long): PoseFrame? {
        if (poseCache.isEmpty()) return null
        val floor = poseCache.floorEntry(timestampMs)
        val ceil = poseCache.ceilingEntry(timestampMs)
        val best = when {
            floor == null && ceil == null -> return null
            floor == null -> ceil!!
            ceil == null -> floor
            (timestampMs - floor.key) <= (ceil.key - timestampMs) -> floor
            else -> ceil
        }
        return if (kotlin.math.abs(best.key - timestampMs) <= MAX_POSE_DISTANCE_MS) best.value else null
    }

    fun cancelAnalysis() {
        analysisJob?.cancel()
        onAnalysisCancelled()
    }

    private fun DetectedKeypoint.toKeypoint() = Keypoint(
        type = type, x = x, y = y, z = z, confidence = confidence
    )
}

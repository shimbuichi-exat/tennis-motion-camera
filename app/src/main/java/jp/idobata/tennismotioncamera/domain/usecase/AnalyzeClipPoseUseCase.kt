package jp.idobata.tennismotioncamera.domain.usecase

import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import jp.idobata.tennismotioncamera.domain.repository.PoseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

// FR-207: クリップ全体のポーズ推論とキャッシュ
class AnalyzeClipPoseUseCase @Inject constructor(
    private val poseRepository: PoseRepository
) {
    data class AnalysisRequest(
        val clipId: String,
        val durationMs: Long,
        val intervalMs: Long = 100L,
        val extractAndDetect: suspend (timestampMs: Long) -> List<jp.idobata.tennismotioncamera.domain.model.Keypoint>?
    )

    sealed class AnalysisProgress {
        data class InProgress(val fraction: Float, val currentMs: Long) : AnalysisProgress()
        data class Completed(val totalFrames: Int) : AnalysisProgress()
        data class Error(val message: String) : AnalysisProgress()
    }

    operator fun invoke(request: AnalysisRequest): Flow<AnalysisProgress> = flow {
        val totalFrames = (request.durationMs / request.intervalMs).toInt().coerceAtLeast(1)

        // 既存キャッシュのタイムスタンプを一括取得してメモリ上で判定
        val cachedTimestamps = poseRepository.getByClipId(request.clipId)
            .map { it.timestampMs }
            .toHashSet()

        val frames = mutableListOf<PoseFrame>()
        var processedCount = 0

        for (i in 0 until totalFrames) {
            val timestampMs = i * request.intervalMs

            if (timestampMs in cachedTimestamps) {
                processedCount++
                if (processedCount % 10 == 0) {
                    emit(AnalysisProgress.InProgress(processedCount.toFloat() / totalFrames, timestampMs))
                }
                continue
            }

            val keypoints = request.extractAndDetect(timestampMs)
            if (keypoints != null && keypoints.isNotEmpty()) {
                frames.add(
                    PoseFrame(
                        clipId = request.clipId,
                        timestampMs = timestampMs,
                        keypoints = keypoints
                    )
                )
            }

            if (frames.size >= 30) {
                poseRepository.save(frames)
                frames.clear()
            }

            processedCount++
            emit(AnalysisProgress.InProgress(processedCount.toFloat() / totalFrames, timestampMs))
        }

        if (frames.isNotEmpty()) {
            poseRepository.save(frames)
        }

        val total = poseRepository.getCachedFrameCount(request.clipId)
        emit(AnalysisProgress.Completed(total))
    }
}

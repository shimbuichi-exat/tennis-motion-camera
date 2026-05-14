package jp.idobata.tennismotioncamera.data.ml

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import jp.idobata.tennismotioncamera.domain.model.LandmarkType
import jp.idobata.tennismotioncamera.core.di.DefaultDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

// FR-201: ML Kit Pose Detection ラッパー
@Singleton
class PoseDetectorWrapper @Inject constructor(
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    private var currentMode: DetectionMode = DetectionMode.ACCURATE
    private var detector: PoseDetector = createDetector(currentMode)

    fun switchMode(mode: DetectionMode) {
        if (mode == currentMode) return
        detector.close()
        currentMode = mode
        detector = createDetector(mode)
        Timber.d("Pose detector switched to $mode")
    }

    suspend fun detect(bitmap: Bitmap): List<DetectedKeypoint> = withContext(defaultDispatcher) {
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val pose: Pose = detector.process(image).await()
            pose.allPoseLandmarks.map { landmark ->
                DetectedKeypoint(
                    type = landmark.landmarkType,
                    x = landmark.position3D.x / bitmap.width,
                    y = landmark.position3D.y / bitmap.height,
                    z = landmark.position3D.z,
                    confidence = landmark.inFrameLikelihood
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Pose detection failed")
            emptyList()
        }
    }

    fun close() {
        detector.close()
    }

    private fun createDetector(mode: DetectionMode): PoseDetector {
        return when (mode) {
            DetectionMode.FAST -> {
                val options = PoseDetectorOptions.Builder()
                    .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                    .build()
                PoseDetection.getClient(options)
            }
            DetectionMode.ACCURATE -> {
                val options = AccuratePoseDetectorOptions.Builder()
                    .setDetectorMode(AccuratePoseDetectorOptions.SINGLE_IMAGE_MODE)
                    .build()
                PoseDetection.getClient(options)
            }
        }
    }

    enum class DetectionMode { FAST, ACCURATE }

    companion object {
        const val KEYPOINT_COUNT = 33

        val SKELETON_CONNECTIONS: List<Pair<Int, Int>> = listOf(
            LandmarkType.LEFT_EAR to LandmarkType.LEFT_EYE,
            LandmarkType.LEFT_EYE to LandmarkType.NOSE,
            LandmarkType.NOSE to LandmarkType.RIGHT_EYE,
            LandmarkType.RIGHT_EYE to LandmarkType.RIGHT_EAR,
            LandmarkType.LEFT_SHOULDER to LandmarkType.RIGHT_SHOULDER,
            LandmarkType.LEFT_SHOULDER to LandmarkType.LEFT_ELBOW,
            LandmarkType.LEFT_ELBOW to LandmarkType.LEFT_WRIST,
            LandmarkType.RIGHT_SHOULDER to LandmarkType.RIGHT_ELBOW,
            LandmarkType.RIGHT_ELBOW to LandmarkType.RIGHT_WRIST,
            LandmarkType.LEFT_SHOULDER to LandmarkType.LEFT_HIP,
            LandmarkType.RIGHT_SHOULDER to LandmarkType.RIGHT_HIP,
            LandmarkType.LEFT_HIP to LandmarkType.RIGHT_HIP,
            LandmarkType.LEFT_HIP to LandmarkType.LEFT_KNEE,
            LandmarkType.LEFT_KNEE to LandmarkType.LEFT_ANKLE,
            LandmarkType.RIGHT_HIP to LandmarkType.RIGHT_KNEE,
            LandmarkType.RIGHT_KNEE to LandmarkType.RIGHT_ANKLE,
            LandmarkType.LEFT_WRIST to LandmarkType.LEFT_THUMB,
            LandmarkType.LEFT_WRIST to LandmarkType.LEFT_INDEX,
            LandmarkType.LEFT_WRIST to LandmarkType.LEFT_PINKY,
            LandmarkType.RIGHT_WRIST to LandmarkType.RIGHT_THUMB,
            LandmarkType.RIGHT_WRIST to LandmarkType.RIGHT_INDEX,
            LandmarkType.RIGHT_WRIST to LandmarkType.RIGHT_PINKY,
            LandmarkType.LEFT_ANKLE to LandmarkType.LEFT_HEEL,
            LandmarkType.LEFT_HEEL to LandmarkType.LEFT_FOOT_INDEX,
            LandmarkType.RIGHT_ANKLE to LandmarkType.RIGHT_HEEL,
            LandmarkType.RIGHT_HEEL to LandmarkType.RIGHT_FOOT_INDEX,
        )
    }
}

data class DetectedKeypoint(
    val type: Int,
    val x: Float,
    val y: Float,
    val z: Float,
    val confidence: Float
)

package jp.idobata.tennismotioncamera.domain.model

data class PoseFrame(
    val id: Long = 0,
    val clipId: String,
    val timestampMs: Long,
    val keypoints: List<Keypoint>
) {
    fun getKeypoint(type: Int): Keypoint? =
        keypoints.firstOrNull { it.type == type }
}

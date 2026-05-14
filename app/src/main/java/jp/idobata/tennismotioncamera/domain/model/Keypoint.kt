package jp.idobata.tennismotioncamera.domain.model

data class Keypoint(
    val type: Int,
    val x: Float,
    val y: Float,
    val z: Float,
    val confidence: Float
)

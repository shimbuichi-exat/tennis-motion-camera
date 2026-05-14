package jp.idobata.tennismotioncamera.domain.model

data class JointAngles(
    val entries: List<JointAngleEntry>
)

data class JointAngleEntry(
    val label: String,
    val angleDegrees: Float,
    val positionX: Float,
    val positionY: Float
)

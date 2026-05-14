package jp.idobata.tennismotioncamera.domain.model

data class AxisLines(
    val shoulderLine: LinePair?,
    val hipLine: LinePair?,
    val verticalAxis: LinePair?
)

data class LinePair(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float
)

package jp.idobata.tennismotioncamera.feature.annotation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import jp.idobata.tennismotioncamera.domain.model.AxisLines
import jp.idobata.tennismotioncamera.domain.model.LinePair

private val SHOULDER_COLOR = Color(0xFFFF4444)
private val HIP_COLOR = Color(0xFF4488FF)
private val VERTICAL_COLOR = Color(0xFF44FF44)
private const val AXIS_WIDTH = 5f

private val dashEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 8f))

// FR-203: 軸線オーバーレイ描画
@Composable
fun AxisOverlay(
    axisLines: AxisLines?,
    modifier: Modifier = Modifier
) {
    if (axisLines == null) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        axisLines.shoulderLine?.let { line ->
            drawAxisLine(line, w, h, SHOULDER_COLOR)
        }

        axisLines.hipLine?.let { line ->
            drawAxisLine(line, w, h, HIP_COLOR)
        }

        axisLines.verticalAxis?.let { line ->
            drawAxisLine(line, w, h, VERTICAL_COLOR)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAxisLine(
    line: LinePair,
    width: Float,
    height: Float,
    color: Color
) {
    drawLine(
        color = color,
        start = Offset(line.startX * width, line.startY * height),
        end = Offset(line.endX * width, line.endY * height),
        strokeWidth = AXIS_WIDTH,
        cap = StrokeCap.Round,
        pathEffect = dashEffect
    )
}

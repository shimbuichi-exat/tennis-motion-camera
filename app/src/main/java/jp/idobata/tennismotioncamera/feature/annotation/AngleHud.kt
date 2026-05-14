package jp.idobata.tennismotioncamera.feature.annotation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import jp.idobata.tennismotioncamera.domain.model.JointAngles

private val BG_COLOR = Color(0x99000000)
private val TEXT_COLOR = android.graphics.Color.WHITE
private const val BADGE_RADIUS = 20f
private const val TEXT_SIZE = 24f

// FR-204: 角度数値オーバーレイ
@Composable
fun AngleHud(
    jointAngles: JointAngles?,
    modifier: Modifier = Modifier
) {
    if (jointAngles == null || jointAngles.entries.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        for (entry in jointAngles.entries) {
            val cx = entry.positionX * w
            val cy = entry.positionY * h
            val text = "${entry.angleDegrees.toInt()}°"
            drawAngleBadge(cx, cy, text)
        }
    }
}

private fun DrawScope.drawAngleBadge(cx: Float, cy: Float, text: String) {
    drawCircle(
        color = BG_COLOR,
        radius = BADGE_RADIUS,
        center = Offset(cx, cy)
    )

    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = TEXT_COLOR
            textSize = TEXT_SIZE
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        drawText(text, cx, cy + TEXT_SIZE / 3f, paint)
    }
}

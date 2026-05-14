package jp.idobata.tennismotioncamera.feature.annotation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import jp.idobata.tennismotioncamera.domain.model.Annotation
import jp.idobata.tennismotioncamera.domain.model.NormalizedPoint
import jp.idobata.tennismotioncamera.domain.model.Stroke

// FR-109: 手描き注釈 — 注釈キャンバス
@Composable
fun AnnotationCanvas(
    clipId: String,
    existingAnnotations: List<Annotation> = emptyList(),
    isInteractive: Boolean = true,
    onSave: (List<Stroke>) -> Unit = {},
    onClearAll: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val drawingState = remember { DrawingState() }

    LaunchedEffect(existingAnnotations) {
        val allStrokes = existingAnnotations.flatMap { it.strokes }
        drawingState.loadStrokes(allStrokes)
    }

    Box(modifier = modifier.fillMaxSize()) {
        val inputModifier = if (isInteractive) {
            Modifier
                .pointerInput(drawingState.isEraser) {
                    if (drawingState.isEraser) {
                        detectTapGestures { offset ->
                            val normalized = NormalizedPoint(
                                x = offset.x / size.width,
                                y = offset.y / size.height
                            )
                            drawingState.eraseAtPoint(normalized)
                            onSave(drawingState.toStrokeList())
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val normalized = NormalizedPoint(
                                x = offset.x / size.width,
                                y = offset.y / size.height
                            )
                            drawingState.beginStroke(normalized)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val normalized = NormalizedPoint(
                                x = change.position.x / size.width,
                                y = change.position.y / size.height
                            )
                            drawingState.addPoint(normalized)
                        },
                        onDragEnd = {
                            drawingState.endStroke()
                            onSave(drawingState.toStrokeList())
                        },
                        onDragCancel = {
                            drawingState.endStroke()
                        }
                    )
                }
        } else {
            Modifier
        }

        Canvas(modifier = Modifier.fillMaxSize().then(inputModifier)) {
            val w = size.width
            val h = size.height

            drawingState.strokes.forEach { stroke ->
                val color = DrawingState.parseColor(stroke.color)
                if (stroke.points.size >= 2) {
                    for (i in 0 until stroke.points.size - 1) {
                        val start = Offset(stroke.points[i].x * w, stroke.points[i].y * h)
                        val end = Offset(stroke.points[i + 1].x * w, stroke.points[i + 1].y * h)
                        drawLine(
                            color = color,
                            start = start,
                            end = end,
                            strokeWidth = stroke.widthPx,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Draw current stroke in progress
            val current = drawingState.currentStroke
            if (current.size >= 2 && !drawingState.isEraser) {
                val color = DrawingState.parseColor(drawingState.selectedColor)
                for (i in 0 until current.size - 1) {
                    val start = Offset(current[i].x * w, current[i].y * h)
                    val end = Offset(current[i + 1].x * w, current[i + 1].y * h)
                    drawLine(
                        color = color,
                        start = start,
                        end = end,
                        strokeWidth = drawingState.selectedWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // FR-109: ツールバー — only shown in interactive mode
        if (isInteractive) {
            Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                AnnotationToolbar(
                    drawingState = drawingState,
                    onClearAll = {
                        drawingState.clearAll()
                        onClearAll()
                    }
                )
            }
        }
    }
}

package com.campus.inspection.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.campus.inspection.data.TrackPoint
import kotlin.math.max

private val mapBackground = Color(0xFFEDF5EE)
private val buildingColor = Color(0xFFD9E8DC)
private val buildingStroke = Color(0xFFB9D2BF)
private val gridColor = Color(0xFFDCE9DE)
private val routeColor = Color(0xFF0F5132)
private val startColor = Color(0xFF198754)
private val endColor = Color(0xFFCF3F3F)

@Composable
fun TrackMap(
    points: List<TrackPoint>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(mapBackground, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val gridPaint = Paint().apply {
                color = gridColor.toArgb()
                strokeWidth = 1f
                style = Paint.Style.STROKE
            }
            for (i in 1..5) {
                val x = width * i / 6f
                drawLine(gridColor, Offset(x, 0f), Offset(x, height), 1f)
            }
            for (i in 1..7) {
                val y = height * i / 8f
                drawLine(gridColor, Offset(0f, y), Offset(width, y), 1f)
            }

            drawRect(
                color = buildingColor,
                topLeft = Offset(width * 0.07f, height * 0.12f),
                size = Size(width * 0.22f, height * 0.16f)
            )
            drawRect(
                color = buildingStroke,
                topLeft = Offset(width * 0.07f, height * 0.12f),
                size = Size(width * 0.22f, height * 0.16f),
                style = Stroke(2f)
            )
            drawRect(
                color = buildingColor,
                topLeft = Offset(width * 0.62f, height * 0.18f),
                size = Size(width * 0.27f, height * 0.2f)
            )
            drawRect(
                color = buildingStroke,
                topLeft = Offset(width * 0.62f, height * 0.18f),
                size = Size(width * 0.27f, height * 0.2f),
                style = Stroke(2f)
            )
            drawRect(
                color = buildingColor,
                topLeft = Offset(width * 0.18f, height * 0.62f),
                size = Size(width * 0.3f, height * 0.18f)
            )
            drawRect(
                color = buildingStroke,
                topLeft = Offset(width * 0.18f, height * 0.62f),
                size = Size(width * 0.3f, height * 0.18f),
                style = Stroke(2f)
            )

            val labelPaint = Paint().apply {
                color = Color(0xFF4C6557).toArgb()
                textSize = 26f
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.apply {
                drawText("教学楼 A", width * 0.09f, height * 0.21f, labelPaint)
                drawText("实验楼 B", width * 0.64f, height * 0.29f, labelPaint)
                drawText("图书馆", width * 0.2f, height * 0.71f, labelPaint)
                drawText("WGS-84", width - 105f, height - 18f, labelPaint)
            }

            if (points.size < 2) {
                if (points.size == 1) {
                    val point = project(points[0], points, width, height)
                    drawCircle(endColor, radius = 12f, center = point)
                }
                return@Canvas
            }

            val minLat = points.minOf { it.latitude }
            val maxLat = points.maxOf { it.latitude }
            val minLon = points.minOf { it.longitude }
            val maxLon = points.maxOf { it.longitude }
            val span = max(max(maxLat - minLat, maxLon - minLon), 0.00035)

            val path = Path()
            points.forEachIndexed { index, point ->
                val offset = project(point, points, width, height, span)
                if (index == 0) path.moveTo(offset.x, offset.y)
                else path.lineTo(offset.x, offset.y)
            }
            drawPath(path, routeColor, style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawPath(path, Color.White, style = Stroke(width = 3f, cap = StrokeCap.Round), alpha = 0.55f)

            val start = project(points.first(), points, width, height, span)
            val end = project(points.last(), points, width, height, span)
            drawCircle(Color.White, radius = 11f, center = start)
            drawCircle(startColor, radius = 8f, center = start)
            drawCircle(Color.White, radius = 11f, center = end)
            drawCircle(endColor, radius = 8f, center = end)

            val pointPaint = Paint().apply {
                color = Color(0xFF33503F).toArgb()
                textSize = 24f
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.drawText(
                "起点",
                start.x + 14f,
                start.y - 12f,
                pointPaint
            )
            drawContext.canvas.nativeCanvas.drawText(
                "终点",
                end.x + 14f,
                end.y + 24f,
                pointPaint
            )
        }
    }
}

private fun project(
    point: TrackPoint,
    all: List<TrackPoint>,
    width: Float,
    height: Float,
    span: Double = 0.00035
): Offset {
    val minLat = all.minOf { it.latitude }
    val maxLat = all.maxOf { it.latitude }
    val minLon = all.minOf { it.longitude }
    val maxLon = all.maxOf { it.longitude }
    val latSpan = max(maxLat - minLat, span)
    val lonSpan = max(maxLon - minLon, span)
    val paddingX = width * 0.12f
    val paddingY = height * 0.14f
    val x = paddingX + ((point.longitude - minLon) / lonSpan).toFloat() * (width - paddingX * 2)
    val y = height - paddingY -
        ((point.latitude - minLat) / latSpan).toFloat() * (height - paddingY * 2)
    return Offset(x, y)
}

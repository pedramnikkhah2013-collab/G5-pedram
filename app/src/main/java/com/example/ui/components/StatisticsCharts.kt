package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DailyStatsPoint
import com.example.domain.StatisticsEngine
import com.example.domain.StatsTimeRange
import com.example.util.toPersianDigits
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

internal fun computeCleanYAxisTicks(maxValue: Int, isPercent: Boolean): List<Int> {
    if (isPercent) return listOf(0, 50, 100)
    val safeMax = max(maxValue, 1)
    return when {
        safeMax <= 3 -> listOf(0, 1, 2, 3)
        safeMax <= 4 -> listOf(0, 2, 4)
        safeMax <= 6 -> listOf(0, 2, 4, 6)
        safeMax <= 9 -> listOf(0, 3, 6, 9)
        safeMax <= 12 -> listOf(0, 4, 8, 12)
        else -> {
            val candidateSteps = listOf(5, 10, 15, 20, 25, 30, 50, 100, 200, 500, 1000)
            val chosenStep = candidateSteps.firstOrNull { it * 4 >= safeMax }
                ?: (((safeMax + 3) / 4 + 9) / 10) * 10
            val tickCount = if (chosenStep * 3 >= safeMax) 3 else 4
            (0..tickCount).map { it * chosenStep }
        }
    }
}

internal fun selectThirtyDayLabelIndices(): Set<Int> = setOf(0, 6, 12, 18, 24, 29)

@Composable
fun ChartEmptyStateBox(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("charts_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Insights,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = StatisticsEngine.EMPTY_CHARTS_MESSAGE,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CozySmoothLineChart(
    points: List<DailyStatsPoint>,
    timeRange: StatsTimeRange,
    isPercentChart: Boolean,
    lineColor: Color,
    chartTestTag: String,
    tooltipTestTag: String,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    var selectedIndex by remember(points, timeRange) { mutableStateOf<Int?>(null) }
    val revealProgress = remember(points, timeRange) { Animatable(0f) }

    LaunchedEffect(points, timeRange) {
        revealProgress.snapTo(0f)
        revealProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
        )
    }

    val yValues = remember(points, isPercentChart) {
        points.map { point ->
            if (isPercentChart) point.masteryPercent.coerceIn(0f, 100f)
            else point.reviewCount.toFloat().coerceAtLeast(0f)
        }
    }
    val maxDataInt = remember(points, isPercentChart) {
        if (isPercentChart) 100 else (points.maxOfOrNull { it.reviewCount } ?: 0)
    }
    val yTicks = remember(maxDataInt, isPercentChart) {
        computeCleanYAxisTicks(maxValue = maxDataInt, isPercent = isPercentChart)
    }
    val yMax = remember(yTicks) { yTicks.last().toFloat().coerceAtLeast(1f) }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val axisTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.52f)
    val dotCenterColor = MaterialTheme.colorScheme.surface
    val tooltipContainerColor = MaterialTheme.colorScheme.primary
    val tooltipTextColor = MaterialTheme.colorScheme.onPrimary

    val yAxisTextStyle = TextStyle(
        color = axisTextColor,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = MaterialTheme.typography.labelSmall.fontFamily
    )
    val xAxisTextStyle = TextStyle(
        color = axisTextColor,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = MaterialTheme.typography.labelSmall.fontFamily
    )

    val yLabelTexts = remember(yTicks, isPercentChart) {
        yTicks.map { tick ->
            if (isPercentChart) "${tick.toPersianDigits()}٪" else tick.toPersianDigits()
        }
    }
    val maxYLabelWidthPx = remember(yLabelTexts, yAxisTextStyle) {
        yLabelTexts.maxOfOrNull { label ->
            textMeasurer.measure(label, style = yAxisTextStyle).size.width
        } ?: 0
    }

    val chartHeight = 196.dp
    var totalWidthPx by remember { mutableStateOf(with(density) { 280.dp.toPx() }) }
    val totalHeightPx = with(density) { chartHeight.toPx() }
    val leftPadPx = with(density) { 12.dp.toPx() }
    val yLabelGapPx = with(density) { 8.dp.toPx() }
    val rightEdgePadPx = with(density) { 4.dp.toPx() }
    val yAxisReservePx = maxYLabelWidthPx.toFloat() + yLabelGapPx + rightEdgePadPx
    val plotLeftPx = leftPadPx
    val plotRightPx = (totalWidthPx - yAxisReservePx).coerceAtLeast(plotLeftPx + 40f)
    val plotTopPx = with(density) { 18.dp.toPx() }
    val xLabelAreaPx = with(density) { 26.dp.toPx() }
    val plotBottomPx = (totalHeightPx - xLabelAreaPx).coerceAtLeast(plotTopPx + 40f)
    val plotWidthPx = (plotRightPx - plotLeftPx).coerceAtLeast(1f)
    val plotHeightPx = (plotBottomPx - plotTopPx).coerceAtLeast(1f)

    val pointOffsets = remember(yValues, plotLeftPx, plotWidthPx, plotTopPx, plotHeightPx, yMax) {
        val n = yValues.size
        yValues.mapIndexed { idx, value ->
            val x = if (n <= 1) {
                plotLeftPx + plotWidthPx / 2f
            } else {
                plotLeftPx + (idx.toFloat() / (n - 1).toFloat()) * plotWidthPx
            }
            val fraction = (value / yMax).coerceIn(0f, 1f)
            val y = plotBottomPx - fraction * plotHeightPx
            Offset(x, y)
        }
    }

    val slotWidthPx = if (points.size > 1) plotWidthPx / (points.size - 1).toFloat() else plotWidthPx
    val useFullWeekdayLabels = remember(points, timeRange, slotWidthPx, xAxisTextStyle) {
        if (timeRange != StatsTimeRange.DAYS_7) false
        else {
            val maxFullW = points.maxOfOrNull {
                textMeasurer.measure(it.weekdayFull, style = xAxisTextStyle).size.width
            } ?: Int.MAX_VALUE
            maxFullW <= slotWidthPx * 0.94f
        }
    }

    val thirtyDayIndices = remember { selectThirtyDayLabelIndices() }

    fun findNearestIndex(touchX: Float): Int {
        var bestIdx = 0
        var bestDist = Float.MAX_VALUE
        pointOffsets.forEachIndexed { idx, pt ->
            val dist = abs(pt.x - touchX)
            if (dist < bestDist) {
                bestDist = dist
                bestIdx = idx
            }
        }
        return bestIdx
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight)
            .onSizeChanged { size ->
                if (size.width > 0) {
                    totalWidthPx = size.width.toFloat()
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag(chartTestTag)
                .pointerInput(pointOffsets) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startPos = down.position
                        var isHorizontalDrag = false
                        var isVerticalScroll = false
                        var completed = false

                        while (!completed) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (!isHorizontalDrag && !isVerticalScroll && !change.isConsumed) {
                                    val nearest = findNearestIndex(change.position.x)
                                    selectedIndex = if (selectedIndex == nearest) null else nearest
                                }
                                completed = true
                                } else {
                                    val dx = change.position.x - startPos.x
                                    val dy = change.position.y - startPos.y
                                    if (!isHorizontalDrag && !isVerticalScroll) {
                                        if (abs(dx) > touchSlop && abs(dx) > abs(dy)) {
                                            isHorizontalDrag = true
                                            change.consume()
                                            selectedIndex = findNearestIndex(change.position.x)
                                        } else if (abs(dy) > touchSlop && abs(dy) > abs(dx)) {
                                            isVerticalScroll = true
                                            completed = true
                                        }
                                    } else if (isHorizontalDrag) {
                                        change.consume()
                                        selectedIndex = findNearestIndex(change.position.x)
                                    }
                                }
                            }
                        }
                    }
            ) {
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                // Horizontal grid lines + Y-axis labels on the right (RTL start edge)
                yTicks.forEachIndexed { idx, tickValue ->
                    val frac = (tickValue.toFloat() / yMax).coerceIn(0f, 1f)
                    val y = plotBottomPx - frac * plotHeightPx
                    drawLine(
                        color = if (tickValue == 0) gridLineColor.copy(alpha = 0.85f) else gridLineColor,
                        start = Offset(plotLeftPx, y),
                        end = Offset(plotRightPx, y),
                        strokeWidth = if (tickValue == 0) 1.5.dp.toPx() else 1.dp.toPx(),
                        pathEffect = if (tickValue == 0) null else dashEffect
                    )

                    val label = yLabelTexts[idx]
                    val measured = textMeasurer.measure(label, style = yAxisTextStyle)
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(
                            x = plotRightPx + yLabelGapPx,
                            y = (y - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height)
                        )
                    )
                }

                // X-axis labels
                val xLabelTopY = plotBottomPx + with(density) { 6.dp.toPx() }
                points.forEachIndexed { idx, pt ->
                    val label: String? = when (timeRange) {
                        StatsTimeRange.DAYS_7 ->
                            if (useFullWeekdayLabels) pt.weekdayFull else pt.weekdayCompact
                        StatsTimeRange.DAYS_30 ->
                            if (idx in thirtyDayIndices) pt.jalaliDayNumberPersian else null
                    }
                    if (label != null) {
                        val measured = textMeasurer.measure(label, style = xAxisTextStyle)
                        val centerX = pointOffsets[idx].x
                        val drawX = (centerX - measured.size.width / 2f)
                            .coerceIn(0f, (plotRightPx - measured.size.width).coerceAtLeast(0f))
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(drawX, xLabelTopY)
                        )
                    }
                }

                // Monotonic cubic Bezier smooth curve + soft vertical gradient fill
                val linePath = buildMonotonicCubicPath(
                    points = pointOffsets,
                    plotTop = plotTopPx,
                    plotBottom = plotBottomPx
                )
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(pointOffsets.last().x, plotBottomPx)
                    lineTo(pointOffsets.first().x, plotBottomPx)
                    close()
                }

                val revealRight = plotLeftPx + (plotWidthPx + with(density) { 8.dp.toPx() }) * revealProgress.value
                clipRect(
                    left = 0f,
                    top = 0f,
                    right = revealRight,
                    bottom = plotBottomPx + with(density) { 10.dp.toPx() }
                ) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.28f),
                                lineColor.copy(alpha = 0.03f)
                            ),
                            startY = plotTopPx,
                            endY = plotBottomPx
                        )
                    )

                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Vertical guide for selected point
                    selectedIndex?.let { selIdx ->
                        if (selIdx in pointOffsets.indices) {
                            val selPt = pointOffsets[selIdx]
                            drawLine(
                                color = lineColor.copy(alpha = 0.45f),
                                start = Offset(selPt.x, plotTopPx),
                                end = Offset(selPt.x, plotBottomPx),
                                strokeWidth = 1.4.dp.toPx(),
                                pathEffect = dashEffect
                            )
                        }
                    }

                    // Dots on every day
                    val outerRadius = if (timeRange == StatsTimeRange.DAYS_7) 4.8.dp.toPx() else 3.0.dp.toPx()
                    val innerRadius = if (timeRange == StatsTimeRange.DAYS_7) 2.2.dp.toPx() else 1.2.dp.toPx()
                    pointOffsets.forEachIndexed { idx, pt ->
                        val isSelected = selectedIndex == idx
                        if (isSelected) {
                            drawCircle(
                                color = lineColor.copy(alpha = 0.22f),
                                radius = 10.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = lineColor,
                                radius = 6.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = dotCenterColor,
                                radius = 2.6.dp.toPx(),
                                center = pt
                            )
                        } else {
                            drawCircle(
                                color = lineColor,
                                radius = outerRadius,
                                center = pt
                            )
                            drawCircle(
                                color = dotCenterColor,
                                radius = innerRadius,
                                center = pt
                            )
                        }
                    }
                }
            }

            // Floating interactive tooltip anchored in physical coordinates regardless of RTL
            val activeIdx = selectedIndex
            if (activeIdx != null && activeIdx in points.indices) {
                val point = points[activeIdx]
                val anchor = pointOffsets[activeIdx]
                var tooltipWidthPx by remember { mutableStateOf(with(density) { 140.dp.toPx().roundToInt() }) }
                val offsetX = (anchor.x - tooltipWidthPx / 2f)
                    .roundToInt()
                    .coerceIn(0, (totalWidthPx.roundToInt() - tooltipWidthPx).coerceAtLeast(0))
                val preferBelow = anchor.y < with(density) { 58.dp.toPx() }
                val offsetY = if (preferBelow) {
                    (anchor.y + with(density) { 12.dp.toPx() }).roundToInt()
                } else {
                    (anchor.y - with(density) { 52.dp.toPx() }).roundToInt().coerceAtLeast(0)
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = AbsoluteAlignment.TopLeft
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tooltipContainerColor,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .absoluteOffset { IntOffset(offsetX, offsetY) }
                            .onSizeChanged { size ->
                                if (size.width > 0) tooltipWidthPx = size.width
                            }
                            .testTag(tooltipTestTag)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = point.tooltipDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = tooltipTextColor.copy(alpha = 0.88f),
                                maxLines = 1
                            )
                            val valueLine = if (isPercentChart) {
                                val pct = point.masteryPercent.roundToInt().toPersianDigits()
                                if (point.reviewCount == 0) {
                                    "${pct}٪ (بدون مرور)"
                                } else {
                                    "${pct}٪ تسلط (${point.easyOrMediumCount.toPersianDigits()} از ${point.reviewCount.toPersianDigits()})"
                                }
                            } else {
                                "${point.reviewCount.toPersianDigits()} مرور"
                            }
                            Text(
                                text = valueLine,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = tooltipTextColor,
                                maxLines = 1
                            )
                        }
                    }
            }
        }
    }
}

private fun buildMonotonicCubicPath(
    points: List<Offset>,
    plotTop: Float,
    plotBottom: Float
): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].x, points[0].y)
    if (points.size == 1) return path
    if (points.size == 2) {
        val midX = (points[0].x + points[1].x) / 2f
        path.cubicTo(midX, points[0].y, midX, points[1].y, points[1].x, points[1].y)
        return path
    }

    val n = points.size
    val slopes = FloatArray(n - 1)
    for (i in 0 until n - 1) {
        val dx = (points[i + 1].x - points[i].x).coerceAtLeast(0.001f)
        slopes[i] = (points[i + 1].y - points[i].y) / dx
    }

    val tangents = FloatArray(n)
    tangents[0] = slopes[0]
    tangents[n - 1] = slopes[n - 2]
    for (i in 1 until n - 1) {
        val sPrev = slopes[i - 1]
        val sNext = slopes[i]
        if (sPrev * sNext <= 0f) {
            // Clamp extrema/flat transitions to zero slope so curves never dip below zero line
            tangents[i] = 0f
        } else {
            val avg = (sPrev + sNext) * 0.5f
            val limit = 3f * minOf(abs(sPrev), abs(sNext))
            tangents[i] = avg.coerceIn(-limit, limit)
        }
    }

    for (i in 0 until n - 1) {
        val p0 = points[i]
        val p1 = points[i + 1]
        val dx = p1.x - p0.x
        val cp1y = (p0.y + tangents[i] * dx / 3f).coerceIn(plotTop, plotBottom)
        val cp2y = (p1.y - tangents[i + 1] * dx / 3f).coerceIn(plotTop, plotBottom)
        path.cubicTo(
            p0.x + dx / 3f,
            cp1y,
            p1.x - dx / 3f,
            cp2y,
            p1.x,
            p1.y
        )
    }
    return path
}

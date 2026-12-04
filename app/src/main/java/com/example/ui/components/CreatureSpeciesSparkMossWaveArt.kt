package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin

internal fun DrawScope.drawSparkFox(
    stage: Int,
    cx: Float,
    cy: Float,
    unit: Float,
    anchor: CreatureAnchorSpec,
    idleWave: Float,
    shimmer: Float
) {
    val s = stage.coerceIn(2, 6)
    val sway = sin(idleWave.toDouble()).toFloat()
    val earWiggle = sin((idleWave + 0.6f).toDouble()).toFloat() * 4.5f
    val outline = Color(0xFF8C3E2D)
    val furTop = Color(0xFFFFC89E)
    val furMid = Color(0xFFFF9671)
    val furShadow = Color(0xFFEE6C5C)
    val cream = Color(0xFFFFF7EA)
    val gold = Color(0xFFFFE07D)

    val headCy = anchor.headCenterY
    val headRx = anchor.headRx
    val headRy = anchor.headRx * 0.88f
    val bodyRx = anchor.bodyRx
    val bodyRy = anchor.bodyRy

    // 1. Fluffy Flame Tail(s) attached behind hip
    val tailCount = when {
        s >= 5 -> 3
        s == 4 -> 2
        else -> 1
    }
    val tailScale = when (s) {
        2 -> 0.58f
        3 -> 0.84f
        4 -> 0.96f
        5 -> 1.08f
        else -> 1.20f
    }
    val tailBase = Offset(cx + bodyRx * 0.56f, cy + bodyRy * 0.38f)
    for (t in 0 until tailCount) {
        val spreadDeg = (t - (tailCount - 1) / 2f) * 22f + sway * (6f + t * 2f)
        rotate(degrees = spreadDeg, pivot = tailBase) {
            val len = unit * 1.18f * tailScale
            val wid = unit * 0.44f * tailScale
            val flamePath = Path().apply {
                moveTo(tailBase.x, tailBase.y)
                cubicTo(
                    tailBase.x + wid * 0.9f, tailBase.y - len * 0.15f,
                    tailBase.x + wid * 1.15f, tailBase.y - len * 0.72f,
                    tailBase.x + wid * 0.35f, tailBase.y - len
                )
                cubicTo(
                    tailBase.x + wid * 0.10f, tailBase.y - len * 0.74f,
                    tailBase.x - wid * 0.12f, tailBase.y - len * 0.40f,
                    tailBase.x - wid * 0.10f, tailBase.y + unit * 0.08f
                )
                close()
            }
            drawPath(
                path = flamePath,
                brush = Brush.verticalGradient(
                    colors = listOf(gold, furMid, furShadow),
                    startY = tailBase.y - len,
                    endY = tailBase.y
                )
            )
            drawPath(flamePath, outline.copy(alpha = 0.75f), style = Stroke(unit * 0.032f, join = StrokeJoin.Round))

            // Fluffy cream-gold inner flame tip (signature at Kid+)
            if (s >= 3) {
                val corePath = Path().apply {
                    moveTo(tailBase.x + wid * 0.18f, tailBase.y - len * 0.28f)
                    cubicTo(
                        tailBase.x + wid * 0.65f, tailBase.y - len * 0.45f,
                        tailBase.x + wid * 0.68f, tailBase.y - len * 0.78f,
                        tailBase.x + wid * 0.33f, tailBase.y - len * 0.92f
                    )
                    cubicTo(
                        tailBase.x + wid * 0.14f, tailBase.y - len * 0.68f,
                        tailBase.x + wid * 0.08f, tailBase.y - len * 0.48f,
                        tailBase.x + wid * 0.18f, tailBase.y - len * 0.28f
                    )
                    close()
                }
                drawPath(corePath, cream.copy(alpha = 0.88f))
            }
        }
    }

    // 2. Seated Fox Haunches (Teen+ for taller, sleeker fox silhouette)
    if (s >= 4) {
        drawOval(
            brush = Brush.verticalGradient(listOf(furMid, furShadow)),
            topLeft = Offset(cx - bodyRx * 1.06f, cy + bodyRy * 0.14f),
            size = Size(bodyRx * 0.72f, bodyRy * 0.74f)
        )
        drawOval(
            brush = Brush.verticalGradient(listOf(furMid, furShadow)),
            topLeft = Offset(cx + bodyRx * 0.34f, cy + bodyRy * 0.14f),
            size = Size(bodyRx * 0.72f, bodyRy * 0.74f)
        )
    }

    // 3. Chubby Fox Torso
    val torsoTop = cy - bodyRy * 0.30f
    val torsoPath = Path().apply {
        moveTo(cx, torsoTop)
        cubicTo(
            cx + bodyRx * 0.85f, torsoTop,
            cx + bodyRx * 1.05f, cy + bodyRy * 0.40f,
            cx + bodyRx * 0.72f, cy + bodyRy * 0.82f
        )
        cubicTo(
            cx + bodyRx * 0.35f, cy + bodyRy * 0.96f,
            cx - bodyRx * 0.35f, cy + bodyRy * 0.96f,
            cx - bodyRx * 0.72f, cy + bodyRy * 0.82f
        )
        cubicTo(
            cx - bodyRx * 1.05f, cy + bodyRy * 0.40f,
            cx - bodyRx * 0.85f, torsoTop,
            cx, torsoTop
        )
        close()
    }
    drawPath(
        torsoPath,
        brush = Brush.radialGradient(
            colors = listOf(furTop, furMid, furShadow),
            center = Offset(cx - bodyRx * 0.2f, cy),
            radius = bodyRx * 1.5f
        )
    )
    drawPath(torsoPath, outline, style = Stroke(unit * 0.036f, join = StrokeJoin.Round))

    // Cream fox belly & fluffy chest ruff
    val ruffScale = if (s >= 5) 1.18f else if (s >= 3) 1.0f else 0.78f
    drawOval(
        color = cream,
        topLeft = Offset(cx - bodyRx * 0.50f * ruffScale, cy - bodyRy * 0.06f),
        size = Size(bodyRx * 1.00f * ruffScale, bodyRy * 0.78f)
    )
    if (s >= 3) {
        // Fluffy chest tufts
        val neckY = anchor.neckY
        listOf(-0.22f, 0f, 0.22f).forEachIndexed { idx, dx ->
            val r = unit * (if (idx == 1) 0.16f else 0.12f) * ruffScale
            drawCircle(cream, radius = r, center = Offset(cx + bodyRx * dx, neckY + unit * 0.05f))
        }
    }
    if (s >= 4) {
        drawStarDot(Offset(cx, cy + bodyRy * 0.28f), unit * 0.11f, gold.copy(alpha = 0.85f * shimmer))
    }

    // Little tucked front fox paws
    val pawY = cy + bodyRy * 0.72f
    listOf(-1f, 1f).forEach { dir ->
        val px = cx + dir * bodyRx * 0.34f
        drawOval(
            color = cream,
            topLeft = Offset(px - unit * 0.13f, pawY - unit * 0.09f),
            size = Size(unit * 0.26f, unit * 0.19f)
        )
        drawOval(
            color = outline.copy(alpha = 0.65f),
            topLeft = Offset(px - unit * 0.13f, pawY - unit * 0.09f),
            size = Size(unit * 0.26f, unit * 0.19f),
            style = Stroke(unit * 0.025f)
        )
    }

    // 4. Symmetrical Lightning-Shaped Fox Ears (Baby = gentle stubby lightning tip; Kid+ = crisp lightning notch)
    listOf(-1f, 1f).forEach { dir ->
        val pivot = Offset(cx + dir * headRx * 0.48f, headCy - headRy * 0.56f)
        rotate(degrees = dir * earWiggle, pivot = pivot) {
            val earH = headRy * when (s) {
                2 -> 0.76f
                3 -> 0.96f
                4 -> 1.06f
                else -> 1.14f
            }
            val earPath = Path().apply {
                moveTo(pivot.x - dir * headRx * 0.22f, pivot.y + headRy * 0.16f)
                if (s >= 3) {
                    // Outer edge with signature curved lightning zig-zag
                    cubicTo(
                        pivot.x + dir * headRx * 0.12f, pivot.y - earH * 0.18f,
                        pivot.x + dir * headRx * 0.44f, pivot.y - earH * 0.34f,
                        pivot.x + dir * headRx * 0.46f, pivot.y - earH * 0.46f
                    )
                    lineTo(pivot.x + dir * headRx * 0.26f, pivot.y - earH * 0.48f)
                    lineTo(pivot.x + dir * headRx * 0.54f, pivot.y - earH * 1.02f)
                    lineTo(pivot.x + dir * headRx * 0.02f, pivot.y - earH * 0.58f)
                    lineTo(pivot.x + dir * headRx * 0.16f, pivot.y - earH * 0.54f)
                    cubicTo(
                        pivot.x - dir * headRx * 0.04f, pivot.y - earH * 0.30f,
                        pivot.x - dir * headRx * 0.14f, pivot.y - earH * 0.10f,
                        pivot.x - dir * headRx * 0.22f, pivot.y + headRy * 0.16f
                    )
                } else {
                    // Baby rounded ear with gentle lightning tip
                    cubicTo(
                        pivot.x + dir * headRx * 0.24f, pivot.y - earH * 0.28f,
                        pivot.x + dir * headRx * 0.36f, pivot.y - earH * 0.78f,
                        pivot.x + dir * headRx * 0.22f, pivot.y - earH * 0.96f
                    )
                    cubicTo(
                        pivot.x - dir * headRx * 0.02f, pivot.y - earH * 0.68f,
                        pivot.x - dir * headRx * 0.16f, pivot.y - earH * 0.22f,
                        pivot.x - dir * headRx * 0.22f, pivot.y + headRy * 0.16f
                    )
                }
                close()
            }
            drawPath(
                earPath,
                brush = Brush.verticalGradient(
                    colors = listOf(gold, furMid),
                    startY = pivot.y - earH,
                    endY = pivot.y
                )
            )
            drawPath(earPath, outline, style = Stroke(unit * 0.034f, join = StrokeJoin.Round))

            // Warm cream inner ear accent
            drawOval(
                color = cream.copy(alpha = 0.82f),
                topLeft = Offset(
                    pivot.x + (if (dir < 0) -headRx * 0.08f else -headRx * 0.04f),
                    pivot.y - earH * 0.42f
                ),
                size = Size(headRx * 0.16f, earH * 0.34f)
            )
        }
    }

    // 5. Fox Head with Fluffy Cheek Tufts
    val headPath = Path().apply {
        moveTo(cx, headCy - headRy)
        cubicTo(
            cx + headRx * 0.72f, headCy - headRy,
            cx + headRx * 1.02f, headCy - headRy * 0.25f,
            cx + headRx * 1.08f, headCy + headRy * 0.18f
        )
        // Cheek fluff tuft right
        lineTo(cx + headRx * 0.92f, headCy + headRy * 0.36f)
        lineTo(cx + headRx * 1.02f, headCy + headRy * 0.50f)
        cubicTo(
            cx + headRx * 0.72f, headCy + headRy * 0.94f,
            cx + headRx * 0.28f, headCy + headRy * 1.02f,
            cx, headCy + headRy * 1.00f
        )
        cubicTo(
            cx - headRx * 0.28f, headCy + headRy * 1.02f,
            cx - headRx * 0.72f, headCy + headRy * 0.94f,
            cx - headRx * 1.02f, headCy + headRy * 0.50f
        )
        // Cheek fluff tuft left
        lineTo(cx - headRx * 0.92f, headCy + headRy * 0.36f)
        lineTo(cx - headRx * 1.08f, headCy + headRy * 0.18f)
        cubicTo(
            cx - headRx * 1.02f, headCy - headRy * 0.25f,
            cx - headRx * 0.72f, headCy - headRy,
            cx, headCy - headRy
        )
        close()
    }
    drawPath(
        headPath,
        brush = Brush.radialGradient(
            colors = listOf(furTop, furMid, furShadow),
            center = Offset(cx - headRx * 0.25f, headCy - headRy * 0.30f),
            radius = headRx * 1.55f
        )
    )
    // Cream lower cheek-muzzle mask (classic kawaii fox face!)
    drawOval(
        color = cream,
        topLeft = Offset(cx - headRx * 0.80f, headCy + headRy * 0.06f),
        size = Size(headRx * 1.60f, headRy * 0.88f)
    )
    drawPath(headPath, outline, style = Stroke(unit * 0.036f, join = StrokeJoin.Round))

    // Soft forehead highlight & Grown/Legendary forehead spark gem
    drawOval(
        color = Color.White.copy(alpha = 0.32f),
        topLeft = Offset(cx - headRx * 0.42f, headCy - headRy * 0.80f),
        size = Size(headRx * 0.48f, headRy * 0.22f)
    )
    if (s >= 5) {
        drawStarDot(Offset(cx, headCy - headRy * 0.56f), unit * 0.10f, gold)
    }
}

internal fun DrawScope.drawMossSpirit(
    stage: Int,
    cx: Float,
    cy: Float,
    unit: Float,
    anchor: CreatureAnchorSpec,
    idleWave: Float,
    shimmer: Float
) {
    val s = stage.coerceIn(2, 6)
    val sway = sin(idleWave.toDouble()).toFloat()
    val outline = Color(0xFF2F5B43)
    val mossLight = Color(0xFFA6E3B0)
    val mossMid = Color(0xFF5FB886)
    val mossDeep = Color(0xFF3A8560)
    val bodyCream = Color(0xFFF3FAEA)
    val bodyShade = Color(0xFFD3E7C6)
    val wood = Color(0xFF9E7051)
    val sakura = Color(0xFFFFB5C8)
    val pollen = Color(0xFFE9FF7A)

    val shellRx = anchor.bodyRx
    val shellRy = anchor.bodyRy
    val shellBottomY = cy + shellRy * 0.72f
    val shellTopY = cy - shellRy * 0.86f
    val headCy = anchor.headCenterY
    val headRx = anchor.headRx
    val headRy = headRx * 0.90f

    // 1. Living Sprout / Sapling / Flowering Tree growing from the back of the mossy shell!
    val treeBaseX = cx + shellRx * 0.14f
    val treeBaseY = shellTopY + shellRy * 0.18f
    rotate(degrees = sway * 2.5f, pivot = Offset(treeBaseX, treeBaseY)) {
        if (s == 2) {
            // Baby: simple cute 2-leaf sprout on back
            drawLine(
                color = mossDeep,
                start = Offset(treeBaseX, treeBaseY + unit * 0.04f),
                end = Offset(treeBaseX, treeBaseY - unit * 0.24f),
                strokeWidth = unit * 0.07f,
                cap = StrokeCap.Round
            )
            rotate(-28f, Offset(treeBaseX, treeBaseY - unit * 0.22f)) {
                drawOval(mossLight, Offset(treeBaseX - unit * 0.28f, treeBaseY - unit * 0.30f), Size(unit * 0.28f, unit * 0.14f))
                drawOval(outline, Offset(treeBaseX - unit * 0.28f, treeBaseY - unit * 0.30f), Size(unit * 0.28f, unit * 0.14f), style = Stroke(unit * 0.025f))
            }
            rotate(28f, Offset(treeBaseX, treeBaseY - unit * 0.22f)) {
                drawOval(mossMid, Offset(treeBaseX, treeBaseY - unit * 0.30f), Size(unit * 0.28f, unit * 0.14f))
                drawOval(outline, Offset(treeBaseX, treeBaseY - unit * 0.30f), Size(unit * 0.28f, unit * 0.14f), style = Stroke(unit * 0.025f))
            }
        } else {
            // Kid -> Legendary: growing wooden trunk & lush layered canopy behind head
            val treeH = unit * (0.34f + (s - 3) * 0.14f)
            val trunkW = unit * (0.12f + (s - 3) * 0.03f)
            drawRoundRect(
                color = wood,
                topLeft = Offset(treeBaseX - trunkW / 2f, treeBaseY - treeH),
                size = Size(trunkW, treeH + unit * 0.10f),
                cornerRadius = CornerRadius(trunkW * 0.4f, trunkW * 0.4f)
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(treeBaseX - trunkW / 2f, treeBaseY - treeH),
                size = Size(trunkW, treeH + unit * 0.10f),
                cornerRadius = CornerRadius(trunkW * 0.4f, trunkW * 0.4f),
                style = Stroke(unit * 0.025f)
            )
            val canopyR = unit * (0.24f + (s - 3) * 0.07f)
            val canopyC = Offset(treeBaseX, treeBaseY - treeH)
            drawCircle(mossDeep, radius = canopyR * 0.85f, center = Offset(canopyC.x - canopyR * 0.65f, canopyC.y + canopyR * 0.22f))
            drawCircle(mossMid, radius = canopyR * 0.85f, center = Offset(canopyC.x + canopyR * 0.65f, canopyC.y + canopyR * 0.22f))
            drawCircle(
                brush = Brush.radialGradient(listOf(mossLight, mossMid, mossDeep), Offset(canopyC.x - canopyR * 0.25f, canopyC.y - canopyR * 0.25f), canopyR * 1.4f),
                radius = canopyR,
                center = canopyC
            )
            drawCircle(outline, radius = canopyR, center = canopyC, style = Stroke(unit * 0.028f))

            if (s >= 4) {
                // Flower buds / blossoms in canopy
                drawCircle(sakura, radius = unit * 0.065f, center = Offset(canopyC.x - canopyR * 0.45f, canopyC.y - canopyR * 0.15f))
                drawCircle(Color(0xFFFFF2A6), radius = unit * 0.06f, center = Offset(canopyC.x + canopyR * 0.40f, canopyC.y - canopyR * 0.22f))
            }
            if (s >= 5) {
                drawCircle(sakura, radius = unit * 0.07f, center = Offset(canopyC.x + canopyR * 0.10f, canopyC.y + canopyR * 0.15f))
                drawCircle(Color(0xFFFFF2A6).copy(alpha = shimmer), radius = unit * 0.055f, center = Offset(canopyC.x - canopyR * 0.72f, canopyC.y + canopyR * 0.18f))
            }
        }
    }

    // 2. Domed Mossy Turtle Shell (horizontal dome clearly distinct from upright blobs)
    val shellPath = Path().apply {
        moveTo(cx - shellRx, shellBottomY - shellRy * 0.22f)
        cubicTo(
            cx - shellRx * 1.04f, shellTopY + shellRy * 0.18f,
            cx - shellRx * 0.50f, shellTopY,
            cx + shellRx * 0.08f, shellTopY
        )
        cubicTo(
            cx + shellRx * 0.72f, shellTopY,
            cx + shellRx * 1.06f, shellTopY + shellRy * 0.28f,
            cx + shellRx, shellBottomY - shellRy * 0.18f
        )
        cubicTo(
            cx + shellRx * 0.60f, shellBottomY + shellRy * 0.04f,
            cx - shellRx * 0.50f, shellBottomY + shellRy * 0.04f,
            cx - shellRx, shellBottomY - shellRy * 0.22f
        )
        close()
    }
    drawPath(
        shellPath,
        brush = Brush.radialGradient(
            colors = listOf(mossLight, mossMid, mossDeep),
            center = Offset(cx + shellRx * 0.10f, shellTopY + shellRy * 0.30f),
            radius = shellRx * 1.35f
        )
    )
    // Soft mossy rim scallop along bottom of shell
    drawArc(
        color = mossLight.copy(alpha = 0.75f),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - shellRx * 0.72f, shellTopY + shellRy * 0.14f),
        size = Size(shellRx * 1.44f, shellRy * 0.62f),
        style = Stroke(unit * 0.045f, cap = StrokeCap.Round)
    )
    drawPath(shellPath, outline, style = Stroke(unit * 0.036f, join = StrokeJoin.Round))

    // Tiny decorative shell mushroom/flower at Grown+
    if (s >= 5) {
        drawCircle(sakura, radius = unit * 0.06f, center = Offset(cx + shellRx * 0.62f, shellBottomY - shellRy * 0.42f))
        drawCircle(Color(0xFFFFF3B0), radius = unit * 0.03f, center = Offset(cx + shellRx * 0.62f, shellBottomY - shellRy * 0.42f))
    }

    // 3. Cream Tortoise-Deer Underbelly & 4 Sturdy Little Feet
    drawOval(
        brush = Brush.verticalGradient(listOf(bodyCream, bodyShade)),
        topLeft = Offset(cx - shellRx * 0.86f, shellBottomY - shellRy * 0.34f),
        size = Size(shellRx * 1.72f, shellRy * 0.48f)
    )
    listOf(-0.62f, -0.22f, 0.24f, 0.62f).forEach { fx ->
        val footX = cx + shellRx * fx
        val footY = shellBottomY - unit * 0.02f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(bodyCream, mossMid)),
            topLeft = Offset(footX - unit * 0.11f, footY - unit * 0.06f),
            size = Size(unit * 0.22f, unit * 0.24f),
            cornerRadius = CornerRadius(unit * 0.09f, unit * 0.09f)
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(footX - unit * 0.11f, footY - unit * 0.06f),
            size = Size(unit * 0.22f, unit * 0.24f),
            cornerRadius = CornerRadius(unit * 0.09f, unit * 0.09f),
            style = Stroke(unit * 0.028f)
        )
    }

    // 4. Deer-Spirit Neck & Round Chubby Head emerging cleanly on front-left/center of shell
    if (s >= 4) {
        // Taller graceful deer-spirit neck at Teen+
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(bodyCream, bodyShade)),
            topLeft = Offset(cx - headRx * 0.42f, headCy + headRy * 0.30f),
            size = Size(headRx * 0.84f, shellBottomY - headCy - headRy * 0.40f),
            cornerRadius = CornerRadius(unit * 0.16f, unit * 0.16f)
        )
    }

    // Floppy leaf-shaped deer ears attached cleanly on both sides of head
    listOf(-1f, 1f).forEach { dir ->
        val earPivot = Offset(cx + dir * headRx * 0.82f, headCy - headRy * 0.18f)
        rotate(degrees = dir * (18f + sway * 4f), pivot = earPivot) {
            val earPath = Path().apply {
                moveTo(earPivot.x, earPivot.y)
                cubicTo(
                    earPivot.x + dir * unit * 0.24f, earPivot.y - unit * 0.14f,
                    earPivot.x + dir * unit * 0.46f, earPivot.y + unit * 0.02f,
                    earPivot.x + dir * unit * 0.44f, earPivot.y + unit * 0.16f
                )
                cubicTo(
                    earPivot.x + dir * unit * 0.24f, earPivot.y + unit * 0.22f,
                    earPivot.x + dir * unit * 0.06f, earPivot.y + unit * 0.12f,
                    earPivot.x, earPivot.y
                )
                close()
            }
            drawPath(earPath, mossMid)
            drawPath(earPath, outline, style = Stroke(unit * 0.028f, join = StrokeJoin.Round))
        }
    }

    // Cute wooden deer antlers starting at Teen (stage 4+)
    if (s >= 4) {
        listOf(-1f, 1f).forEach { dir ->
            val antBase = Offset(cx + dir * headRx * 0.42f, headCy - headRy * 0.78f)
            val antTop = Offset(cx + dir * headRx * 0.62f, headCy - headRy * (1.22f + (s - 4) * 0.10f))
            drawLine(wood, antBase, antTop, strokeWidth = unit * 0.065f, cap = StrokeCap.Round)
            if (s >= 5) {
                val branchEnd = Offset(antTop.x - dir * unit * 0.13f, antTop.y + unit * 0.10f)
                drawLine(wood, Offset((antBase.x + antTop.x) * 0.5f, (antBase.y + antTop.y) * 0.5f), branchEnd, strokeWidth = unit * 0.05f, cap = StrokeCap.Round)
                drawCircle(sakura, radius = unit * 0.055f, center = antTop)
            }
        }
    }

    // Chubby Deer-Spirit Head
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(bodyCream, bodyShade),
            center = Offset(cx - headRx * 0.2f, headCy - headRy * 0.2f),
            radius = headRx * 1.35f
        ),
        topLeft = Offset(cx - headRx, headCy - headRy),
        size = Size(headRx * 2f, headRy * 2f)
    )
    drawOval(
        color = outline,
        topLeft = Offset(cx - headRx, headCy - headRy),
        size = Size(headRx * 2f, headRy * 2f),
        style = Stroke(unit * 0.036f)
    )

    // Drifting forest fireflies around Moss
    val ffAlpha = (0.55f + 0.45f * shimmer).coerceIn(0f, 1f)
    drawCircle(pollen.copy(alpha = ffAlpha), radius = unit * 0.045f, center = Offset(cx - shellRx * 0.96f, cy - shellRy * (0.45f + sway * 0.08f)))
    drawCircle(pollen.copy(alpha = ffAlpha * 0.85f), radius = unit * 0.040f, center = Offset(cx + shellRx * 0.96f, cy - shellRy * (0.30f - sway * 0.08f)))
}

internal fun DrawScope.drawWaveJellyWhale(
    stage: Int,
    cx: Float,
    cy: Float,
    unit: Float,
    anchor: CreatureAnchorSpec,
    idleWave: Float,
    shimmer: Float
) {
    val s = stage.coerceIn(2, 6)
    val sway = sin(idleWave.toDouble()).toFloat()
    val finFlap = sin((idleWave + 0.5f).toDouble()).toFloat() * 10f
    val outline = Color(0xFF1F6387)
    val iceTop = Color(0xFFEAFCFF)
    val aquaMid = Color(0xFF91E5FA)
    val oceanDeep = Color(0xFF56BBE5)
    val lavenderVeil = Color(0xFFCBB2FE)
    val seafoam = Color(0xFFA6F5E8)

    val rx = anchor.bodyRx
    val ry = anchor.bodyRy
    val bellBottomY = cy + ry * 0.34f

    // 1. Undulating Translucent Jellyfish Tentacles (NO legs, purely flowing ocean ribbons!)
    val tentacleCount = (s + 1).coerceIn(3, 7)
    val tentacleLen = unit * (0.36f + (s - 2) * 0.10f)
    for (i in 0 until tentacleCount) {
        val ratio = i / (tentacleCount - 1).coerceAtLeast(1).toFloat()
        val startX = cx - rx * 0.58f + rx * 1.16f * ratio
        val phaseShift = sin((idleWave + i * 0.9f).toDouble()).toFloat()
        val ribbonColor = if (i % 2 == 0) aquaMid.copy(alpha = 0.72f) else lavenderVeil.copy(alpha = 0.70f)
        val tentPath = Path().apply {
            moveTo(startX, bellBottomY - unit * 0.04f)
            cubicTo(
                startX + phaseShift * unit * 0.22f, bellBottomY + tentacleLen * 0.35f,
                startX - phaseShift * unit * 0.22f, bellBottomY + tentacleLen * 0.70f,
                startX + phaseShift * unit * 0.14f, bellBottomY + tentacleLen
            )
        }
        drawPath(
            path = tentPath,
            color = ribbonColor,
            style = Stroke(width = unit * (0.095f - (i % 2) * 0.02f), cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.65f * shimmer),
            radius = unit * 0.045f,
            center = Offset(startX + phaseShift * unit * 0.14f, bellBottomY + tentacleLen)
        )
    }

    // 2. Inner Bioluminescent Jellyfish Skirt / Veil (Teen+)
    if (s >= 4) {
        drawOval(
            color = lavenderVeil.copy(alpha = 0.42f),
            topLeft = Offset(cx - rx * 0.74f, bellBottomY - ry * 0.26f),
            size = Size(rx * 1.48f, ry * 0.54f)
        )
    }

    // 3. Symmetrical Swimming Whale Flippers attached cleanly at sides (NO ears!)
    val finW = unit * (0.34f + (s - 2) * 0.05f)
    val finH = unit * (0.19f + (s - 2) * 0.03f)
    listOf(-1f, 1f).forEach { dir ->
        val pivot = Offset(cx + dir * rx * 0.86f, cy + ry * 0.06f)
        rotate(degrees = dir * (16f + finFlap), pivot = pivot) {
            val finPath = Path().apply {
                moveTo(pivot.x, pivot.y - finH * 0.35f)
                cubicTo(
                    pivot.x + dir * finW * 0.70f, pivot.y - finH * 0.60f,
                    pivot.x + dir * finW * 1.10f, pivot.y + finH * 0.20f,
                    pivot.x + dir * finW * 0.72f, pivot.y + finH * 0.65f
                )
                cubicTo(
                    pivot.x + dir * finW * 0.32f, pivot.y + finH * 0.72f,
                    pivot.x, pivot.y + finH * 0.32f,
                    pivot.x, pivot.y - finH * 0.35f
                )
                close()
            }
            drawPath(
                finPath,
                brush = Brush.horizontalGradient(listOf(seafoam, aquaMid))
            )
            drawPath(finPath, outline, style = Stroke(unit * 0.030f, join = StrokeJoin.Round))
        }
    }

    // 4. Streamlined Chubby Jelly-Whale Dome with Scalloped Frill Rim
    val domePath = Path().apply {
        moveTo(cx - rx, bellBottomY - ry * 0.08f)
        cubicTo(
            cx - rx * 1.04f, cy - ry * 0.96f,
            cx - rx * 0.42f, cy - ry * 1.12f,
            cx, cy - ry * 1.10f
        )
        cubicTo(
            cx + rx * 0.42f, cy - ry * 1.12f,
            cx + rx * 1.04f, cy - ry * 0.96f,
            cx + rx, bellBottomY - ry * 0.08f
        )
        // Scalloped jellyfish bell bottom rim
        val waves = 4
        val step = (rx * 2f) / waves
        for (i in waves downTo 1) {
            val xEnd = cx - rx + step * (i - 1)
            val xMid = cx - rx + step * (i - 0.5f)
            quadraticTo(xMid, bellBottomY + unit * 0.14f, xEnd, bellBottomY - ry * 0.08f)
        }
        close()
    }
    drawPath(
        domePath,
        brush = Brush.radialGradient(
            colors = listOf(iceTop, aquaMid, oceanDeep),
            center = Offset(cx - rx * 0.22f, cy - ry * 0.45f),
            radius = rx * 1.55f
        )
    )
    drawPath(domePath, outline, style = Stroke(unit * 0.036f, join = StrokeJoin.Round))

    // Translucent sea-foam cream whale belly crescent
    drawOval(
        color = iceTop.copy(alpha = 0.72f),
        topLeft = Offset(cx - rx * 0.62f, cy - ry * 0.04f),
        size = Size(rx * 1.24f, ry * 0.36f)
    )

    // Glossy water-drop highlight on dome
    drawOval(
        color = Color.White.copy(alpha = 0.62f * shimmer),
        topLeft = Offset(cx - rx * 0.56f, cy - ry * 0.86f),
        size = Size(rx * 0.44f, ry * 0.22f)
    )

    // Pearl brow crest (Teen+) & floating bubbles
    if (s >= 4) {
        drawCircle(Color(0xFFFFF6CC), radius = unit * 0.075f, center = Offset(cx, cy - ry * 0.72f))
        drawCircle(outline.copy(alpha = 0.5f), radius = unit * 0.075f, center = Offset(cx, cy - ry * 0.72f), style = Stroke(unit * 0.02f))
    }
    if (s >= 5) {
        drawStarDot(Offset(cx, cy + ry * 0.16f), unit * 0.10f, Color(0xFFFFF4B8).copy(alpha = shimmer))
    }
    drawCircle(
        color = iceTop.copy(alpha = 0.80f * shimmer),
        radius = unit * 0.06f,
        center = Offset(cx - rx * 0.92f, cy - ry * (0.65f + sway * 0.12f))
    )
    drawCircle(
        color = iceTop.copy(alpha = 0.65f * shimmer),
        radius = unit * 0.045f,
        center = Offset(cx + rx * 0.94f, cy - ry * (0.52f - sway * 0.10f))
    )
}

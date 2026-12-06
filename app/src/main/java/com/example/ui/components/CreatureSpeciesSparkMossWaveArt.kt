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
    val swayCos = kotlin.math.cos(idleWave.toDouble()).toFloat()
    val strokeW = unit * 0.034f
    val outline = Color(0xFF2D5640)
    val mossGlow = Color(0xFFC5F2C7)
    val mossLight = Color(0xFF9BE0A7)
    val mossMid = Color(0xFF56B27F)
    val mossDeep = Color(0xFF337A57)
    val veinColor = Color(0xFFE0F9DC)
    val bodyHighlight = Color(0xFFFAFEF4)
    val bodyCream = Color(0xFFEFF8E3)
    val bodyShade = Color(0xFFCEE3C1)
    val earBlush = Color(0xFFFFCAD4)
    val woodLight = Color(0xFFB2815D)
    val woodDark = Color(0xFF7D5337)
    val sakura = Color(0xFFFFAEC4)
    val sakuraSoft = Color(0xFFFFD9E4)
    val blossomGold = Color(0xFFFFEA8A)
    val skyPetal = Color(0xFFA7DCFF)
    val mushroomCap = Color(0xFFFF856D)
    val mushroomCapAlt = Color(0xFFFFB56B)
    val pollen = Color(0xFFE9FF82)

    val shellRx = anchor.bodyRx
    val shellRy = anchor.bodyRy
    val shellBottomY = cy + shellRy * 0.72f
    val shellTopY = cy - shellRy * 0.86f
    val headCy = anchor.headCenterY
    val headRx = anchor.headRx
    val headRy = headRx * 0.91f

    fun drawLittleBlossom(center: Offset, petalR: Float, petalColor: Color, centerColor: Color = blossomGold) {
        for (i in 0 until 5) {
            val angle = -kotlin.math.PI / 2.0 + i * (2.0 * kotlin.math.PI / 5.0)
            val px = center.x + (petalR * 0.86f * kotlin.math.cos(angle)).toFloat()
            val py = center.y + (petalR * 0.86f * kotlin.math.sin(angle)).toFloat()
            drawCircle(petalColor, radius = petalR * 0.62f, center = Offset(px, py))
        }
        drawCircle(centerColor, radius = petalR * 0.45f, center = center)
    }

    fun drawTinyMushroom(base: Offset, stemH: Float, capRx: Float, capColor: Color) {
        val stemW = capRx * 0.66f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(bodyHighlight, bodyShade)),
            topLeft = Offset(base.x - stemW * 0.5f, base.y - stemH),
            size = Size(stemW, stemH + unit * 0.02f),
            cornerRadius = CornerRadius(stemW * 0.4f, stemW * 0.4f)
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(base.x - stemW * 0.5f, base.y - stemH),
            size = Size(stemW, stemH + unit * 0.02f),
            cornerRadius = CornerRadius(stemW * 0.4f, stemW * 0.4f),
            style = Stroke(strokeW * 0.72f, join = StrokeJoin.Round)
        )
        val capPath = Path().apply {
            val capY = base.y - stemH * 0.78f
            moveTo(base.x - capRx, capY)
            cubicTo(
                base.x - capRx * 0.95f, capY - capRx * 1.15f,
                base.x + capRx * 0.95f, capY - capRx * 1.15f,
                base.x + capRx, capY
            )
            quadraticTo(base.x, capY + capRx * 0.25f, base.x - capRx, capY)
            close()
        }
        drawPath(capPath, capColor)
        drawPath(capPath, outline, style = Stroke(strokeW * 0.72f, join = StrokeJoin.Round))
        drawCircle(bodyHighlight.copy(alpha = 0.92f), radius = capRx * 0.20f, center = Offset(base.x - capRx * 0.34f, base.y - stemH * 0.78f - capRx * 0.38f))
        drawCircle(bodyHighlight.copy(alpha = 0.88f), radius = capRx * 0.15f, center = Offset(base.x + capRx * 0.28f, base.y - stemH * 0.78f - capRx * 0.48f))
    }

    // 1. Living Sprout / Blossoming Spirit Tree on the back of the mossy shell
    val treeBaseX = cx + shellRx * 0.16f
    val treeBaseY = shellTopY + shellRy * 0.20f
    rotate(degrees = sway * 2.8f, pivot = Offset(treeBaseX, treeBaseY)) {
        if (s == 2) {
            // Baby: tender curved stem with 3 plump dewy leaves + tiny blossom bud
            val stemPath = Path().apply {
                moveTo(treeBaseX, treeBaseY + unit * 0.04f)
                quadraticTo(treeBaseX - unit * 0.03f, treeBaseY - unit * 0.14f, treeBaseX + unit * 0.02f, treeBaseY - unit * 0.28f)
            }
            drawPath(stemPath, mossDeep, style = Stroke(unit * 0.068f, cap = StrokeCap.Round))
            drawPath(stemPath, outline, style = Stroke(strokeW * 0.75f, cap = StrokeCap.Round))

            val sproutTip = Offset(treeBaseX + unit * 0.02f, treeBaseY - unit * 0.26f)
            rotate(-34f, sproutTip) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(mossGlow, mossMid)),
                    topLeft = Offset(sproutTip.x - unit * 0.28f, sproutTip.y - unit * 0.08f),
                    size = Size(unit * 0.28f, unit * 0.15f)
                )
                drawOval(outline, Offset(sproutTip.x - unit * 0.28f, sproutTip.y - unit * 0.08f), Size(unit * 0.28f, unit * 0.15f), style = Stroke(strokeW * 0.75f))
            }
            rotate(32f, sproutTip) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(mossLight, mossDeep)),
                    topLeft = Offset(sproutTip.x, sproutTip.y - unit * 0.08f),
                    size = Size(unit * 0.28f, unit * 0.15f)
                )
                drawOval(outline, Offset(sproutTip.x, sproutTip.y - unit * 0.08f), Size(unit * 0.28f, unit * 0.15f), style = Stroke(strokeW * 0.75f))
            }
            drawCircle(sakura, radius = unit * 0.065f, center = Offset(sproutTip.x, sproutTip.y - unit * 0.06f))
            drawCircle(outline, radius = unit * 0.065f, center = Offset(sproutTip.x, sproutTip.y - unit * 0.06f), style = Stroke(strokeW * 0.6f))
        } else {
            // Stages 3..6: organic curved wooden trunk + fluffy layered blossoming tree canopy
            val treeH = unit * (0.34f + (s - 3) * 0.12f)
            val trunkW = unit * (0.13f + (s - 3) * 0.025f)
            val trunkTopY = treeBaseY - treeH
            val trunkPath = Path().apply {
                moveTo(treeBaseX - trunkW * 0.78f, treeBaseY + unit * 0.08f)
                cubicTo(
                    treeBaseX - trunkW * 0.42f, treeBaseY - treeH * 0.35f,
                    treeBaseX - trunkW * 0.36f, treeBaseY - treeH * 0.78f,
                    treeBaseX - trunkW * 0.40f, trunkTopY
                )
                lineTo(treeBaseX + trunkW * 0.40f, trunkTopY)
                cubicTo(
                    treeBaseX + trunkW * 0.42f, treeBaseY - treeH * 0.72f,
                    treeBaseX + trunkW * 0.50f, treeBaseY - treeH * 0.32f,
                    treeBaseX + trunkW * 0.85f, treeBaseY + unit * 0.08f
                )
                close()
            }
            drawPath(trunkPath, Brush.horizontalGradient(listOf(woodLight, woodDark), startX = treeBaseX - trunkW, endX = treeBaseX + trunkW))
            drawPath(trunkPath, outline, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))

            // Side branch at Teen+
            if (s >= 4) {
                drawLine(
                    color = woodDark,
                    start = Offset(treeBaseX + trunkW * 0.15f, treeBaseY - treeH * 0.48f),
                    end = Offset(treeBaseX + trunkW * 1.45f, treeBaseY - treeH * 0.74f),
                    strokeWidth = trunkW * 0.46f,
                    cap = StrokeCap.Round
                )
            }

            val canopyR = unit * (0.24f + (s - 3) * 0.06f)
            val canopyC = Offset(treeBaseX, trunkTopY)

            // Legendary soft golden canopy halo
            if (s == 6) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(blossomGold.copy(alpha = 0.36f * shimmer), Color.Transparent),
                        center = canopyC,
                        radius = canopyR * 1.65f
                    ),
                    radius = canopyR * 1.65f,
                    center = canopyC
                )
            }

            val puffOffsets = if (s >= 5) {
                listOf(
                    Triple(-0.82f, 0.24f, 0.76f),
                    Triple(0.84f, 0.22f, 0.78f),
                    Triple(-0.46f, -0.36f, 0.78f),
                    Triple(0.48f, -0.32f, 0.76f),
                    Triple(0f, -0.10f, 1.02f)
                )
            } else {
                listOf(
                    Triple(-0.68f, 0.22f, 0.78f),
                    Triple(0.68f, 0.22f, 0.78f),
                    Triple(0f, -0.06f, 0.98f)
                )
            }
            puffOffsets.forEach { (ox, oy, rScale) ->
                val pc = Offset(canopyC.x + canopyR * ox, canopyC.y + canopyR * oy)
                val pr = canopyR * rScale
                drawCircle(outline, radius = pr + strokeW * 0.45f, center = pc)
            }
            puffOffsets.forEach { (ox, oy, rScale) ->
                val pc = Offset(canopyC.x + canopyR * ox, canopyC.y + canopyR * oy)
                val pr = canopyR * rScale
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(mossGlow, mossLight, mossMid, mossDeep),
                        center = Offset(pc.x - pr * 0.28f, pc.y - pr * 0.32f),
                        radius = pr * 1.45f
                    ),
                    radius = pr,
                    center = pc
                )
            }
            // Delicate leafy highlight arcs inside canopy
            drawArc(
                color = mossGlow.copy(alpha = 0.65f),
                startAngle = 205f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(canopyC.x - canopyR * 0.72f, canopyC.y - canopyR * 0.76f),
                size = Size(canopyR * 1.2f, canopyR * 0.8f),
                style = Stroke(strokeW * 0.7f, cap = StrokeCap.Round)
            )

            // Blossoms on tree canopy scaling cleanly from Kid -> Legendary
            drawLittleBlossom(Offset(canopyC.x - canopyR * 0.42f, canopyC.y - canopyR * 0.16f), unit * 0.055f, sakura)
            if (s >= 4) {
                drawLittleBlossom(Offset(canopyC.x + canopyR * 0.44f, canopyC.y - canopyR * 0.24f), unit * 0.058f, sakuraSoft)
                drawLittleBlossom(Offset(canopyC.x + canopyR * 0.12f, canopyC.y + canopyR * 0.18f), unit * 0.052f, sakura)
            }
            if (s >= 5) {
                drawLittleBlossom(Offset(canopyC.x - canopyR * 0.76f, canopyC.y + canopyR * 0.20f), unit * 0.054f, sakuraSoft)
                drawLittleBlossom(Offset(canopyC.x + canopyR * 0.78f, canopyC.y + canopyR * 0.14f), unit * 0.056f, sakura)
            }
            if (s == 6) {
                drawLittleBlossom(Offset(canopyC.x, canopyC.y - canopyR * 0.56f), unit * 0.062f, Color(0xFFFFD1E0))
                drawStarDot(Offset(canopyC.x - canopyR * 0.18f, canopyC.y - canopyR * 0.36f), unit * 0.055f, blossomGold.copy(alpha = shimmer))
                drawStarDot(Offset(canopyC.x + canopyR * 0.56f, canopyC.y - canopyR * 0.42f), unit * 0.050f, Color.White.copy(alpha = shimmer))
            }
        }
    }

    // 2. Soft Rounded Mossy Shell with Fluffy Scalloped Texture & Leaf Veins
    val shellPath = Path().apply {
        moveTo(cx - shellRx * 0.96f, shellBottomY - shellRy * 0.24f)
        cubicTo(
            cx - shellRx * 1.02f, shellTopY + shellRy * 0.14f,
            cx - shellRx * 0.48f, shellTopY - shellRy * 0.02f,
            cx + shellRx * 0.08f, shellTopY
        )
        cubicTo(
            cx + shellRx * 0.68f, shellTopY,
            cx + shellRx * 1.04f, shellTopY + shellRy * 0.24f,
            cx + shellRx * 0.98f, shellBottomY - shellRy * 0.20f
        )
        cubicTo(
            cx + shellRx * 0.58f, shellBottomY + shellRy * 0.04f,
            cx - shellRx * 0.52f, shellBottomY + shellRy * 0.04f,
            cx - shellRx * 0.96f, shellBottomY - shellRy * 0.24f
        )
        close()
    }
    drawPath(
        shellPath,
        brush = Brush.radialGradient(
            colors = listOf(mossGlow, mossLight, mossMid, mossDeep),
            center = Offset(cx + shellRx * 0.04f, shellTopY + shellRy * 0.28f),
            radius = shellRx * 1.38f
        )
    )

    // Fluffy scalloped moss clusters nestled smoothly along shell upper/side dome
    listOf(
        Triple(0.32f, 0.28f, 0.16f),
        Triple(0.56f, 0.36f, 0.15f),
        Triple(0.76f, 0.50f, 0.13f),
        Triple(-0.56f, 0.40f, 0.14f)
    ).forEach { (xr, yr, rr) ->
        drawCircle(
            brush = Brush.radialGradient(
                listOf(mossGlow.copy(alpha = 0.72f), mossLight.copy(alpha = 0.10f)),
                center = Offset(cx + shellRx * xr, shellTopY + shellRy * yr),
                radius = shellRx * rr
            ),
            radius = shellRx * rr,
            center = Offset(cx + shellRx * xr, shellTopY + shellRy * yr)
        )
    }

    // Soft leaf-vein botanical curves across the mossy shell
    val veinMid = Path().apply {
        moveTo(cx + shellRx * 0.08f, shellTopY + shellRy * 0.16f)
        quadraticTo(cx + shellRx * 0.46f, shellTopY + shellRy * 0.42f, cx + shellRx * 0.80f, shellBottomY - shellRy * 0.34f)
    }
    drawPath(veinMid, veinColor.copy(alpha = 0.38f), style = Stroke(strokeW * 0.72f, cap = StrokeCap.Round))
    drawLine(
        color = veinColor.copy(alpha = 0.34f),
        start = Offset(cx + shellRx * 0.38f, shellTopY + shellRy * 0.36f),
        end = Offset(cx + shellRx * 0.58f, shellTopY + shellRy * 0.24f),
        strokeWidth = strokeW * 0.56f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = veinColor.copy(alpha = 0.34f),
        start = Offset(cx + shellRx * 0.56f, shellTopY + shellRy * 0.49f),
        end = Offset(cx + shellRx * 0.78f, shellTopY + shellRy * 0.38f),
        strokeWidth = strokeW * 0.56f,
        cap = StrokeCap.Round
    )

    drawPath(shellPath, outline, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Cute flowers & spotted mushrooms on mossy shell (increasing beauty across stages!)
    drawLittleBlossom(Offset(cx + shellRx * 0.54f, shellBottomY - shellRy * 0.40f), unit * 0.056f, sakura)
    if (s >= 3) {
        drawTinyMushroom(
            base = Offset(cx + shellRx * 0.72f, shellBottomY - shellRy * 0.30f),
            stemH = unit * 0.095f,
            capRx = unit * 0.095f,
            capColor = mushroomCap
        )
        drawLittleBlossom(Offset(cx + shellRx * 0.44f, shellBottomY - shellRy * 0.58f), unit * 0.046f, skyPetal)
    }
    if (s >= 4) {
        drawTinyMushroom(
            base = Offset(cx + shellRx * 0.58f, shellBottomY - shellRy * 0.24f),
            stemH = unit * 0.068f,
            capRx = unit * 0.068f,
            capColor = mushroomCapAlt
        )
    }
    if (s >= 5) {
        drawLittleBlossom(Offset(cx - shellRx * 0.62f, shellBottomY - shellRy * 0.42f), unit * 0.054f, Color(0xFFFFD8E6))
    }

    // 3. Cream Tortoise-Fawn Underbelly & 4 Cozy Rounded Feet
    val bellyPath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                offset = Offset(cx - shellRx * 0.84f, shellBottomY - shellRy * 0.34f),
                size = Size(shellRx * 1.68f, shellRy * 0.46f)
            )
        )
    }
    drawPath(bellyPath, Brush.verticalGradient(listOf(bodyCream, bodyShade)))
    drawPath(bellyPath, outline.copy(alpha = 0.78f), style = Stroke(strokeW * 0.78f))

    listOf(-0.60f, -0.22f, 0.24f, 0.62f).forEach { fx ->
        val footX = cx + shellRx * fx
        val footY = shellBottomY - unit * 0.02f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(bodyCream, mossMid)),
            topLeft = Offset(footX - unit * 0.115f, footY - unit * 0.06f),
            size = Size(unit * 0.23f, unit * 0.23f),
            cornerRadius = CornerRadius(unit * 0.105f, unit * 0.105f)
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(footX - unit * 0.115f, footY - unit * 0.06f),
            size = Size(unit * 0.23f, unit * 0.23f),
            cornerRadius = CornerRadius(unit * 0.105f, unit * 0.105f),
            style = Stroke(strokeW * 0.82f)
        )
    }

    // 4. Graceful Neck (Teen+) + Natural Fawn Ears + Properly Attached Antlers
    if (s >= 4) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(bodyCream, bodyShade)),
            topLeft = Offset(cx - headRx * 0.40f, headCy + headRy * 0.30f),
            size = Size(headRx * 0.80f, shellBottomY - headCy - headRy * 0.38f),
            cornerRadius = CornerRadius(unit * 0.16f, unit * 0.16f)
        )
    }

    // Soft natural rounded fawn ears (NO awkward floating leaf-ears!)
    listOf(-1f, 1f).forEach { dir ->
        val earBase = Offset(cx + dir * headRx * 0.78f, headCy - headRy * 0.26f)
        rotate(degrees = dir * (28f + sway * 2.5f), pivot = earBase) {
            val earPath = Path().apply {
                moveTo(earBase.x - dir * unit * 0.04f, earBase.y + unit * 0.06f)
                cubicTo(
                    earBase.x + dir * unit * 0.14f, earBase.y - unit * 0.20f,
                    earBase.x + dir * unit * 0.34f, earBase.y - unit * 0.18f,
                    earBase.x + dir * unit * 0.32f, earBase.y + unit * 0.04f
                )
                cubicTo(
                    earBase.x + dir * unit * 0.26f, earBase.y + unit * 0.15f,
                    earBase.x + dir * unit * 0.08f, earBase.y + unit * 0.14f,
                    earBase.x - dir * unit * 0.04f, earBase.y + unit * 0.06f
                )
                close()
            }
            drawPath(earPath, Brush.verticalGradient(listOf(bodyHighlight, bodyShade)))
            drawPath(earPath, outline, style = Stroke(strokeW * 0.88f, join = StrokeJoin.Round))

            // Soft rosy-blush inner ear hollow
            drawOval(
                color = earBlush.copy(alpha = 0.72f),
                topLeft = Offset(
                    earBase.x + (if (dir > 0) unit * 0.08f else -unit * 0.24f),
                    earBase.y - unit * 0.06f
                ),
                size = Size(unit * 0.16f, unit * 0.11f)
            )
        }
    }

    // Natural smoothly-curved wooden antlers properly rooted to the head (Stage 4+ Teen/Grown/Legendary)
    if (s >= 4) {
        listOf(-1f, 1f).forEach { dir ->
            val root = Offset(cx + dir * headRx * 0.42f, headCy - headRy * 0.74f)
            val tip = Offset(cx + dir * headRx * 0.68f, headCy - headRy * (1.26f + (s - 4) * 0.08f))
            val ctrl = Offset(cx + dir * headRx * 0.46f, headCy - headRy * 1.06f)
            val mainBranch = Path().apply {
                moveTo(root.x, root.y + unit * 0.04f)
                quadraticTo(ctrl.x, ctrl.y, tip.x, tip.y)
            }
            // Outline underneath + warm wood fill on top for a clean, seamlessly attached look
            drawPath(mainBranch, outline, style = Stroke(unit * 0.105f, cap = StrokeCap.Round))
            drawPath(mainBranch, woodLight, style = Stroke(unit * 0.062f, cap = StrokeCap.Round))

            if (s >= 5) {
                val forkOrigin = Offset((root.x + tip.x) * 0.52f, (root.y + tip.y) * 0.50f)
                val forkEnd = Offset(forkOrigin.x - dir * unit * 0.14f, forkOrigin.y - unit * 0.12f)
                drawLine(outline, forkOrigin, forkEnd, strokeWidth = unit * 0.085f, cap = StrokeCap.Round)
                drawLine(woodLight, forkOrigin, forkEnd, strokeWidth = unit * 0.048f, cap = StrokeCap.Round)
                drawLittleBlossom(tip, unit * 0.046f, sakura)
            } else {
                // Tiny spring leaf bud on Teen antler
                drawCircle(mossLight, radius = unit * 0.045f, center = tip)
                drawCircle(outline, radius = unit * 0.045f, center = tip, style = Stroke(strokeW * 0.55f))
            }
            if (s == 6) {
                drawStarDot(Offset(tip.x + dir * unit * 0.02f, tip.y - unit * 0.08f), unit * 0.055f, blossomGold.copy(alpha = shimmer))
            }
        }
    }

    // 5. Soft, Chubby Rounded Forest-Spirit Head
    val headPath = Path().apply {
        moveTo(cx, headCy - headRy)
        cubicTo(
            cx + headRx * 0.72f, headCy - headRy,
            cx + headRx * 1.02f, headCy - headRy * 0.34f,
            cx + headRx * 1.02f, headCy + headRy * 0.16f
        )
        cubicTo(
            cx + headRx * 1.02f, headCy + headRy * 0.74f,
            cx + headRx * 0.58f, headCy + headRy * 1.00f,
            cx, headCy + headRy * 1.00f
        )
        cubicTo(
            cx - headRx * 0.58f, headCy + headRy * 1.00f,
            cx - headRx * 1.02f, headCy + headRy * 0.74f,
            cx - headRx * 1.02f, headCy + headRy * 0.16f
        )
        cubicTo(
            cx - headRx * 1.02f, headCy - headRy * 0.34f,
            cx - headRx * 0.72f, headCy - headRy,
            cx, headCy - headRy
        )
        close()
    }
    drawPath(
        headPath,
        brush = Brush.radialGradient(
            colors = listOf(bodyHighlight, bodyCream, bodyShade),
            center = Offset(cx - headRx * 0.24f, headCy - headRy * 0.28f),
            radius = headRx * 1.45f
        )
    )
    // Soft mint-moss brow crest on forehead
    drawOval(
        color = mossGlow.copy(alpha = 0.45f),
        topLeft = Offset(cx - headRx * 0.36f, headCy - headRy * 0.86f),
        size = Size(headRx * 0.72f, headRy * 0.24f)
    )
    if (s >= 5) {
        drawLittleBlossom(Offset(cx, headCy - headRy * 0.72f), unit * 0.042f, sakura)
    }
    drawPath(headPath, outline, style = Stroke(strokeW, join = StrokeJoin.Round))

    // 6. Calm Drifting Forest Fireflies with Warm Halo
    val fireflies = listOf(
        Triple(-0.98f, -0.46f, 0.08f),
        Triple(1.02f, -0.30f, -0.07f),
        Triple(-0.78f, -0.96f, 0.06f)
    ) + if (s >= 4) listOf(Triple(0.86f, -0.86f, -0.05f)) else emptyList()

    fireflies.forEachIndexed { idx, (fx, fy, amp) ->
        val phase = if (idx % 2 == 0) sway else swayCos
        val pos = Offset(cx + shellRx * fx + phase * unit * 0.05f, cy + shellRy * (fy + phase * amp))
        val alpha = (0.58f + 0.42f * shimmer).coerceIn(0f, 1f)
        drawCircle(
            brush = Brush.radialGradient(listOf(pollen.copy(alpha = alpha * 0.55f), Color.Transparent), pos, unit * 0.13f),
            radius = unit * 0.13f,
            center = pos
        )
        drawCircle(pollen.copy(alpha = alpha), radius = unit * 0.042f, center = pos)
        drawCircle(Color.White.copy(alpha = alpha * 0.9f), radius = unit * 0.018f, center = pos)
    }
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

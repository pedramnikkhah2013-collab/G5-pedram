package com.example.ui.components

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

internal fun DrawScope.drawStarOwlCat(
    stage: Int,
    cx: Float,
    cy: Float,
    unit: Float,
    anchor: CreatureAnchorSpec,
    idleWave: Float,
    shimmer: Float
) {
    val s = stage.coerceIn(2, 6)
    val wingFlap = sin((idleWave + 0.3f).toDouble()).toFloat() * 7f
    val earSway = sin(idleWave.toDouble()).toFloat() * 3.5f
    val outline = Color(0xFF392E78)
    val furTop = Color(0xFFCCBFFF)
    val furMid = Color(0xFF9382EA)
    val furDeep = Color(0xFF6453C4)
    val wingDark = Color(0xFF7B6AE0)
    val moonCream = Color(0xFFF7F2FF)
    val starGold = Color(0xFFFFE17D)

    val headCy = anchor.headCenterY
    val headRx = anchor.headRx
    val headRy = headRx * 0.90f
    val bodyRx = anchor.bodyRx
    val bodyRy = anchor.bodyRy

    // 1. Tufted Owl-Cat Tail Feathers (visible Teen+)
    if (s >= 4) {
        val tailBase = Offset(cx + bodyRx * 0.45f, cy + bodyRy * 0.56f)
        rotate(degrees = 16f + sin(idleWave.toDouble()).toFloat() * 5f, pivot = tailBase) {
            listOf(-14f, 0f, 14f).forEach { deg ->
                rotate(deg, tailBase) {
                    drawOval(
                        color = furDeep,
                        topLeft = Offset(tailBase.x - unit * 0.08f, tailBase.y - unit * 0.04f),
                        size = Size(unit * 0.36f, unit * 0.16f)
                    )
                }
            }
        }
    }

    // 2. Symmetrical Layered Feathered Owl Wings attached cleanly to shoulders
    val wingW = unit * (0.30f + (s - 2) * 0.07f)
    val wingH = bodyRy * (0.72f + (s - 2) * 0.07f)
    listOf(-1f, 1f).forEach { dir ->
        val pivot = Offset(cx + dir * bodyRx * 0.82f, cy - bodyRy * 0.14f)
        rotate(degrees = dir * (10f + wingFlap), pivot = pivot) {
            val wingPath = Path().apply {
                moveTo(pivot.x, pivot.y - wingH * 0.25f)
                cubicTo(
                    pivot.x + dir * wingW * 0.85f, pivot.y - wingH * 0.38f,
                    pivot.x + dir * wingW * 1.15f, pivot.y + wingH * 0.28f,
                    pivot.x + dir * wingW * 0.52f, pivot.y + wingH * 0.84f
                )
                cubicTo(
                    pivot.x + dir * wingW * 0.16f, pivot.y + wingH * 0.94f,
                    pivot.x - dir * wingW * 0.05f, pivot.y + wingH * 0.44f,
                    pivot.x, pivot.y - wingH * 0.25f
                )
                close()
            }
            drawPath(
                wingPath,
                brush = Brush.verticalGradient(listOf(wingDark, furDeep))
            )
            drawPath(wingPath, outline, style = Stroke(unit * 0.030f, join = StrokeJoin.Round))

            // Layered feather scallop markings on wings (Kid+)
            if (s >= 3) {
                drawArc(
                    color = furTop.copy(alpha = 0.72f),
                    startAngle = if (dir > 0) 290f else 130f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(pivot.x + (if (dir > 0) wingW * 0.12f else -wingW * 0.68f), pivot.y + wingH * 0.12f),
                    size = Size(wingW * 0.56f, wingH * 0.44f),
                    style = Stroke(unit * 0.025f, cap = StrokeCap.Round)
                )
            }
            if (s >= 5) {
                drawCircle(
                    color = starGold.copy(alpha = shimmer),
                    radius = unit * 0.04f,
                    center = Offset(pivot.x + dir * wingW * 0.55f, pivot.y + wingH * 0.34f)
                )
            }
        }
    }

    // 3. Plump Owl-Cat Torso + Tiny Owl-Cat Feet
    val torsoTop = cy - bodyRy * 0.45f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(furTop, furMid, furDeep),
            center = Offset(cx - bodyRx * 0.2f, cy),
            radius = bodyRx * 1.45f
        ),
        topLeft = Offset(cx - bodyRx, torsoTop),
        size = Size(bodyRx * 2f, bodyRy * 1.38f)
    )
    drawOval(
        color = outline,
        topLeft = Offset(cx - bodyRx, torsoTop),
        size = Size(bodyRx * 2f, bodyRy * 1.38f),
        style = Stroke(unit * 0.036f)
    )

    // Moonlit cream tummy with starry speckles
    drawOval(
        color = moonCream,
        topLeft = Offset(cx - bodyRx * 0.62f, cy - bodyRy * 0.14f),
        size = Size(bodyRx * 1.24f, bodyRy * 0.88f)
    )
    if (s >= 3) {
        drawStarDot(Offset(cx, cy + bodyRy * 0.24f), unit * 0.11f, starGold)
    }
    if (s >= 4) {
        drawCircle(furMid.copy(alpha = 0.55f), radius = unit * 0.038f, center = Offset(cx - bodyRx * 0.30f, cy + bodyRy * 0.12f))
        drawCircle(furMid.copy(alpha = 0.55f), radius = unit * 0.038f, center = Offset(cx + bodyRx * 0.30f, cy + bodyRy * 0.12f))
    }

    // Tiny golden owl-cat toes at bottom
    val feetY = torsoTop + bodyRy * 1.34f
    listOf(-1f, 1f).forEach { dir ->
        val fx = cx + dir * bodyRx * 0.32f
        drawOval(starGold, Offset(fx - unit * 0.11f, feetY - unit * 0.05f), Size(unit * 0.22f, unit * 0.12f))
        drawOval(outline, Offset(fx - unit * 0.11f, feetY - unit * 0.05f), Size(unit * 0.22f, unit * 0.12f), style = Stroke(unit * 0.024f))
    }

    // 4. Feathered Owl-Cat Ear Tufts attached cleanly to brow
    listOf(-1f, 1f).forEach { dir ->
        val pivot = Offset(cx + dir * headRx * 0.52f, headCy - headRy * 0.62f)
        rotate(degrees = dir * (12f + earSway), pivot = pivot) {
            val tuftH = headRy * (0.48f + (s - 2) * 0.10f)
            val tuftPath = Path().apply {
                moveTo(pivot.x - dir * headRx * 0.20f, pivot.y + headRy * 0.12f)
                cubicTo(
                    pivot.x + dir * headRx * 0.05f, pivot.y - tuftH * 0.40f,
                    pivot.x + dir * headRx * 0.32f, pivot.y - tuftH * 0.88f,
                    pivot.x + dir * headRx * 0.26f, pivot.y - tuftH
                )
                cubicTo(
                    pivot.x + dir * headRx * 0.06f, pivot.y - tuftH * 0.68f,
                    pivot.x + dir * headRx * 0.22f, pivot.y - tuftH * 0.25f,
                    pivot.x + dir * headRx * 0.24f, pivot.y + headRy * 0.20f
                )
                close()
            }
            drawPath(tuftPath, furDeep)
            drawPath(tuftPath, outline, style = Stroke(unit * 0.030f, join = StrokeJoin.Round))
        }
    }

    // 5. Owl-Cat Head + Heart-Shaped Moonlit Owl Facial Disc
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(furTop, furMid, furDeep),
            center = Offset(cx - headRx * 0.2f, headCy - headRy * 0.2f),
            radius = headRx * 1.4f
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

    // Classic owl heart-shaped facial disc
    val discTop = headCy - headRy * 0.62f
    val discPath = Path().apply {
        moveTo(cx, headCy - headRy * 0.36f)
        cubicTo(
            cx + headRx * 0.34f, discTop - headRy * 0.18f,
            cx + headRx * 0.92f, headCy - headRy * 0.28f,
            cx + headRx * 0.82f, headCy + headRy * 0.36f
        )
        cubicTo(
            cx + headRx * 0.65f, headCy + headRy * 0.80f,
            cx + headRx * 0.20f, headCy + headRy * 0.88f,
            cx, headCy + headRy * 0.84f
        )
        cubicTo(
            cx - headRx * 0.20f, headCy + headRy * 0.88f,
            cx - headRx * 0.65f, headCy + headRy * 0.80f,
            cx - headRx * 0.82f, headCy + headRy * 0.36f
        )
        cubicTo(
            cx - headRx * 0.92f, headCy - headRy * 0.28f,
            cx - headRx * 0.34f, discTop - headRy * 0.18f,
            cx, headCy - headRy * 0.36f
        )
        close()
    }
    drawPath(discPath, moonCream)
    drawPath(discPath, furMid.copy(alpha = 0.45f), style = Stroke(unit * 0.022f))

    // Moon crest on forehead (Grown+)
    if (s >= 5) {
        drawCircle(starGold, radius = unit * 0.085f, center = Offset(cx, headCy - headRy * 0.66f))
        drawCircle(furMid, radius = unit * 0.062f, center = Offset(cx + unit * 0.035f, headCy - headRy * 0.69f))
    }
}

internal fun DrawScope.drawShadowGhostCat(
    stage: Int,
    cx: Float,
    cy: Float,
    unit: Float,
    anchor: CreatureAnchorSpec,
    idleWave: Float,
    shimmer: Float
) {
    val s = stage.coerceIn(2, 6)
    val floatWave = sin(idleWave.toDouble()).toFloat()
    val tailWave = sin((idleWave + 0.8f).toDouble()).toFloat()
    val outline = Color(0xFF3E3069)
    val ghostTop = Color(0xFFEDE4FC)
    val ghostMid = Color(0xFFB7A1E5)
    val ghostDeep = Color(0xFF7B65B2)
    val mistHem = Color(0xFFF6F0FF)
    val pawPink = Color(0xFFFF9AB8)
    val crescent = Color(0xFFEBB8FF)

    val headCy = anchor.headCenterY
    val headRx = anchor.headRx
    val headRy = headRx * 0.88f
    val rx = anchor.bodyRx
    val ry = anchor.bodyRy
    val hemY = cy + ry * 0.86f

    // 1. Curled Wispy Translucent Ghost-Cat Tail (NO legs anywhere!)
    val tailBase = Offset(cx + rx * 0.56f, cy + ry * 0.34f)
    val tailLen = unit * (0.66f + (s - 2) * 0.09f)
    val tailPath = Path().apply {
        moveTo(tailBase.x, tailBase.y)
        cubicTo(
            tailBase.x + tailLen * 0.68f, tailBase.y + unit * 0.12f,
            tailBase.x + tailLen * 0.92f, tailBase.y - tailLen * 0.56f + tailWave * unit * 0.08f,
            tailBase.x + tailLen * 0.54f, tailBase.y - tailLen * 0.78f + tailWave * unit * 0.10f
        )
        cubicTo(
            tailBase.x + tailLen * 0.34f, tailBase.y - tailLen * 0.86f,
            tailBase.x + tailLen * 0.42f, tailBase.y - tailLen * 0.35f,
            tailBase.x + unit * 0.08f, tailBase.y - unit * 0.06f
        )
        close()
    }
    drawPath(
        tailPath,
        brush = Brush.verticalGradient(listOf(crescent.copy(alpha = 0.88f), ghostDeep.copy(alpha = 0.85f)))
    )
    drawPath(tailPath, outline.copy(alpha = 0.65f), style = Stroke(unit * 0.028f, join = StrokeJoin.Round))

    // 2. Pointed Cat Ears attached seamlessly to ghost-cat head
    listOf(-1f, 1f).forEach { dir ->
        val earBaseX = cx + dir * headRx * 0.46f
        val earBaseY = headCy - headRy * 0.58f
        val earH = headRy * (0.62f + (s - 2) * 0.07f)
        val earPath = Path().apply {
            moveTo(earBaseX - dir * headRx * 0.24f, earBaseY + headRy * 0.18f)
            quadraticTo(
                earBaseX + dir * headRx * 0.14f, earBaseY - earH * 0.85f,
                earBaseX + dir * headRx * 0.24f, earBaseY - earH
            )
            quadraticTo(
                earBaseX + dir * headRx * 0.38f, earBaseY - earH * 0.32f,
                earBaseX + dir * headRx * 0.34f, earBaseY + headRy * 0.28f
            )
            close()
        }
        drawPath(earPath, ghostMid)
        drawPath(earPath, outline, style = Stroke(unit * 0.034f, join = StrokeJoin.Round))

        // Soft sakura-pink inner ear triangle
        val innerPath = Path().apply {
            moveTo(earBaseX - dir * headRx * 0.06f, earBaseY + headRy * 0.06f)
            lineTo(earBaseX + dir * headRx * 0.18f, earBaseY - earH * 0.66f)
            lineTo(earBaseX + dir * headRx * 0.22f, earBaseY + headRy * 0.10f)
            close()
        }
        drawPath(innerPath, pawPink.copy(alpha = 0.72f))
    }

    // 3. Floating Ghost-Cat Body + Wavy Scalloped Translucent Hem
    val bodyPath = Path().apply {
        moveTo(cx, headCy - headRy)
        cubicTo(
            cx + headRx * 0.85f, headCy - headRy,
            cx + rx * 1.05f, cy - ry * 0.10f,
            cx + rx * 1.04f, hemY - unit * 0.08f
        )
        // Wavy scalloped floating ghost hem
        val lobes = if (s >= 4) 5 else 3
        val span = rx * 2.08f
        val step = span / lobes
        for (i in lobes downTo 1) {
            val xEnd = cx - rx * 1.04f + step * (i - 1)
            val xMid = cx - rx * 1.04f + step * (i - 0.5f)
            val waveLift = if (i % 2 == 0) unit * 0.14f else -unit * 0.04f
            quadraticTo(xMid, hemY + waveLift + floatWave * unit * 0.04f, xEnd, hemY - unit * 0.06f)
        }
        cubicTo(
            cx - rx * 1.05f, cy - ry * 0.10f,
            cx - headRx * 0.85f, headCy - headRy,
            cx, headCy - headRy
        )
        close()
    }
    drawPath(
        bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(ghostTop, ghostMid, ghostDeep, mistHem.copy(alpha = 0.86f)),
            startY = headCy - headRy,
            endY = hemY
        )
    )
    drawPath(bodyPath, outline, style = Stroke(unit * 0.036f, join = StrokeJoin.Round))

    // Misty velvet shawl / collar wisps at Grown+ (Stage 5-6)
    if (s >= 5) {
        drawArc(
            color = crescent.copy(alpha = 0.45f * shimmer),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - rx * 0.78f, anchor.neckY - unit * 0.12f),
            size = Size(rx * 1.56f, unit * 0.42f),
            style = Stroke(unit * 0.11f, cap = StrokeCap.Round)
        )
    }

    // 4. Signature Marshmallow Cat Paws with TINY PINK PAW BEANS!
    val pawY = cy + ry * 0.44f + floatWave * unit * 0.03f
    val pawScale = if (s == 2) 0.82f else 1.0f
    listOf(-1f, 1f).forEach { dir ->
        val px = cx + dir * rx * 0.40f
        val pr = unit * 0.15f * pawScale
        drawOval(
            color = ghostTop,
            topLeft = Offset(px - pr * 1.05f, pawY - pr * 0.85f),
            size = Size(pr * 2.1f, pr * 1.7f)
        )
        drawOval(
            color = outline,
            topLeft = Offset(px - pr * 1.05f, pawY - pr * 0.85f),
            size = Size(pr * 2.1f, pr * 1.7f),
            style = Stroke(unit * 0.026f)
        )
        // Central pink bean pad + 3 tiny toe beans
        drawCircle(pawPink, radius = pr * 0.34f, center = Offset(px, pawY + pr * 0.16f))
        drawCircle(pawPink, radius = pr * 0.16f, center = Offset(px - pr * 0.42f, pawY - pr * 0.24f))
        drawCircle(pawPink, radius = pr * 0.16f, center = Offset(px, pawY - pr * 0.36f))
        drawCircle(pawPink, radius = pr * 0.16f, center = Offset(px + pr * 0.42f, pawY - pr * 0.24f))
    }

    // Glowing pastel crescent moon mark on forehead (Teen+)
    if (s >= 4) {
        val moonC = Offset(cx, headCy - headRy * 0.64f)
        drawCircle(crescent.copy(alpha = 0.92f * shimmer), radius = unit * 0.105f, center = moonC)
        drawCircle(ghostTop, radius = unit * 0.078f, center = Offset(moonC.x + unit * 0.04f, moonC.y - unit * 0.02f))
    }
}

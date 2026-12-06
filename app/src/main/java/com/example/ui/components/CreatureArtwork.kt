package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.example.domain.CreatureSpecies
import com.example.domain.GeeMood
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class CreatureAnchorSpec(
    val headCenterY: Float,
    val headTopY: Float,
    val headRx: Float,
    val eyeY: Float,
    val eyeDx: Float,
    val eyeR: Float,
    val mouthY: Float,
    val neckY: Float,
    val bodyRx: Float,
    val bodyRy: Float,
    val capeTopY: Float,
    val capeBottomY: Float,
    val hatScale: Float,
    val itemScale: Float,
    val lanternPos: Offset
)

fun DrawScope.drawMysteryEgg(
    species: CreatureSpecies,
    cx: Float,
    cy: Float,
    unit: Float,
    shimmer: Float,
    breath: Float,
    showNest: Boolean = true,
    isCheekyTease: Boolean = false
) {
    val eggTop = cy - unit * 0.94f
    val eggW = unit * 1.28f
    val eggH = unit * 1.56f
    val eggBottom = eggTop + eggH

    val auraColor = Color(species.accentColorHex)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(auraColor.copy(alpha = 0.34f * shimmer), auraColor.copy(alpha = 0f)),
            center = Offset(cx, cy - unit * 0.12f),
            radius = unit * (1.42f + breath * 0.10f)
        ),
        radius = unit * (1.42f + breath * 0.10f),
        center = Offset(cx, cy - unit * 0.12f)
    )

    if (showNest) {
        val nestColorTop = when (species) {
            CreatureSpecies.SPARK -> Color(0xFFC98A55)
            CreatureSpecies.MOSS -> Color(0xFF529E73)
            CreatureSpecies.WAVE -> Color(0xFF63B9D4)
            CreatureSpecies.STAR -> Color(0xFF564B9C)
            CreatureSpecies.SHADOW -> Color(0xFF574478)
        }
        val nestColorBottom = when (species) {
            CreatureSpecies.SPARK -> Color(0xFF8C532B)
            CreatureSpecies.MOSS -> Color(0xFF316648)
            CreatureSpecies.WAVE -> Color(0xFF3882A3)
            CreatureSpecies.STAR -> Color(0xFF362D6B)
            CreatureSpecies.SHADOW -> Color(0xFF33264D)
        }
        drawOval(
            brush = Brush.verticalGradient(listOf(nestColorTop, nestColorBottom)),
            topLeft = Offset(cx - unit * 1.10f, eggBottom - unit * 0.30f),
            size = Size(unit * 2.20f, unit * 0.54f)
        )
        drawOval(
            color = nestColorBottom.copy(alpha = 0.85f),
            topLeft = Offset(cx - unit * 1.10f, eggBottom - unit * 0.30f),
            size = Size(unit * 2.20f, unit * 0.54f),
            style = Stroke(unit * 0.04f)
        )
    }

    // Organic egg silhouette (slightly tapered upper dome, plump rounded base)
    val eggPath = Path().apply {
        moveTo(cx, eggTop)
        cubicTo(
            cx + eggW * 0.42f, eggTop,
            cx + eggW * 0.56f, eggTop + eggH * 0.46f,
            cx + eggW * 0.48f, eggTop + eggH * 0.78f
        )
        cubicTo(
            cx + eggW * 0.40f, eggBottom,
            cx + eggW * 0.16f, eggBottom + eggH * 0.03f,
            cx, eggBottom
        )
        cubicTo(
            cx - eggW * 0.16f, eggBottom + eggH * 0.03f,
            cx - eggW * 0.40f, eggBottom,
            cx - eggW * 0.48f, eggTop + eggH * 0.78f
        )
        cubicTo(
            cx - eggW * 0.56f, eggTop + eggH * 0.46f,
            cx - eggW * 0.42f, eggTop,
            cx, eggTop
        )
        close()
    }

    val shellGradient = when (species) {
        CreatureSpecies.SPARK -> listOf(Color(0xFFFFF4DA), Color(0xFFFFAE6B), Color(0xFFE86A58))
        CreatureSpecies.MOSS -> listOf(Color(0xFFEAF9E6), Color(0xFF7FD19E), Color(0xFF38825E))
        CreatureSpecies.WAVE -> listOf(Color(0xFFECFDFF), Color(0xFF7CE0F7), Color(0xFF2E9CCA))
        CreatureSpecies.STAR -> listOf(Color(0xFFF0E4FF), Color(0xFF8170E8), Color(0xFF3B2E8A))
        CreatureSpecies.SHADOW -> listOf(Color(0xFFECE0FA), Color(0xFF836EB5), Color(0xFF3B2C59))
    }

    drawPath(
        path = eggPath,
        brush = Brush.radialGradient(
            colors = shellGradient,
            center = Offset(cx - eggW * 0.16f, eggTop + eggH * 0.30f),
            radius = eggH * 0.90f
        )
    )

    // Species-distinct spoiler-free shell patterns & glow
    when (species) {
        CreatureSpecies.SPARK -> {
            // Golden lightning-rune band + warm floating ember sparks
            val bolt = Path().apply {
                moveTo(cx - eggW * 0.28f, cy - unit * 0.22f)
                lineTo(cx - eggW * 0.08f, cy - unit * 0.34f)
                lineTo(cx + eggW * 0.06f, cy - unit * 0.14f)
                lineTo(cx + eggW * 0.28f, cy - unit * 0.30f)
            }
            drawPath(bolt, Color(0xFFFFE57F), style = Stroke(unit * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(Color(0xFFFFE57F).copy(alpha = shimmer), radius = unit * 0.065f, center = Offset(cx + unit * 0.48f, cy - unit * (0.48f + breath * 0.08f)))
            drawCircle(Color(0xFFFF9B71).copy(alpha = shimmer * 0.85f), radius = unit * 0.048f, center = Offset(cx - unit * 0.52f, cy - unit * (0.24f - breath * 0.06f)))
        }
        CreatureSpecies.MOSS -> {
            // Two-leaf clover sprout on crown + botanical vine band + flowers & fireflies
            drawOval(Color(0xFF8CE0A2), Offset(cx - unit * 0.24f, eggTop - unit * 0.12f), Size(unit * 0.24f, unit * 0.14f))
            drawOval(Color(0xFF5BB381), Offset(cx, eggTop - unit * 0.14f), Size(unit * 0.24f, unit * 0.14f))
            drawArc(
                color = Color(0xFFD5F7DC),
                startAngle = 18f,
                sweepAngle = 144f,
                useCenter = false,
                topLeft = Offset(cx - eggW * 0.38f, cy - unit * 0.22f),
                size = Size(eggW * 0.76f, unit * 0.36f),
                style = Stroke(unit * 0.06f, cap = StrokeCap.Round)
            )
            // Soft moss cushion & tiny pastel flowers around base
            drawOval(Color(0xFF478F68), Offset(cx - unit * 0.68f, eggBottom - unit * 0.24f), Size(unit * 1.36f, unit * 0.28f))
            drawCircle(Color(0xFFFFB5C8), radius = unit * 0.06f, center = Offset(cx - unit * 0.36f, eggBottom - unit * 0.12f))
            drawCircle(Color(0xFFFFF2A6), radius = unit * 0.055f, center = Offset(cx + unit * 0.02f, eggBottom - unit * 0.06f))
            drawCircle(Color(0xFFFFCCD5), radius = unit * 0.06f, center = Offset(cx + unit * 0.38f, eggBottom - unit * 0.14f))
            // Glowing fireflies
            drawCircle(Color(0xFFE4FF7A).copy(alpha = 0.88f * shimmer), radius = unit * 0.055f, center = Offset(cx - unit * 0.62f, cy - unit * (0.28f + breath * 0.09f)))
            drawCircle(Color(0xFFE4FF7A).copy(alpha = 0.78f * shimmer), radius = unit * 0.045f, center = Offset(cx + unit * 0.62f, cy - unit * (0.04f - breath * 0.07f)))
        }
        CreatureSpecies.WAVE -> {
            // Double flowing wave ribbons + iridescent pearl bubbles
            drawArc(
                color = Color.White.copy(alpha = 0.78f),
                startAngle = 12f,
                sweepAngle = 156f,
                useCenter = false,
                topLeft = Offset(cx - eggW * 0.38f, cy - unit * 0.32f),
                size = Size(eggW * 0.76f, unit * 0.30f),
                style = Stroke(unit * 0.06f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFFB5F7EB).copy(alpha = 0.75f),
                startAngle = 12f,
                sweepAngle = 156f,
                useCenter = false,
                topLeft = Offset(cx - eggW * 0.40f, cy - unit * 0.08f),
                size = Size(eggW * 0.80f, unit * 0.30f),
                style = Stroke(unit * 0.05f, cap = StrokeCap.Round)
            )
            drawCircle(Color.White.copy(alpha = 0.78f * shimmer), radius = unit * 0.065f, center = Offset(cx + unit * 0.52f, cy - unit * (0.44f + breath * 0.08f)))
            drawCircle(Color.White.copy(alpha = 0.62f * shimmer), radius = unit * 0.045f, center = Offset(cx - unit * 0.50f, cy + unit * (0.04f - breath * 0.06f)))
        }
        CreatureSpecies.STAR -> {
            // Constellation star & crescent charm + drifting stardust
            drawStarDot(Offset(cx, cy - unit * 0.14f), unit * 0.19f, Color(0xFFFFE17D).copy(alpha = shimmer))
            drawCircle(Color(0xFFFFE79E), radius = unit * 0.11f, center = Offset(cx + unit * 0.24f, cy - unit * 0.48f))
            drawCircle(Color(0xFF6455C8), radius = unit * 0.085f, center = Offset(cx + unit * 0.29f, cy - unit * 0.50f))
            drawCircle(Color(0xFFFFF4B8).copy(alpha = shimmer), radius = unit * 0.048f, center = Offset(cx - unit * 0.50f, cy - unit * (0.36f + breath * 0.08f)))
            drawCircle(Color(0xFFA2EEFF).copy(alpha = shimmer), radius = unit * 0.045f, center = Offset(cx + unit * 0.52f, cy + unit * (0.08f - breath * 0.06f)))
        }
        CreatureSpecies.SHADOW -> {
            // Soft curling purple mist ribbon + mystic crescent moon
            val mistCurl = Path().apply {
                moveTo(cx - unit * 0.62f, cy + unit * 0.20f)
                quadraticTo(cx - unit * 0.08f, cy + unit * 0.40f, cx + unit * 0.60f, cy + unit * (0.04f - breath * 0.06f))
            }
            drawPath(mistCurl, Color(0xFFD9A7FF).copy(alpha = 0.46f * shimmer), style = Stroke(unit * 0.10f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFEBC2FF).copy(alpha = shimmer), radius = unit * 0.18f, center = Offset(cx, cy - unit * 0.16f))
            drawCircle(Color(0xFF4F3E7A), radius = unit * 0.14f, center = Offset(cx + unit * 0.07f, cy - unit * 0.20f))
            drawCircle(Color(0xFFD9A7FF).copy(alpha = 0.58f * shimmer), radius = unit * 0.055f, center = Offset(cx - unit * 0.48f, cy - unit * 0.28f))
        }
    }

    // Glossy specular crescent & outline on every egg
    drawOval(
        color = Color.White.copy(alpha = 0.44f),
        topLeft = Offset(cx - eggW * 0.28f, eggTop + eggH * 0.14f),
        size = Size(eggW * 0.22f, eggH * 0.22f)
    )
    drawPath(eggPath, Color(species.secondaryColorHex).copy(alpha = 0.85f), style = Stroke(unit * 0.040f, join = StrokeJoin.Round))

    // Suspicious squinting crack-like "eyebrow" glow before hatching (never reveals the creature)
    if (isCheekyTease) {
        val glowColor = Color(0xFFFFF1A8).copy(alpha = 0.92f)
        val outlineGlow = Color(0xFF4A3B2C).copy(alpha = 0.65f)
        val leftBrow = Path().apply {
            moveTo(cx - eggW * 0.26f, cy - unit * 0.28f)
            lineTo(cx - eggW * 0.15f, cy - unit * 0.36f)
            lineTo(cx - eggW * 0.06f, cy - unit * 0.28f)
        }
        val rightBrow = Path().apply {
            moveTo(cx + eggW * 0.06f, cy - unit * 0.21f)
            lineTo(cx + eggW * 0.17f, cy - unit * 0.25f)
            lineTo(cx + eggW * 0.27f, cy - unit * 0.31f)
        }
        drawPath(leftBrow, outlineGlow, style = Stroke(unit * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(rightBrow, outlineGlow, style = Stroke(unit * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(leftBrow, glowColor, style = Stroke(unit * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(rightBrow, glowColor, style = Stroke(unit * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Tiny suspicious squinting light-arcs underneath
        drawArc(
            color = glowColor,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - eggW * 0.24f, cy - unit * 0.22f),
            size = Size(eggW * 0.16f, unit * 0.09f),
            style = Stroke(unit * 0.036f, cap = StrokeCap.Round)
        )
        drawLine(
            color = glowColor,
            start = Offset(cx + eggW * 0.08f, cy - unit * 0.16f),
            end = Offset(cx + eggW * 0.24f, cy - unit * 0.18f),
            strokeWidth = unit * 0.038f,
            cap = StrokeCap.Round
        )
    }
}

fun computeAnchorSpec(
    species: CreatureSpecies,
    stage: Int,
    cx: Float,
    cy: Float,
    unit: Float
): CreatureAnchorSpec {
    val s = stage.coerceIn(2, 6)
    val stageScale = when (s) {
        2 -> 0.84f
        3 -> 0.94f
        4 -> 1.03f
        5 -> 1.12f
        else -> 1.18f
    }

    return when (species) {
        CreatureSpecies.SPARK -> {
            val headRx = unit * 0.68f * (0.94f + (s - 2) * 0.03f)
            val bodyRx = unit * 0.66f * stageScale
            val bodyRy = unit * (0.58f + (s - 2) * 0.05f) * stageScale
            val headCy = cy - bodyRy * (0.44f + (s - 2) * 0.04f)
            val headRy = headRx * 0.88f
            val eyeR = headRx * 0.23f
            CreatureAnchorSpec(
                headCenterY = headCy,
                headTopY = headCy - headRy,
                headRx = headRx,
                eyeY = headCy + headRy * 0.04f,
                eyeDx = headRx * 0.40f,
                eyeR = eyeR,
                mouthY = headCy + headRy * 0.40f,
                neckY = headCy + headRy * 0.88f,
                bodyRx = bodyRx,
                bodyRy = bodyRy,
                capeTopY = headCy + headRy * 0.72f,
                capeBottomY = cy + bodyRy * 0.90f,
                hatScale = headRx * 0.92f,
                itemScale = unit * stageScale,
                lanternPos = Offset(cx - bodyRx * 1.48f, cy + bodyRy * 0.10f)
            )
        }
        CreatureSpecies.MOSS -> {
            val shellRx = unit * 0.92f * stageScale
            val shellRy = unit * 0.64f * stageScale
            val headRx = unit * 0.60f * (0.92f + (s - 2) * 0.035f)
            val headRy = headRx * 0.91f
            val headCy = cy - shellRy * (0.14f + if (s >= 4) 0.16f else 0.02f)
            val eyeR = headRx * 0.275f
            CreatureAnchorSpec(
                headCenterY = headCy,
                headTopY = headCy - headRy,
                headRx = headRx,
                eyeY = headCy + headRy * 0.02f,
                eyeDx = headRx * 0.42f,
                eyeR = eyeR,
                mouthY = headCy + headRy * 0.44f,
                neckY = headCy + headRy * 0.88f,
                bodyRx = shellRx,
                bodyRy = shellRy,
                capeTopY = headCy + headRy * 0.64f,
                capeBottomY = cy + shellRy * 0.78f,
                hatScale = headRx * 0.88f,
                itemScale = unit * stageScale,
                lanternPos = Offset(cx - shellRx * 1.12f, cy - shellRy * 0.22f)
            )
        }
        CreatureSpecies.WAVE -> {
            val rx = unit * 0.86f * stageScale
            val ry = unit * (0.64f + (s - 2) * 0.03f) * stageScale
            val headCy = cy - ry * 0.30f
            val eyeR = rx * 0.175f
            CreatureAnchorSpec(
                headCenterY = headCy,
                headTopY = cy - ry * 1.10f,
                headRx = rx * 0.86f,
                eyeY = cy - ry * 0.28f,
                eyeDx = rx * 0.36f,
                eyeR = eyeR,
                mouthY = cy - ry * 0.02f,
                neckY = cy + ry * 0.18f,
                bodyRx = rx,
                bodyRy = ry,
                capeTopY = cy - ry * 0.08f,
                capeBottomY = cy + ry * 0.82f,
                hatScale = rx * 0.78f,
                itemScale = unit * stageScale,
                lanternPos = Offset(cx + rx * 1.38f, cy - ry * 0.25f)
            )
        }
        CreatureSpecies.STAR -> {
            val headRx = unit * 0.68f * (0.94f + (s - 2) * 0.03f)
            val headRy = headRx * 0.90f
            val bodyRx = unit * 0.66f * stageScale
            val bodyRy = unit * (0.60f + (s - 2) * 0.05f) * stageScale
            val headCy = cy - bodyRy * (0.44f + (s - 2) * 0.04f)
            val eyeR = headRx * 0.24f
            CreatureAnchorSpec(
                headCenterY = headCy,
                headTopY = headCy - headRy,
                headRx = headRx,
                eyeY = headCy + headRy * 0.02f,
                eyeDx = headRx * 0.39f,
                eyeR = eyeR,
                mouthY = headCy + headRy * 0.42f,
                neckY = headCy + headRy * 0.88f,
                bodyRx = bodyRx,
                bodyRy = bodyRy,
                capeTopY = headCy + headRy * 0.70f,
                capeBottomY = cy + bodyRy * 0.90f,
                hatScale = headRx * 0.90f,
                itemScale = unit * stageScale,
                lanternPos = Offset(cx - bodyRx * 1.48f, cy - bodyRy * 0.15f)
            )
        }
        CreatureSpecies.SHADOW -> {
            val headRx = unit * 0.66f * (0.94f + (s - 2) * 0.03f)
            val headRy = headRx * 0.88f
            val bodyRx = unit * 0.68f * stageScale
            val bodyRy = unit * (0.62f + (s - 2) * 0.05f) * stageScale
            val headCy = cy - bodyRy * (0.42f + (s - 2) * 0.04f)
            val eyeR = headRx * 0.23f
            CreatureAnchorSpec(
                headCenterY = headCy,
                headTopY = headCy - headRy,
                headRx = headRx,
                eyeY = headCy + headRy * 0.04f,
                eyeDx = headRx * 0.39f,
                eyeR = eyeR,
                mouthY = headCy + headRy * 0.38f,
                neckY = headCy + headRy * 0.76f,
                bodyRx = bodyRx,
                bodyRy = bodyRy,
                capeTopY = headCy + headRy * 0.68f,
                capeBottomY = cy + bodyRy * 0.86f,
                hatScale = headRx * 0.90f,
                itemScale = unit * stageScale,
                lanternPos = Offset(cx - bodyRx * 1.44f, cy - bodyRy * 0.15f)
            )
        }
    }
}

fun DrawScope.drawSpeciesCreatureBody(
    species: CreatureSpecies,
    stage: Int,
    mood: GeeMood,
    cx: Float,
    cy: Float,
    unit: Float,
    anchor: CreatureAnchorSpec,
    idleWave: Float,
    lookX: Float,
    isBlinking: Boolean,
    mouthOpen: Float,
    shimmer: Float,
    hasEquippedGlasses: Boolean = false,
    isCheekyTease: Boolean = false
) {
    // Stage 6 Legendary Guardian Aura + Floating Sparkles
    if (stage >= 6) {
        drawLegendaryAura(species, cx, cy - unit * 0.12f, unit, idleWave, shimmer)
    }

    when (species) {
        CreatureSpecies.SPARK -> drawSparkFox(stage, cx, cy, unit, anchor, idleWave, shimmer)
        CreatureSpecies.MOSS -> drawMossSpirit(stage, cx, cy, unit, anchor, idleWave, shimmer)
        CreatureSpecies.WAVE -> drawWaveJellyWhale(stage, cx, cy, unit, anchor, idleWave, shimmer)
        CreatureSpecies.STAR -> drawStarOwlCat(stage, cx, cy, unit, anchor, idleWave, shimmer)
        CreatureSpecies.SHADOW -> drawShadowGhostCat(stage, cx, cy, unit, anchor, idleWave, shimmer)
    }

    drawKawaiiEyesAndFace(
        species = species,
        stage = stage,
        mood = mood,
        cx = cx,
        anchor = anchor,
        unit = unit,
        lookX = lookX,
        isBlinking = isBlinking,
        mouthOpen = mouthOpen,
        hasEquippedGlasses = hasEquippedGlasses,
        isCheekyTease = isCheekyTease
    )
}

private fun DrawScope.drawLegendaryAura(
    species: CreatureSpecies,
    cx: Float,
    cy: Float,
    unit: Float,
    idleWave: Float,
    shimmer: Float
) {
    val auraPrimary = Color(species.accentColorHex)
    val auraGold = Color(0xFFFFE17D)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(auraPrimary.copy(alpha = 0.28f * shimmer), auraPrimary.copy(alpha = 0f)),
            center = Offset(cx, cy),
            radius = unit * 1.62f
        ),
        radius = unit * 1.62f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = auraGold.copy(alpha = 0.56f * shimmer),
        radius = unit * 1.32f,
        center = Offset(cx, cy),
        style = Stroke(width = unit * 0.048f)
    )
    // Orbiting guardian star sparkles
    for (i in 0 until 4) {
        val angle = idleWave * 0.5f + i * (PI / 2.0)
        val rOrbit = unit * 1.34f
        val sx = cx + (rOrbit * cos(angle)).toFloat()
        val sy = cy + (rOrbit * sin(angle)).toFloat() * 0.78f
        drawStarDot(Offset(sx, sy), unit * 0.11f, if (i % 2 == 0) auraGold else Color.White.copy(alpha = 0.9f))
    }
}

private fun DrawScope.drawKawaiiEyesAndFace(
    species: CreatureSpecies,
    stage: Int,
    mood: GeeMood,
    cx: Float,
    anchor: CreatureAnchorSpec,
    unit: Float,
    lookX: Float,
    isBlinking: Boolean,
    mouthOpen: Float,
    hasEquippedGlasses: Boolean,
    isCheekyTease: Boolean
) {
    val eyeY = anchor.eyeY
    val eyeDx = anchor.eyeDx
    val eyeR = anchor.eyeR
    val mouthY = anchor.mouthY
    val effectiveLookX = if (isCheekyTease) 0.72f else lookX
    val lineColor = when (species) {
        CreatureSpecies.SPARK -> Color(0xFF6B2D20)
        CreatureSpecies.MOSS -> Color(0xFF284F3B)
        CreatureSpecies.WAVE -> Color(0xFF1A5276)
        CreatureSpecies.STAR -> Color(0xFF33286B)
        CreatureSpecies.SHADOW -> Color(0xFF3A2B61)
    }

    // Soft pastel rosy cheeks on every creature
    val cheekDx = eyeDx + eyeR * 0.95f
    val cheekY = eyeY + eyeR * 0.88f
    drawOval(
        color = Color(0xFFFF8AA8).copy(alpha = 0.50f),
        topLeft = Offset(cx - cheekDx - eyeR * 0.58f, cheekY - eyeR * 0.30f),
        size = Size(eyeR * 1.16f, eyeR * 0.62f)
    )
    drawOval(
        color = Color(0xFFFF8AA8).copy(alpha = 0.50f),
        topLeft = Offset(cx + cheekDx - eyeR * 0.58f, cheekY - eyeR * 0.30f),
        size = Size(eyeR * 1.16f, eyeR * 0.62f)
    )

    // Large, round, glossy eyes with TWO white highlights
    val irisTop = when (species) {
        CreatureSpecies.SPARK -> Color(0xFF59251A)
        CreatureSpecies.MOSS -> Color(0xFF224D3B)
        CreatureSpecies.WAVE -> Color(0xFF17456E)
        CreatureSpecies.STAR -> Color(0xFF2D2266)
        CreatureSpecies.SHADOW -> Color(0xFF3E296E)
    }
    val irisGlow = when (species) {
        CreatureSpecies.SPARK -> Color(0xFFFFB26B)
        CreatureSpecies.MOSS -> Color(0xFF9DF0B8)
        CreatureSpecies.WAVE -> Color(0xFF7BE8FF)
        CreatureSpecies.STAR -> Color(0xFFFFE17D)
        CreatureSpecies.SHADOW -> Color(0xFFE7AEFF)
    }

    if (isBlinking && !isCheekyTease) {
        listOf(-1f, 1f).forEach { dir ->
            drawArc(
                color = lineColor,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx + dir * eyeDx - eyeR, eyeY - eyeR * 0.45f),
                size = Size(eyeR * 2f, eyeR * 1.1f),
                style = Stroke(width = unit * 0.042f, cap = StrokeCap.Round)
            )
        }
    } else if (mouthOpen > 0.35f && !isCheekyTease) {
        // Joyful "^ ^" happy eyes while eating memory star
        listOf(-1f, 1f).forEach { dir ->
            drawArc(
                color = lineColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx + dir * eyeDx - eyeR * 0.95f, eyeY - eyeR * 0.35f),
                size = Size(eyeR * 1.9f, eyeR * 1.05f),
                style = Stroke(width = unit * 0.045f, cap = StrokeCap.Round)
            )
        }
    } else {
        listOf(-1f, 1f).forEach { dir ->
            val ex = cx + dir * eyeDx
            // Soft outer iris rim
            drawCircle(
                brush = Brush.verticalGradient(listOf(irisTop, irisTop, irisGlow)),
                radius = eyeR,
                center = Offset(ex, eyeY)
            )
            // Pupil (shifts strongly sideways during cheeky sideways glance)
            drawCircle(
                color = Color(0xFF171326),
                radius = eyeR * 0.56f,
                center = Offset(ex + effectiveLookX * eyeR * 0.28f, eyeY)
            )
            // Special tiny star twinkle inside Star owl-cat's cosmic eyes
            if (species == CreatureSpecies.STAR) {
                drawStarDot(Offset(ex + effectiveLookX * eyeR * 0.14f, eyeY + eyeR * 0.24f), eyeR * 0.36f, Color(0xFFFFE17D))
            }
            // TWO glossy white highlights (big top-left + tiny bottom-right!)
            drawCircle(
                color = Color.White,
                radius = eyeR * 0.34f,
                center = Offset(ex - eyeR * 0.30f + effectiveLookX * eyeR * 0.16f, eyeY - eyeR * 0.32f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = eyeR * 0.14f,
                center = Offset(ex + eyeR * 0.28f + effectiveLookX * eyeR * 0.12f, eyeY + eyeR * 0.32f)
            )

            // Cheeky tease raised eyebrow + sly half-lidded squint OR Sleepy upper lid
            if (isCheekyTease) {
                val lidColor = when (species) {
                    CreatureSpecies.SPARK -> Color(0xFFFFAE7D)
                    CreatureSpecies.MOSS -> Color(0xFFEEF7E4)
                    CreatureSpecies.WAVE -> Color(0xFFB4EFFC)
                    CreatureSpecies.STAR -> Color(0xFFEDE4FF)
                    CreatureSpecies.SHADOW -> Color(0xFFD0C0F0)
                }
                if (dir < 0f) {
                    // Left eye: high raised curious eyebrow!
                    drawArc(
                        color = lineColor,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(ex - eyeR * 0.95f, eyeY - eyeR * 1.85f),
                        size = Size(eyeR * 1.90f, eyeR * 0.90f),
                        style = Stroke(width = unit * 0.036f, cap = StrokeCap.Round)
                    )
                } else {
                    // Right eye: sly skeptical half-lidded squint + slanted brow
                    drawArc(
                        color = lidColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(ex - eyeR * 1.08f, eyeY - eyeR * 1.08f),
                        size = Size(eyeR * 2.16f, eyeR * 1.60f)
                    )
                    drawLine(
                        color = lineColor,
                        start = Offset(ex - eyeR * 1.05f, eyeY - eyeR * 0.28f),
                        end = Offset(ex + eyeR * 1.05f, eyeY - eyeR * 0.20f),
                        strokeWidth = unit * 0.036f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = lineColor,
                        start = Offset(ex - eyeR * 0.82f, eyeY - eyeR * 1.16f),
                        end = Offset(ex + eyeR * 0.92f, eyeY - eyeR * 1.38f),
                        strokeWidth = unit * 0.034f,
                        cap = StrokeCap.Round
                    )
                }
            } else if (mood == GeeMood.SLEEPY) {
                val lidColor = when (species) {
                    CreatureSpecies.SPARK -> Color(0xFFFFAE7D)
                    CreatureSpecies.MOSS -> Color(0xFFEEF7E4)
                    CreatureSpecies.WAVE -> Color(0xFFB4EFFC)
                    CreatureSpecies.STAR -> Color(0xFFEDE4FF)
                    CreatureSpecies.SHADOW -> Color(0xFFD0C0F0)
                }
                drawArc(
                    color = lidColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ex - eyeR * 1.08f, eyeY - eyeR * 1.06f),
                    size = Size(eyeR * 2.16f, eyeR * 1.85f)
                )
                drawLine(
                    color = lineColor,
                    start = Offset(ex - eyeR * 1.02f, eyeY - eyeR * 0.12f),
                    end = Offset(ex + eyeR * 1.02f, eyeY - eyeR * 0.12f),
                    strokeWidth = unit * 0.032f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // Star Owl-Cat signature little round gold glasses (from Stage 3 Kid+ when no store glasses override)
    if (species == CreatureSpecies.STAR && stage >= 3 && !hasEquippedGlasses) {
        val rim = Color(0xFFE5A93B)
        val lensR = eyeR * 1.24f
        drawCircle(rim, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(unit * 0.030f))
        drawCircle(rim, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(unit * 0.030f))
        drawLine(
            color = rim,
            start = Offset(cx - eyeDx + lensR, eyeY),
            end = Offset(cx + eyeDx - lensR, eyeY),
            strokeWidth = unit * 0.028f
        )
    }

    // Tiny cute nose / beak above mouth
    when (species) {
        CreatureSpecies.SPARK -> {
            drawOval(lineColor, Offset(cx - unit * 0.045f, mouthY - unit * 0.11f), Size(unit * 0.09f, unit * 0.06f))
        }
        CreatureSpecies.MOSS -> {
            drawOval(Color(0xFF477D5D), Offset(cx - unit * 0.04f, mouthY - unit * 0.10f), Size(unit * 0.08f, unit * 0.05f))
        }
        CreatureSpecies.STAR -> {
            val beak = Path().apply {
                moveTo(cx, mouthY - unit * 0.13f)
                lineTo(cx + unit * 0.055f, mouthY - unit * 0.06f)
                lineTo(cx, mouthY - unit * 0.02f)
                lineTo(cx - unit * 0.055f, mouthY - unit * 0.06f)
                close()
            }
            drawPath(beak, Color(0xFFFFC95C))
        }
        CreatureSpecies.SHADOW -> {
            drawOval(Color(0xFFFF9AB8), Offset(cx - unit * 0.042f, mouthY - unit * 0.10f), Size(unit * 0.084f, unit * 0.055f))
        }
        CreatureSpecies.WAVE -> Unit
    }

    // Playful smirk during cheeky tease, open mouth when eating, or cute smile / ":3"
    if (isCheekyTease) {
        val smirkPath = Path().apply {
            moveTo(cx - unit * 0.11f, mouthY + unit * 0.01f)
            quadraticTo(cx + unit * 0.02f, mouthY + unit * 0.08f, cx + unit * 0.13f, mouthY - unit * 0.04f)
        }
        drawPath(smirkPath, lineColor, style = Stroke(unit * 0.036f, cap = StrokeCap.Round))
    } else if (mouthOpen > 0.15f) {
        drawOval(
            color = Color(0xFFFF7A99),
            topLeft = Offset(cx - unit * 0.11f, mouthY - unit * 0.03f),
            size = Size(unit * 0.22f, unit * (0.20f * mouthOpen))
        )
    } else if (mood == GeeMood.SLEEPY) {
        drawCircle(lineColor, radius = unit * 0.042f, center = Offset(cx, mouthY + unit * 0.02f), style = Stroke(unit * 0.028f))
    } else if (species == CreatureSpecies.SPARK || species == CreatureSpecies.STAR || species == CreatureSpecies.SHADOW) {
        // Classic kawaii ":3" w-smile
        drawArc(lineColor, 0f, 180f, false, Offset(cx - unit * 0.10f, mouthY - unit * 0.04f), Size(unit * 0.10f, unit * 0.08f), style = Stroke(unit * 0.032f, cap = StrokeCap.Round))
        drawArc(lineColor, 0f, 180f, false, Offset(cx, mouthY - unit * 0.04f), Size(unit * 0.10f, unit * 0.08f), style = Stroke(unit * 0.032f, cap = StrokeCap.Round))
    } else {
        drawArc(lineColor, 18f, 144f, false, Offset(cx - unit * 0.11f, mouthY - unit * 0.04f), Size(unit * 0.22f, unit * 0.12f), style = Stroke(unit * 0.034f, cap = StrokeCap.Round))
    }
}

fun DrawScope.drawStarDot(center: Offset, r: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * PI / 5.0
        val rad = if (i % 2 == 0) r else r * 0.45f
        val px = center.x + (rad * cos(angle)).toFloat()
        val py = center.y + (rad * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun MemoryStarIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFFFB703)
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.46f
        drawStarDot(Offset(cx, cy), r, color)
        drawStarDot(Offset(cx, cy), r * 0.55f, Color(0xFFFFF3B0))
    }
}

@Composable
fun CoinBadgeIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        drawCircle(Color(0xFFFFB703), radius = r, center = Offset(cx, cy))
        drawCircle(Color(0xFFD98A2B), radius = r, center = Offset(cx, cy), style = Stroke(width = r * 0.22f))
        drawCircle(Color(0xFFFFEA8A), radius = r * 0.52f, center = Offset(cx, cy))
    }
}

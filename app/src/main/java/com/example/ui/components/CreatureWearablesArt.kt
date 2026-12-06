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
import com.example.domain.CreatureSpecies
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawEquippedCape(
    capeId: String,
    cx: Float,
    anchor: CreatureAnchorSpec,
    species: CreatureSpecies = CreatureSpecies.SPARK,
    stage: Int = 2,
    idleWave: Float = 0f,
    shimmer: Float = 0.85f
) {
    val sway = sin(idleWave.toDouble()).toFloat()
    val capeColors = when (capeId) {
        "cape_leaf_green" -> listOf(Color(0xFF52B788), Color(0xFF2D6A4F))
        "cape_classic_red" -> listOf(Color(0xFFE63946), Color(0xFFC1121F))
        "cape_midnight_blue" -> listOf(Color(0xFF3E619B), Color(0xFF1B3156))
        "cape_starry_night" -> listOf(Color(0xFF1E294B), Color(0xFF0B1124))
        "cape_streak_30" -> listOf(Color(0xFFFF6B35), Color(0xFFD62828), Color(0xFF8C1414))
        "cape_royal_purple" -> listOf(Color(0xFF9D4EDD), Color(0xFF5A189A), Color(0xFF3C096C))
        "cape_rainbow_shimmer" -> listOf(
            Color(0xFFFF85A1), Color(0xFFFFB703), Color(0xFF80ED99), Color(0xFF72DDF7), Color(0xFFC77DFF)
        )
        else -> listOf(Color(0xFF7209B7), Color(0xFF3A0CA3), Color(0xFF1D1042))
    }
    val trimColor = when (capeId) {
        "cape_leaf_green" -> Color(0xFFB7E4C7)
        "cape_classic_red" -> Color(0xFFFFD166)
        "cape_midnight_blue" -> Color(0xFFD8E2F3)
        "cape_starry_night" -> Color(0xFFFFE58F)
        "cape_streak_30" -> Color(0xFFFFD166)
        "cape_royal_purple" -> Color(0xFFFFE082)
        "cape_rainbow_shimmer" -> Color.White.copy(alpha = 0.90f)
        else -> Color(0xFFFFE599)
    }

    val topY = anchor.capeTopY
    val bottomY = anchor.capeBottomY
    val isMoss = species == CreatureSpecies.MOSS
    val isWave = species == CreatureSpecies.WAVE
    val topHalf = anchor.bodyRx * when {
        isMoss -> 0.56f
        isWave -> 0.78f
        else -> 0.70f
    }
    val bottomHalf = anchor.bodyRx * when {
        isMoss -> 0.98f
        isWave -> 1.18f
        else -> 1.26f
    } + sway * anchor.itemScale * 0.03f

    val capePath = Path().apply {
        moveTo(cx - topHalf, topY)
        cubicTo(
            cx - bottomHalf * 0.90f, (topY + bottomY) * 0.50f,
            cx - bottomHalf * 1.04f, bottomY - (bottomY - topY) * 0.08f,
            cx - bottomHalf, bottomY
        )
        if (capeId == "cape_rainbow_shimmer" || capeId == "cape_nebula_royal") {
            val midY = bottomY + (bottomY - topY) * 0.09f
            quadraticTo(cx - bottomHalf * 0.5f, midY, cx, bottomY + (bottomY - topY) * 0.02f)
            quadraticTo(cx + bottomHalf * 0.5f, midY, cx + bottomHalf, bottomY)
        } else {
            quadraticTo(cx, bottomY + (bottomY - topY) * 0.08f, cx + bottomHalf, bottomY)
        }
        cubicTo(
            cx + bottomHalf * 1.04f, bottomY - (bottomY - topY) * 0.08f,
            cx + bottomHalf * 0.90f, (topY + bottomY) * 0.50f,
            cx + topHalf, topY
        )
        close()
    }

    if (capeId == "cape_nebula_royal" || capeId == "cape_rainbow_shimmer") {
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFE599).copy(alpha = 0.24f * shimmer), Color.Transparent),
                Offset(cx, (topY + bottomY) * 0.5f),
                bottomHalf * 1.25f
            ),
            topLeft = Offset(cx - bottomHalf * 1.18f, topY - anchor.itemScale * 0.08f),
            size = Size(bottomHalf * 2.36f, (bottomY - topY) * 1.25f)
        )
    }

    drawPath(capePath, Brush.verticalGradient(capeColors, startY = topY, endY = bottomY))
    val strokeW = anchor.itemScale * if (capeId == "cape_nebula_royal" || capeId == "cape_royal_purple") 0.056f else 0.044f
    drawPath(capePath, trimColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

    val s = anchor.itemScale
    when (capeId) {
        "cape_classic_red" -> {
            drawCircle(Color(0xFFFFD166), radius = s * 0.068f, center = Offset(cx, topY + s * 0.04f))
        }
        "cape_midnight_blue" -> {
            drawCircle(Color(0xFFE0ECFF), radius = s * 0.065f, center = Offset(cx, bottomY - s * 0.14f))
            drawCircle(Color(0xFF1B3156), radius = s * 0.048f, center = Offset(cx + s * 0.025f, bottomY - s * 0.16f))
        }
        "cape_starry_night" -> {
            drawStarDot(Offset(cx - bottomHalf * 0.52f, (topY + bottomY) * 0.54f), s * 0.072f, Color.White.copy(alpha = shimmer))
            drawStarDot(Offset(cx + bottomHalf * 0.48f, (topY + bottomY) * 0.64f), s * 0.065f, Color(0xFFFFE07D))
            drawStarDot(Offset(cx, bottomY - s * 0.12f), s * 0.075f, Color.White)
        }
        "cape_streak_30" -> {
            // Flame hem crests + blazing gold emblem
            drawStarDot(Offset(cx - bottomHalf * 0.54f, bottomY - s * 0.12f), s * 0.085f, Color(0xFFFFD166))
            drawStarDot(Offset(cx + bottomHalf * 0.54f, bottomY - s * 0.12f), s * 0.085f, Color(0xFFFFD166))
            drawCircle(Color(0xFFFFD166), radius = s * 0.085f, center = Offset(cx, topY + s * 0.05f))
            drawCircle(Color(0xFFFF5400), radius = s * 0.045f, center = Offset(cx, topY + s * 0.05f))
        }
        "cape_royal_purple" -> {
            drawRoundRect(
                Color(0xFFFDFBF7),
                Offset(cx - topHalf * 1.10f, topY - s * 0.04f),
                Size(topHalf * 2.20f, s * 0.13f),
                CornerRadius(s * 0.06f, s * 0.06f)
            )
            listOf(-0.6f, 0f, 0.6f).forEach { dx ->
                drawCircle(Color(0xFF2B2D42), radius = s * 0.020f, center = Offset(cx + topHalf * dx, topY + s * 0.025f))
            }
            drawCircle(Color(0xFFFFD166), radius = s * 0.08f, center = Offset(cx, topY + s * 0.06f))
            drawCircle(Color(0xFFD90429), radius = s * 0.045f, center = Offset(cx, topY + s * 0.06f))
        }
        "cape_rainbow_shimmer" -> {
            drawStarDot(Offset(cx - bottomHalf * 0.55f, (topY + bottomY) * 0.58f), s * 0.075f, Color.White.copy(alpha = shimmer))
            drawStarDot(Offset(cx + bottomHalf * 0.55f, (topY + bottomY) * 0.58f), s * 0.075f, Color(0xFFFFF3B0).copy(alpha = shimmer))
            drawCircle(Color(0xFFFFE588), radius = s * 0.075f, center = Offset(cx, topY + s * 0.05f))
        }
        "cape_nebula_royal" -> {
            drawStarDot(Offset(cx - bottomHalf * 0.56f, (topY + bottomY) * 0.52f), s * 0.085f, Color(0xFFFFE599).copy(alpha = shimmer))
            drawStarDot(Offset(cx + bottomHalf * 0.56f, (topY + bottomY) * 0.60f), s * 0.080f, Color(0xFF90E0EF).copy(alpha = shimmer))
            drawStarDot(Offset(cx, bottomY - s * 0.14f), s * 0.090f, Color(0xFFFFD166))
            drawCircle(Color(0xFF4CC9F0), radius = s * 0.075f, center = Offset(cx, topY + s * 0.05f))
        }
    }
    if (stage >= 6 && capeId == "cape_nebula_royal") {
        drawStarDot(Offset(cx - bottomHalf * 0.85f, bottomY - s * 0.25f), s * 0.06f, Color.White.copy(alpha = shimmer))
    }
}

internal fun DrawScope.drawEquippedHat(
    hatId: String,
    cx: Float,
    anchor: CreatureAnchorSpec,
    species: CreatureSpecies = CreatureSpecies.SPARK,
    stage: Int = 2,
    idleWave: Float = 0f,
    shimmer: Float = 0.85f
) {
    val sway = sin(idleWave.toDouble()).toFloat()
    val antlerInset = if (species == CreatureSpecies.MOSS && stage >= 4) 0.90f else 1.0f
    val s = anchor.hatScale * antlerInset
    val baseY = anchor.headTopY + s * 0.07f

    when (hatId) {
        "hat_paper_boat" -> {
            val boat = Path().apply {
                moveTo(cx - s * 0.48f, baseY)
                lineTo(cx + s * 0.48f, baseY)
                lineTo(cx + s * 0.30f, baseY - s * 0.25f)
                lineTo(cx, baseY - s * 0.48f)
                lineTo(cx - s * 0.30f, baseY - s * 0.25f)
                close()
            }
            drawPath(boat, Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFEDE4D3))))
            drawPath(boat, Color(0xFF284B63), style = Stroke(width = s * 0.040f, join = StrokeJoin.Round))
            drawLine(
                color = Color(0xFF72BCE3),
                start = Offset(cx - s * 0.28f, baseY - s * 0.09f),
                end = Offset(cx + s * 0.28f, baseY - s * 0.09f),
                strokeWidth = s * 0.030f,
                cap = StrokeCap.Round
            )
        }
        "hat_chef" -> {
            val bandW = s * 0.60f
            val bandH = s * 0.14f
            drawRoundRect(Color(0xFFECEFF1), Offset(cx - bandW / 2f, baseY - bandH), Size(bandW, bandH), CornerRadius(s * 0.04f, s * 0.04f))
            drawCircle(Color.White, radius = s * 0.20f, center = Offset(cx - s * 0.16f, baseY - bandH - s * 0.09f))
            drawCircle(Color.White, radius = s * 0.24f, center = Offset(cx, baseY - bandH - s * 0.16f))
            drawCircle(Color.White, radius = s * 0.20f, center = Offset(cx + s * 0.16f, baseY - bandH - s * 0.09f))
            drawRoundRect(Color(0xFFB0BEC5), Offset(cx - bandW / 2f, baseY - bandH), Size(bandW, bandH), CornerRadius(s * 0.04f, s * 0.04f), style = Stroke(s * 0.030f))
        }
        "hat_pom_beanie" -> {
            val beanieW = s * 0.66f
            val beanieH = s * 0.38f
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFE76F51), Color(0xFFD62828))),
                Offset(cx - beanieW / 2f, baseY - beanieH),
                Size(beanieW, beanieH),
                CornerRadius(beanieW * 0.45f, beanieW * 0.45f)
            )
            drawRoundRect(Color(0xFF264653), Offset(cx - beanieW * 0.52f, baseY - s * 0.11f), Size(beanieW * 1.04f, s * 0.13f), CornerRadius(s * 0.05f, s * 0.05f))
            drawCircle(Color(0xFFF4A261), radius = s * 0.12f, center = Offset(cx, baseY - beanieH - s * 0.05f))
        }
        "hat_straw_summer" -> {
            drawOval(Color(0xFFE9C46A), Offset(cx - s * 0.54f, baseY - s * 0.06f), Size(s * 1.08f, s * 0.17f))
            drawRoundRect(Color(0xFFF1D483), Offset(cx - s * 0.32f, baseY - s * 0.32f), Size(s * 0.64f, s * 0.30f), CornerRadius(s * 0.11f, s * 0.11f))
            drawRoundRect(Color(0xFFE63946), Offset(cx - s * 0.33f, baseY - s * 0.09f), Size(s * 0.66f, s * 0.075f), CornerRadius(s * 0.03f, s * 0.03f))
        }
        "hat_wizard_star" -> {
            drawOval(Color(0xFF1D3557), Offset(cx - s * 0.56f, baseY - s * 0.10f), Size(s * 1.12f, s * 0.21f))
            val cone = Path().apply {
                moveTo(cx - s * 0.34f, baseY - s * 0.01f)
                lineTo(cx, baseY - s * 0.66f)
                lineTo(cx + s * 0.34f, baseY - s * 0.01f)
                close()
            }
            drawPath(cone, Brush.verticalGradient(listOf(Color(0xFF3E6BA8), Color(0xFF1D3557))))
            drawPath(cone, Color(0xFF14243D), style = Stroke(s * 0.030f, join = StrokeJoin.Round))
            drawRoundRect(Color(0xFFFFD166), Offset(cx - s * 0.34f, baseY - s * 0.08f), Size(s * 0.68f, s * 0.06f), CornerRadius(s * 0.02f, s * 0.02f))
            drawStarDot(Offset(cx, baseY - s * 0.32f), s * 0.12f, Color(0xFFFFE07D))
        }
        "hat_wizard_purple_stars" -> {
            // Distinct whimsical curved velvet wizard hat with gold brim & starry constellation
            drawOval(Color(0xFF4A1078), Offset(cx - s * 0.60f, baseY - s * 0.11f), Size(s * 1.20f, s * 0.22f))
            drawOval(Color(0xFFFFD166), Offset(cx - s * 0.60f, baseY - s * 0.11f), Size(s * 1.20f, s * 0.22f), style = Stroke(s * 0.028f))
            val bentCone = Path().apply {
                moveTo(cx - s * 0.36f, baseY - s * 0.02f)
                cubicTo(cx - s * 0.22f, baseY - s * 0.38f, cx - s * 0.02f, baseY - s * 0.64f, cx + s * 0.26f, baseY - s * 0.68f)
                cubicTo(cx + s * 0.14f, baseY - s * 0.44f, cx + s * 0.24f, baseY - s * 0.22f, cx + s * 0.36f, baseY - s * 0.02f)
                close()
            }
            drawPath(bentCone, Brush.verticalGradient(listOf(Color(0xFF9D4EDD), Color(0xFF5A189A), Color(0xFF3C096C))))
            drawPath(bentCone, Color(0xFF240046), style = Stroke(s * 0.032f, join = StrokeJoin.Round))
            drawStarDot(Offset(cx - s * 0.02f, baseY - s * 0.30f), s * 0.12f, Color(0xFFFFE07D))
            drawStarDot(Offset(cx - s * 0.16f, baseY - s * 0.12f), s * 0.075f, Color(0xFFFFE07D))
            drawStarDot(Offset(cx + s * 0.14f, baseY - s * 0.50f), s * 0.075f, Color.White.copy(alpha = shimmer))
        }
        "hat_flower_crown" -> {
            val crownW = s * 0.80f
            drawOval(Color(0xFF2D6A4F), Offset(cx - crownW / 2f, baseY - s * 0.12f), Size(crownW, s * 0.19f), style = Stroke(s * 0.052f))
            listOf(
                Triple(-0.26f, -0.04f, Color(0xFFFFB4D6)),
                Triple(0f, -0.09f, Color(0xFFFFD166)),
                Triple(0.26f, -0.04f, Color(0xFF80ED99)),
                Triple(-0.13f, -0.07f, Color(0xFF90E0EF)),
                Triple(0.13f, -0.07f, Color(0xFFFF9E00))
            ).forEach { (fx, fy, c) ->
                drawCircle(c, radius = s * 0.078f, center = Offset(cx + s * fx, baseY + s * fy))
                drawCircle(Color.White.copy(alpha = 0.9f), radius = s * 0.028f, center = Offset(cx + s * fx, baseY + s * fy))
            }
        }
        "hat_aviator_cap" -> {
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF77492A), Color(0xFF4A2810))), Offset(cx - s * 0.42f, baseY - s * 0.35f), Size(s * 0.84f, s * 0.40f), CornerRadius(s * 0.21f, s * 0.21f))
            drawRoundRect(Color(0xFF4A2810), Offset(cx - s * 0.44f, baseY - s * 0.08f), Size(s * 0.15f, s * 0.24f), CornerRadius(s * 0.05f, s * 0.05f))
            drawRoundRect(Color(0xFF4A2810), Offset(cx + s * 0.29f, baseY - s * 0.08f), Size(s * 0.15f, s * 0.24f), CornerRadius(s * 0.05f, s * 0.05f))
            drawCircle(Color(0xFF90E0EF), radius = s * 0.095f, center = Offset(cx - s * 0.13f, baseY - s * 0.20f))
            drawCircle(Color(0xFF90E0EF), radius = s * 0.095f, center = Offset(cx + s * 0.13f, baseY - s * 0.20f))
            drawCircle(Color(0xFFFFD166), radius = s * 0.095f, center = Offset(cx - s * 0.13f, baseY - s * 0.20f), style = Stroke(s * 0.032f))
            drawCircle(Color(0xFFFFD166), radius = s * 0.095f, center = Offset(cx + s * 0.13f, baseY - s * 0.20f), style = Stroke(s * 0.032f))
        }
        "hat_streak_7" -> {
            drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFD62828))), Offset(cx - s * 0.40f, baseY - s * 0.24f), Size(s * 0.80f, s * 0.24f), CornerRadius(s * 0.09f, s * 0.09f))
            drawStarDot(Offset(cx, baseY - s * 0.30f), s * 0.16f, Color(0xFFFFBE0B))
            drawStarDot(Offset(cx, baseY - s * 0.30f), s * 0.08f, Color.White)
        }
        "hat_astronaut" -> {
            val helmR = maxOf(anchor.headRx * 1.24f, (anchor.neckY - anchor.headTopY) * 0.68f)
            val helmCenter = Offset(cx, anchor.headCenterY - anchor.headRx * 0.04f)
            // Starlight antenna on top
            drawLine(Color(0xFF94A3B8), Offset(cx, helmCenter.y - helmR), Offset(cx, helmCenter.y - helmR - s * 0.18f), strokeWidth = s * 0.04f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFD166).copy(alpha = shimmer), radius = s * 0.065f, center = Offset(cx, helmCenter.y - helmR - s * 0.20f))
            drawCircle(Color(0xFFBDEFFF).copy(alpha = 0.22f), radius = helmR, center = helmCenter)
            drawCircle(Color(0xFF72D6F5).copy(alpha = 0.80f), radius = helmR, center = helmCenter, style = Stroke(width = s * 0.070f))
            drawArc(Color.White.copy(alpha = 0.72f), 200f, 62f, false, Offset(helmCenter.x - helmR * 0.80f, helmCenter.y - helmR * 0.80f), Size(helmR * 1.60f, helmR * 1.60f), style = Stroke(s * 0.055f, cap = StrokeCap.Round))
        }
        "hat_tiny_golden_crown" -> {
            val crown = Path().apply {
                moveTo(cx - s * 0.32f, baseY)
                lineTo(cx - s * 0.36f, baseY - s * 0.28f)
                lineTo(cx - s * 0.12f, baseY - s * 0.12f)
                lineTo(cx, baseY - s * 0.38f)
                lineTo(cx + s * 0.12f, baseY - s * 0.12f)
                lineTo(cx + s * 0.36f, baseY - s * 0.28f)
                lineTo(cx + s * 0.32f, baseY)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFD166), Color(0xFFE09F1F))))
            drawPath(crown, Color(0xFF9E6408), style = Stroke(s * 0.032f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFE63946), radius = s * 0.050f, center = Offset(cx, baseY - s * 0.10f))
            drawCircle(Color(0xFF0096C7), radius = s * 0.038f, center = Offset(cx - s * 0.18f, baseY - s * 0.06f))
            drawCircle(Color(0xFF0096C7), radius = s * 0.038f, center = Offset(cx + s * 0.18f, baseY - s * 0.06f))
            drawStarDot(Offset(cx, baseY - s * 0.42f), s * 0.075f, Color.White.copy(alpha = shimmer))
        }
        "hat_graduation_cap" -> {
            val capTop = Path().apply {
                moveTo(cx, baseY - s * 0.38f)
                lineTo(cx + s * 0.44f, baseY - s * 0.22f)
                lineTo(cx, baseY - s * 0.06f)
                lineTo(cx - s * 0.44f, baseY - s * 0.22f)
                close()
            }
            drawRoundRect(Color(0xFF0F172A), Offset(cx - s * 0.20f, baseY - s * 0.14f), Size(s * 0.40f, s * 0.15f), CornerRadius(s * 0.04f, s * 0.04f))
            drawPath(capTop, Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))))
            drawPath(capTop, Color(0xFFFFD166).copy(alpha = 0.72f), style = Stroke(s * 0.022f, join = StrokeJoin.Round))
            drawLine(Color(0xFFFFD166), Offset(cx, baseY - s * 0.22f), Offset(cx + s * (0.36f + sway * 0.03f), baseY - s * 0.02f), strokeWidth = s * 0.034f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFD166), radius = s * 0.055f, center = Offset(cx + s * (0.36f + sway * 0.03f), baseY - s * 0.02f))
        }
        else -> {
            // Legendary hat_guardian_crown: luminous halo + jeweled diadem + orbiting sparkles
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFEA8A).copy(alpha = 0.42f * shimmer), Color.Transparent), Offset(cx, baseY - s * 0.24f), s * 0.62f),
                radius = s * 0.62f,
                center = Offset(cx, baseY - s * 0.24f)
            )
            val crown = Path().apply {
                moveTo(cx - s * 0.42f, baseY)
                lineTo(cx - s * 0.48f, baseY - s * 0.36f)
                lineTo(cx - s * 0.18f, baseY - s * 0.16f)
                lineTo(cx, baseY - s * 0.50f)
                lineTo(cx + s * 0.18f, baseY - s * 0.16f)
                lineTo(cx + s * 0.48f, baseY - s * 0.36f)
                lineTo(cx + s * 0.42f, baseY)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF7C2), Color(0xFFFFD166), Color(0xFFDD8A12))))
            drawPath(crown, Color(0xFF9E6408), style = Stroke(s * 0.036f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFD90429), radius = s * 0.072f, center = Offset(cx, baseY - s * 0.15f))
            drawCircle(Color(0xFF4CC9F0), radius = s * 0.048f, center = Offset(cx - s * 0.22f, baseY - s * 0.08f))
            drawCircle(Color(0xFF4CC9F0), radius = s * 0.048f, center = Offset(cx + s * 0.22f, baseY - s * 0.08f))
            drawStarDot(Offset(cx, baseY - s * 0.54f), s * 0.095f, Color(0xFFFFF3B0).copy(alpha = shimmer))
        }
    }
}

private fun heartLensPath(cx: Float, cy: Float, r: Float): Path {
    return Path().apply {
        moveTo(cx, cy + r * 0.85f)
        cubicTo(cx - r * 1.35f, cy + r * 0.08f, cx - r * 1.15f, cy - r * 0.92f, cx, cy - r * 0.32f)
        cubicTo(cx + r * 1.15f, cy - r * 0.92f, cx + r * 1.35f, cy + r * 0.08f, cx, cy + r * 0.85f)
        close()
    }
}

internal fun DrawScope.drawEquippedGlasses(
    glassesId: String,
    cx: Float,
    anchor: CreatureAnchorSpec,
    shimmer: Float = 0.85f
) {
    val eyeY = anchor.eyeY
    val eyeDx = anchor.eyeDx
    val eyeR = anchor.eyeR
    val s = anchor.itemScale

    when (glassesId) {
        "glasses_gold_round" -> {
            val frame = Color(0xFFFFD166)
            val lensR = eyeR * 1.28f
            drawCircle(Color(0xFFE0F7FA).copy(alpha = 0.18f), radius = lensR, center = Offset(cx - eyeDx, eyeY))
            drawCircle(Color(0xFFE0F7FA).copy(alpha = 0.18f), radius = lensR, center = Offset(cx + eyeDx, eyeY))
            drawCircle(frame, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(s * 0.032f))
            drawCircle(frame, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.032f))
            drawArc(frame, 200f, 140f, false, Offset(cx - eyeDx + lensR, eyeY - s * 0.06f), Size((eyeDx - lensR) * 2f, s * 0.10f), style = Stroke(s * 0.030f, cap = StrokeCap.Round))
        }
        "glasses_round_scholar" -> {
            val frame = Color(0xFF5C3A21)
            val lensR = eyeR * 1.30f
            drawCircle(frame, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(s * 0.052f))
            drawCircle(frame, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.052f))
            drawLine(frame, Offset(cx - eyeDx + lensR, eyeY), Offset(cx + eyeDx - lensR, eyeY), strokeWidth = s * 0.044f)
            drawLine(frame, Offset(cx - eyeDx - lensR, eyeY - s * 0.04f), Offset(cx - eyeDx - lensR - s * 0.12f, eyeY - s * 0.08f), strokeWidth = s * 0.036f, cap = StrokeCap.Round)
            drawLine(frame, Offset(cx + eyeDx + lensR, eyeY - s * 0.04f), Offset(cx + eyeDx + lensR + s * 0.12f, eyeY - s * 0.08f), strokeWidth = s * 0.036f, cap = StrokeCap.Round)
        }
        "glasses_heart_pink" -> {
            val heartFrame = Color(0xFFFF4D8D)
            val heartTint = Color(0xFFFF9EC2).copy(alpha = 0.42f)
            val r = eyeR * 1.32f
            listOf(-1f, 1f).forEach { dir ->
                val p = heartLensPath(cx + dir * eyeDx, eyeY, r)
                drawPath(p, heartTint)
                drawPath(p, heartFrame, style = Stroke(s * 0.042f, join = StrokeJoin.Round))
            }
            drawLine(heartFrame, Offset(cx - eyeDx + r * 0.72f, eyeY - r * 0.16f), Offset(cx + eyeDx - r * 0.72f, eyeY - r * 0.16f), strokeWidth = s * 0.038f, cap = StrokeCap.Round)
        }
        "glasses_cool_shades" -> {
            val shadeW = eyeR * 2.65f
            val shadeH = eyeR * 1.75f
            listOf(-1f, 1f).forEach { dir ->
                val leftX = cx + dir * eyeDx - shadeW / 2f
                val topY = eyeY - shadeH / 2f
                drawRoundRect(
                    Brush.verticalGradient(listOf(Color(0xFF1F2937), Color(0xFF0F172A))),
                    Offset(leftX, topY),
                    Size(shadeW, shadeH),
                    CornerRadius(s * 0.07f, s * 0.07f)
                )
                drawLine(Color.White.copy(alpha = 0.45f), Offset(leftX + shadeW * 0.18f, topY + shadeH * 0.25f), Offset(leftX + shadeW * 0.45f, topY + shadeH * 0.65f), strokeWidth = s * 0.028f, cap = StrokeCap.Round)
            }
            drawLine(Color(0xFFFFD166), Offset(cx - eyeDx + shadeW * 0.45f, eyeY - shadeH * 0.22f), Offset(cx + eyeDx - shadeW * 0.45f, eyeY - shadeH * 0.22f), strokeWidth = s * 0.046f)
        }
        "glasses_scientist_goggles" -> {
            val brass = Color(0xFFC67D28)
            val lensR = eyeR * 1.36f
            drawCircle(Color(0xFF90E0EF).copy(alpha = 0.22f), radius = lensR, center = Offset(cx - eyeDx, eyeY))
            drawCircle(Color(0xFF4CC9F0).copy(alpha = 0.34f), radius = lensR, center = Offset(cx + eyeDx, eyeY))
            drawCircle(brass, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(s * 0.058f))
            drawCircle(brass, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.058f))
            drawLine(brass, Offset(cx - eyeDx + lensR, eyeY), Offset(cx + eyeDx - lensR, eyeY), strokeWidth = s * 0.050f)
            drawCircle(Color(0xFFFFD166), radius = lensR * 0.56f, center = Offset(cx + eyeDx + lensR * 0.32f, eyeY - lensR * 0.26f), style = Stroke(s * 0.032f))
        }
        else -> {
            // Legendary glasses_cosmic_monocle: glowing crystal lens, gold bezel, star chain & sparkle
            val lensR = eyeR * 1.40f
            val mx = cx + eyeDx
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF90E0EF).copy(alpha = 0.45f), Color(0xFF7209B7).copy(alpha = 0.22f)), Offset(mx, eyeY), lensR),
                radius = lensR,
                center = Offset(mx, eyeY)
            )
            drawCircle(Color(0xFFFFD166), radius = lensR, center = Offset(mx, eyeY), style = Stroke(s * 0.052f))
            drawLine(Color(0xFFFFD166), Offset(mx + lensR * 0.95f, eyeY + s * 0.04f), Offset(mx + lensR * 1.18f, eyeY + s * 0.42f), strokeWidth = s * 0.024f, cap = StrokeCap.Round)
            drawStarDot(Offset(mx + lensR * 1.18f, eyeY + s * 0.46f), s * 0.068f, Color(0xFFFFE588).copy(alpha = shimmer))
            drawStarDot(Offset(mx - lensR * 0.45f, eyeY - lensR * 0.55f), s * 0.07f, Color.White.copy(alpha = shimmer))
        }
    }
}

internal fun DrawScope.drawEquippedAccessory(
    accId: String,
    cx: Float,
    anchor: CreatureAnchorSpec,
    shimmer: Float,
    species: CreatureSpecies = CreatureSpecies.SPARK
) {
    val s = anchor.itemScale
    val neckY = anchor.neckY

    when (accId) {
        "acc_red_bowtie_simple" -> {
            // Common plain red soft fabric bow tie with crisp white polka dots
            val wing = s * 0.22f
            val h = s * 0.115f
            val left = Path().apply {
                moveTo(cx, neckY)
                quadraticTo(cx - wing * 0.85f, neckY - h * 1.15f, cx - wing, neckY)
                quadraticTo(cx - wing * 0.85f, neckY + h * 1.15f, cx, neckY)
                close()
            }
            val right = Path().apply {
                moveTo(cx, neckY)
                quadraticTo(cx + wing * 0.85f, neckY - h * 1.15f, cx + wing, neckY)
                quadraticTo(cx + wing * 0.85f, neckY + h * 1.15f, cx, neckY)
                close()
            }
            val redFabric = Color(0xFFE63946)
            val redEdge = Color(0xFF9E1F28)
            drawPath(left, redFabric)
            drawPath(right, redFabric)
            drawPath(left, redEdge, style = Stroke(s * 0.022f, join = StrokeJoin.Round))
            drawPath(right, redEdge, style = Stroke(s * 0.022f, join = StrokeJoin.Round))
            // Crisp white polka dots
            listOf(
                Offset(cx - wing * 0.52f, neckY - h * 0.28f),
                Offset(cx - wing * 0.64f, neckY + h * 0.28f),
                Offset(cx + wing * 0.52f, neckY - h * 0.28f),
                Offset(cx + wing * 0.64f, neckY + h * 0.28f)
            ).forEach { dot ->
                drawCircle(Color.White.copy(alpha = 0.92f), radius = s * 0.024f, center = dot)
            }
            drawCircle(Color(0xFFC1121F), radius = s * 0.052f, center = Offset(cx, neckY))
            drawCircle(redEdge, radius = s * 0.052f, center = Offset(cx, neckY), style = Stroke(s * 0.018f))
        }
        "acc_red_bowtie" -> {
            // Epic deep ruby satin bow tie with gold trim, large faceted ruby center gem & sparkle
            val wing = s * 0.26f
            val h = s * 0.14f
            val left = Path().apply {
                moveTo(cx, neckY)
                lineTo(cx - wing, neckY - h)
                quadraticTo(cx - wing * 1.08f, neckY, cx - wing, neckY + h)
                close()
            }
            val right = Path().apply {
                moveTo(cx, neckY)
                lineTo(cx + wing, neckY - h)
                quadraticTo(cx + wing * 1.08f, neckY, cx + wing, neckY + h)
                close()
            }
            val satinBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFD90429), Color(0xFF9B0622), Color(0xFF5E0314)),
                startY = neckY - h,
                endY = neckY + h
            )
            drawPath(left, satinBrush)
            drawPath(right, satinBrush)
            drawPath(left, Color(0xFFFFD166), style = Stroke(s * 0.030f, join = StrokeJoin.Round))
            drawPath(right, Color(0xFFFFD166), style = Stroke(s * 0.030f, join = StrokeJoin.Round))
            // Satin pleat folds
            drawLine(Color(0xFFFF8FA3).copy(alpha = 0.55f), Offset(cx - s * 0.06f, neckY), Offset(cx - wing * 0.72f, neckY - h * 0.30f), strokeWidth = s * 0.018f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF8FA3).copy(alpha = 0.55f), Offset(cx + s * 0.06f, neckY), Offset(cx + wing * 0.72f, neckY - h * 0.30f), strokeWidth = s * 0.018f, cap = StrokeCap.Round)
            // Gold bezel + large faceted ruby gem center
            drawCircle(Color(0xFFFFD166), radius = s * 0.072f, center = Offset(cx, neckY))
            val gem = Path().apply {
                moveTo(cx, neckY - s * 0.056f)
                lineTo(cx + s * 0.052f, neckY)
                lineTo(cx, neckY + s * 0.056f)
                lineTo(cx - s * 0.052f, neckY)
                close()
            }
            drawPath(gem, Brush.radialGradient(listOf(Color(0xFFFF4D6D), Color(0xFFA4133C)), Offset(cx, neckY), s * 0.06f))
            drawCircle(Color.White.copy(alpha = 0.90f), radius = s * 0.018f, center = Offset(cx - s * 0.016f, neckY - s * 0.018f))
            drawStarDot(Offset(cx + wing * 0.78f, neckY - h * 0.85f), s * 0.065f, Color(0xFFFFE599).copy(alpha = shimmer))
        }
        "acc_striped_wool_scarf" -> {
            val scarfW = if (species == CreatureSpecies.WAVE) anchor.headRx * 1.48f else anchor.headRx * 1.40f
            drawRoundRect(
                Brush.horizontalGradient(listOf(Color(0xFFE76F51), Color(0xFF264653), Color(0xFFE76F51), Color(0xFF264653))),
                Offset(cx - scarfW / 2f, neckY - s * 0.05f),
                Size(scarfW, s * 0.16f),
                CornerRadius(s * 0.08f, s * 0.08f)
            )
            drawRoundRect(Color(0xFFF4A261), Offset(cx + scarfW * 0.12f, neckY + s * 0.06f), Size(s * 0.16f, s * 0.32f), CornerRadius(s * 0.05f, s * 0.05f))
        }
        "acc_cozy_scarf" -> {
            val scarfW = if (species == CreatureSpecies.WAVE) anchor.headRx * 1.50f else anchor.headRx * 1.42f
            drawRoundRect(
                Brush.horizontalGradient(listOf(Color(0xFFF77F00), Color(0xFFFCBF49), Color(0xFFF77F00))),
                Offset(cx - scarfW / 2f, neckY - s * 0.06f),
                Size(scarfW, s * 0.18f),
                CornerRadius(s * 0.09f, s * 0.09f)
            )
            drawRoundRect(Color(0xFFD62828), Offset(cx + scarfW * 0.14f, neckY + s * 0.07f), Size(s * 0.18f, s * 0.36f), CornerRadius(s * 0.07f, s * 0.07f))
            // Golden autumn leaf clasp + fringe stitches
            drawOval(Color(0xFFFFE07D), Offset(cx - s * 0.06f, neckY - s * 0.02f), Size(s * 0.12f, s * 0.08f))
            listOf(0.03f, 0.09f, 0.15f).forEach { dx ->
                drawLine(Color(0xFFFFD166), Offset(cx + scarfW * 0.14f + s * dx, neckY + s * 0.42f), Offset(cx + scarfW * 0.14f + s * dx, neckY + s * 0.47f), strokeWidth = s * 0.020f, cap = StrokeCap.Round)
            }
        }
        "acc_star_necklace" -> {
            val arcW = anchor.headRx * 1.06f
            drawArc(Color(0xFFFFD166), 15f, 150f, false, Offset(cx - arcW / 2f, neckY - s * 0.08f), Size(arcW, s * 0.24f), style = Stroke(s * 0.032f))
            drawStarDot(Offset(cx, neckY + s * 0.14f), s * 0.115f, Color(0xFFFFB703))
            drawStarDot(Offset(cx, neckY + s * 0.14f), s * 0.055f, Color(0xFFFFF3B0))
        }
        "acc_glowing_halo" -> {
            val haloY = anchor.headTopY - s * 0.16f
            drawOval(Color(0xFFFFE588).copy(alpha = 0.36f * shimmer), Offset(cx - s * 0.46f, haloY - s * 0.12f), Size(s * 0.92f, s * 0.24f))
            drawOval(Color(0xFFFFD166).copy(alpha = 0.95f), Offset(cx - s * 0.38f, haloY - s * 0.08f), Size(s * 0.76f, s * 0.16f), style = Stroke(s * 0.056f))
            drawOval(Color.White.copy(alpha = 0.85f), Offset(cx - s * 0.30f, haloY - s * 0.05f), Size(s * 0.60f, s * 0.10f), style = Stroke(s * 0.020f))
            drawStarDot(Offset(cx - s * 0.28f, haloY), s * 0.075f, Color(0xFFFFF3B0).copy(alpha = shimmer))
            drawStarDot(Offset(cx + s * 0.28f, haloY), s * 0.075f, Color(0xFFFFF3B0).copy(alpha = shimmer))
        }
        "acc_reviews_100" -> {
            val lx = anchor.lanternPos.x
            val ly = anchor.lanternPos.y
            drawCircle(Color(0xFFFFE57F).copy(alpha = 0.42f * shimmer), radius = s * 0.36f, center = Offset(lx, ly))
            drawRoundRect(Color(0xFF1D3E5D), Offset(lx - s * 0.14f, ly - s * 0.20f), Size(s * 0.28f, s * 0.38f), CornerRadius(s * 0.06f, s * 0.06f))
            drawRoundRect(Color(0xFFFFD166), Offset(lx - s * 0.14f, ly - s * 0.20f), Size(s * 0.28f, s * 0.38f), CornerRadius(s * 0.06f, s * 0.06f), style = Stroke(s * 0.028f))
            drawCircle(Color(0xFFFFD166), radius = s * 0.095f, center = Offset(lx, ly))
            drawCircle(Color.White.copy(alpha = 0.88f), radius = s * 0.045f, center = Offset(lx, ly))
        }
    }
}

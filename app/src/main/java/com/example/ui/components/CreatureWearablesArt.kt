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

internal fun DrawScope.drawEquippedCape(
    capeId: String,
    cx: Float,
    anchor: CreatureAnchorSpec
) {
    val capeColors = when (capeId) {
        "cape_leaf_green" -> listOf(Color(0xFF52B788), Color(0xFF2D6A4F))
        "cape_classic_red" -> listOf(Color(0xFFEF476F), Color(0xFFD62828))
        "cape_midnight_blue" -> listOf(Color(0xFF3A5A9B), Color(0xFF1D3557))
        "cape_starry_night" -> listOf(Color(0xFF1E293B), Color(0xFF0F172A))
        "cape_streak_30" -> listOf(Color(0xFFEF476F), Color(0xFFD62828))
        "cape_royal_purple" -> listOf(Color(0xFF8A2BE2), Color(0xFF4B0082))
        "cape_rainbow_shimmer" -> listOf(Color(0xFFFF70A6), Color(0xFFFF9770), Color(0xFFFFD670), Color(0xFFE9FF70), Color(0xFF70D6FF))
        else -> listOf(Color(0xFF8338EC), Color(0xFF4A148C))
    }
    val trimColor = when (capeId) {
        "cape_classic_red" -> Color(0xFFFFD166)
        "cape_streak_30" -> Color(0xFFFFD166)
        "cape_nebula_royal" -> Color(0xFFFFE599)
        "cape_royal_purple" -> Color.White
        else -> Color.White.copy(alpha = 0.72f)
    }

    val topY = anchor.capeTopY
    val bottomY = anchor.capeBottomY
    val topHalf = anchor.bodyRx * 0.72f
    val bottomHalf = anchor.bodyRx * 1.28f

    val capePath = Path().apply {
        moveTo(cx - topHalf, topY)
        cubicTo(
            cx - bottomHalf * 0.92f, (topY + bottomY) * 0.5f,
            cx - bottomHalf * 1.05f, bottomY - (bottomY - topY) * 0.08f,
            cx - bottomHalf, bottomY
        )
        quadraticTo(cx, bottomY + (bottomY - topY) * 0.08f, cx + bottomHalf, bottomY)
        cubicTo(
            cx + bottomHalf * 1.05f, bottomY - (bottomY - topY) * 0.08f,
            cx + bottomHalf * 0.92f, (topY + bottomY) * 0.5f,
            cx + topHalf, topY
        )
        close()
    }
    drawPath(capePath, Brush.verticalGradient(capeColors, startY = topY, endY = bottomY))
    drawPath(capePath, trimColor, style = Stroke(width = anchor.itemScale * 0.048f, join = StrokeJoin.Round))

    when (capeId) {
        "cape_classic_red" -> {
            drawCircle(Color(0xFFFFD166), radius = anchor.itemScale * 0.075f, center = Offset(cx, topY + anchor.itemScale * 0.04f))
            drawCircle(Color(0xFFD62828), radius = anchor.itemScale * 0.038f, center = Offset(cx, topY + anchor.itemScale * 0.04f))
        }
        "cape_starry_night" -> {
            drawStarDot(Offset(cx - bottomHalf * 0.5f, (topY + bottomY) * 0.55f), anchor.itemScale * 0.07f, Color.White)
            drawStarDot(Offset(cx + bottomHalf * 0.45f, (topY + bottomY) * 0.65f), anchor.itemScale * 0.06f, Color(0xFFFFE07D))
            drawStarDot(Offset(cx, bottomY - anchor.itemScale * 0.12f), anchor.itemScale * 0.07f, Color.White)
        }
        "cape_royal_purple" -> {
            drawRoundRect(
                Color.White,
                Offset(cx - topHalf * 1.1f, topY - anchor.itemScale * 0.04f),
                Size(topHalf * 2.2f, anchor.itemScale * 0.12f),
                CornerRadius(anchor.itemScale * 0.06f, anchor.itemScale * 0.06f)
            )
        }
    }
}

internal fun DrawScope.drawEquippedHat(
    hatId: String,
    cx: Float,
    anchor: CreatureAnchorSpec
) {
    val s = anchor.hatScale
    val baseY = anchor.headTopY + s * 0.06f

    when (hatId) {
        "hat_paper_boat" -> {
            val boat = Path().apply {
                moveTo(cx - s * 0.52f, baseY)
                lineTo(cx + s * 0.52f, baseY)
                lineTo(cx + s * 0.34f, baseY - s * 0.28f)
                lineTo(cx, baseY - s * 0.54f)
                lineTo(cx - s * 0.34f, baseY - s * 0.28f)
                close()
            }
            drawPath(boat, Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFEDE4D3))))
            drawPath(boat, Color(0xFF284B63), style = Stroke(width = s * 0.042f, join = StrokeJoin.Round))
            drawLine(
                color = Color(0xFF90E0EF),
                start = Offset(cx - s * 0.32f, baseY - s * 0.10f),
                end = Offset(cx + s * 0.32f, baseY - s * 0.10f),
                strokeWidth = s * 0.035f,
                cap = StrokeCap.Round
            )
        }
        "hat_chef" -> {
            val bandW = s * 0.64f
            val bandH = s * 0.15f
            drawRoundRect(
                Color(0xFFECEFF1),
                Offset(cx - bandW / 2f, baseY - bandH),
                Size(bandW, bandH),
                CornerRadius(s * 0.04f, s * 0.04f)
            )
            drawRoundRect(
                Color(0xFFB0BEC5),
                Offset(cx - bandW / 2f, baseY - bandH),
                Size(bandW, bandH),
                CornerRadius(s * 0.04f, s * 0.04f),
                style = Stroke(s * 0.032f)
            )
            drawCircle(Color.White, radius = s * 0.22f, center = Offset(cx - s * 0.18f, baseY - bandH - s * 0.10f))
            drawCircle(Color.White, radius = s * 0.26f, center = Offset(cx, baseY - bandH - s * 0.18f))
            drawCircle(Color.White, radius = s * 0.22f, center = Offset(cx + s * 0.18f, baseY - bandH - s * 0.10f))
        }
        "hat_pom_beanie" -> {
            val beanieW = s * 0.70f
            val beanieH = s * 0.42f
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFE76F51), Color(0xFFD62828))),
                Offset(cx - beanieW / 2f, baseY - beanieH),
                Size(beanieW, beanieH),
                CornerRadius(beanieW * 0.45f, beanieW * 0.45f)
            )
            drawRoundRect(
                Color(0xFF264653),
                Offset(cx - beanieW * 0.52f, baseY - s * 0.12f),
                Size(beanieW * 1.04f, s * 0.14f),
                CornerRadius(s * 0.05f, s * 0.05f)
            )
            drawCircle(Color(0xFFF4A261), radius = s * 0.13f, center = Offset(cx, baseY - beanieH - s * 0.06f))
        }
        "hat_straw_summer" -> {
            drawOval(Color(0xFFE9C46A), Offset(cx - s * 0.58f, baseY - s * 0.06f), Size(s * 1.16f, s * 0.18f))
            drawRoundRect(
                Color(0xFFE9C46A),
                Offset(cx - s * 0.34f, baseY - s * 0.34f),
                Size(s * 0.68f, s * 0.32f),
                CornerRadius(s * 0.12f, s * 0.12f)
            )
            drawRoundRect(
                Color(0xFFE63946),
                Offset(cx - s * 0.35f, baseY - s * 0.10f),
                Size(s * 0.70f, s * 0.08f),
                CornerRadius(s * 0.03f, s * 0.03f)
            )
        }
        "hat_wizard_star", "hat_wizard_purple_stars" -> {
            val brimColor = if (hatId == "hat_wizard_purple_stars") Color(0xFF5A189A) else Color(0xFF244068)
            val coneColors = if (hatId == "hat_wizard_purple_stars") {
                listOf(Color(0xFF7B2CBF), Color(0xFF3C096C))
            } else {
                listOf(Color(0xFF3E6BA8), Color(0xFF1D3557))
            }
            drawOval(
                color = brimColor,
                topLeft = Offset(cx - s * 0.62f, baseY - s * 0.12f),
                size = Size(s * 1.24f, s * 0.24f)
            )
            val cone = Path().apply {
                moveTo(cx - s * 0.38f, baseY - s * 0.02f)
                cubicTo(
                    cx - s * 0.20f, baseY - s * 0.42f,
                    cx + s * 0.02f, baseY - s * 0.68f,
                    cx + s * 0.12f, baseY - s * 0.80f
                )
                cubicTo(
                    cx + s * 0.22f, baseY - s * 0.54f,
                    cx + s * 0.30f, baseY - s * 0.25f,
                    cx + s * 0.38f, baseY - s * 0.02f
                )
                close()
            }
            drawPath(cone, Brush.verticalGradient(coneColors))
            drawPath(cone, Color(0xFF14243D), style = Stroke(s * 0.032f, join = StrokeJoin.Round))
            drawStarDot(Offset(cx + s * 0.02f, baseY - s * 0.34f), s * 0.13f, Color(0xFFFFE07D))
            if (hatId == "hat_wizard_purple_stars") {
                drawStarDot(Offset(cx - s * 0.16f, baseY - s * 0.12f), s * 0.08f, Color(0xFFFFE07D))
                drawStarDot(Offset(cx + s * 0.12f, baseY - s * 0.54f), s * 0.08f, Color(0xFFFFE07D))
            }
        }
        "hat_flower_crown" -> {
            val crownW = s * 0.82f
            drawOval(Color(0xFF2D6A4F), Offset(cx - crownW / 2f, baseY - s * 0.12f), Size(crownW, s * 0.20f), style = Stroke(s * 0.055f))
            drawCircle(Color(0xFFFFB4D6), radius = s * 0.085f, center = Offset(cx - s * 0.26f, baseY - s * 0.04f))
            drawCircle(Color(0xFFFFD166), radius = s * 0.085f, center = Offset(cx, baseY - s * 0.09f))
            drawCircle(Color(0xFF80ED99), radius = s * 0.085f, center = Offset(cx + s * 0.26f, baseY - s * 0.04f))
            drawCircle(Color(0xFF90E0EF), radius = s * 0.065f, center = Offset(cx - s * 0.13f, baseY - s * 0.07f))
            drawCircle(Color(0xFFFF9E00), radius = s * 0.065f, center = Offset(cx + s * 0.13f, baseY - s * 0.07f))
        }
        "hat_aviator_cap" -> {
            drawRoundRect(
                Color(0xFF5C3A21),
                Offset(cx - s * 0.44f, baseY - s * 0.36f),
                Size(s * 0.88f, s * 0.42f),
                CornerRadius(s * 0.22f, s * 0.22f)
            )
            drawRoundRect(
                Color(0xFF4A2810),
                Offset(cx - s * 0.46f, baseY - s * 0.08f),
                Size(s * 0.16f, s * 0.26f),
                CornerRadius(s * 0.06f, s * 0.06f)
            )
            drawRoundRect(
                Color(0xFF4A2810),
                Offset(cx + s * 0.30f, baseY - s * 0.08f),
                Size(s * 0.16f, s * 0.26f),
                CornerRadius(s * 0.06f, s * 0.06f)
            )
            drawCircle(Color(0xFF90E0EF), radius = s * 0.10f, center = Offset(cx - s * 0.13f, baseY - s * 0.20f))
            drawCircle(Color(0xFF90E0EF), radius = s * 0.10f, center = Offset(cx + s * 0.13f, baseY - s * 0.20f))
            drawCircle(Color(0xFFFFD166), radius = s * 0.10f, center = Offset(cx - s * 0.13f, baseY - s * 0.20f), style = Stroke(s * 0.032f))
            drawCircle(Color(0xFFFFD166), radius = s * 0.10f, center = Offset(cx + s * 0.13f, baseY - s * 0.20f), style = Stroke(s * 0.032f))
        }
        "hat_astronaut" -> {
            val helmR = maxOf(anchor.headRx * 1.32f, (anchor.neckY - anchor.headTopY) * 0.72f)
            val helmCenter = Offset(cx, anchor.headCenterY - anchor.headRx * 0.04f)
            drawCircle(
                color = Color(0xFFBDEFFF).copy(alpha = 0.22f),
                radius = helmR,
                center = helmCenter
            )
            drawCircle(
                color = Color(0xFF72D6F5).copy(alpha = 0.72f),
                radius = helmR,
                center = helmCenter,
                style = Stroke(width = s * 0.068f)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.68f),
                startAngle = 200f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(helmCenter.x - helmR * 0.80f, helmCenter.y - helmR * 0.80f),
                size = Size(helmR * 1.60f, helmR * 1.60f),
                style = Stroke(width = s * 0.055f, cap = StrokeCap.Round)
            )
        }
        "hat_tiny_golden_crown" -> {
            val crown = Path().apply {
                moveTo(cx - s * 0.32f, baseY)
                lineTo(cx - s * 0.36f, baseY - s * 0.28f)
                lineTo(cx - s * 0.12f, baseY - s * 0.12f)
                lineTo(cx, baseY - s * 0.36f)
                lineTo(cx + s * 0.12f, baseY - s * 0.12f)
                lineTo(cx + s * 0.36f, baseY - s * 0.28f)
                lineTo(cx + s * 0.32f, baseY)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFEA8A), Color(0xFFFFB703))))
            drawPath(crown, Color(0xFFAD6D0B), style = Stroke(s * 0.028f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFE63946), radius = s * 0.045f, center = Offset(cx, baseY - s * 0.10f))
            drawCircle(Color(0xFF0077B6), radius = s * 0.035f, center = Offset(cx - s * 0.18f, baseY - s * 0.06f))
            drawCircle(Color(0xFF0077B6), radius = s * 0.035f, center = Offset(cx + s * 0.18f, baseY - s * 0.06f))
        }
        "hat_graduation_cap" -> {
            val capTop = Path().apply {
                moveTo(cx, baseY - s * 0.40f)
                lineTo(cx + s * 0.45f, baseY - s * 0.24f)
                lineTo(cx, baseY - s * 0.08f)
                lineTo(cx - s * 0.45f, baseY - s * 0.24f)
                close()
            }
            drawPath(capTop, Color(0xFF1E293B))
            drawRoundRect(
                Color(0xFF0F172A),
                Offset(cx - s * 0.20f, baseY - s * 0.14f),
                Size(s * 0.40f, s * 0.16f),
                CornerRadius(s * 0.04f, s * 0.04f)
            )
            drawLine(
                Color(0xFFFFD166),
                Offset(cx, baseY - s * 0.24f),
                Offset(cx + s * 0.38f, baseY - s * 0.04f),
                strokeWidth = s * 0.032f
            )
            drawCircle(Color(0xFFFFD166), radius = s * 0.055f, center = Offset(cx + s * 0.38f, baseY - s * 0.04f))
        }
        "hat_streak_7" -> {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFD62828))),
                topLeft = Offset(cx - s * 0.42f, baseY - s * 0.28f),
                size = Size(s * 0.84f, s * 0.28f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
            )
            drawStarDot(Offset(cx, baseY - s * 0.34f), s * 0.16f, Color(0xFFFFBE0B))
        }
        else -> {
            val crown = Path().apply {
                moveTo(cx - s * 0.44f, baseY)
                lineTo(cx - s * 0.50f, baseY - s * 0.38f)
                lineTo(cx - s * 0.18f, baseY - s * 0.16f)
                lineTo(cx, baseY - s * 0.50f)
                lineTo(cx + s * 0.18f, baseY - s * 0.16f)
                lineTo(cx + s * 0.50f, baseY - s * 0.38f)
                lineTo(cx + s * 0.44f, baseY)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFEA8A), Color(0xFFFFB703))))
            drawPath(crown, Color(0xFFAD6D0B), style = Stroke(s * 0.036f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFE63946), radius = s * 0.072f, center = Offset(cx, baseY - s * 0.15f))
        }
    }
}

internal fun DrawScope.drawEquippedGlasses(
    glassesId: String,
    cx: Float,
    anchor: CreatureAnchorSpec
) {
    val eyeY = anchor.eyeY
    val eyeDx = anchor.eyeDx
    val eyeR = anchor.eyeR
    val s = anchor.itemScale

    when (glassesId) {
        "glasses_gold_round" -> {
            val frame = Color(0xFFFFD166)
            val lensR = eyeR * 1.30f
            drawCircle(Color.White.copy(alpha = 0.16f), radius = lensR, center = Offset(cx - eyeDx, eyeY))
            drawCircle(Color.White.copy(alpha = 0.16f), radius = lensR, center = Offset(cx + eyeDx, eyeY))
            drawCircle(frame, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(s * 0.038f))
            drawCircle(frame, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.038f))
            drawLine(frame, Offset(cx - eyeDx + lensR, eyeY), Offset(cx + eyeDx - lensR, eyeY), strokeWidth = s * 0.032f)
        }
        "glasses_heart_pink" -> {
            val heartColor = Color(0xFFFF69B4)
            val hW = eyeR * 2.4f
            val hH = eyeR * 1.8f
            drawRoundRect(
                color = heartColor.copy(alpha = 0.45f),
                topLeft = Offset(cx - eyeDx - hW / 2f, eyeY - hH / 2f),
                size = Size(hW, hH),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f)
            )
            drawRoundRect(
                color = heartColor,
                topLeft = Offset(cx - eyeDx - hW / 2f, eyeY - hH / 2f),
                size = Size(hW, hH),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
                style = Stroke(s * 0.042f)
            )
            drawRoundRect(
                color = heartColor.copy(alpha = 0.45f),
                topLeft = Offset(cx + eyeDx - hW / 2f, eyeY - hH / 2f),
                size = Size(hW, hH),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f)
            )
            drawRoundRect(
                color = heartColor,
                topLeft = Offset(cx + eyeDx - hW / 2f, eyeY - hH / 2f),
                size = Size(hW, hH),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
                style = Stroke(s * 0.042f)
            )
            drawLine(heartColor, Offset(cx - eyeDx + hW / 2f, eyeY), Offset(cx + eyeDx - hW / 2f, eyeY), strokeWidth = s * 0.038f)
        }
        "glasses_scientist_goggles" -> {
            val brass = Color(0xFFC67D28)
            val lensR = eyeR * 1.38f
            drawCircle(brass, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(s * 0.060f))
            drawCircle(brass, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.060f))
            drawLine(brass, Offset(cx - eyeDx + lensR, eyeY), Offset(cx + eyeDx - lensR, eyeY), strokeWidth = s * 0.050f)
            drawCircle(Color(0xFF4CC9F0).copy(alpha = 0.45f), radius = lensR * 0.65f, center = Offset(cx + eyeDx, eyeY))
            drawCircle(Color(0xFFFFD166), radius = lensR * 0.65f, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.035f))
        }
        "glasses_round_scholar" -> {
            val frame = Color(0xFF4E301B)
            val lensR = eyeR * 1.32f
            drawCircle(frame, radius = lensR, center = Offset(cx - eyeDx, eyeY), style = Stroke(s * 0.044f))
            drawCircle(frame, radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.044f))
            drawLine(frame, Offset(cx - eyeDx + lensR, eyeY), Offset(cx + eyeDx - lensR, eyeY), strokeWidth = s * 0.038f)
        }
        "glasses_cool_shades" -> {
            val shadeW = eyeR * 2.75f
            val shadeH = eyeR * 1.85f
            drawRoundRect(
                color = Color(0xFF1A202C),
                topLeft = Offset(cx - eyeDx - shadeW / 2f, eyeY - shadeH / 2f),
                size = Size(shadeW, shadeH),
                cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
            )
            drawRoundRect(
                color = Color(0xFF1A202C),
                topLeft = Offset(cx + eyeDx - shadeW / 2f, eyeY - shadeH / 2f),
                size = Size(shadeW, shadeH),
                cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
            )
            drawLine(
                color = Color(0xFF1A202C),
                start = Offset(cx - eyeDx + shadeW * 0.48f, eyeY - shadeH * 0.15f),
                end = Offset(cx + eyeDx - shadeW * 0.48f, eyeY - shadeH * 0.15f),
                strokeWidth = s * 0.048f
            )
        }
        "glasses_star_pop", "glasses_sparkle_stars" -> {
            drawStarDot(Offset(cx - eyeDx, eyeY), eyeR * 1.48f, Color(0xFFFFC300).copy(alpha = 0.88f))
            drawStarDot(Offset(cx + eyeDx, eyeY), eyeR * 1.48f, Color(0xFFFFC300).copy(alpha = 0.88f))
            drawLine(
                color = Color(0xFFD98A2B),
                start = Offset(cx - eyeDx + eyeR * 0.85f, eyeY),
                end = Offset(cx + eyeDx - eyeR * 0.85f, eyeY),
                strokeWidth = s * 0.036f
            )
        }
        else -> {
            val lensR = eyeR * 1.42f
            drawCircle(Color(0xFF72D6F5).copy(alpha = 0.30f), radius = lensR * 0.92f, center = Offset(cx + eyeDx, eyeY))
            drawCircle(Color(0xFFFFD166), radius = lensR, center = Offset(cx + eyeDx, eyeY), style = Stroke(s * 0.052f))
        }
    }
}

internal fun DrawScope.drawEquippedAccessory(
    accId: String,
    cx: Float,
    anchor: CreatureAnchorSpec,
    shimmer: Float
) {
    val s = anchor.itemScale
    val neckY = anchor.neckY

    when (accId) {
        "acc_red_bowtie", "acc_red_bowtie_simple" -> {
            val wing = s * 0.23f
            val h = s * 0.12f
            val left = Path().apply {
                moveTo(cx, neckY)
                lineTo(cx - wing, neckY - h)
                lineTo(cx - wing, neckY + h)
                close()
            }
            val right = Path().apply {
                moveTo(cx, neckY)
                lineTo(cx + wing, neckY - h)
                lineTo(cx + wing, neckY + h)
                close()
            }
            drawPath(left, Color(0xFFE63946))
            drawPath(right, Color(0xFFE63946))
            drawPath(left, Color(0xFF8C1C24), style = Stroke(s * 0.022f, join = StrokeJoin.Round))
            drawPath(right, Color(0xFF8C1C24), style = Stroke(s * 0.022f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFFFD166), radius = s * 0.055f, center = Offset(cx, neckY))
        }
        "acc_striped_wool_scarf" -> {
            val scarfW = anchor.headRx * 1.42f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFE76F51), Color(0xFF264653), Color(0xFFE76F51), Color(0xFF264653))),
                topLeft = Offset(cx - scarfW / 2f, neckY - s * 0.06f),
                size = Size(scarfW, s * 0.18f),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f)
            )
            drawRoundRect(
                color = Color(0xFFF4A261),
                topLeft = Offset(cx + scarfW * 0.12f, neckY + s * 0.06f),
                size = Size(s * 0.18f, s * 0.36f),
                cornerRadius = CornerRadius(s * 0.06f, s * 0.06f)
            )
        }
        "acc_cozy_scarf" -> {
            val scarfW = anchor.headRx * 1.44f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFF77F00), Color(0xFFFCBF49))),
                topLeft = Offset(cx - scarfW / 2f, neckY - s * 0.06f),
                size = Size(scarfW, s * 0.20f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
            )
            drawRoundRect(
                color = Color(0xFFD62828),
                topLeft = Offset(cx + scarfW * 0.14f, neckY + s * 0.08f),
                size = Size(s * 0.20f, s * 0.40f),
                cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
            )
        }
        "acc_angel_wings" -> {
            val wingR = s * 0.34f
            val wingY = neckY - s * 0.04f
            drawCircle(Color(0xFFE8F1F5), radius = wingR, center = Offset(cx - anchor.bodyRx * 0.85f, wingY))
            drawCircle(Color.White, radius = wingR * 0.70f, center = Offset(cx - anchor.bodyRx * 0.85f, wingY - s * 0.04f))
            drawCircle(Color(0xFFE8F1F5), radius = wingR, center = Offset(cx + anchor.bodyRx * 0.85f, wingY))
            drawCircle(Color.White, radius = wingR * 0.70f, center = Offset(cx + anchor.bodyRx * 0.85f, wingY - s * 0.04f))
        }
        "acc_star_necklace" -> {
            val arcW = anchor.headRx * 1.05f
            drawArc(
                Color(0xFFFFD166),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - arcW / 2f, neckY - s * 0.08f),
                size = Size(arcW, s * 0.26f),
                style = Stroke(s * 0.032f)
            )
            drawStarDot(Offset(cx, neckY + s * 0.15f), s * 0.11f, Color(0xFFFFB703))
        }
        "acc_butterfly_wings" -> {
            val bWingW = s * 0.40f
            val bWingH = s * 0.48f
            drawOval(
                Brush.radialGradient(listOf(Color(0xFFFF007F), Color(0xFF7B2CBF))),
                Offset(cx - anchor.bodyRx * 1.15f - bWingW * 0.5f, neckY - s * 0.22f),
                Size(bWingW, bWingH)
            )
            drawOval(
                Brush.radialGradient(listOf(Color(0xFF00F5D4), Color(0xFF0077B6))),
                Offset(cx + anchor.bodyRx * 1.15f - bWingW * 0.5f, neckY - s * 0.22f),
                Size(bWingW, bWingH)
            )
        }
        "acc_glowing_halo" -> {
            val haloY = anchor.headTopY - s * 0.16f
            drawOval(
                Color(0xFFFFD166).copy(alpha = 0.92f),
                Offset(cx - s * 0.38f, haloY - s * 0.08f),
                Size(s * 0.76f, s * 0.16f),
                style = Stroke(s * 0.052f)
            )
            drawStarDot(Offset(cx - s * 0.26f, haloY), s * 0.07f, Color(0xFFFFF3B0).copy(alpha = shimmer))
            drawStarDot(Offset(cx + s * 0.26f, haloY), s * 0.07f, Color(0xFFFFF3B0).copy(alpha = shimmer))
        }
        "acc_reviews_100" -> {
            val lx = anchor.lanternPos.x
            val ly = anchor.lanternPos.y
            drawCircle(Color(0xFFFFE57F).copy(alpha = 0.36f * shimmer), radius = s * 0.34f, center = Offset(lx, ly))
            drawRoundRect(
                color = Color(0xFF1D3E5D),
                topLeft = Offset(lx - s * 0.14f, ly - s * 0.20f),
                size = Size(s * 0.28f, s * 0.38f),
                cornerRadius = CornerRadius(s * 0.06f, s * 0.06f)
            )
            drawCircle(Color(0xFFFFD166), radius = s * 0.09f, center = Offset(lx, ly))
        }
    }
}

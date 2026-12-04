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
        "cape_midnight_blue" -> listOf(Color(0xFF3A5A9B), Color(0xFF1D3557))
        "cape_streak_30" -> listOf(Color(0xFFEF476F), Color(0xFFD62828))
        else -> listOf(Color(0xFF8338EC), Color(0xFF4A148C))
    }
    val trimColor = when (capeId) {
        "cape_streak_30" -> Color(0xFFFFD166)
        "cape_nebula_royal" -> Color(0xFFFFE599)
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
        "hat_wizard_star" -> {
            drawOval(
                color = Color(0xFF244068),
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
            drawPath(cone, Brush.verticalGradient(listOf(Color(0xFF3E6BA8), Color(0xFF1D3557))))
            drawPath(cone, Color(0xFF14243D), style = Stroke(s * 0.032f, join = StrokeJoin.Round))
            drawStarDot(Offset(cx + s * 0.02f, baseY - s * 0.34f), s * 0.13f, Color(0xFFFFE07D))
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
        "glasses_star_pop" -> {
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
        "acc_red_bowtie" -> {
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

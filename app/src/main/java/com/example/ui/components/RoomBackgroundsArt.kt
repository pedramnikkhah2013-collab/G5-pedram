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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawRoomBackground(
    bgId: String,
    w: Float,
    h: Float,
    shimmer: Float,
    idleWave: Float = 0f
) {
    when (bgId) {
        "bg_cozy_forest" -> drawCozyForestRoom(w, h, shimmer, idleWave)
        "bg_spring_garden" -> drawSpringGardenRoom(w, h, shimmer, idleWave)
        "bg_starry_garden" -> drawStarryGardenRoom(w, h, shimmer, idleWave)
        "bg_sunset_beach" -> drawSunsetBeachRoom(w, h, shimmer, idleWave)
        "bg_library_nook" -> drawLibraryNookRoom(w, h, shimmer, idleWave)
        "bg_starry_crescent_night" -> drawStarryCrescentNightRoom(w, h, shimmer, idleWave)
        "bg_aurora_snow" -> drawAuroraSnowRoom(w, h, shimmer, idleWave)
        "bg_autumn_golden_forest" -> drawAutumnGoldenForestRoom(w, h, shimmer, idleWave)
        "bg_lantern_treehouse" -> drawLanternTreehouseRoom(w, h, shimmer, idleWave)
        "bg_cloud_castle" -> drawCloudCastleRoom(w, h, shimmer, idleWave)
        "bg_memory_galaxy" -> drawMemoryGalaxyRoom(w, h, shimmer, idleWave)
        else -> drawCozyEveningDeskRoom(w = w, h = h, shimmer = shimmer, idleWave = idleWave)
    }
}

private fun DrawScope.drawPineSilhouette(
    cx: Float,
    baseY: Float,
    width: Float,
    height: Float,
    trunkColor: Color,
    foliageColor: Color
) {
    drawRect(
        color = trunkColor,
        topLeft = Offset(cx - width * 0.10f, baseY - height * 0.20f),
        size = Size(width * 0.20f, height * 0.22f)
    )
    val tiers = 3
    for (t in 0 until tiers) {
        val ratio = t / tiers.toFloat()
        val tierBottom = baseY - height * (0.14f + ratio * 0.24f)
        val tierTop = tierBottom - height * (0.44f - ratio * 0.05f)
        val tierHalfW = width * (0.52f - ratio * 0.12f)
        val tri = Path().apply {
            moveTo(cx, tierTop)
            lineTo(cx + tierHalfW, tierBottom)
            lineTo(cx - tierHalfW, tierBottom)
            close()
        }
        drawPath(tri, foliageColor)
    }
}

private fun DrawScope.drawSoftCloud(center: Offset, width: Float, color: Color) {
    val r = width * 0.22f
    drawOval(color, Offset(center.x - width * 0.50f, center.y - r * 0.55f), Size(width, r * 1.1f))
    drawCircle(color, r * 0.95f, Offset(center.x - width * 0.22f, center.y - r * 0.35f))
    drawCircle(color, r * 1.15f, Offset(center.x + width * 0.06f, center.y - r * 0.52f))
    drawCircle(color, r * 0.85f, Offset(center.x + width * 0.28f, center.y - r * 0.24f))
}

private fun DrawScope.drawTinyBlossom(center: Offset, r: Float, petal: Color, core: Color = Color(0xFFFFEA8A)) {
    for (i in 0 until 5) {
        val a = -PI / 2.0 + i * (2.0 * PI / 5.0)
        drawCircle(
            petal,
            radius = r * 0.62f,
            center = Offset(center.x + (r * 0.8f * cos(a)).toFloat(), center.y + (r * 0.8f * sin(a)).toFloat())
        )
    }
    drawCircle(core, radius = r * 0.44f, center = center)
}

private fun DrawScope.drawButterfly(center: Offset, span: Float, wingColor: Color, flapPhase: Float) {
    val flap = 0.60f + 0.40f * kotlin.math.abs(sin(flapPhase.toDouble())).toFloat()
    val w = span * 0.5f * flap
    drawOval(wingColor, Offset(center.x - w * 1.15f, center.y - span * 0.36f), Size(w, span * 0.48f))
    drawOval(wingColor.copy(alpha = 0.85f), Offset(center.x + w * 0.15f, center.y - span * 0.36f), Size(w, span * 0.48f))
    drawOval(wingColor.copy(alpha = 0.78f), Offset(center.x - w * 0.9f, center.y + span * 0.04f), Size(w * 0.78f, span * 0.36f))
    drawOval(wingColor.copy(alpha = 0.78f), Offset(center.x + w * 0.12f, center.y + span * 0.04f), Size(w * 0.78f, span * 0.36f))
    drawLine(Color(0xFF4A3040), Offset(center.x, center.y - span * 0.22f), Offset(center.x, center.y + span * 0.28f), strokeWidth = span * 0.10f, cap = StrokeCap.Round)
}

private fun DrawScope.drawGlowingLantern(anchor: Offset, s: Float, swayDeg: Float, shimmer: Float) {
    rotate(swayDeg, pivot = anchor) {
        drawLine(Color(0xFF3E2723), anchor, Offset(anchor.x, anchor.y + s * 0.38f), strokeWidth = s * 0.04f)
        val lc = Offset(anchor.x, anchor.y + s * 0.56f)
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFFE57F).copy(alpha = 0.65f * shimmer), Color.Transparent), lc, s * 0.46f),
            radius = s * 0.46f,
            center = lc
        )
        drawRoundRect(
            Color(0xFF2B2D42),
            Offset(lc.x - s * 0.16f, lc.y - s * 0.22f),
            Size(s * 0.32f, s * 0.44f),
            CornerRadius(s * 0.06f, s * 0.06f)
        )
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFB703))),
            Offset(lc.x - s * 0.11f, lc.y - s * 0.14f),
            Size(s * 0.22f, s * 0.28f),
            CornerRadius(s * 0.04f, s * 0.04f)
        )
    }
}

private fun DrawScope.drawCozyForestRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far sunlit meadow sky
    drawRect(Brush.verticalGradient(listOf(Color(0xFFD6F0E0), Color(0xFFE7F5D8), Color(0xFFC5E5B8))))
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF4B8).copy(alpha = 0.90f), Color(0xFFFFE082).copy(alpha = 0.20f), Color.Transparent), Offset(w * 0.82f, h * 0.18f), w * 0.30f),
        radius = w * 0.30f,
        center = Offset(w * 0.82f, h * 0.18f)
    )
    // Soft sunbeams slanting across clearing
    val beam = Path().apply {
        moveTo(w * 0.72f, 0f)
        lineTo(w * 0.94f, 0f)
        lineTo(w * 0.54f, h * 0.85f)
        lineTo(w * 0.22f, h * 0.85f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(Color(0xFFFFF8D6).copy(alpha = 0.24f * shimmer), Color.Transparent)))

    // Far misty hills & pines
    drawOval(Color(0xFF9AC99A).copy(alpha = 0.72f), Offset(-w * 0.15f, h * 0.52f), Size(w * 0.85f, h * 0.34f))
    drawOval(Color(0xFF88BD8B).copy(alpha = 0.76f), Offset(w * 0.35f, h * 0.50f), Size(w * 0.80f, h * 0.36f))
    drawPineSilhouette(w * 0.12f, h * 0.66f, w * 0.16f, h * 0.28f, Color(0xFF6B4E3D), Color(0xFF4F8E65))
    drawPineSilhouette(w * 0.88f, h * 0.64f, w * 0.18f, h * 0.32f, Color(0xFF6B4E3D), Color(0xFF47835C))

    // Cozy timber cabin silhouette tucked on left midground with glowing warm window
    drawRoundRect(Color(0xFF7F4F24), Offset(w * 0.04f, h * 0.50f), Size(w * 0.22f, h * 0.22f), CornerRadius(w * 0.015f, w * 0.015f))
    val roof = Path().apply {
        moveTo(w * 0.01f, h * 0.52f)
        lineTo(w * 0.15f, h * 0.39f)
        lineTo(w * 0.29f, h * 0.52f)
        close()
    }
    drawPath(roof, Color(0xFF582F0E))
    drawRoundRect(Color(0xFFFFE58F).copy(alpha = 0.92f), Offset(w * 0.10f, h * 0.56f), Size(w * 0.09f, h * 0.08f), CornerRadius(w * 0.01f, w * 0.01f))
    drawCircle(Color(0xFFFFE58F).copy(alpha = 0.28f * shimmer), w * 0.10f, Offset(w * 0.145f, h * 0.60f))

    // Foreground mossy hills & wildflowers
    drawOval(
        Brush.verticalGradient(listOf(Color(0xFF72B56C), Color(0xFF4E9150))),
        Offset(-w * 0.12f, h * 0.71f),
        Size(w * 1.24f, h * 0.38f)
    )
    drawTinyBlossom(Offset(w * 0.16f, h * 0.80f), w * 0.018f, Color(0xFFFFC2D4))
    drawTinyBlossom(Offset(w * 0.84f, h * 0.82f), w * 0.018f, Color(0xFFFFF1A6))
    // Drifting forest fireflies/pollen
    drawCircle(Color(0xFFFFF59D).copy(alpha = 0.70f * shimmer), w * 0.010f, Offset(w * (0.28f + sway * 0.02f), h * 0.38f))
    drawCircle(Color(0xFFFFF59D).copy(alpha = 0.60f * shimmer), w * 0.008f, Offset(w * (0.72f - sway * 0.02f), h * 0.44f))
}

private fun DrawScope.drawSpringGardenRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far pastel morning sky & soft clouds
    drawRect(Brush.verticalGradient(listOf(Color(0xFFD6F1FF), Color(0xFFEBF9EE), Color(0xFFC8EBC7))))
    drawCircle(Color(0xFFFFF6B3), w * 0.12f, Offset(w * 0.84f, h * 0.15f))
    drawSoftCloud(Offset(w * (0.24f + sway * 0.02f), h * 0.18f), w * 0.24f, Color.White.copy(alpha = 0.88f))
    drawSoftCloud(Offset(w * (0.64f - sway * 0.015f), h * 0.24f), w * 0.18f, Color.White.copy(alpha = 0.78f))

    // Midground white garden fence & sakura canopy peeking from top corners
    val fenceY = h * 0.62f
    drawRect(Color(0xFFFDFBF7).copy(alpha = 0.88f), Offset(0f, fenceY + h * 0.04f), Size(w, h * 0.025f))
    for (i in 0..8) {
        val px = w * (0.04f + i * 0.115f)
        drawRoundRect(Color(0xFFFDFBF7).copy(alpha = 0.90f), Offset(px, fenceY), Size(w * 0.042f, h * 0.16f), CornerRadius(w * 0.015f, w * 0.015f))
    }
    // Blossom tree boughs framing upper left/right
    drawCircle(Color(0xFFFFCAD4).copy(alpha = 0.88f), w * 0.14f, Offset(w * 0.05f, h * 0.08f))
    drawCircle(Color(0xFFFFB4C8).copy(alpha = 0.82f), w * 0.10f, Offset(w * 0.15f, h * 0.04f))
    drawCircle(Color(0xFFFFD8E2).copy(alpha = 0.85f), w * 0.13f, Offset(w * 0.95f, h * 0.10f))

    // Foreground lush lawn + flowering bushes
    drawOval(Brush.verticalGradient(listOf(Color(0xFF93D98B), Color(0xFF68B669))), Offset(-w * 0.15f, h * 0.70f), Size(w * 1.30f, h * 0.38f))
    listOf(0.10f to 0.76f, 0.22f to 0.83f, 0.78f to 0.81f, 0.90f to 0.75f).forEachIndexed { idx, (fx, fy) ->
        drawTinyBlossom(Offset(w * fx, h * fy), w * 0.022f, if (idx % 2 == 0) Color(0xFFFF9EC2) else Color(0xFFFFE082))
    }
    // Animated butterflies + floating petals
    drawButterfly(Offset(w * (0.24f + sway * 0.03f), h * (0.30f + cos(idleWave.toDouble()).toFloat() * 0.02f)), w * 0.042f, Color(0xFFFF7EB6), idleWave * 2f)
    drawButterfly(Offset(w * (0.76f - sway * 0.025f), h * (0.26f + sway * 0.02f)), w * 0.036f, Color(0xFF72DDF7), idleWave * 2.2f + 1.1f)
    drawCircle(Color(0xFFFFB5C8).copy(alpha = 0.75f * shimmer), w * 0.009f, Offset(w * 0.42f, h * (0.18f + 0.04f * shimmer)))
}

private fun DrawScope.drawStarryGardenRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far twilight indigo sky + glowing full moon halo
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0E1B38), Color(0xFF1A3261), Color(0xFF214A6B))))
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF4B8).copy(alpha = 0.36f), Color.Transparent), Offset(w * 0.18f, h * 0.18f), w * 0.24f),
        radius = w * 0.24f,
        center = Offset(w * 0.18f, h * 0.18f)
    )
    drawCircle(Color(0xFFFFF5C2), w * 0.075f, Offset(w * 0.18f, h * 0.18f))

    listOf(Triple(0.78f, 0.16f, 0.022f), Triple(0.42f, 0.12f, 0.016f), Triple(0.64f, 0.24f, 0.018f), Triple(0.88f, 0.29f, 0.014f))
        .forEachIndexed { idx, (sx, sy, sr) ->
            val tw = (0.55f + 0.45f * sin((idleWave + idx * 1.4f).toDouble()).toFloat()).coerceIn(0.25f, 1f)
            drawStarDot(Offset(w * sx, h * sy), w * sr, Color(0xFFFFF4C4).copy(alpha = tw))
        }

    // Midground dark teal hills + garden trellis silhouette
    drawOval(Color(0xFF153844), Offset(-w * 0.1f, h * 0.62f), Size(w * 0.75f, h * 0.30f))
    drawOval(Color(0xFF1B454B), Offset(w * 0.35f, h * 0.60f), Size(w * 0.75f, h * 0.32f))

    // Foreground nocturnal grass & glowing moonflowers + fireflies
    drawRect(Brush.verticalGradient(listOf(Color(0xFF163A37), Color(0xFF0E2726))), Offset(0f, h * 0.74f), Size(w, h * 0.26f))
    drawTinyBlossom(Offset(w * 0.14f, h * 0.80f), w * 0.018f, Color(0xFFBDE0FE), Color(0xFFFFEA8A))
    drawTinyBlossom(Offset(w * 0.86f, h * 0.79f), w * 0.018f, Color(0xFFE0B1CB), Color(0xFFFFEA8A))
    drawCircle(Color(0xFFE4FF7A).copy(alpha = 0.85f * shimmer), w * 0.011f, Offset(w * (0.24f + sway * 0.025f), h * 0.56f))
    drawCircle(Color(0xFFE4FF7A).copy(alpha = 0.78f * shimmer), w * 0.009f, Offset(w * (0.76f - sway * 0.025f), h * 0.50f))
}

private fun DrawScope.drawSunsetBeachRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val wave = sin(idleWave.toDouble()).toFloat()
    // Far warm golden-coral sunset sky + sunlit clouds
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFF7A59), Color(0xFFFFA566), Color(0xFFFFCE85), Color(0xFF28536B))))
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFB703).copy(alpha = 0.35f), Color.Transparent), Offset(w * 0.50f, h * 0.45f), w * 0.28f),
        radius = w * 0.28f,
        center = Offset(w * 0.50f, h * 0.45f)
    )
    drawCircle(Color(0xFFFFE590), w * 0.135f, Offset(w * 0.50f, h * 0.45f))
    drawSoftCloud(Offset(w * 0.20f, h * 0.20f), w * 0.26f, Color(0xFFFFD8BE).copy(alpha = 0.55f))
    drawSoftCloud(Offset(w * 0.80f, h * 0.26f), w * 0.22f, Color(0xFFFFD8BE).copy(alpha = 0.45f))

    // Distant seabirds silhouettes
    listOf(0.28f to 0.24f, 0.34f to 0.28f).forEach { (bx, by) ->
        drawArc(Color(0xFF6B3E2E), 200f, 140f, false, Offset(w * bx, h * by), Size(w * 0.03f, h * 0.02f), style = Stroke(w * 0.005f, cap = StrokeCap.Round))
    }

    // Midground ocean with animated sunlit reflection & gentle surf line
    drawRect(Brush.verticalGradient(listOf(Color(0xFF234D6E), Color(0xFF2B6F8A))), Offset(0f, h * 0.55f), Size(w, h * 0.20f))
    drawOval(Color(0xFFFFE590).copy(alpha = 0.42f * shimmer), Offset(w * 0.36f, h * 0.56f), Size(w * 0.28f, h * 0.04f))
    drawOval(Color(0xFFFFE590).copy(alpha = 0.32f * shimmer), Offset(w * 0.40f, h * 0.62f), Size(w * 0.20f, h * 0.03f))
    drawOval(Color(0xFFA8E6CF).copy(alpha = 0.55f), Offset(-w * 0.05f + wave * w * 0.015f, h * 0.68f), Size(w * 1.10f, h * 0.06f))

    // Foreground warm sandy shore with tiny seashells
    drawOval(Brush.verticalGradient(listOf(Color(0xFFF3D289), Color(0xFFD9AE5F))), Offset(-w * 0.12f, h * 0.71f), Size(w * 1.24f, h * 0.38f))
    drawOval(Color(0xFFFFF3E0), Offset(w * 0.16f, h * 0.83f), Size(w * 0.035f, w * 0.024f))
    drawOval(Color(0xFFFFB5A7), Offset(w * 0.82f, h * 0.81f), Size(w * 0.032f, w * 0.022f))
}

private fun DrawScope.drawLibraryNookRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val flicker = 0.85f + 0.15f * sin((idleWave * 2f).toDouble()).toFloat()
    // Warm timber wall
    drawRect(Brush.verticalGradient(listOf(Color(0xFF422820), Color(0xFF2C1812))))

    // Left arched wooden bookcase with colorful books
    drawRoundRect(Color(0xFF5D3A28), Offset(w * 0.04f, h * 0.10f), Size(w * 0.34f, h * 0.64f), CornerRadius(w * 0.02f, w * 0.02f))
    val shelfYs = listOf(h * 0.25f, h * 0.42f, h * 0.59f)
    val bookColors = listOf(Color(0xFFD62828), Color(0xFF2B6CB0), Color(0xFF2F855A), Color(0xFFD97706), Color(0xFF7B2CBF))
    shelfYs.forEachIndexed { sIdx, sy ->
        drawRect(Color(0xFF8D5B42), Offset(w * 0.055f, sy), Size(w * 0.31f, h * 0.02f))
        for (b in 0..4) {
            val bx = w * (0.07f + b * 0.056f)
            val bh = h * (0.08f + ((b + sIdx) % 3) * 0.02f)
            drawRoundRect(bookColors[(b + sIdx) % bookColors.size], Offset(bx, sy - bh), Size(w * 0.046f, bh), CornerRadius(w * 0.006f, w * 0.006f))
        }
    }

    // Center tall window showing cozy twilight sky
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFF1A2948), Color(0xFF3E5580))),
        Offset(w * 0.42f, h * 0.12f),
        Size(w * 0.22f, h * 0.36f),
        CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(Color(0xFF5D3A28), Offset(w * 0.42f, h * 0.12f), Size(w * 0.22f, h * 0.36f), CornerRadius(w * 0.02f, w * 0.02f), style = Stroke(w * 0.012f))
    drawStarDot(Offset(w * 0.53f, h * 0.22f), w * 0.012f, Color(0xFFFFF3B0).copy(alpha = shimmer))

    // Right warm glowing fireplace + flickering flame
    drawRoundRect(Color(0xFF6D4C41), Offset(w * 0.68f, h * 0.36f), Size(w * 0.28f, h * 0.38f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFF21120E), Offset(w * 0.72f, h * 0.46f), Size(w * 0.20f, h * 0.28f), CornerRadius(w * 0.06f, w * 0.06f))
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFF9E00).copy(alpha = 0.42f * flicker), Color.Transparent), Offset(w * 0.82f, h * 0.64f), w * 0.26f),
        radius = w * 0.26f,
        center = Offset(w * 0.82f, h * 0.64f)
    )
    drawOval(Color(0xFFFF6D00), Offset(w * 0.78f, h * 0.57f), Size(w * 0.08f, h * 0.12f * flicker))
    drawOval(Color(0xFFFFEA8A), Offset(w * 0.80f, h * 0.60f), Size(w * 0.045f, h * 0.08f * flicker))

    // Foreground polished wooden study floor & warm rug
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6D4532), Color(0xFF492B1D))), Offset(0f, h * 0.74f), Size(w, h * 0.26f))
    drawOval(Color(0xFF8C2F39).copy(alpha = 0.78f), Offset(w * 0.20f, h * 0.79f), Size(w * 0.60f, h * 0.16f))
}

private fun DrawScope.drawStarryCrescentNightRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far deep night sky + soft Milky Way glow ribbon
    drawRect(Brush.verticalGradient(listOf(Color(0xFF091128), Color(0xFF18264A), Color(0xFF2F4574))))
    drawOval(
        Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF6B8DD6).copy(alpha = 0.18f), Color.Transparent)),
        Offset(w * 0.08f, h * 0.14f),
        Size(w * 0.84f, h * 0.24f)
    )
    // Radiant golden crescent moon
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD166).copy(alpha = 0.30f), Color.Transparent), Offset(w * 0.80f, h * 0.22f), w * 0.22f), w * 0.22f, Offset(w * 0.80f, h * 0.22f))
    drawCircle(Color(0xFFFFDC73), w * 0.105f, Offset(w * 0.80f, h * 0.22f))
    drawCircle(Color(0xFF0E1834), w * 0.088f, Offset(w * 0.76f, h * 0.19f))

    listOf(
        Triple(0.16f, 0.14f, 0.022f), Triple(0.36f, 0.24f, 0.017f),
        Triple(0.54f, 0.12f, 0.020f), Triple(0.24f, 0.38f, 0.015f),
        Triple(0.64f, 0.32f, 0.014f), Triple(0.88f, 0.42f, 0.018f)
    ).forEachIndexed { idx, (sx, sy, sr) ->
        val tw = (0.45f + 0.55f * sin((idleWave + idx * 1.1f).toDouble()).toFloat()).coerceIn(0.2f, 1f)
        drawStarDot(Offset(w * sx, h * sy), w * sr, Color(0xFFFFF4C8).copy(alpha = tw))
    }

    // Midground silhouette hills + Foreground moonlit grass
    drawOval(Color(0xFF152447), Offset(-w * 0.12f, h * 0.64f), Size(w * 0.76f, h * 0.30f))
    drawOval(Color(0xFF101D3B), Offset(w * 0.38f, h * 0.62f), Size(w * 0.76f, h * 0.32f))
    drawOval(Brush.verticalGradient(listOf(Color(0xFF182B4E), Color(0xFF0C152B))), Offset(-w * 0.1f, h * 0.74f), Size(w * 1.2f, h * 0.36f))
    // Swaying silver grass blades on edges
    listOf(0.10f, 0.15f, 0.86f, 0.91f).forEach { gx ->
        drawLine(Color(0xFF4E6D9C), Offset(w * gx, h * 0.86f), Offset(w * (gx + sway * 0.012f), h * 0.75f), strokeWidth = w * 0.008f, cap = StrokeCap.Round)
    }
    drawCircle(Color(0xFFFFE588).copy(alpha = 0.65f * shimmer), w * 0.008f, Offset(w * 0.45f, h * 0.52f))
}

private fun DrawScope.drawAuroraSnowRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far polar sky + animated undulating aurora curtains
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0A1931), Color(0xFF163D5C), Color(0xFF3E789E))))
    val aurora1 = Path().apply {
        moveTo(-w * 0.05f, h * 0.24f)
        cubicTo(w * 0.28f, h * (0.10f + sway * 0.03f), w * 0.65f, h * (0.28f - sway * 0.03f), w * 1.05f, h * 0.14f)
        lineTo(w * 1.05f, h * 0.32f)
        cubicTo(w * 0.65f, h * (0.42f - sway * 0.03f), w * 0.28f, h * (0.24f + sway * 0.03f), -w * 0.05f, h * 0.36f)
        close()
    }
    drawPath(aurora1, Brush.horizontalGradient(listOf(Color(0xFF64DFDF).copy(alpha = 0.36f * shimmer), Color(0xFF80FFDB).copy(alpha = 0.42f * shimmer), Color(0xFFC77DFF).copy(alpha = 0.34f * shimmer))))

    // Midground snowy mountains & frosted pines
    val m1 = Path().apply {
        moveTo(-w * 0.05f, h * 0.74f)
        lineTo(w * 0.22f, h * 0.42f)
        lineTo(w * 0.48f, h * 0.74f)
        close()
    }
    val m2 = Path().apply {
        moveTo(w * 0.54f, h * 0.74f)
        lineTo(w * 0.80f, h * 0.40f)
        lineTo(w * 1.05f, h * 0.74f)
        close()
    }
    drawPath(m1, Color(0xFF28527A))
    drawPath(m2, Color(0xFF244A6E))
    drawPineSilhouette(w * 0.10f, h * 0.72f, w * 0.14f, h * 0.22f, Color(0xFF3E2723), Color(0xFF1F4E5F))
    drawPineSilhouette(w * 0.90f, h * 0.71f, w * 0.14f, h * 0.24f, Color(0xFF3E2723), Color(0xFF1F4E5F))

    // Foreground sparkling snowdrifts & drifting snowflakes
    drawOval(Brush.verticalGradient(listOf(Color(0xFFF6FCFA), Color(0xFFD9ECF5))), Offset(-w * 0.12f, h * 0.72f), Size(w * 1.24f, h * 0.38f))
    listOf(0.18f to 0.26f, 0.42f to 0.18f, 0.74f to 0.30f, 0.84f to 0.50f).forEachIndexed { idx, (fx, fy) ->
        val fall = ((fy + (idleWave / (2f * PI.toFloat())) * 0.08f + idx * 0.05f) % 0.65f)
        drawCircle(Color.White.copy(alpha = 0.78f * shimmer), w * 0.008f, Offset(w * (fx + sway * 0.015f), h * fall))
    }
}

private fun DrawScope.drawAutumnGoldenForestRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far warm amber sunlit sky + forest trunks
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE09F67), Color(0xFFFBE6C2), Color(0xFFE5C896))))
    drawCircle(Color(0xFFFFF4C2).copy(alpha = 0.55f), w * 0.16f, Offset(w * 0.52f, h * 0.20f))
    // Midground birch/oak trunks + layered russet/gold autumn canopies
    listOf(0.08f, 0.22f, 0.78f, 0.92f).forEach { tx ->
        drawRect(Color(0xFF7F4F24).copy(alpha = 0.85f), Offset(w * tx, h * 0.18f), Size(w * 0.055f, h * 0.60f))
    }
    drawCircle(Color(0xFFE76F51).copy(alpha = 0.86f), w * 0.22f, Offset(w * 0.10f, h * 0.12f))
    drawCircle(Color(0xFFF4A261).copy(alpha = 0.84f), w * 0.20f, Offset(w * 0.26f, h * 0.08f))
    drawCircle(Color(0xFFE9C46A).copy(alpha = 0.86f), w * 0.22f, Offset(w * 0.88f, h * 0.14f))
    drawCircle(Color(0xFFE76F51).copy(alpha = 0.78f), w * 0.18f, Offset(w * 0.74f, h * 0.06f))

    // Foreground warm fallen-leaf carpet & gently tumbling leaves
    drawOval(Brush.verticalGradient(listOf(Color(0xFFD68238), Color(0xFFA8541A))), Offset(-w * 0.12f, h * 0.72f), Size(w * 1.24f, h * 0.38f))
    listOf(Triple(0.24f, 0.34f, Color(0xFFE76F51)), Triple(0.76f, 0.40f, Color(0xFFF4A261)), Triple(0.56f, 0.24f, Color(0xFFE9C46A))).forEachIndexed { idx, (lx, ly, lc) ->
        val driftX = w * (lx + sway * 0.025f * (if (idx % 2 == 0) 1f else -1f))
        val driftY = h * (ly + 0.04f * cos((idleWave + idx).toDouble()).toFloat())
        drawOval(lc, Offset(driftX, driftY), Size(w * 0.032f, w * 0.016f))
    }
}

private fun DrawScope.drawLanternTreehouseRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far twilight emerald forest sky
    drawRect(Brush.verticalGradient(listOf(Color(0xFF15382C), Color(0xFF235347), Color(0xFF39765E))))
    // Massive oak trunk & cozy treehouse platform + warm glowing windows
    drawRect(Color(0xFF582F0E), Offset(w * 0.06f, h * 0.12f), Size(w * 0.18f, h * 0.72f))
    drawCircle(Color(0xFF2D6A4F), w * 0.26f, Offset(w * 0.14f, h * 0.10f))
    drawCircle(Color(0xFF40916C), w * 0.24f, Offset(w * 0.88f, h * 0.12f))
    drawRoundRect(Color(0xFF7F4F24), Offset(w * 0.04f, h * 0.36f), Size(w * 0.36f, h * 0.22f), CornerRadius(w * 0.025f, w * 0.025f))
    drawRoundRect(Color(0xFFFFE58F), Offset(w * 0.12f, h * 0.42f), Size(w * 0.11f, h * 0.10f), CornerRadius(w * 0.015f, w * 0.015f))
    drawRoundRect(Color(0xFFFFE58F), Offset(w * 0.26f, h * 0.42f), Size(w * 0.08f, h * 0.10f), CornerRadius(w * 0.015f, w * 0.015f))

    // Swaying glowing lanterns hanging from branch & treehouse eaves
    drawGlowingLantern(Offset(w * 0.42f, h * 0.34f), w * 0.18f, sway * 4f, shimmer)
    drawGlowingLantern(Offset(w * 0.82f, h * 0.22f), w * 0.16f, -sway * 3.5f, shimmer)

    // Foreground wooden deck railing & mossy branch floor
    drawOval(Brush.verticalGradient(listOf(Color(0xFF4E6C3E), Color(0xFF2B4126))), Offset(-w * 0.12f, h * 0.73f), Size(w * 1.24f, h * 0.36f))
    drawCircle(Color(0xFFFFEA8A).copy(alpha = 0.72f * shimmer), w * 0.009f, Offset(w * (0.64f + sway * 0.02f), h * 0.48f))
}

private fun DrawScope.drawCloudCastleRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far dreamy cotton-candy sky
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFCD5CE), Color(0xFFE2ECE9), Color(0xFFDFE7FD))))
    drawSoftCloud(Offset(w * (0.18f + sway * 0.02f), h * 0.22f), w * 0.24f, Color.White.copy(alpha = 0.86f))
    drawSoftCloud(Offset(w * (0.82f - sway * 0.02f), h * 0.24f), w * 0.24f, Color.White.copy(alpha = 0.86f))

    // Midground pastel fairy-tale spires + golden roofs + glowing arch windows
    drawRoundRect(Color(0xFFB5E2FA), Offset(w * 0.38f, h * 0.30f), Size(w * 0.24f, h * 0.36f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFF90E0EF), Offset(w * 0.25f, h * 0.38f), Size(w * 0.15f, h * 0.28f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFF90E0EF), Offset(w * 0.60f, h * 0.38f), Size(w * 0.15f, h * 0.28f), CornerRadius(w * 0.02f, w * 0.02f))
    listOf(Triple(0.50f, 0.30f, 0.16f), Triple(0.325f, 0.38f, 0.11f), Triple(0.675f, 0.38f, 0.11f)).forEach { (sx, sy, sw) ->
        val spire = Path().apply {
            moveTo(w * sx, h * (sy - 0.12f))
            lineTo(w * (sx + sw * 0.85f), h * sy)
            lineTo(w * (sx - sw * 0.85f), h * sy)
            close()
        }
        drawPath(spire, Color(0xFFFFB5C8))
        drawStarDot(Offset(w * sx, h * (sy - 0.14f)), w * 0.020f, Color(0xFFFFD166).copy(alpha = shimmer))
    }
    drawRoundRect(Color(0xFFFFE58F), Offset(w * 0.46f, h * 0.44f), Size(w * 0.08f, h * 0.10f), CornerRadius(w * 0.04f, w * 0.04f))

    // Foreground fluffy sunlit cloud terrace
    drawSoftCloud(Offset(w * 0.20f, h * 0.78f), w * 0.56f, Color.White.copy(alpha = 0.96f))
    drawSoftCloud(Offset(w * 0.50f, h * 0.80f), w * 0.64f, Color.White)
    drawSoftCloud(Offset(w * 0.80f, h * 0.78f), w * 0.56f, Color.White.copy(alpha = 0.96f))
    drawStarDot(Offset(w * 0.15f, h * 0.16f), w * 0.018f, Color(0xFFFFD166).copy(alpha = shimmer))
    drawStarDot(Offset(w * 0.85f, h * 0.18f), w * 0.018f, Color(0xFFFFD166).copy(alpha = shimmer))
}

private fun DrawScope.drawMemoryGalaxyRoom(w: Float, h: Float, shimmer: Float, idleWave: Float) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Far deep cosmic gradient + swirling nebula clouds
    drawRect(Brush.verticalGradient(listOf(Color(0xFF140729), Color(0xFF2D124C), Color(0xFF1D2448))))
    drawCircle(Brush.radialGradient(listOf(Color(0xFF8338EC).copy(alpha = 0.34f * shimmer), Color.Transparent), Offset(w * 0.22f, h * 0.28f), w * 0.40f), w * 0.40f, Offset(w * 0.22f, h * 0.28f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFF4CC9F0).copy(alpha = 0.28f * shimmer), Color.Transparent), Offset(w * 0.80f, h * 0.30f), w * 0.36f), w * 0.36f, Offset(w * 0.80f, h * 0.30f))

    // Midground ringed pastel planet + animated shooting star
    val pCenter = Offset(w * 0.80f, h * 0.24f)
    drawCircle(Brush.linearGradient(listOf(Color(0xFFFFD6A5), Color(0xFFFF9F1C))), w * 0.068f, pCenter)
    rotate(-18f, pCenter) {
        drawOval(Color(0xFFFFE599).copy(alpha = 0.72f), Offset(pCenter.x - w * 0.12f, pCenter.y - w * 0.025f), Size(w * 0.24f, w * 0.05f), style = Stroke(w * 0.010f))
    }
    val shootX = w * (0.14f + 0.12f * (0.5f + 0.5f * sway))
    val shootY = h * (0.16f + 0.04f * (0.5f + 0.5f * sway))
    drawLine(Color(0xFFFFF3B0).copy(alpha = 0.65f * shimmer), Offset(shootX - w * 0.09f, shootY - h * 0.03f), Offset(shootX, shootY), strokeWidth = w * 0.008f, cap = StrokeCap.Round)
    drawStarDot(Offset(shootX, shootY), w * 0.020f, Color.White)

    // Starry constellation sparkles
    drawStarDot(Offset(w * 0.22f, h * 0.18f), w * 0.024f, Color(0xFFFFD166).copy(alpha = shimmer))
    drawStarDot(Offset(w * 0.52f, h * 0.11f), w * 0.020f, Color(0xFF90E0EF).copy(alpha = shimmer))
    drawStarDot(Offset(w * 0.14f, h * 0.44f), w * 0.016f, Color.White.copy(alpha = shimmer))

    // Foreground crystalline starlight terrace
    drawOval(Brush.verticalGradient(listOf(Color(0xFF312466), Color(0xFF1A113D))), Offset(-w * 0.12f, h * 0.74f), Size(w * 1.24f, h * 0.36f))
    drawOval(Color(0xFF9D4EDD).copy(alpha = 0.38f * shimmer), Offset(w * 0.12f, h * 0.76f), Size(w * 0.76f, h * 0.04f))
}

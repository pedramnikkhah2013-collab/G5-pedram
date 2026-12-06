package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.domain.CreatureSpecies
import com.example.domain.EquippedLoadout
import com.example.domain.GeeMood
import kotlinx.coroutines.delay
import kotlin.math.PI

enum class GeeAnimationCue {
    IDLE,
    HEARTBEAT,
    GIGGLE,
    EAT_STAR,
    REACT_EASY,
    REACT_MEDIUM,
    REACT_HARD,
    CHEEKY_TEASE,
    NORMAL_LINE
}

@Composable
fun MysteryEggCanvas(
    species: CreatureSpecies,
    wobblePhaseOffset: Float = 0f,
    isPickedUp: Boolean = false,
    fillSlot: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "egg_idle_${species.id}")
    val cyclePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "egg_cycle_phase"
    )

    val phase = cyclePhase + wobblePhaseOffset
    val wobbleDegrees = kotlin.math.sin(phase) * (if (isPickedUp) 4.2f else 3.2f)
    val shimmer = 0.68f + 0.32f * (0.5f + 0.5f * kotlin.math.sin(phase * 1.1f + 0.6f))
    val breath = 0.5f + 0.5f * kotlin.math.cos(phase)

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = if (fillSlot) {
            size.height * (if (isPickedUp) 0.51f else 0.54f)
        } else {
            size.height * (if (isPickedUp) 0.50f else 0.56f)
        }
        val unit = if (fillSlot) {
            minOf(size.width / 1.40f, size.height / 1.68f) * (if (isPickedUp) 1.05f else 1.0f)
        } else {
            minOf(size.width, size.height) * (if (isPickedUp) 0.36f else 0.34f)
        }
        rotate(degrees = wobbleDegrees, pivot = Offset(cx, cy + unit * 0.34f)) {
            drawMysteryEgg(
                species = species,
                cx = cx,
                cy = cy,
                unit = unit,
                shimmer = shimmer,
                breath = breath,
                showNest = false
            )
        }
    }
}

@Composable
fun GeeStageScene(
    species: CreatureSpecies?,
    stage: Int,
    mood: GeeMood,
    loadout: EquippedLoadout,
    cue: GeeAnimationCue = GeeAnimationCue.IDLE,
    cueTriggerId: Long = 0L,
    showRoomBackground: Boolean = true,
    modifier: Modifier = Modifier
) {
    val activeSpecies = species ?: CreatureSpecies.SPARK
    val infiniteTransition = rememberInfiniteTransition(label = "creature_idle")
    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val lookPhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "look"
    )
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )
    val idleWave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "idle_wave"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        while (true) {
            delay(if (mood == GeeMood.SLEEPY) 2000L else 3300L)
            isBlinking = true
            delay(140L)
            isBlinking = false
        }
    }

    val bounceAnim = remember { Animatable(0f) }
    val wiggleAnim = remember { Animatable(0f) }
    val pulseScale = remember { Animatable(1f) }
    val mouthOpenAnim = remember { Animatable(0f) }

    LaunchedEffect(cueTriggerId) {
        if (cueTriggerId == 0L) return@LaunchedEffect
        when (cue) {
            GeeAnimationCue.HEARTBEAT -> {
                pulseScale.snapTo(1.13f)
                pulseScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 360f))
                delay(90L)
                pulseScale.snapTo(1.16f)
                pulseScale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 340f))
            }
            GeeAnimationCue.GIGGLE, GeeAnimationCue.REACT_EASY -> {
                bounceAnim.snapTo(-18f)
                bounceAnim.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = 300f))
                wiggleAnim.snapTo(-8f)
                wiggleAnim.animateTo(8f, tween(90))
                wiggleAnim.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 350f))
            }
            GeeAnimationCue.EAT_STAR -> {
                mouthOpenAnim.snapTo(1f)
                pulseScale.snapTo(1.12f)
                pulseScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 340f))
                mouthOpenAnim.animateTo(0f, tween(280))
            }
            GeeAnimationCue.REACT_MEDIUM -> {
                bounceAnim.snapTo(-10f)
                bounceAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 320f))
            }
            GeeAnimationCue.REACT_HARD -> {
                wiggleAnim.snapTo(-5f)
                wiggleAnim.animateTo(5f, tween(130))
                wiggleAnim.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 320f))
            }
            GeeAnimationCue.CHEEKY_TEASE -> {
                if (stage <= 1) {
                    // Egg suspicious wiggle sequence
                    wiggleAnim.snapTo(-8f)
                    wiggleAnim.animateTo(8f, tween(95))
                    wiggleAnim.animateTo(-6f, tween(95))
                    wiggleAnim.animateTo(5f, tween(95))
                    wiggleAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 320f))
                } else {
                    // Playful head-tilt & sly peek
                    bounceAnim.snapTo(-10f)
                    bounceAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 340f))
                    wiggleAnim.animateTo(-6.5f, tween(180))
                    delay(1400L)
                    wiggleAnim.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 300f))
                }
            }
            GeeAnimationCue.NORMAL_LINE -> {
                bounceAnim.snapTo(-15f)
                bounceAnim.animateTo(0f, spring(dampingRatio = 0.46f, stiffness = 320f))
                wiggleAnim.snapTo(6f)
                wiggleAnim.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 340f))
            }
            GeeAnimationCue.IDLE -> Unit
        }
    }

    Box(modifier = modifier.clipToBounds()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (showRoomBackground) {
                drawRoomBackground(loadout.backgroundId, w, h, shimmer)
            }

            val cx = w * 0.5f
            val baseCy = h * 0.60f + bounceAnim.value + (breath - 0.5f) * h * 0.028f
            val scale = pulseScale.value

            drawOval(
                color = Color.Black.copy(alpha = 0.14f),
                topLeft = Offset(cx - w * 0.21f, h * 0.83f),
                size = Size(w * 0.42f, h * 0.07f)
            )

            rotate(degrees = wiggleAnim.value, pivot = Offset(cx, baseCy)) {
                val unit = minOf(w, h) * 0.285f * scale
                val isCheekyTease = cue == GeeAnimationCue.CHEEKY_TEASE
                if (stage <= 1) {
                    drawMysteryEgg(
                        species = activeSpecies,
                        cx = cx,
                        cy = baseCy,
                        unit = unit,
                        shimmer = shimmer,
                        breath = breath,
                        showNest = true,
                        isCheekyTease = isCheekyTease
                    )
                } else {
                    val anchor = computeAnchorSpec(activeSpecies, stage, cx, baseCy, unit)

                    if (loadout.accessoryId == "acc_streak_100") {
                        val haloCy = anchor.headCenterY
                        drawCircle(
                            color = Color(0xFF4CC9F0).copy(alpha = 0.24f * shimmer),
                            radius = unit * 1.48f,
                            center = Offset(cx, haloCy)
                        )
                        drawCircle(
                            color = Color(0xFFFFD166).copy(alpha = 0.48f * shimmer),
                            radius = unit * 1.28f,
                            center = Offset(cx, haloCy),
                            style = Stroke(width = unit * 0.055f)
                        )
                    }

                    loadout.capeId?.let { capeId ->
                        drawEquippedCape(capeId, cx, anchor)
                    }

                    drawSpeciesCreatureBody(
                        species = activeSpecies,
                        stage = stage,
                        mood = mood,
                        cx = cx,
                        cy = baseCy,
                        unit = unit,
                        anchor = anchor,
                        idleWave = idleWave,
                        lookX = lookPhase * 0.25f,
                        isBlinking = isBlinking,
                        mouthOpen = mouthOpenAnim.value,
                        shimmer = shimmer,
                        hasEquippedGlasses = loadout.glassesId != null,
                        isCheekyTease = isCheekyTease
                    )

                    loadout.accessoryId?.let { accId ->
                        drawEquippedAccessory(accId, cx, anchor, shimmer)
                    }

                    loadout.glassesId?.let { glassesId ->
                        drawEquippedGlasses(glassesId, cx, anchor)
                    }

                    loadout.hatId?.let { hatId ->
                        drawEquippedHat(hatId, cx, anchor)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRoomBackground(bgId: String, w: Float, h: Float, shimmer: Float) {
    when (bgId) {
        "bg_cozy_forest" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFE7F5E8), Color(0xFFCDEAC0), Color(0xFF9AC98D))))
            drawCircle(Color(0xFFFFE599).copy(alpha = 0.65f), radius = w * 0.15f, center = Offset(w * 0.82f, h * 0.20f))
            drawOval(Color(0xFF77B255).copy(alpha = 0.45f), topLeft = Offset(-w * 0.1f, h * 0.72f), size = Size(w * 0.7f, h * 0.4f))
            drawOval(Color(0xFF5E9C42).copy(alpha = 0.45f), topLeft = Offset(w * 0.45f, h * 0.70f), size = Size(w * 0.7f, h * 0.4f))
        }
        "bg_starry_garden" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF10203D), Color(0xFF1E3B6E), Color(0xFF234D6E))))
            drawCircle(Color(0xFFFFF3B0), radius = w * 0.08f, center = Offset(w * 0.18f, h * 0.20f))
            drawStarDot(Offset(w * 0.78f, h * 0.18f), w * 0.025f, Color.White.copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.36f, h * 0.14f), w * 0.018f, Color(0xFFFFE4BA).copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.64f, h * 0.28f), w * 0.020f, Color.White.copy(alpha = shimmer * 0.8f))
            drawRect(Color(0xFF183A37), topLeft = Offset(0f, h * 0.76f), size = Size(w, h * 0.24f))
        }
        "bg_aurora_snow" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0E1D36), Color(0xFF1B4965), Color(0xFF5FA8D3))))
            drawOval(
                Brush.horizontalGradient(listOf(Color(0xFF72EFDD).copy(alpha = 0.35f * shimmer), Color(0xFFC77DFF).copy(alpha = 0.32f * shimmer))),
                topLeft = Offset(w * 0.05f, h * 0.06f),
                size = Size(w * 0.9f, h * 0.28f)
            )
            drawOval(Color(0xFFF1FAEE), topLeft = Offset(-w * 0.1f, h * 0.74f), size = Size(w * 1.2f, h * 0.36f))
        }
        "bg_memory_galaxy" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1A0B2E), Color(0xFF3C1642), Color(0xFF2B2D42))))
            drawCircle(Color(0xFF7209B7).copy(alpha = 0.30f * shimmer), radius = w * 0.38f, center = Offset(w * 0.22f, h * 0.26f))
            drawCircle(Color(0xFF4CC9F0).copy(alpha = 0.24f * shimmer), radius = w * 0.32f, center = Offset(w * 0.78f, h * 0.32f))
            drawStarDot(Offset(w * 0.20f, h * 0.18f), w * 0.028f, Color(0xFFFFD166).copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.82f, h * 0.20f), w * 0.025f, Color(0xFF90E0EF).copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.50f, h * 0.12f), w * 0.022f, Color.White.copy(alpha = shimmer))
        }
        "bg_spring_garden" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9), Color(0xFFA5D6A7))))
            drawCircle(Color(0xFFFFF9C4), radius = w * 0.14f, center = Offset(w * 0.85f, h * 0.16f))
            drawOval(Color(0xFF81C784), topLeft = Offset(-w * 0.15f, h * 0.70f), size = Size(w * 0.8f, h * 0.4f))
            drawOval(Color(0xFF66BB6A), topLeft = Offset(w * 0.35f, h * 0.68f), size = Size(w * 0.8f, h * 0.4f))
            drawCircle(Color(0xFFFFB4D6), radius = w * 0.022f, center = Offset(w * 0.15f, h * 0.78f))
            drawCircle(Color(0xFFFFB4D6), radius = w * 0.022f, center = Offset(w * 0.82f, h * 0.80f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(w * 0.15f, h * 0.78f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(w * 0.82f, h * 0.80f))
            val bX = w * (0.28f + 0.03f * shimmer)
            val bY = h * (0.22f + 0.02f * shimmer)
            drawCircle(Color(0xFFFF80AB), radius = w * 0.012f, center = Offset(bX, bY))
            drawCircle(Color(0xFFFF80AB), radius = w * 0.012f, center = Offset(bX + w * 0.016f, bY))
        }
        "bg_sunset_beach" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFFF7043), Color(0xFFF4A261), Color(0xFFE76F51), Color(0xFF264653))))
            drawCircle(Color(0xFFFFE082), radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.48f))
            drawOval(Color(0xFFFFE082).copy(alpha = 0.35f * shimmer), topLeft = Offset(w * 0.35f, h * 0.54f), size = Size(w * 0.30f, h * 0.06f))
            drawRect(Color(0xFF1D3557).copy(alpha = 0.80f), topLeft = Offset(0f, h * 0.58f), size = Size(w, h * 0.22f))
            drawOval(Color(0xFF457B9D).copy(alpha = 0.65f), topLeft = Offset(-w * 0.1f, h * 0.62f), size = Size(w * 1.2f, h * 0.10f))
            drawOval(Color(0xFFE9C46A), topLeft = Offset(-w * 0.1f, h * 0.72f), size = Size(w * 1.2f, h * 0.38f))
        }
        "bg_library_nook" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF3E2723), Color(0xFF271510))))
            drawRect(Color(0xFF4E342E), topLeft = Offset(w * 0.05f, h * 0.10f), size = Size(w * 0.36f, h * 0.62f))
            drawRect(Color(0xFF8D6E63), topLeft = Offset(w * 0.07f, h * 0.18f), size = Size(w * 0.32f, h * 0.02f))
            drawRect(Color(0xFFD32F2F), topLeft = Offset(w * 0.08f, h * 0.12f), size = Size(w * 0.05f, h * 0.06f))
            drawRect(Color(0xFF1976D2), topLeft = Offset(w * 0.14f, h * 0.11f), size = Size(w * 0.06f, h * 0.07f))
            drawRect(Color(0xFF388E3C), topLeft = Offset(w * 0.21f, h * 0.13f), size = Size(w * 0.05f, h * 0.05f))
            drawRect(Color(0xFFFFA000), topLeft = Offset(w * 0.27f, h * 0.12f), size = Size(w * 0.07f, h * 0.06f))
            drawCircle(Color(0xFFFF6F00).copy(alpha = 0.40f * shimmer), radius = w * 0.30f, center = Offset(w * 0.88f, h * 0.75f))
            drawRect(Color(0xFF5D4037), topLeft = Offset(0f, h * 0.74f), size = Size(w, h * 0.26f))
        }
        "bg_starry_crescent_night" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0B132B), Color(0xFF1C2541), Color(0xFF3A506B))))
            drawCircle(Color(0xFFFFD166), radius = w * 0.13f, center = Offset(w * 0.80f, h * 0.22f))
            drawCircle(Color(0xFF0B132B), radius = w * 0.11f, center = Offset(w * 0.76f, h * 0.19f))
            drawStarDot(Offset(w * 0.18f, h * 0.15f), w * 0.024f, Color.White.copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.38f, h * 0.26f), w * 0.018f, Color(0xFFFFE082).copy(alpha = shimmer * 0.9f))
            drawStarDot(Offset(w * 0.55f, h * 0.12f), w * 0.022f, Color.White.copy(alpha = shimmer * 0.8f))
            drawStarDot(Offset(w * 0.25f, h * 0.38f), w * 0.016f, Color(0xFF80D8FF).copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.88f, h * 0.42f), w * 0.020f, Color.White.copy(alpha = shimmer))
            drawOval(Color(0xFF0A1128), topLeft = Offset(-w * 0.1f, h * 0.76f), size = Size(w * 1.2f, h * 0.35f))
        }
        "bg_autumn_golden_forest" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFD4A373), Color(0xFFFAEDCD), Color(0xFFCCD5AE))))
            drawCircle(Color(0xFFE76F51).copy(alpha = 0.55f), radius = w * 0.35f, center = Offset(w * 0.15f, h * 0.10f))
            drawCircle(Color(0xFFF4A261).copy(alpha = 0.60f), radius = w * 0.38f, center = Offset(w * 0.85f, h * 0.12f))
            drawOval(Color(0xFFE76F51), topLeft = Offset(w * (0.25f + 0.03f * shimmer), h * (0.35f + 0.05f * shimmer)), size = Size(w * 0.035f, w * 0.018f))
            drawOval(Color(0xFFF4A261), topLeft = Offset(w * (0.75f - 0.03f * shimmer), h * (0.42f + 0.04f * shimmer)), size = Size(w * 0.032f, w * 0.016f))
            drawOval(Color(0xFFE9C46A), topLeft = Offset(w * 0.48f, h * (0.28f + 0.03f * shimmer)), size = Size(w * 0.028f, w * 0.015f))
            drawOval(Color(0xFFBC6C25), topLeft = Offset(-w * 0.1f, h * 0.72f), size = Size(w * 1.2f, h * 0.38f))
        }
        "bg_lantern_treehouse" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1B4332), Color(0xFF2D6A4F), Color(0xFF40916C))))
            drawRect(Color(0xFF582F0E), topLeft = Offset(w * 0.08f, h * 0.30f), size = Size(w * 0.22f, h * 0.70f))
            drawRoundRect(Color(0xFF7F4F24), Offset(w * 0.05f, h * 0.38f), Size(w * 0.55f, h * 0.22f), CornerRadius(w * 0.04f, w * 0.04f))
            drawRoundRect(Color(0xFFFFE07D), Offset(w * 0.18f, h * 0.42f), Size(w * 0.14f, h * 0.12f), CornerRadius(w * 0.02f, w * 0.02f))
            drawLine(Color(0xFF333333), Offset(w * 0.45f, h * 0.38f), Offset(w * 0.45f, h * 0.52f), strokeWidth = w * 0.008f)
            drawRoundRect(Color(0xFF2B2D42), Offset(w * 0.41f, h * 0.52f), Size(w * 0.08f, h * 0.10f), CornerRadius(w * 0.015f, w * 0.015f))
            drawCircle(Color(0xFFFFD166).copy(alpha = 0.75f * shimmer), radius = w * 0.07f, center = Offset(w * 0.45f, h * 0.57f))
            drawCircle(Color(0xFFFFE07D), radius = w * 0.025f, center = Offset(w * 0.45f, h * 0.57f))
            drawOval(Color(0xFF333D29), topLeft = Offset(-w * 0.1f, h * 0.75f), size = Size(w * 1.2f, h * 0.35f))
        }
        "bg_cloud_castle" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFFDE2E4), Color(0xFFE2ECE9), Color(0xFFDFE7FD))))
            drawRoundRect(Color(0xFFB5E2FA), Offset(w * 0.38f, h * 0.32f), Size(w * 0.24f, h * 0.30f), CornerRadius(w * 0.02f, w * 0.02f))
            drawRoundRect(Color(0xFF90E0EF), Offset(w * 0.26f, h * 0.38f), Size(w * 0.14f, h * 0.24f), CornerRadius(w * 0.02f, w * 0.02f))
            drawRoundRect(Color(0xFF90E0EF), Offset(w * 0.60f, h * 0.38f), Size(w * 0.14f, h * 0.24f), CornerRadius(w * 0.02f, w * 0.02f))
            drawStarDot(Offset(w * 0.50f, h * 0.26f), w * 0.035f, Color(0xFFFFD166))
            drawStarDot(Offset(w * 0.33f, h * 0.34f), w * 0.025f, Color(0xFFFFD166))
            drawStarDot(Offset(w * 0.67f, h * 0.34f), w * 0.025f, Color(0xFFFFD166))
            drawCircle(Color.White.copy(alpha = 0.90f), radius = w * 0.26f, center = Offset(w * 0.22f, h * 0.74f))
            drawCircle(Color.White.copy(alpha = 0.95f), radius = w * 0.32f, center = Offset(w * 0.50f, h * 0.76f))
            drawCircle(Color.White.copy(alpha = 0.90f), radius = w * 0.26f, center = Offset(w * 0.78f, h * 0.74f))
            drawStarDot(Offset(w * 0.15f, h * 0.20f), w * 0.020f, Color(0xFFFFD166).copy(alpha = shimmer))
            drawStarDot(Offset(w * 0.85f, h * 0.24f), w * 0.020f, Color(0xFFFFD166).copy(alpha = shimmer))
        }
        else -> {
            drawCozyEveningDeskRoom(w = w, h = h, shimmer = shimmer)
        }
    }
}

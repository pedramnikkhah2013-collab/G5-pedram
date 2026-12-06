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
                drawRoomBackground(loadout.backgroundId, w, h, shimmer, idleWave)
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
                        val haloCy = anchor.headCenterY + unit * 0.08f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF4CC9F0).copy(alpha = 0.28f * shimmer), Color(0xFF9D4EDD).copy(alpha = 0.14f * shimmer), Color.Transparent),
                                center = Offset(cx, haloCy),
                                radius = unit * 1.36f
                            ),
                            radius = unit * 1.36f,
                            center = Offset(cx, haloCy)
                        )
                        drawCircle(
                            color = Color(0xFFFFD166).copy(alpha = 0.56f * shimmer),
                            radius = unit * 1.22f,
                            center = Offset(cx, haloCy),
                            style = Stroke(width = unit * 0.050f)
                        )
                        drawCircle(
                            color = Color(0xFF80FFDB).copy(alpha = 0.45f * shimmer),
                            radius = unit * 1.12f,
                            center = Offset(cx, haloCy),
                            style = Stroke(width = unit * 0.025f)
                        )
                    }

                    loadout.capeId?.let { capeId ->
                        drawEquippedCape(
                            capeId = capeId,
                            cx = cx,
                            anchor = anchor,
                            species = activeSpecies,
                            stage = stage,
                            idleWave = idleWave,
                            shimmer = shimmer
                        )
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
                        drawEquippedAccessory(
                            accId = accId,
                            cx = cx,
                            anchor = anchor,
                            shimmer = shimmer,
                            species = activeSpecies
                        )
                    }

                    loadout.glassesId?.let { glassesId ->
                        drawEquippedGlasses(
                            glassesId = glassesId,
                            cx = cx,
                            anchor = anchor,
                            shimmer = shimmer
                        )
                    }

                    loadout.hatId?.let { hatId ->
                        drawEquippedHat(
                            hatId = hatId,
                            cx = cx,
                            anchor = anchor,
                            species = activeSpecies,
                            stage = stage,
                            idleWave = idleWave,
                            shimmer = shimmer
                        )
                    }
                }
            }
        }
    }
}

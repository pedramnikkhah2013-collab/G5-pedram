package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import com.example.domain.CreatureSpecies
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BoxVelvetTheme {
    BURGUNDY,
    MIDNIGHT_BLUE
}

/**
 * Handcrafted oak/walnut wooden G5 treasure box with brass corners, hinges,
 * front brass latch & keyhole, engraved brass "G5" plate, soft velvet interior,
 * warm golden glow, and floating dust motes & sparkles.
 *
 * [lidOpenFraction]:
 *  - 0f = closed
 *  - ~0.22f = gently ajar with warm glow peeking out
 *  - ~0.85f..1f = wide open displaying the velvet interior & optional [insideContent]
 */
@Composable
fun HandcraftedG5WoodenBox(
    lidOpenFraction: Float = 0.22f,
    enableIdleAnimation: Boolean = true,
    velvetTheme: BoxVelvetTheme = BoxVelvetTheme.BURGUNDY,
    glowIntensity: Float = 1f,
    showFrontG5Plate: Boolean = false,
    modifier: Modifier = Modifier,
    insideContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val textMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "g5_wood_box_idle")
    val creakPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lid_creak"
    )
    val motePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dust_motes"
    )

    val animatedOpen by animateFloatAsState(
        targetValue = lidOpenFraction.coerceIn(0f, 1f),
        animationSpec = tween(480, easing = LinearOutSlowInEasing),
        label = "lid_open_anim"
    )

    val effectiveOpen = if (enableIdleAnimation && animatedOpen > 0.05f) {
        (animatedOpen + (creakPhase - 0.5f) * 0.055f).coerceIn(0.05f, 1f)
    } else {
        animatedOpen
    }
    val glowPulse = if (enableIdleAnimation) 0.78f + 0.22f * creakPhase else 0.9f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Back & open-box interior layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawHandcraftedBoxBackAndInterior(
                w = size.width,
                h = size.height,
                openFraction = effectiveOpen,
                velvetTheme = velvetTheme,
                glowPulse = glowPulse * glowIntensity,
                motePhase = motePhase,
                textMeasurer = textMeasurer
            )
        }

        // Content resting inside the open box (5 eggs or chosen egg/creature):
        // Hidden while lid is closed (<= 0.015f) and immediately visible the instant the lid starts opening (> 0.015f),
        // clipped below the rising front lid during the first frames of opening so eggs never poke above a closed lid
        // and the box never flashes empty during opening.
        if (insideContent != null && effectiveOpen > 0.015f) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boxMaxHeight = maxHeight
                val clipTopFraction = if (effectiveOpen < 0.36f) {
                    val t = (effectiveOpen / 0.36f).coerceIn(0f, 1f)
                    (0.46f - 0.46f * t).coerceIn(0f, 0.46f)
                } else {
                    0f
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = boxMaxHeight * clipTopFraction)
                        .clipToBounds()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = -(boxMaxHeight * clipTopFraction)),
                        contentAlignment = Alignment.Center,
                        content = insideContent
                    )
                }
            }
        }

        // Foreground rim, latch, brass corners, and front plate (drawn crisp over lower egg cushion edge)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawHandcraftedBoxFrontAndLidOverlay(
                w = size.width,
                h = size.height,
                openFraction = effectiveOpen,
                velvetTheme = velvetTheme,
                glowPulse = glowPulse * glowIntensity,
                motePhase = motePhase,
                showFrontG5Plate = showFrontG5Plate,
                textMeasurer = textMeasurer
            )
        }
    }
}

/**
 * Shared 5-egg arrangement resting inside [HandcraftedG5WoodenBox] on the velvet lining.
 * Used identically across Loading, Intro, and Egg Selection screens so all 5 eggs
 * (Spark, Moss, Wave, Star, Shadow) are consistently positioned with upper halves clearly above the rim.
 */
@Composable
fun FiveEggsInsideG5BoxContent(
    selectedSpecies: CreatureSpecies? = null,
    warmedSpecies: CreatureSpecies? = null,
    confirmedSpecies: CreatureSpecies? = null,
    interactive: Boolean = false,
    onEggClick: ((CreatureSpecies) -> Unit)? = null,
    rowTag: String = "g5_box_five_eggs_row",
    eggTagPrefix: String? = "egg_option_",
    modifier: Modifier = Modifier
) {
    val speciesList = CreatureSpecies.entries
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boxW = maxWidth
        val boxH = maxHeight
        val rowWidth = boxW * (if (interactive) 0.74f else 0.72f)
        val slotW = rowWidth / speciesList.size
        val slotWpx = with(density) { slotW.toPx() }
        val baseSlotH = boxH * 0.34f
        val dirSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f

        Row(
            modifier = Modifier
                .width(rowWidth)
                .align(Alignment.BottomCenter)
                .padding(bottom = boxH * 0.31f)
                .testTag(rowTag),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            speciesList.forEachIndexed { idx, species ->
                val isSelected = selectedSpecies == species
                val isWarmed = warmedSpecies == species
                val isConfirmedTarget = confirmedSpecies == species
                val otherConfirmed = confirmedSpecies != null && !isConfirmedTarget

                val eggAlpha by animateFloatAsState(
                    targetValue = if (otherConfirmed) 0f else 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                    label = "egg_alpha_${species.id}"
                )
                val eggScale by animateFloatAsState(
                    targetValue = when {
                        isConfirmedTarget -> 1.30f
                        otherConfirmed -> 0.62f
                        interactive && isSelected && isWarmed -> 1.18f
                        interactive && isSelected -> 1.10f
                        interactive -> 0.92f
                        else -> 1.0f
                    },
                    animationSpec = tween(durationMillis = if (confirmedSpecies != null) 520 else 240, easing = FastOutSlowInEasing),
                    label = "egg_scale_${species.id}"
                )
                val liftFraction = when {
                    isConfirmedTarget -> -0.04f
                    interactive && isSelected -> -0.035f
                    else -> 0f
                }
                val translationX by animateFloatAsState(
                    targetValue = if (isConfirmedTarget) dirSign * (2 - idx) * slotWpx else 0f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                    label = "egg_center_tx_${species.id}"
                )

                val accentGlow = Color(species.secondaryColorHex)
                val slotModifier = Modifier
                    .weight(1f)
                    .then(if (interactive) Modifier.widthIn(min = 48.dp) else Modifier)
                    .height(baseSlotH)
                    .offset(y = boxH * liftFraction)
                    .graphicsLayer {
                        this.alpha = eggAlpha
                        this.translationX = translationX
                        this.scaleX = eggScale
                        this.scaleY = eggScale
                    }
                    .let { base ->
                        if (interactive && onEggClick != null && confirmedSpecies == null) {
                            base.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onEggClick(species) }
                        } else {
                            base
                        }
                    }
                    .let { tagged ->
                        if (eggTagPrefix != null) tagged.testTag("$eggTagPrefix${species.id}") else tagged
                    }

                Box(
                    modifier = slotModifier,
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected || isConfirmedTarget) {
                        Box(
                            modifier = Modifier
                                .size(minOf(slotW, baseSlotH) * 1.35f)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            accentGlow.copy(
                                                alpha = when {
                                                    isConfirmedTarget -> 0.72f
                                                    isWarmed -> 0.68f
                                                    else -> 0.45f
                                                }
                                            ),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    MysteryEggCanvas(
                        species = species,
                        wobblePhaseOffset = idx * 1.15f,
                        isPickedUp = isSelected || isWarmed || isConfirmedTarget,
                        fillSlot = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * Displays ONLY the user's single chosen egg centered cleanly inside the open wooden G5 box
 * (used after an egg has been chosen so all 5 eggs never reappear).
 */
@Composable
fun SingleEggInsideG5BoxContent(
    species: CreatureSpecies,
    modifier: Modifier = Modifier
) {
    val accentGlow = Color(species.secondaryColorHex)
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boxW = maxWidth
        val boxH = maxHeight
        val slotSize = minOf(boxW * 0.28f, boxH * 0.42f)

        Box(
            modifier = Modifier
                .size(slotSize * 1.25f)
                .align(Alignment.BottomCenter)
                .padding(bottom = boxH * 0.31f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(accentGlow.copy(alpha = 0.56f), Color.Transparent)
                        )
                    )
            )
            MysteryEggCanvas(
                species = species,
                wobblePhaseOffset = 0.4f,
                isPickedUp = true,
                fillSlot = true,
                modifier = Modifier.size(slotSize)
            )
        }
    }
}

private data class BoxMetrics(
    val left: Float,
    val right: Float,
    val topY: Float,
    val bottomY: Float,
    val centerX: Float,
    val boxW: Float,
    val boxH: Float,
    val rimH: Float,
    val s: Float
)

private fun computeBoxMetrics(w: Float, h: Float, openFraction: Float): BoxMetrics {
    val boxW = w * 0.78f
    val boxH = h * (0.34f + 0.04f * openFraction)
    val left = (w - boxW) * 0.5f
    val right = left + boxW
    val bottomY = h * 0.90f
    val topY = bottomY - boxH
    val rimH = boxH * 0.25f
    return BoxMetrics(
        left = left,
        right = right,
        topY = topY,
        bottomY = bottomY,
        centerX = w * 0.5f,
        boxW = boxW,
        boxH = boxH,
        rimH = rimH,
        s = (minOf(w, h) / 220f).coerceAtLeast(0.4f)
    )
}

private fun DrawScope.drawHandcraftedBoxBackAndInterior(
    w: Float,
    h: Float,
    openFraction: Float,
    velvetTheme: BoxVelvetTheme,
    glowPulse: Float,
    motePhase: Float,
    textMeasurer: TextMeasurer
) {
    val m = computeBoxMetrics(w, h, openFraction)
    val s = m.s

    // Soft contact shadow on desk surface
    drawOval(
        color = Color(0xFF1A0D06).copy(alpha = 0.42f),
        topLeft = Offset(m.left - 8f * s, m.bottomY - 8f * s),
        size = Size(m.boxW + 16f * s, 20f * s)
    )

    // Warm golden ambient glow spilling up out of the box when lid opens
    if (openFraction > 0.015f && glowPulse > 0.01f) {
        val rayAlpha = (openFraction * 1.4f).coerceIn(0f, 1f) * 0.48f * glowPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF0A8).copy(alpha = rayAlpha),
                    Color(0xFFFFB703).copy(alpha = rayAlpha * 0.45f),
                    Color.Transparent
                ),
                center = Offset(m.centerX, m.topY - 12f * s * openFraction),
                radius = m.boxW * (0.58f + 0.24f * openFraction)
            ),
            radius = m.boxW * (0.58f + 0.24f * openFraction),
            center = Offset(m.centerX, m.topY - 12f * s * openFraction)
        )

        // Soft light cone upward
        val lightBeam = Path().apply {
            moveTo(m.left + m.boxW * 0.12f, m.topY + 6f * s)
            lineTo(m.left - m.boxW * 0.08f, m.topY - m.boxH * (0.75f + 0.65f * openFraction))
            lineTo(m.right + m.boxW * 0.08f, m.topY - m.boxH * (0.75f + 0.65f * openFraction))
            lineTo(m.right - m.boxW * 0.12f, m.topY + 6f * s)
            close()
        }
        drawPath(
            lightBeam,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFFE588).copy(alpha = rayAlpha * 0.42f),
                    Color(0xFFFFD166).copy(alpha = rayAlpha * 0.62f)
                ),
                startY = m.topY - m.boxH * (0.75f + 0.65f * openFraction),
                endY = m.topY + 6f * s
            )
        )
    }

    // Hinged wooden lid swung backward behind interior when openFraction >= 0.36f
    if (openFraction >= 0.36f) {
        drawOpenedBackLid(m = m, openFraction = openFraction, velvetTheme = velvetTheme, textMeasurer = textMeasurer)
    }

    // Inner back wall & plush velvet cushion bed (visible whenever lid is ajar/open)
    if (openFraction > 0.015f) {
        val innerPadX = 11f * s
        val cavityTop = m.topY - m.rimH * (0.72f * openFraction)
        val cavityBottom = m.topY + m.rimH * 0.92f
        val backWall = Path().apply {
            moveTo(m.left + innerPadX, cavityTop)
            lineTo(m.right - innerPadX, cavityTop)
            lineTo(m.right - 6f * s, cavityBottom)
            lineTo(m.left + 6f * s, cavityBottom)
            close()
        }
        val velvetColors = when (velvetTheme) {
            BoxVelvetTheme.BURGUNDY -> listOf(Color(0xFF3E0F21), Color(0xFF6B1D3B), Color(0xFF4B1227))
            BoxVelvetTheme.MIDNIGHT_BLUE -> listOf(Color(0xFF101D38), Color(0xFF1E3768), Color(0xFF152548))
        }
        drawPath(
            backWall,
            brush = Brush.verticalGradient(velvetColors, startY = cavityTop, endY = cavityBottom)
        )

        // Plush tufted velvet rim cushion
        drawOval(
            brush = Brush.horizontalGradient(
                colors = when (velvetTheme) {
                    BoxVelvetTheme.BURGUNDY -> listOf(Color(0xFF56152E), Color(0xFF8A284C), Color(0xFF56152E))
                    BoxVelvetTheme.MIDNIGHT_BLUE -> listOf(Color(0xFF17294F), Color(0xFF2B4B8A), Color(0xFF17294F))
                }
            ),
            topLeft = Offset(m.left + 9f * s, m.topY - 7f * s),
            size = Size(m.boxW - 18f * s, m.rimH * 0.95f)
        )

        // Soft warm golden light pool radiating from inside the velvet lining under the eggs
        val cushionGlowAlpha = (openFraction * 1.5f).coerceIn(0f, 1f) * 0.36f * glowPulse
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF0A8).copy(alpha = cushionGlowAlpha),
                    Color(0xFFFFCA3A).copy(alpha = cushionGlowAlpha * 0.45f),
                    Color.Transparent
                ),
                center = Offset(m.centerX, m.topY + 2f * s),
                radius = m.boxW * 0.44f
            ),
            topLeft = Offset(m.left + 12f * s, m.topY - 10f * s),
            size = Size(m.boxW - 24f * s, m.rimH * 1.4f)
        )

        // Brass rear hinges visible along upper edge
        val hingeW = 14f * s
        val hingeH = 7f * s
        listOf(m.left + m.boxW * 0.24f, m.right - m.boxW * 0.24f - hingeW).forEach { hx ->
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFC58A28))),
                topLeft = Offset(hx, cavityTop - 2f * s),
                size = Size(hingeW, hingeH),
                cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
            )
            drawCircle(Color(0xFF6E470A), radius = 1.2f * s, center = Offset(hx + 3.5f * s, cavityTop + 1.5f * s))
            drawCircle(Color(0xFF6E470A), radius = 1.2f * s, center = Offset(hx + hingeW - 3.5f * s, cavityTop + 1.5f * s))
        }
    }

    // Floating dust motes & gentle sparkles behind foreground rim
    drawFloatingSparklesAndMotes(
        center = Offset(m.centerX, m.topY - m.boxH * 0.35f),
        spreadW = m.boxW * 0.62f,
        spreadH = m.boxH * 0.72f,
        s = s,
        motePhase = motePhase,
        alphaScale = (0.45f + 0.55f * openFraction) * glowPulse
    )
}

private fun DrawScope.drawHandcraftedBoxFrontAndLidOverlay(
    w: Float,
    h: Float,
    openFraction: Float,
    velvetTheme: BoxVelvetTheme,
    glowPulse: Float,
    motePhase: Float,
    showFrontG5Plate: Boolean,
    textMeasurer: TextMeasurer
) {
    val m = computeBoxMetrics(w, h, openFraction)
    val s = m.s

    val bodyTop = if (openFraction > 0.35f) m.topY + m.rimH * 0.42f else m.topY
    val bodyH = m.bottomY - bodyTop
    val bodyCorner = 14f * s

    // Main warm oak/walnut wood body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFB57243), Color(0xFF8C512A), Color(0xFF623418)),
            startY = bodyTop,
            endY = m.bottomY
        ),
        topLeft = Offset(m.left, bodyTop),
        size = Size(m.boxW, bodyH),
        cornerRadius = CornerRadius(bodyCorner, bodyCorner)
    )

    // Horizontal plank seams & organic wood grain lines
    val plank1Y = bodyTop + bodyH * 0.36f
    val plank2Y = bodyTop + bodyH * 0.69f
    listOf(plank1Y, plank2Y).forEach { py ->
        drawLine(
            color = Color(0xFF47230E).copy(alpha = 0.45f),
            start = Offset(m.left + 8f * s, py),
            end = Offset(m.right - 8f * s, py),
            strokeWidth = 1.6f * s
        )
        drawLine(
            color = Color(0xFFD99E6E).copy(alpha = 0.25f),
            start = Offset(m.left + 10f * s, py + 1.5f * s),
            end = Offset(m.right - 10f * s, py + 1.5f * s),
            strokeWidth = 1.0f * s
        )
    }

    // Subtle handcrafted wood grain waves + charming tiny patina scratches
    val grainAlpha = 0.24f
    listOf(0.20f, 0.52f, 0.83f).forEachIndexed { idx, frac ->
        val gy = bodyTop + bodyH * frac
        val grain = Path().apply {
            moveTo(m.left + 16f * s, gy)
            quadraticTo(
                m.left + m.boxW * 0.35f,
                gy + (if (idx % 2 == 0) -3.5f else 3.2f) * s,
                m.left + m.boxW * 0.68f,
                gy
            )
            quadraticTo(
                m.left + m.boxW * 0.84f,
                gy + (if (idx % 2 == 0) 2.5f else -2.2f) * s,
                m.right - 16f * s,
                gy
            )
        }
        drawPath(grain, color = Color(0xFF4B250F).copy(alpha = grainAlpha), style = Stroke(width = 1.2f * s, cap = StrokeCap.Round))
    }
    // Tiny patina wear marks
    drawLine(
        color = Color(0xFFE7B68A).copy(alpha = 0.32f),
        start = Offset(m.left + m.boxW * 0.21f, bodyTop + bodyH * 0.28f),
        end = Offset(m.left + m.boxW * 0.27f, bodyTop + bodyH * 0.31f),
        strokeWidth = 1.1f * s,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF421F0B).copy(alpha = 0.35f),
        start = Offset(m.right - m.boxW * 0.24f, bodyTop + bodyH * 0.77f),
        end = Offset(m.right - m.boxW * 0.19f, bodyTop + bodyH * 0.74f),
        strokeWidth = 1.1f * s,
        cap = StrokeCap.Round
    )

    // Upper rim bevel highlight when open
    if (openFraction > 0.15f) {
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF7D4521), Color(0xFFC88652), Color(0xFF7D4521))
            ),
            topLeft = Offset(m.left + 2f * s, bodyTop - 4f * s),
            size = Size(m.boxW - 4f * s, 9f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s)
        )
    }

    // Body border outline
    drawRoundRect(
        color = Color(0xFF3E1E0B),
        topLeft = Offset(m.left, bodyTop),
        size = Size(m.boxW, bodyH),
        cornerRadius = CornerRadius(bodyCorner, bodyCorner),
        style = Stroke(width = 2.0f * s)
    )

    // Polished brass vertical reinforcement straps on sides
    val strapW = 10f * s
    listOf(m.left + m.boxW * 0.19f, m.right - m.boxW * 0.19f - strapW).forEach { sx ->
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFB6781E), Color(0xFFFFDE7D), Color(0xFFA76B16))),
            topLeft = Offset(sx, bodyTop + 2f * s),
            size = Size(strapW, bodyH - 4f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawCircle(Color(0xFF6A4309), radius = 1.4f * s, center = Offset(sx + strapW * 0.5f, bodyTop + bodyH * 0.22f))
        drawCircle(Color(0xFF6A4309), radius = 1.4f * s, center = Offset(sx + strapW * 0.5f, bodyTop + bodyH * 0.80f))
    }

    // 4 Brass Corner Protectors with rivets
    drawBrassCornerProtectors(
        left = m.left,
        top = bodyTop,
        right = m.right,
        bottom = m.bottomY,
        cornerSize = 18f * s,
        s = s
    )

    // Brass Front Latch & Keyhole (or front plate + latch)
    val latchW = 22f * s
    val latchH = 24f * s
    val latchLeft = m.centerX - latchW * 0.5f
    val latchTop = bodyTop - 4f * s
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE58F), Color(0xFFE0A236), Color(0xFF9E6514))),
        topLeft = Offset(latchLeft, latchTop),
        size = Size(latchW, latchH),
        cornerRadius = CornerRadius(6f * s, 6f * s)
    )
    drawRoundRect(
        color = Color(0xFF5D3A07),
        topLeft = Offset(latchLeft, latchTop),
        size = Size(latchW, latchH),
        cornerRadius = CornerRadius(6f * s, 6f * s),
        style = Stroke(width = 1.5f * s)
    )
    // Keyhole silhouette inside latch
    val keyCenter = Offset(m.centerX, latchTop + latchH * 0.42f)
    drawCircle(color = Color(0xFF2B1808), radius = 3.1f * s, center = keyCenter)
    val keySlot = Path().apply {
        moveTo(keyCenter.x - 1.6f * s, keyCenter.y + 1.5f * s)
        lineTo(keyCenter.x + 1.6f * s, keyCenter.y + 1.5f * s)
        lineTo(keyCenter.x + 2.4f * s, keyCenter.y + 8.5f * s)
        lineTo(keyCenter.x - 2.4f * s, keyCenter.y + 8.5f * s)
        close()
    }
    drawPath(keySlot, color = Color(0xFF2B1808))

    // Optional small brass "G5" plaque on front when box is wide open (since top lid is tilted back)
    if (showFrontG5Plate || openFraction >= 0.36f) {
        val plaqueW = 46f * s
        val plaqueH = 18f * s
        val plaqueTop = bodyTop + bodyH * 0.52f
        val plaqueLeft = m.centerX - plaqueW * 0.5f
        drawBrassG5Plaque(
            left = plaqueLeft,
            top = plaqueTop,
            width = plaqueW,
            height = plaqueH,
            s = s,
            textMeasurer = textMeasurer
        )
    }

    // Closed or Opening Domed Lid (when openFraction < 0.36f)
    if (openFraction < 0.36f) {
        val t = (openFraction / 0.36f).coerceIn(0f, 1f)
        val tiltDegrees = -t * 20f
        val liftY = -t * (m.boxH * 0.50f)
        val dynamicLidH = m.boxH * (0.56f - 0.18f * t)
        rotate(degrees = tiltDegrees, pivot = Offset(m.left + 8f * s, m.topY + liftY)) {
            drawFrontClosedOrAjarLid(
                left = m.left - 2f * s,
                right = m.right + 2f * s,
                bottomY = m.topY + 4f * s + liftY,
                lidH = dynamicLidH,
                s = s,
                glowPulse = glowPulse,
                openFraction = openFraction,
                textMeasurer = textMeasurer
            )
        }
    }

    // Crisp foreground sparkles
    if (glowPulse > 0.05f) {
        drawStarDot(
            center = Offset(m.left + m.boxW * 0.14f, m.topY - 8f * s + sin(motePhase) * 3f * s),
            r = 5.0f * s,
            color = Color(0xFFFFE588).copy(alpha = 0.85f * glowPulse)
        )
        drawStarDot(
            center = Offset(m.right - m.boxW * 0.12f, m.topY - 14f * s + cos(motePhase) * 3.5f * s),
            r = 4.5f * s,
            color = Color(0xFFFFD166).copy(alpha = 0.80f * glowPulse)
        )
    }
}

private fun DrawScope.drawOpenedBackLid(
    m: BoxMetrics,
    openFraction: Float,
    velvetTheme: BoxVelvetTheme,
    textMeasurer: TextMeasurer
) {
    val s = m.s
    val lidRise = m.boxH * (0.42f + 0.34f * openFraction)
    val lidLeft = m.left + 4f * s
    val lidRight = m.right - 4f * s
    val lidBottom = m.topY - m.rimH * (0.65f * openFraction) + 4f * s
    val lidTop = lidBottom - lidRise

    // Curved arched wooden lid seen from the inside/back
    val outerLid = Path().apply {
        moveTo(lidLeft, lidBottom)
        lineTo(lidLeft + 6f * s, lidTop + 14f * s)
        quadraticTo(m.centerX, lidTop - 10f * s, lidRight - 6f * s, lidTop + 14f * s)
        lineTo(lidRight, lidBottom)
        close()
    }
    drawPath(
        outerLid,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9C5C32), Color(0xFF703B1D)),
            startY = lidTop,
            endY = lidBottom
        )
    )
    drawPath(outerLid, color = Color(0xFF3E1E0B), style = Stroke(width = 2f * s, join = StrokeJoin.Round))

    // Velvet interior inside the open lid
    val innerLid = Path().apply {
        moveTo(lidLeft + 10f * s, lidBottom - 3f * s)
        lineTo(lidLeft + 14f * s, lidTop + 19f * s)
        quadraticTo(m.centerX, lidTop + 1f * s, lidRight - 14f * s, lidTop + 19f * s)
        lineTo(lidRight - 10f * s, lidBottom - 3f * s)
        close()
    }
    drawPath(
        innerLid,
        brush = Brush.verticalGradient(
            colors = when (velvetTheme) {
                BoxVelvetTheme.BURGUNDY -> listOf(Color(0xFF5D1732), Color(0xFF3A0D1E))
                BoxVelvetTheme.MIDNIGHT_BLUE -> listOf(Color(0xFF1E3768), Color(0xFF0F1B35))
            }
        )
    )

    // Brass rim edge along lid arch
    drawBrassG5Plaque(
        left = m.centerX - 24f * s,
        top = lidTop + 4f * s,
        width = 48f * s,
        height = 17f * s,
        s = s,
        textMeasurer = textMeasurer
    )
}

private fun DrawScope.drawFrontClosedOrAjarLid(
    left: Float,
    right: Float,
    bottomY: Float,
    lidH: Float,
    s: Float,
    glowPulse: Float,
    openFraction: Float,
    textMeasurer: TextMeasurer
) {
    val width = right - left
    val centerX = (left + right) * 0.5f
    val topY = bottomY - lidH

    // Golden crack glow along bottom edge of lid when slightly open
    if (openFraction > 0.015f) {
        drawRoundRect(
            color = Color(0xFFFFE066).copy(alpha = 0.65f * glowPulse),
            topLeft = Offset(left + 10f * s, bottomY - 4f * s),
            size = Size(width - 20f * s, 7f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s)
        )
    }

    val lidPath = Path().apply {
        moveTo(left, bottomY)
        lineTo(left + 4f * s, topY + lidH * 0.32f)
        quadraticTo(centerX, topY - lidH * 0.18f, right - 4f * s, topY + lidH * 0.32f)
        lineTo(right, bottomY)
        close()
    }
    drawPath(
        lidPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFC78451), Color(0xFF98582E), Color(0xFF6D391A)),
            startY = topY,
            endY = bottomY
        )
    )
    // Specular highlight along dome crest
    drawLine(
        color = Color(0xFFFFDFB8).copy(alpha = 0.35f),
        start = Offset(left + width * 0.22f, topY + lidH * 0.24f),
        end = Offset(right - width * 0.22f, topY + lidH * 0.24f),
        strokeWidth = 2.6f * s,
        cap = StrokeCap.Round
    )
    // Lid horizontal plank line
    drawLine(
        color = Color(0xFF47230E).copy(alpha = 0.42f),
        start = Offset(left + 8f * s, topY + lidH * 0.56f),
        end = Offset(right - 8f * s, topY + lidH * 0.56f),
        strokeWidth = 1.5f * s
    )
    drawPath(lidPath, color = Color(0xFF3E1E0B), style = Stroke(width = 2.0f * s, join = StrokeJoin.Round))

    // Left & right brass arch bands over lid
    listOf(left + width * 0.19f, right - width * 0.19f - 10f * s).forEach { bx ->
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFB6781E), Color(0xFFFFE082), Color(0xFFA76B16))),
            topLeft = Offset(bx, topY + lidH * 0.18f),
            size = Size(10f * s, lidH * 0.80f),
            cornerRadius = CornerRadius(4f * s, 4f * s)
        )
        drawCircle(Color(0xFF6A4309), radius = 1.4f * s, center = Offset(bx + 5f * s, topY + lidH * 0.34f))
        drawCircle(Color(0xFF6A4309), radius = 1.4f * s, center = Offset(bx + 5f * s, bottomY - 7f * s))
    }

    // Brass rim bar along lid lip
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFCC8C27))),
        topLeft = Offset(left, bottomY - 6f * s),
        size = Size(width, 6.5f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s)
    )

    // Engraved "G5" brass plate right on center of lid
    val plaqueW = 56f * s
    val plaqueH = 22f * s
    drawBrassG5Plaque(
        left = centerX - plaqueW * 0.5f,
        top = topY + lidH * 0.33f,
        width = plaqueW,
        height = plaqueH,
        s = s,
        textMeasurer = textMeasurer
    )
}

private fun DrawScope.drawBrassG5Plaque(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    s: Float,
    textMeasurer: TextMeasurer
) {
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFEC9E), Color(0xFFE3A83B), Color(0xFFB5781B)),
            start = Offset(left, top),
            end = Offset(left + width, top + height)
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(5f * s, 5f * s)
    )
    drawRoundRect(
        color = Color(0xFF663F08),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(5f * s, 5f * s),
        style = Stroke(width = 1.4f * s)
    )
    // Corner rivets on plaque
    val rPad = 3.5f * s
    listOf(
        Offset(left + rPad, top + rPad),
        Offset(left + width - rPad, top + rPad),
        Offset(left + rPad, top + height - rPad),
        Offset(left + width - rPad, top + height - rPad)
    ).forEach { rivet ->
        drawCircle(color = Color(0xFF6E470A), radius = 1.1f * s, center = rivet)
    }

    val fontSizeSp = (height * 0.44f / density).coerceIn(8f, 20f).sp
    val layoutResult = textMeasurer.measure(
        text = "G5",
        style = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp,
            color = Color(0xFF472705)
        )
    )
    drawText(
        textLayoutResult = layoutResult,
        topLeft = Offset(
            x = left + (width - layoutResult.size.width) * 0.5f,
            y = top + (height - layoutResult.size.height) * 0.5f
        )
    )
}

private fun DrawScope.drawBrassCornerProtectors(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    cornerSize: Float,
    s: Float
) {
    val goldBrush = Brush.linearGradient(listOf(Color(0xFFFFE28A), Color(0xFFC98A26)))
    val strokeColor = Color(0xFF5D3A07)

    val corners = listOf(
        // Top-Left
        Path().apply {
            moveTo(left, top)
            lineTo(left + cornerSize, top)
            lineTo(left + cornerSize * 0.4f, top + cornerSize * 0.4f)
            lineTo(left, top + cornerSize)
            close()
        } to Offset(left + 4.5f * s, top + 4.5f * s),
        // Top-Right
        Path().apply {
            moveTo(right, top)
            lineTo(right - cornerSize, top)
            lineTo(right - cornerSize * 0.4f, top + cornerSize * 0.4f)
            lineTo(right, top + cornerSize)
            close()
        } to Offset(right - 4.5f * s, top + 4.5f * s),
        // Bottom-Left
        Path().apply {
            moveTo(left, bottom)
            lineTo(left + cornerSize, bottom)
            lineTo(left + cornerSize * 0.4f, bottom - cornerSize * 0.4f)
            lineTo(left, bottom - cornerSize)
            close()
        } to Offset(left + 4.5f * s, bottom - 4.5f * s),
        // Bottom-Right
        Path().apply {
            moveTo(right, bottom)
            lineTo(right - cornerSize, bottom)
            lineTo(right - cornerSize * 0.4f, bottom - cornerSize * 0.4f)
            lineTo(right, bottom - cornerSize)
            close()
        } to Offset(right - 4.5f * s, bottom - 4.5f * s)
    )

    corners.forEach { (path, rivet) ->
        drawPath(path, brush = goldBrush)
        drawPath(path, color = strokeColor, style = Stroke(width = 1.2f * s, join = StrokeJoin.Round))
        drawCircle(color = Color(0xFF5D3A07), radius = 1.2f * s, center = rivet)
    }
}

private fun DrawScope.drawFloatingSparklesAndMotes(
    center: Offset,
    spreadW: Float,
    spreadH: Float,
    s: Float,
    motePhase: Float,
    alphaScale: Float
) {
    if (alphaScale <= 0.02f) return
    val motes = listOf(
        Triple(-0.42f, -0.35f, 0f),
        Triple(-0.18f, -0.55f, 1.3f),
        Triple(0.15f, -0.48f, 2.4f),
        Triple(0.40f, -0.30f, 3.6f),
        Triple(-0.28f, -0.15f, 4.7f),
        Triple(0.28f, -0.18f, 5.2f)
    )
    motes.forEachIndexed { idx, (fx, fy, offset) ->
        val driftX = sin(motePhase + offset) * 6f * s
        val driftY = cos(motePhase * 0.8f + offset) * 5f * s
        val twinkle = (0.45f + 0.55f * (0.5f + 0.5f * sin(motePhase * 1.4f + offset)))
        val pt = Offset(center.x + fx * spreadW + driftX, center.y + fy * spreadH + driftY)
        if (idx % 2 == 0) {
            drawStarDot(pt, 3.6f * s, Color(0xFFFFE588).copy(alpha = twinkle * alphaScale))
        } else {
            drawCircle(
                color = Color(0xFFFFF3C4).copy(alpha = twinkle * 0.75f * alphaScale),
                radius = 2.1f * s,
                center = pt
            )
        }
    }
}

/**
 * Draws the warm cozy wooden desk by a window with soft evening light (replaces old library room).
 */
fun DrawScope.drawCozyEveningDeskRoom(w: Float, h: Float, shimmer: Float, idleWave: Float = 0f) {
    val sway = sin(idleWave.toDouble()).toFloat()
    // Warm twilight wall
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF212D47), Color(0xFF394466), Color(0xFF6B534A))
        )
    )

    // Window overlooking soft evening sky
    val winW = w * 0.48f
    val winH = h * 0.44f
    val winLeft = w * 0.26f
    val winTop = h * 0.08f
    val winRight = winLeft + winW
    val winBottom = winTop + winH

    // Evening sky & distant hills inside window panes
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF172542), Color(0xFF344B77), Color(0xFFD68D67)),
            startY = winTop,
            endY = winBottom
        ),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawOval(
        color = Color(0xFF213152),
        topLeft = Offset(winLeft + winW * 0.02f, winBottom - winH * 0.24f),
        size = Size(winW * 0.96f, winH * 0.30f)
    )

    // Warm crescent evening moon & soft stars through window
    drawCircle(
        color = Color(0xFFFFF0B8).copy(alpha = 0.88f),
        radius = minOf(winW, winH) * 0.11f,
        center = Offset(winLeft + winW * 0.72f, winTop + winH * 0.28f)
    )
    drawCircle(
        color = Color(0xFF20325A),
        radius = minOf(winW, winH) * 0.092f,
        center = Offset(winLeft + winW * 0.68f, winTop + winH * 0.25f)
    )
    drawStarDot(Offset(winLeft + winW * 0.26f, winTop + winH * 0.24f), minOf(w, h) * 0.015f, Color(0xFFFFF2C2).copy(alpha = shimmer))
    drawStarDot(Offset(winLeft + winW * 0.38f, winTop + winH * 0.36f), minOf(w, h) * 0.011f, Color.White.copy(alpha = 0.75f * shimmer))

    // Wooden window frame, sill & cross panes
    drawRoundRect(
        color = Color(0xFF5D361E),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 7f)
    )
    drawLine(
        color = Color(0xFF5D361E),
        start = Offset(winLeft + winW * 0.5f, winTop),
        end = Offset(winLeft + winW * 0.5f, winBottom),
        strokeWidth = 4.5f
    )
    drawLine(
        color = Color(0xFF5D361E),
        start = Offset(winLeft, winTop + winH * 0.52f),
        end = Offset(winRight, winTop + winH * 0.52f),
        strokeWidth = 4.5f
    )
    drawRoundRect(
        color = Color(0xFF6B3F24),
        topLeft = Offset(winLeft - w * 0.02f, winBottom - 2f),
        size = Size(winW + w * 0.04f, h * 0.024f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Soft golden evening light beam falling from window across desk
    val lightBeam = Path().apply {
        moveTo(winLeft + 6f, winBottom)
        lineTo(winRight - 6f, winBottom)
        lineTo(w * 0.94f, h * 0.98f)
        lineTo(w * 0.06f, h * 0.98f)
        close()
    }
    drawPath(
        lightBeam,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFD89B).copy(alpha = 0.16f * shimmer),
                Color(0xFFFFE2AE).copy(alpha = 0.07f * shimmer),
                Color.Transparent
            ),
            startY = winBottom,
            endY = h
        )
    )

    // Cozy wooden desk surface in foreground
    val deskTop = h * 0.72f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9D6137), Color(0xFF7B4724), Color(0xFF5B3116)),
            startY = deskTop,
            endY = h
        ),
        topLeft = Offset(0f, deskTop),
        size = Size(w, h - deskTop)
    )
    drawLine(
        color = Color(0xFFD59D6C).copy(alpha = 0.45f),
        start = Offset(0f, deskTop),
        end = Offset(w, deskTop),
        strokeWidth = 3f
    )
    // Subtle wood planks on desk
    drawLine(
        color = Color(0xFF47240F).copy(alpha = 0.28f),
        start = Offset(w * 0.08f, deskTop + (h - deskTop) * 0.45f),
        end = Offset(w * 0.92f, deskTop + (h - deskTop) * 0.45f),
        strokeWidth = 1.6f
    )

    // Cozy corner props on desk edges (stacked notebooks left, glowing candle/lamp right)
    drawRoundRect(Color(0xFF2B5876), Offset(w * 0.05f, deskTop - h * 0.03f), Size(w * 0.14f, h * 0.045f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFB54949), Offset(w * 0.06f, deskTop - h * 0.068f), Size(w * 0.12f, h * 0.040f), CornerRadius(4f, 4f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFE588).copy(alpha = 0.34f * shimmer), Color.Transparent), Offset(w * 0.89f, deskTop - h * 0.08f), w * 0.16f),
        radius = w * 0.16f,
        center = Offset(w * 0.89f, deskTop - h * 0.08f)
    )
    drawRoundRect(Color(0xFFF3E5D0), Offset(w * 0.865f, deskTop - h * 0.07f), Size(w * 0.05f, h * 0.085f), CornerRadius(4f, 4f))
    drawOval(Color(0xFFFFB703).copy(alpha = 0.92f), Offset(w * 0.878f, deskTop - h * 0.11f), Size(w * 0.024f, h * 0.042f))

    // Floating dust motes in the soft evening window light
    drawCircle(Color(0xFFFFF3C4).copy(alpha = 0.55f * shimmer), radius = w * 0.011f, center = Offset(w * (0.30f + sway * 0.015f), h * 0.38f))
    drawCircle(Color(0xFFFFE599).copy(alpha = 0.48f * shimmer), radius = w * 0.009f, center = Offset(w * (0.70f - sway * 0.015f), h * 0.34f))
    drawStarDot(Offset(w * 0.24f, h * (0.56f + sway * 0.01f)), w * 0.016f, Color(0xFFFFD166).copy(alpha = 0.60f * shimmer))
    drawStarDot(Offset(w * 0.76f, h * (0.54f - sway * 0.01f)), w * 0.015f, Color(0xFFFFF3B0).copy(alpha = 0.55f * shimmer))
}

/**
 * Subtle, gentle, non-scary ambient "Fog of Forgetting" mist behind home content.
 * Softly thickens when cards are waiting to be reviewed and clears brightly once reviewed.
 */
@Composable
fun SubtleStudyFogOverlay(
    dueCount: Int,
    modifier: Modifier = Modifier
) {
    val targetIntensity = when {
        dueCount <= 0 -> 0f
        dueCount <= 3 -> 0.32f
        dueCount <= 8 -> 0.58f
        else -> 0.85f
    }
    val fogAlphaScale by animateFloatAsState(
        targetValue = targetIntensity,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "study_fog_intensity"
    )

    if (fogAlphaScale <= 0.01f) return

    val driftTransition = rememberInfiniteTransition(label = "study_fog_drift")
    val drift by driftTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(9500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fog_wave"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseMistColor = Color(0xFFDCE7F3)
        val warmMistColor = Color(0xFFEDF2F7)

        val wisps = listOf(
            // (xRatio, yRatio, rxRatio, ryRatio, phaseOffset)
            Triple(0.18f, 0.14f, 0.44f) to 0.0f,
            Triple(0.84f, 0.22f, 0.48f) to 1.6f,
            Triple(0.25f, 0.54f, 0.42f) to 3.1f,
            Triple(0.78f, 0.68f, 0.46f) to 4.4f,
            Triple(0.50f, 0.90f, 0.62f) to 2.2f
        )

        wisps.forEach { (geom, phaseOff) ->
            val (xr, yr, radiusR) = geom
            val cx = w * xr + sin(drift + phaseOff) * w * 0.045f
            val cy = h * yr + cos(drift * 0.7f + phaseOff) * h * 0.018f
            val r = minOf(w, h) * radiusR
            val a = 0.20f * fogAlphaScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        baseMistColor.copy(alpha = a),
                        warmMistColor.copy(alpha = a * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy)
            )
        }
    }
}

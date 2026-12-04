package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.LibrarianExpression
import com.example.domain.LibrarianProp
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VazirmatnFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom kawaii storybook vector-style illustration for "کتابدار" (the Librarian):
 * a chubby, segmented soft-green bookworm emerging from an open leather-bound book,
 * wearing round golden glasses, a tiny red bow tie, a librarian vest with pocket,
 * a bookmark ribbon hat, and holding either a glowing library lantern or golden feather quill.
 * Completely distinct from all 5 mystery creatures.
 */
@Composable
fun LibrarianBookwormAvatar(
    isCelebrating: Boolean = false,
    expression: LibrarianExpression = if (isCelebrating) LibrarianExpression.CHEERING else LibrarianExpression.IDLE,
    prop: LibrarianProp = LibrarianProp.LANTERN,
    enterFromSide: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeExpression = if (isCelebrating) LibrarianExpression.CHEERING else expression

    // Slide-in bounce when entering a new card/overlay
    val entranceOffset = remember { Animatable(if (enterFromSide) 36f else 0f) }
    val entranceScale = remember { Animatable(if (enterFromSide) 0.85f else 1f) }
    LaunchedEffect(enterFromSide) {
        if (enterFromSide) {
            entranceOffset.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }
    LaunchedEffect(enterFromSide) {
        if (enterFromSide) {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "librarian_alive")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val wigglePhase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggle"
    )
    val fastMotion by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (activeExpression) {
                    LibrarianExpression.JUMPING_JOY, LibrarianExpression.CHEERING -> 420
                    LibrarianExpression.WAVING -> 480
                    else -> 880
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fast_motion"
    )
    val confettiPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti"
    )

    // Natural eye blink & gentle book-page flip timer
    var isBlinking by remember { mutableStateOf(false) }
    var pageFlipFraction by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        var cycle = 0
        while (true) {
            delay(2700L)
            isBlinking = true
            delay(130L)
            isBlinking = false
            cycle++
            if (cycle % 2 == 0) {
                for (step in 1..10) {
                    pageFlipFraction = step / 10f
                    delay(26L)
                }
                pageFlipFraction = 0f
            }
        }
    }

    Canvas(
        modifier = modifier
            .offset(x = entranceOffset.value.dp)
            .scale(entranceScale.value)
    ) {
        val w = size.width
        val h = size.height
        val s = size.minDimension / 120f

        val jumpLift = when (activeExpression) {
            LibrarianExpression.JUMPING_JOY, LibrarianExpression.CHEERING -> -fastMotion * 9f * s
            LibrarianExpression.ENCOURAGING_SAD -> breath * 1.4f * s
            else -> (breath - 0.5f) * 3.8f * s
        }
        val bodyTiltDeg = when (activeExpression) {
            LibrarianExpression.THINKING -> -5f
            LibrarianExpression.POINTING -> -6f
            LibrarianExpression.ENCOURAGING_SAD -> 3.5f
            LibrarianExpression.WAVING -> wigglePhase * 4.5f
            else -> wigglePhase * 2.2f
        }

        // Cozy amber halo backdrop behind the bookworm
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF7DC).copy(alpha = 0.92f),
                    Color(0xFFF6E3B9).copy(alpha = 0.65f),
                    Color(0xFFE7CC9A).copy(alpha = 0f)
                ),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = size.minDimension * 0.49f
            ),
            radius = size.minDimension * 0.49f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        // Old open library book at the base
        drawOpenLibraryBook(w = w, h = h, s = s, pageFlip = pageFlipFraction)

        // Chubby segmented green bookworm emerging upward out of the book
        val seg3 = Offset(w * 0.66f + wigglePhase * 2.2f * s, h * 0.72f + jumpLift * 0.28f)
        val seg2 = Offset(w * 0.57f - wigglePhase * 1.8f * s, h * 0.65f + jumpLift * 0.55f)
        val chest = Offset(w * 0.49f + wigglePhase * 1.0f * s, h * 0.55f + jumpLift * 0.80f)
        val head = Offset(w * 0.49f + wigglePhase * 0.8f * s, h * 0.36f + jumpLift)

        // Soft drop shadow on the book pages
        drawOval(
            color = Color(0xFF422916).copy(alpha = 0.20f),
            topLeft = Offset(w * 0.31f, h * 0.73f),
            size = Size(w * 0.48f, 9f * s)
        )

        // Tail worm segment (chubby rounded green)
        drawBookwormSegment(center = seg3, radius = 14.5f * s, s = s)
        // Middle worm segment
        drawBookwormSegment(center = seg2, radius = 17.5f * s, s = s)

        // Chest segment + tailored Librarian Vest with pocket + red bow tie
        drawBookwormSegment(center = chest, radius = 21.0f * s, s = s)
        drawLibrarianVestAndBowTie(chest = chest, s = s)

        // Expressive arms & held prop (Lantern or Quill)
        drawLibrarianArmsAndProp(
            chest = chest,
            head = head,
            s = s,
            expression = activeExpression,
            prop = prop,
            fastMotion = fastMotion,
            breath = breath
        )

        // Plump round head + bookmark ribbon hat + shiny eyes + golden glasses + cheeks
        rotate(degrees = bodyTiltDeg, pivot = chest) {
            // Bookmark ribbon hat perched cutely on top of the head
            drawBookmarkRibbonHat(head = head, s = s, wave = wigglePhase)

            // Main head sphere with layered kawaii gradient & highlight
            val headR = 23.5f * s
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB4ECCB), Color(0xFF72C69A), Color(0xFF479971)),
                    center = Offset(head.x - 6f * s, head.y - 8f * s),
                    radius = headR * 1.45f
                ),
                radius = headR,
                center = head
            )
            // Soft top gloss highlight
            drawOval(
                color = Color.White.copy(alpha = 0.30f),
                topLeft = Offset(head.x - 12f * s, head.y - 20f * s),
                size = Size(16f * s, 7f * s)
            )
            drawCircle(
                color = Color(0xFF286348),
                radius = headR,
                center = head,
                style = Stroke(width = 1.9f * s)
            )

            // Rosy kawaii cheeks
            drawOval(
                color = Color(0xFFFF8F9B).copy(alpha = 0.65f),
                topLeft = Offset(head.x - 18.5f * s, head.y + 3.2f * s),
                size = Size(7.5f * s, 4.6f * s)
            )
            drawOval(
                color = Color(0xFFFF8F9B).copy(alpha = 0.65f),
                topLeft = Offset(head.x + 11.0f * s, head.y + 3.2f * s),
                size = Size(7.5f * s, 4.6f * s)
            )

            // Big shiny round eyes & round golden glasses
            val leftEye = Offset(head.x - 8.2f * s, head.y - 1.5f * s)
            val rightEye = Offset(head.x + 8.2f * s, head.y - 1.5f * s)
            drawLibrarianEyesAndBrows(
                leftEye = leftEye,
                rightEye = rightEye,
                s = s,
                expression = activeExpression,
                isBlinking = isBlinking
            )
            drawGoldenGlasses(leftEye = leftEye, rightEye = rightEye, s = s)

            // Expressive warm smile
            drawLibrarianMouth(head = head, s = s, expression = activeExpression)
        }

        // Floating expression cues: Lightbulb for THINKING, Confetti for CHEERING/JUMPING_JOY
        if (activeExpression == LibrarianExpression.THINKING) {
            drawThinkingLightbulb(
                center = Offset(head.x + 25f * s, head.y - 26f * s - breath * 3f * s),
                s = s,
                glow = breath
            )
        }
        if (activeExpression == LibrarianExpression.CHEERING || activeExpression == LibrarianExpression.JUMPING_JOY) {
            drawCelebrationConfetti(
                origin = Offset(w * 0.5f, h * 0.42f),
                radius = 48f * s,
                s = s,
                phase = confettiPhase
            )
        }
    }
}

private fun DrawScope.drawOpenLibraryBook(
    w: Float,
    h: Float,
    s: Float,
    pageFlip: Float
) {
    val bookY = h * 0.78f
    // Deep leather spine & cover
    drawRoundRect(
        color = Color(0xFF5D321B),
        topLeft = Offset(w * 0.08f, bookY + 4f * s),
        size = Size(w * 0.84f, 15f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s)
    )
    drawRoundRect(
        color = Color(0xFF8C5332),
        topLeft = Offset(w * 0.09f, bookY + 3f * s),
        size = Size(w * 0.82f, 11f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s)
    )
    // Gold book corner accents
    drawCircle(color = SaffronGold, radius = 2.2f * s, center = Offset(w * 0.11f, bookY + 11f * s))
    drawCircle(color = SaffronGold, radius = 2.2f * s, center = Offset(w * 0.89f, bookY + 11f * s))

    val leftPage = Path().apply {
        moveTo(w * 0.12f, bookY - 5f * s)
        quadraticTo(w * 0.32f, bookY - 15f * s, w * 0.50f, bookY - 4f * s)
        lineTo(w * 0.50f, bookY + 12f * s)
        quadraticTo(w * 0.32f, bookY + 4f * s, w * 0.11f, bookY + 9f * s)
        close()
    }
    val rightPage = Path().apply {
        moveTo(w * 0.88f, bookY - 5f * s)
        quadraticTo(w * 0.68f, bookY - 15f * s, w * 0.50f, bookY - 4f * s)
        lineTo(w * 0.50f, bookY + 12f * s)
        quadraticTo(w * 0.68f, bookY + 4f * s, w * 0.89f, bookY + 9f * s)
        close()
    }
    drawPath(leftPage, color = Color(0xFFFFFCF3))
    drawPath(rightPage, color = Color(0xFFF6ECDA))
    drawPath(leftPage, color = Color(0xFFA78663), style = Stroke(width = 1.4f * s))
    drawPath(rightPage, color = Color(0xFFA78663), style = Stroke(width = 1.4f * s))

    // Animated fluttering turning page
    if (pageFlip > 0.01f && pageFlip < 0.99f) {
        val archX = w * (0.82f - 0.64f * pageFlip)
        val archY = bookY - 6f * s - sin(pageFlip * PI).toFloat() * 14f * s
        val turningPath = Path().apply {
            moveTo(w * 0.50f, bookY - 4f * s)
            quadraticTo((w * 0.50f + archX) / 2f, archY - 6f * s, archX, archY)
            lineTo(archX, archY + 10f * s)
            quadraticTo((w * 0.50f + archX) / 2f, bookY + 4f * s, w * 0.50f, bookY + 11f * s)
            close()
        }
        drawPath(turningPath, color = Color(0xFFFFFEFA).copy(alpha = 0.92f))
        drawPath(turningPath, color = Color(0xFFBFA17F), style = Stroke(width = 1.1f * s))
    }
}

private fun DrawScope.drawBookwormSegment(center: Offset, radius: Float, s: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFA7E4C4), Color(0xFF66BC90), Color(0xFF3E8D66)),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    // Soft pale mint belly highlight
    drawOval(
        color = Color(0xFFE3F9EC).copy(alpha = 0.72f),
        topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 0.1f),
        size = Size(radius * 1.1f, radius * 0.85f)
    )
    drawCircle(
        color = Color(0xFF286348),
        radius = radius,
        center = center,
        style = Stroke(width = 1.7f * s)
    )
}

private fun DrawScope.drawLibrarianVestAndBowTie(chest: Offset, s: Float) {
    // Warm burgundy-plum vest wrapping the plump chest segment
    val vestPath = Path().apply {
        moveTo(chest.x - 17f * s, chest.y - 6f * s)
        quadraticTo(chest.x - 20f * s, chest.y + 8f * s, chest.x - 13f * s, chest.y + 18f * s)
        quadraticTo(chest.x, chest.y + 21f * s, chest.x + 13f * s, chest.y + 18f * s)
        quadraticTo(chest.x + 20f * s, chest.y + 8f * s, chest.x + 17f * s, chest.y - 6f * s)
        lineTo(chest.x + 6f * s, chest.y - 9f * s)
        lineTo(chest.x, chest.y - 1f * s)
        lineTo(chest.x - 6f * s, chest.y - 9f * s)
        close()
    }
    drawPath(
        vestPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9E4453), Color(0xFF6B2735)),
            startY = chest.y - 9f * s,
            endY = chest.y + 20f * s
        )
    )
    drawPath(
        vestPath,
        color = Color(0xFF471620),
        style = Stroke(width = 1.5f * s, join = StrokeJoin.Round)
    )

    // Vest center seam + tiny brass buttons
    drawLine(
        color = Color(0xFF4E1B26),
        start = Offset(chest.x, chest.y - 1f * s),
        end = Offset(chest.x, chest.y + 18f * s),
        strokeWidth = 1.3f * s
    )
    drawCircle(color = SaffronGold, radius = 1.6f * s, center = Offset(chest.x, chest.y + 5f * s))
    drawCircle(color = SaffronGold, radius = 1.6f * s, center = Offset(chest.x, chest.y + 12f * s))

    // Stitched vest pocket on side with tiny cream library card peeking out
    val pocketX = chest.x + 5.5f * s
    val pocketY = chest.y + 5f * s
    drawRoundRect(
        color = Color(0xFFFFF8E8),
        topLeft = Offset(pocketX + 1.2f * s, pocketY - 2.8f * s),
        size = Size(6.5f * s, 5f * s),
        cornerRadius = CornerRadius(1.2f * s, 1.2f * s)
    )
    drawRoundRect(
        color = Color(0xFF7A2D3B),
        topLeft = Offset(pocketX, pocketY),
        size = Size(8.8f * s, 7.2f * s),
        cornerRadius = CornerRadius(2f * s, 2f * s)
    )
    drawRoundRect(
        color = Color(0xFFD69F4E),
        topLeft = Offset(pocketX, pocketY),
        size = Size(8.8f * s, 7.2f * s),
        cornerRadius = CornerRadius(2f * s, 2f * s),
        style = Stroke(width = 1.0f * s)
    )

    // Tiny red bow tie at collar
    val bowCenter = Offset(chest.x, chest.y - 9.5f * s)
    val leftWing = Path().apply {
        moveTo(bowCenter.x, bowCenter.y)
        lineTo(bowCenter.x - 8.5f * s, bowCenter.y - 4.8f * s)
        quadraticTo(bowCenter.x - 10.5f * s, bowCenter.y, bowCenter.x - 8.5f * s, bowCenter.y + 4.8f * s)
        close()
    }
    val rightWing = Path().apply {
        moveTo(bowCenter.x, bowCenter.y)
        lineTo(bowCenter.x + 8.5f * s, bowCenter.y - 4.8f * s)
        quadraticTo(bowCenter.x + 10.5f * s, bowCenter.y, bowCenter.x + 8.5f * s, bowCenter.y + 4.8f * s)
        close()
    }
    drawPath(leftWing, color = Color(0xFFE53E4D))
    drawPath(rightWing, color = Color(0xFFE53E4D))
    drawPath(leftWing, color = Color(0xFF8C1C28), style = Stroke(width = 1.1f * s, join = StrokeJoin.Round))
    drawPath(rightWing, color = Color(0xFF8C1C28), style = Stroke(width = 1.1f * s, join = StrokeJoin.Round))
    drawCircle(color = SaffronGold, radius = 2.6f * s, center = bowCenter)
    drawCircle(color = Color(0xFF8C1C28), radius = 2.6f * s, center = bowCenter, style = Stroke(width = 1.0f * s))
}

private fun DrawScope.drawBookmarkRibbonHat(head: Offset, s: Float, wave: Float) {
    val capBase = Offset(head.x - 4f * s, head.y - 21f * s)
    // Cute tilted crimson bookmark folded like a scholarly beret/hat with gold trim
    val hatBody = Path().apply {
        moveTo(capBase.x - 12f * s, capBase.y + 2f * s)
        quadraticTo(capBase.x - 2f * s, capBase.y - 12f * s, capBase.x + 13f * s, capBase.y - 3f * s)
        quadraticTo(capBase.x + 4f * s, capBase.y + 4f * s, capBase.x - 12f * s, capBase.y + 2f * s)
        close()
    }
    drawPath(
        hatBody,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE04856), Color(0xFFA62936)),
            start = Offset(capBase.x - 12f * s, capBase.y - 10f * s),
            end = Offset(capBase.x + 12f * s, capBase.y + 4f * s)
        )
    )
    drawPath(hatBody, color = SaffronGold, style = Stroke(width = 1.5f * s, join = StrokeJoin.Round))

    // Swallowtail bookmark ribbon trailing off the side of the hat
    val tailTipX = capBase.x - 19f * s + wave * 1.4f * s
    val tailTipY = capBase.y + 9f * s + wave * 0.8f * s
    val tailPath = Path().apply {
        moveTo(capBase.x - 10f * s, capBase.y)
        lineTo(tailTipX, tailTipY)
        lineTo(tailTipX + 4.5f * s, tailTipY - 1.5f * s)
        lineTo(tailTipX + 5.5f * s, tailTipY + 4.5f * s)
        lineTo(capBase.x - 6f * s, capBase.y + 3f * s)
        close()
    }
    drawPath(tailPath, color = Color(0xFFC23240))
    drawPath(tailPath, color = SaffronGold, style = Stroke(width = 1.1f * s, join = StrokeJoin.Round))
    drawCircle(color = SaffronGold, radius = 2.4f * s, center = Offset(capBase.x + 1f * s, capBase.y - 4f * s))
}

private fun DrawScope.drawLibrarianEyesAndBrows(
    leftEye: Offset,
    rightEye: Offset,
    s: Float,
    expression: LibrarianExpression,
    isBlinking: Boolean
) {
    when {
        isBlinking -> {
            drawLine(
                color = Color(0xFF1A2933),
                start = Offset(leftEye.x - 4.2f * s, leftEye.y),
                end = Offset(leftEye.x + 4.2f * s, leftEye.y),
                strokeWidth = 2.1f * s,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF1A2933),
                start = Offset(rightEye.x - 4.2f * s, rightEye.y),
                end = Offset(rightEye.x + 4.2f * s, rightEye.y),
                strokeWidth = 2.1f * s,
                cap = StrokeCap.Round
            )
        }
        expression == LibrarianExpression.JUMPING_JOY || expression == LibrarianExpression.CHEERING -> {
            // Happy crescent ^ ^ eyes
            val leftArc = Path().apply {
                moveTo(leftEye.x - 4.2f * s, leftEye.y + 1.5f * s)
                quadraticTo(leftEye.x, leftEye.y - 4.5f * s, leftEye.x + 4.2f * s, leftEye.y + 1.5f * s)
            }
            val rightArc = Path().apply {
                moveTo(rightEye.x - 4.2f * s, rightEye.y + 1.5f * s)
                quadraticTo(rightEye.x, rightEye.y - 4.5f * s, rightEye.x + 4.2f * s, rightEye.y + 1.5f * s)
            }
            drawPath(leftArc, color = Color(0xFF1A2933), style = Stroke(width = 2.4f * s, cap = StrokeCap.Round))
            drawPath(rightArc, color = Color(0xFF1A2933), style = Stroke(width = 2.4f * s, cap = StrokeCap.Round))
        }
        else -> {
            // Big shiny round kawaii eyes with crisp dual white highlights
            val lookShiftX = if (expression == LibrarianExpression.THINKING) 1.2f * s else 0f
            val lookShiftY = if (expression == LibrarianExpression.THINKING) -1.0f * s else 0f
            listOf(leftEye, rightEye).forEach { eye ->
                drawCircle(color = Color(0xFF18242E), radius = 4.0f * s, center = Offset(eye.x + lookShiftX, eye.y + lookShiftY))
                drawCircle(
                    color = Color.White,
                    radius = 1.55f * s,
                    center = Offset(eye.x + lookShiftX - 1.3f * s, eye.y + lookShiftY - 1.4f * s)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = 0.75f * s,
                    center = Offset(eye.x + lookShiftX + 1.4f * s, eye.y + lookShiftY + 1.3f * s)
                )
            }
        }
    }

    // Eyebrows per expression
    when (expression) {
        LibrarianExpression.THINKING -> {
            drawLine(
                color = Color(0xFF285943),
                start = Offset(leftEye.x - 4f * s, leftEye.y - 9.2f * s),
                end = Offset(leftEye.x + 3.5f * s, leftEye.y - 10.8f * s),
                strokeWidth = 1.8f * s,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF285943),
                start = Offset(rightEye.x - 3.5f * s, rightEye.y - 8.2f * s),
                end = Offset(rightEye.x + 4f * s, rightEye.y - 8.5f * s),
                strokeWidth = 1.8f * s,
                cap = StrokeCap.Round
            )
        }
        LibrarianExpression.ENCOURAGING_SAD -> {
            drawLine(
                color = Color(0xFF285943),
                start = Offset(leftEye.x - 4f * s, leftEye.y - 8.2f * s),
                end = Offset(leftEye.x + 3.5f * s, leftEye.y - 10.2f * s),
                strokeWidth = 1.8f * s,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF285943),
                start = Offset(rightEye.x - 3.5f * s, rightEye.y - 10.2f * s),
                end = Offset(rightEye.x + 4f * s, rightEye.y - 8.2f * s),
                strokeWidth = 1.8f * s,
                cap = StrokeCap.Round
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawGoldenGlasses(leftEye: Offset, rightEye: Offset, s: Float) {
    val lensRadius = 7.4f * s
    // Translucent lens + diagonal specular sheen
    listOf(leftEye, rightEye).forEach { center ->
        drawCircle(color = Color.White.copy(alpha = 0.22f), radius = lensRadius, center = center)
        drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(center.x - 4f * s, center.y - 3.5f * s),
            end = Offset(center.x - 1.5f * s, center.y - 5.2f * s),
            strokeWidth = 1.5f * s,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFD99B26),
            radius = lensRadius,
            center = center,
            style = Stroke(width = 2.2f * s)
        )
    }
    // Bridge & subtle temple arms
    drawLine(
        color = Color(0xFFD99B26),
        start = Offset(leftEye.x + lensRadius, leftEye.y - 0.5f * s),
        end = Offset(rightEye.x - lensRadius, rightEye.y - 0.5f * s),
        strokeWidth = 2.1f * s,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFD99B26),
        start = Offset(leftEye.x - lensRadius, leftEye.y - 0.5f * s),
        end = Offset(leftEye.x - lensRadius - 4.8f * s, leftEye.y - 2.2f * s),
        strokeWidth = 1.7f * s,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFD99B26),
        start = Offset(rightEye.x + lensRadius, rightEye.y - 0.5f * s),
        end = Offset(rightEye.x + lensRadius + 4.8f * s, rightEye.y - 2.2f * s),
        strokeWidth = 1.7f * s,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawLibrarianMouth(head: Offset, s: Float, expression: LibrarianExpression) {
    when (expression) {
        LibrarianExpression.WAVING,
        LibrarianExpression.JUMPING_JOY,
        LibrarianExpression.CHEERING -> {
            val openMouth = Path().apply {
                moveTo(head.x - 6.2f * s, head.y + 7.2f * s)
                quadraticTo(head.x, head.y + 15.5f * s, head.x + 6.2f * s, head.y + 7.2f * s)
                close()
            }
            drawPath(openMouth, color = Color(0xFFB23A48))
            drawPath(openMouth, color = Color(0xFF244536), style = Stroke(width = 1.6f * s, join = StrokeJoin.Round))
        }
        LibrarianExpression.THINKING -> {
            drawCircle(
                color = Color(0xFF244536),
                radius = 2.4f * s,
                center = Offset(head.x + 1.5f * s, head.y + 10f * s),
                style = Stroke(width = 1.7f * s)
            )
        }
        LibrarianExpression.ENCOURAGING_SAD -> {
            val gentleSmile = Path().apply {
                moveTo(head.x - 4.6f * s, head.y + 9.2f * s)
                quadraticTo(head.x, head.y + 11.4f * s, head.x + 4.6f * s, head.y + 9.2f * s)
            }
            drawPath(gentleSmile, color = Color(0xFF244536), style = Stroke(width = 1.9f * s, cap = StrokeCap.Round))
        }
        else -> {
            val smile = Path().apply {
                moveTo(head.x - 5.5f * s, head.y + 7.8f * s)
                quadraticTo(head.x, head.y + 13.0f * s, head.x + 5.5f * s, head.y + 7.8f * s)
            }
            drawPath(smile, color = Color(0xFF244536), style = Stroke(width = 2.0f * s, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawLibrarianArmsAndProp(
    chest: Offset,
    head: Offset,
    s: Float,
    expression: LibrarianExpression,
    prop: LibrarianProp,
    fastMotion: Float,
    breath: Float
) {
    // Left arm (gesture arm: waving / pointing / chin-thinking / cheering)
    val leftHandTarget = when (expression) {
        LibrarianExpression.WAVING ->
            Offset(chest.x - 28f * s, chest.y - 18f * s + (fastMotion - 0.5f) * 11f * s)
        LibrarianExpression.POINTING ->
            Offset(chest.x - 34f * s, chest.y - 10f * s - fastMotion * 4f * s)
        LibrarianExpression.THINKING ->
            Offset(head.x - 10f * s, head.y + 13f * s)
        LibrarianExpression.JUMPING_JOY, LibrarianExpression.CHEERING ->
            Offset(chest.x - 27f * s, chest.y - 20f * s - fastMotion * 5f * s)
        else ->
            Offset(chest.x - 24f * s, chest.y + 3f * s + breath * 2.5f * s)
    }
    val leftShoulder = Offset(chest.x - 16f * s, chest.y - 2f * s)
    drawLine(
        color = Color(0xFF286348),
        start = leftShoulder,
        end = leftHandTarget,
        strokeWidth = 7.4f * s,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF72C69A),
        start = leftShoulder,
        end = leftHandTarget,
        strokeWidth = 4.6f * s,
        cap = StrokeCap.Round
    )
    drawCircle(color = Color(0xFF7AD0A3), radius = 4.2f * s, center = leftHandTarget)

    // Right arm holding Prop (Lantern or Golden Quill)
    val rightShoulder = Offset(chest.x + 16f * s, chest.y - 1f * s)
    val rightHandTarget = when (expression) {
        LibrarianExpression.JUMPING_JOY, LibrarianExpression.CHEERING ->
            Offset(chest.x + 28f * s, chest.y - 16f * s - fastMotion * 5f * s)
        LibrarianExpression.POINTING ->
            Offset(chest.x + 26f * s, chest.y + 1f * s)
        else ->
            Offset(chest.x + 26f * s, chest.y - 2f * s + breath * 2.5f * s)
    }
    drawLine(
        color = Color(0xFF286348),
        start = rightShoulder,
        end = rightHandTarget,
        strokeWidth = 7.4f * s,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF72C69A),
        start = rightShoulder,
        end = rightHandTarget,
        strokeWidth = 4.6f * s,
        cap = StrokeCap.Round
    )
    drawCircle(color = Color(0xFF7AD0A3), radius = 4.2f * s, center = rightHandTarget)

    when (prop) {
        LibrarianProp.LANTERN -> drawMiniLantern(hand = rightHandTarget, s = s, glow = breath)
        LibrarianProp.QUILL -> drawGoldenFeatherQuill(hand = rightHandTarget, s = s)
    }
}

private fun DrawScope.drawMiniLantern(hand: Offset, s: Float, glow: Float) {
    val bodyTop = Offset(hand.x + 2f * s, hand.y + 4f * s)
    // Lantern ring handle
    drawCircle(
        color = SaffronGold,
        radius = 2.6f * s,
        center = Offset(bodyTop.x, bodyTop.y - 2.2f * s),
        style = Stroke(width = 1.4f * s)
    )
    // Warm glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SaffronGold.copy(alpha = 0.45f + glow * 0.25f), Color.Transparent),
            center = Offset(bodyTop.x, bodyTop.y + 7f * s),
            radius = 18f * s
        ),
        radius = 18f * s,
        center = Offset(bodyTop.x, bodyTop.y + 7f * s)
    )
    // Brass cap
    drawRoundRect(
        color = Color(0xFF8C5A1E),
        topLeft = Offset(bodyTop.x - 5.5f * s, bodyTop.y),
        size = Size(11f * s, 3f * s),
        cornerRadius = CornerRadius(1.5f * s, 1.5f * s)
    )
    // Glass + flame
    drawRoundRect(
        color = Color(0xFFFFE599),
        topLeft = Offset(bodyTop.x - 4.5f * s, bodyTop.y + 3f * s),
        size = Size(9f * s, 10f * s),
        cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
    )
    drawCircle(
        color = Color(0xFFFF9800),
        radius = 2.3f * s,
        center = Offset(bodyTop.x, bodyTop.y + 8.5f * s)
    )
    drawRoundRect(
        color = Color(0xFF8C5A1E),
        topLeft = Offset(bodyTop.x - 5.5f * s, bodyTop.y + 13f * s),
        size = Size(11f * s, 3f * s),
        cornerRadius = CornerRadius(1.5f * s, 1.5f * s)
    )
}

private fun DrawScope.drawGoldenFeatherQuill(hand: Offset, s: Float) {
    val featherPath = Path().apply {
        moveTo(hand.x - 2f * s, hand.y + 4f * s)
        lineTo(hand.x + 14f * s, hand.y - 18f * s)
        quadraticTo(hand.x + 21f * s, hand.y - 12f * s, hand.x + 12f * s, hand.y - 2f * s)
        close()
    }
    drawPath(
        featherPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFE082), SaffronGold),
            start = Offset(hand.x, hand.y),
            end = Offset(hand.x + 16f * s, hand.y - 18f * s)
        )
    )
    drawLine(
        color = Color(0xFF7B4E12),
        start = Offset(hand.x - 3f * s, hand.y + 6f * s),
        end = Offset(hand.x + 14f * s, hand.y - 18f * s),
        strokeWidth = 1.5f * s,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawThinkingLightbulb(center: Offset, s: Float, glow: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SaffronGold.copy(alpha = 0.55f + glow * 0.2f), Color.Transparent),
            center = center,
            radius = 15f * s
        ),
        radius = 15f * s,
        center = center
    )
    drawCircle(color = Color(0xFFFFEE88), radius = 6.5f * s, center = center)
    drawCircle(color = SaffronGold, radius = 6.5f * s, center = center, style = Stroke(width = 1.4f * s))
    drawRoundRect(
        color = Color(0xFF7B6A58),
        topLeft = Offset(center.x - 2.6f * s, center.y + 5.8f * s),
        size = Size(5.2f * s, 3.6f * s),
        cornerRadius = CornerRadius(1.2f * s, 1.2f * s)
    )
    // Light rays
    listOf(-135f, -90f, -45f).forEach { deg ->
        val rad = deg * (PI / 180.0)
        drawLine(
            color = SaffronGold,
            start = Offset(center.x + (cos(rad) * 9.0 * s).toFloat(), center.y + (sin(rad) * 9.0 * s).toFloat()),
            end = Offset(center.x + (cos(rad) * 12.8 * s).toFloat(), center.y + (sin(rad) * 12.8 * s).toFloat()),
            strokeWidth = 1.5f * s,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCelebrationConfetti(
    origin: Offset,
    radius: Float,
    s: Float,
    phase: Float
) {
    val palette = listOf(
        SaffronGold,
        Color(0xFFEF476F),
        Color(0xFF06D6A0),
        Color(0xFF4CC9F0),
        Color(0xFFFFD166)
    )
    for (idx in 0 until 8) {
        val angle = idx * (2.0 * PI / 8.0) + phase * 1.4
        val dist = radius * (0.62f + 0.35f * sin((phase * 2.0 * PI + idx).toFloat()))
        val px = origin.x + (cos(angle) * dist).toFloat()
        val py = origin.y + (sin(angle) * dist * 0.85f).toFloat()
        drawRoundRect(
            color = palette[idx % palette.size],
            topLeft = Offset(px, py),
            size = Size(4.2f * s, 2.4f * s),
            cornerRadius = CornerRadius(1f * s, 1f * s)
        )
    }
}

enum class SpeechTailSide {
    START,        // Horizontal tail pointing toward Start (right side in RTL)
    BOTTOM_START, // Tail pointing down toward bottom-right Librarian
    TOP_START,
    NONE
}

/**
 * Clash-of-Clans-inspired speech bubble with triangular tail, gentle typewriter reveal,
 * soft blip audio callbacks, tap-to-complete / tap-to-continue, and small bouncing arrow.
 */
@Composable
fun TypewriterSpeechBubble(
    fullText: String,
    speakerLabel: String = "کتابدار ✨",
    tailSide: SpeechTailSide = SpeechTailSide.START,
    showContinueArrow: Boolean = false,
    continueLabel: String = "بزن ادامه بدیم",
    textSize: TextUnit = 16.sp,
    maxContentHeight: Dp = 200.dp,
    onTypeBlip: (Int) -> Unit = {},
    onContinueTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var revealedChars by remember(fullText) { mutableIntStateOf(0) }
    var forceComplete by remember(fullText) { mutableStateOf(false) }

    LaunchedEffect(fullText, forceComplete) {
        if (forceComplete) {
            revealedChars = fullText.length
            return@LaunchedEffect
        }
        revealedChars = 0
        var blipCount = 0
        while (revealedChars < fullText.length) {
            delay(24L)
            revealedChars++
            val ch = fullText.getOrNull(revealedChars - 1)
            if (ch != null && !ch.isWhitespace() && revealedChars % 3 == 1) {
                onTypeBlip(blipCount++)
            }
        }
    }

    val isTypingDone = revealedChars >= fullText.length
    val visibleText = if (isTypingDone) fullText else fullText.substring(0, revealedChars.coerceIn(0, fullText.length))

    val bounceTransition = rememberInfiniteTransition(label = "continue_arrow_bounce")
    val arrowBounce by bounceTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_bounce"
    )

    val tailSpaceStart = if (tailSide == SpeechTailSide.START) 12.dp else 0.dp
    val tailSpaceBottom = if (tailSide == SpeechTailSide.BOTTOM_START) 12.dp else 0.dp
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clickable(
                interactionSource = noRipple,
                indication = null
            ) {
                if (!isTypingDone) {
                    forceComplete = true
                } else {
                    onContinueTap?.invoke()
                }
            }
    ) {
        // Custom vector-drawn Cream Parchment speech bubble + tail pointing at the guide
        Canvas(modifier = Modifier.matchParentSize()) {
            val corner = 20.dp.toPx()
            val tailStartPx = if (tailSide == SpeechTailSide.START) 12.dp.toPx() else 0f
            val tailBottomPx = if (tailSide == SpeechTailSide.BOTTOM_START) 12.dp.toPx() else 0f

            // In RTL layout direction, Start = right side (size.width)
            val rectLeft = 0f
            val rectTop = 0f
            val rectRight = size.width - tailStartPx
            val rectBottom = size.height - tailBottomPx

            val bubblePath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = Rect(rectLeft, rectTop, rectRight, rectBottom),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                )
            }

            if (tailSide == SpeechTailSide.START) {
                val midY = (rectBottom * 0.56f).coerceIn(28f, rectBottom - 20f)
                val tail = Path().apply {
                    moveTo(rectRight - 2f, midY - 10.dp.toPx())
                    lineTo(size.width, midY)
                    lineTo(rectRight - 2f, midY + 10.dp.toPx())
                    close()
                }
                bubblePath.addPath(tail)
            } else if (tailSide == SpeechTailSide.BOTTOM_START) {
                val tailX = (rectRight - 36.dp.toPx()).coerceAtLeast(32f)
                val tail = Path().apply {
                    moveTo(tailX - 10.dp.toPx(), rectBottom - 2f)
                    lineTo(tailX + 4.dp.toPx(), size.height)
                    lineTo(tailX + 12.dp.toPx(), rectBottom - 2f)
                    close()
                }
                bubblePath.addPath(tail)
            }

            drawPath(path = bubblePath, color = Color(0xFFFFFDF7))
            drawPath(
                path = bubblePath,
                color = SaffronGold,
                style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
            )
        }

        Column(
            modifier = Modifier
                .padding(
                    start = 14.dp,
                    end = 14.dp + tailSpaceStart,
                    top = 11.dp,
                    bottom = 11.dp + tailSpaceBottom
                )
                .heightIn(max = maxContentHeight)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SaffronGold.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = speakerLabel,
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7A4B00),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }

                if (!isTypingDone) {
                    Text(
                        text = "برای نمایش کامل بزن...",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 11.sp,
                        color = Color(0xFF6B7785)
                    )
                }
            }

            Text(
                text = visibleText,
                fontFamily = VazirmatnFontFamily,
                fontSize = textSize,
                lineHeight = (textSize.value + 10f).sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A232E),
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("librarian_speech_text")
            )

            AnimatedVisibility(
                visible = isTypingDone && showContinueArrow,
                enter = fadeIn(tween(180))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SaffronGold.copy(alpha = 0.22f),
                        modifier = Modifier
                            .offset(x = arrowBounce.dp)
                            .testTag("tutorial_continue_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = continueLabel,
                                fontFamily = VazirmatnFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B4100)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "ادامه",
                                tint = Color(0xFF6B4100),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

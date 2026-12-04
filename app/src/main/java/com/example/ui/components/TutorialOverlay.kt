package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CreatureSpecies
import com.example.domain.IntroVisualBeat
import com.example.domain.LibrarianExpression
import com.example.domain.LibrarianProp
import com.example.domain.ScreenHintId
import com.example.domain.TutorialCatalog
import com.example.domain.TutorialHighlightTarget
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VazirmatnFontFamily
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

class TutorialBoundsRegistry {
    private val boundsMap = mutableStateMapOf<TutorialHighlightTarget, Rect>()

    fun update(target: TutorialHighlightTarget, rect: Rect) {
        if (rect.width > 0f && rect.height > 0f) {
            boundsMap[target] = rect
        }
    }

    fun remove(target: TutorialHighlightTarget) {
        boundsMap.remove(target)
    }

    fun get(target: TutorialHighlightTarget): Rect? = boundsMap[target]
}

fun Modifier.tutorialTarget(
    registry: TutorialBoundsRegistry?,
    target: TutorialHighlightTarget
): Modifier = composed {
    if (registry == null) return@composed this
    DisposableEffect(registry, target) {
        onDispose { registry.remove(target) }
    }
    this.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            val pos = coords.positionInRoot()
            val w = coords.size.width.toFloat()
            val h = coords.size.height.toFloat()
            registry.update(target, Rect(pos.x, pos.y, pos.x + w, pos.y + h))
        }
    }
}

/**
 * Intro scene: cozy evening wooden desk with the handcrafted G5 box, animated memory light & fog
 * across the 6 intro story beats, narrated by the tutorial helper.
 */
@Composable
fun ShortStoryIntroScreen(
    onOpenBox: () -> Unit,
    onRequestSkip: () -> Unit = {},
    onTypeBlip: (Int) -> Unit = {},
    onStepBeatSound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var beatIndex by remember { mutableIntStateOf(0) }
    val beats = TutorialCatalog.INTRO_BEATS
    val currentBeat = beats[beatIndex.coerceIn(0, beats.lastIndex)]
    val isFinalBeat = beatIndex >= beats.lastIndex
    val visualBeat = currentBeat.visualBeat

    val transition = rememberInfiniteTransition(label = "intro_desk_scene")
    val warmGlow by transition.animateFloat(
        initialValue = 0.60f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "warm_glow"
    )
    val fogDrift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "intro_fog_drift"
    )

    val boxLidOpen = when (visualBeat) {
        IntroVisualBeat.MIND_LIGHT -> 0.06f
        IntroVisualBeat.FOG_SETTLING -> 0.04f
        IntroVisualBeat.BOX_CLEARS_FOG -> 0.42f
        IntroVisualBeat.FIVE_MYSTERY_EGGS -> 0.88f
        IntroVisualBeat.COMPANION_HELPER -> 0.88f
        IntroVisualBeat.STAYS_IN_MIND -> 0.72f
    }

    val boxGlowIntensity = when (visualBeat) {
        IntroVisualBeat.MIND_LIGHT -> 0.5f
        IntroVisualBeat.FOG_SETTLING -> 0.2f
        IntroVisualBeat.BOX_CLEARS_FOG -> 1.25f
        IntroVisualBeat.FIVE_MYSTERY_EGGS -> 1.15f
        IntroVisualBeat.COMPANION_HELPER -> 1.25f
        IntroVisualBeat.STAYS_IN_MIND -> 1.35f
    }

    val fogStrength by animateFloatAsState(
        targetValue = when (visualBeat) {
            IntroVisualBeat.FOG_SETTLING -> 0.92f
            IntroVisualBeat.BOX_CLEARS_FOG -> 0.34f
            else -> 0f
        },
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "intro_fog_strength"
    )

    val lightStrength by animateFloatAsState(
        targetValue = when (visualBeat) {
            IntroVisualBeat.MIND_LIGHT -> 1.0f
            IntroVisualBeat.FOG_SETTLING -> 0.32f
            IntroVisualBeat.BOX_CLEARS_FOG -> 1.0f
            IntroVisualBeat.FIVE_MYSTERY_EGGS -> 0.75f
            IntroVisualBeat.COMPANION_HELPER -> 0.95f
            IntroVisualBeat.STAYS_IN_MIND -> 1.15f
        },
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "intro_light_strength"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1F2840))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("intro_story_screen")
    ) {
        val isCompactHeight = maxHeight < 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar with step badge and Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1F2A38).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "آشنایی با جعبه‌ی جی ۵ • ${(beatIndex + 1).toPersianDigits()} از ${beats.size.toPersianDigits()}",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFE5B4),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    onClick = onRequestSkip,
                    shape = CircleShape,
                    color = Color(0xFF1F2A38).copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("tutorial_skip_button")
                ) {
                    Text(
                        text = "رد کردن",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Upper Scene: Cozy wooden desk by evening window + handcrafted wooden G5 box + beat visual
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Cozy desk & evening window background
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCozyEveningDeskRoom(
                        w = size.width,
                        h = size.height,
                        shimmer = warmGlow
                    )
                }

                // Handcrafted G5 Wooden Box centered on desk
                HandcraftedG5WoodenBox(
                    lidOpenFraction = boxLidOpen,
                    enableIdleAnimation = true,
                    velvetTheme = BoxVelvetTheme.BURGUNDY,
                    glowIntensity = boxGlowIntensity,
                    showFrontG5Plate = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (isCompactHeight) 6.dp else 14.dp)
                        .size(
                            width = if (isCompactHeight) 244.dp else 284.dp,
                            height = if (isCompactHeight) 186.dp else 224.dp
                        )
                ) {
                    if (visualBeat == IntroVisualBeat.FIVE_MYSTERY_EGGS ||
                        visualBeat == IntroVisualBeat.COMPANION_HELPER ||
                        visualBeat == IntroVisualBeat.STAYS_IN_MIND
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .align(Alignment.BottomCenter)
                                .padding(bottom = if (isCompactHeight) 56.dp else 68.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            CreatureSpecies.entries.forEachIndexed { idx, sp ->
                                val highlightCompanion =
                                    visualBeat == IntroVisualBeat.COMPANION_HELPER && idx == 0
                                Box(
                                    modifier = Modifier
                                        .size(
                                            when {
                                                highlightCompanion -> if (isCompactHeight) 44.dp else 50.dp
                                                isCompactHeight -> 34.dp
                                                else -> 40.dp
                                            }
                                        )
                                        .offset(y = if (highlightCompanion) (-8).dp else 0.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    MysteryEggCanvas(
                                        species = sp,
                                        wobblePhaseOffset = idx * 0.9f,
                                        isPickedUp = highlightCompanion,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                // Memory light orb & soft forgetting-fog layer driven by current visualBeat
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Little memory light floating softly in mind/above box
                    if (lightStrength > 0.05f) {
                        val orbCenter = Offset(
                            x = w * 0.5f,
                            y = when (visualBeat) {
                                IntroVisualBeat.STAYS_IN_MIND -> h * 0.26f
                                else -> h * 0.28f
                            } + sin(fogDrift) * 5f
                        )
                        val orbRadius = w * (0.14f + 0.04f * lightStrength)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFF8CC).copy(alpha = 0.85f * lightStrength),
                                    SaffronGold.copy(alpha = 0.42f * lightStrength),
                                    Color.Transparent
                                ),
                                center = orbCenter,
                                radius = orbRadius * 1.9f
                            ),
                            radius = orbRadius * 1.9f,
                            center = orbCenter
                        )
                        drawCircle(
                            color = Color(0xFFFFF8D6).copy(alpha = (0.9f * lightStrength).coerceIn(0f, 1f)),
                            radius = orbRadius * 0.34f,
                            center = orbCenter
                        )
                        if (visualBeat == IntroVisualBeat.MIND_LIGHT ||
                            visualBeat == IntroVisualBeat.BOX_CLEARS_FOG ||
                            visualBeat == IntroVisualBeat.STAYS_IN_MIND
                        ) {
                            drawStarDot(
                                center = Offset(orbCenter.x - w * 0.14f, orbCenter.y + h * 0.03f),
                                r = 6f,
                                color = Color(0xFFFFE588).copy(alpha = 0.85f * warmGlow)
                            )
                            drawStarDot(
                                center = Offset(orbCenter.x + w * 0.15f, orbCenter.y - h * 0.04f),
                                r = 5.5f,
                                color = Color(0xFFFFE588).copy(alpha = 0.85f * warmGlow)
                            )
                        }
                    }

                    // Gentle mist / fog of forgetting settling or retreating
                    if (fogStrength > 0.02f) {
                        val spread = if (visualBeat == IntroVisualBeat.BOX_CLEARS_FOG) 0.26f else 0.04f
                        val mistColor = Color(0xFFDCE7F3)
                        val puffs = listOf(
                            Triple(0.24f - spread, 0.25f, 0.28f),
                            Triple(0.76f + spread, 0.28f, 0.30f),
                            Triple(0.50f, if (visualBeat == IntroVisualBeat.FOG_SETTLING) 0.32f else 0.14f, 0.34f),
                            Triple(0.32f - spread, 0.46f, 0.26f),
                            Triple(0.68f + spread, 0.46f, 0.26f)
                        )
                        puffs.forEachIndexed { idx, (fx, fy, fr) ->
                            val cx = w * fx + sin(fogDrift + idx) * w * 0.03f
                            val cy = h * fy + cos(fogDrift * 0.8f + idx) * h * 0.015f
                            val r = minOf(w, h) * fr
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        mistColor.copy(alpha = 0.56f * fogStrength),
                                        mistColor.copy(alpha = 0.22f * fogStrength),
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

                // Mystery question marks pill over the 5 mystery eggs
                androidx.compose.animation.AnimatedVisibility(
                    visible = visualBeat == IntroVisualBeat.FIVE_MYSTERY_EGGS,
                    enter = fadeIn() + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1F2A38).copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, SaffronGold)
                    ) {
                        Text(
                            text = "؟  ؟  ؟  ؟  ؟",
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SaffronGold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // Final badge: "چیزی که یاد می‌گیری تو ذهنت می‌مونه 🌟" visual reinforcement
                androidx.compose.animation.AnimatedVisibility(
                    visible = visualBeat == IntroVisualBeat.STAYS_IN_MIND,
                    enter = fadeIn() + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    AnimatedContent(targetState = visualBeat, label = "intro_badge_anim", transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    }) { _ ->
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1F2A38).copy(alpha = 0.88f),
                            border = BorderStroke(1.4.dp, SaffronGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MemoryStarIcon(modifier = Modifier.size(18.dp))
                                Text(
                                    text = "نور یادگیری روشن موند ✨",
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFE5B4)
                                )
                            }
                        }
                    }
                }
            }

            // Lower Area (never overlaps upper box scene): Friendly Helper + Speech Bubble + Tail
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LibrarianBookwormAvatar(
                        expression = currentBeat.expression,
                        prop = LibrarianProp.LANTERN,
                        enterFromSide = beatIndex == 0,
                        modifier = Modifier.size(if (isCompactHeight) 92.dp else 112.dp)
                    )

                    TypewriterSpeechBubble(
                        fullText = currentBeat.textPersian,
                        tailSide = SpeechTailSide.START,
                        showContinueArrow = true,
                        continueLabel = if (isFinalBeat) "باز کردن جعبه ✨" else "بزن ادامه بدیم",
                        textSize = if (isCompactHeight) 16.sp else 16.5.sp,
                        maxContentHeight = if (isCompactHeight) 150.dp else 185.dp,
                        onTypeBlip = onTypeBlip,
                        onContinueTap = {
                            if (!isFinalBeat) {
                                beatIndex++
                                onStepBeatSound()
                            } else {
                                onOpenBox()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("intro_speech_bubble")
                    )
                }

                if (isFinalBeat) {
                    Button(
                        onClick = onOpenBox,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = Color(0xFF1A1204)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("intro_story_continue_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "باز کردن جعبه و دیدن تخم‌ها ✨",
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Spotlight overlay for interactive tutorial steps 1 & 3–11:
 * - Soft darkens ONLY the non-highlighted areas; highlighted element & text stay 100% bright
 * - Places Librarian + Speech Bubble + Tail in the opposite non-overlapping region
 * - Points a big bouncing arrow directly at the highlighted target
 * - Small-screen safe via computed free height & scrollable speech bubble
 */
@Composable
fun TutorialSpotlightOverlay(
    tutorialState: TutorialState,
    registry: TutorialBoundsRegistry,
    activeTarget: TutorialHighlightTarget,
    hasPreviewedEgg: Boolean,
    isAnswerRevealed: Boolean,
    onRequestSkip: () -> Unit,
    onNudgeTap: () -> Unit,
    onTypeBlip: (Int) -> Unit = {},
    onWelcomeStart: () -> Unit,
    onReminderEnableClick: () -> Unit,
    onReminderDeclineClick: () -> Unit,
    onReminderContinueAfterDecline: () -> Unit,
    onFinishTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!tutorialState.isActive) return

    val step = tutorialState.currentStep
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var replayTipNonce by remember(step) { mutableIntStateOf(0) }

    val density = LocalDensity.current
    val pulseTransition = rememberInfiniteTransition(label = "spotlight_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val rawRect = if (activeTarget != TutorialHighlightTarget.NONE) {
        registry.get(activeTarget)
    } else {
        null
    }
    val localRect = rawRect?.translate(-overlayOriginInRoot.x, -overlayOriginInRoot.y)
    val message = TutorialCatalog.librarianMessageFor(
        step = step,
        hasPreviewedEgg = hasPreviewedEgg,
        isAnswerRevealed = isAnswerRevealed,
        remindersDeniedFollowup = tutorialState.remindersDeniedFollowup,
        isInReviewSession = activeTarget == TutorialHighlightTarget.REVEAL_ANSWER_BUTTON || isAnswerRevealed
    )
    val guideExpression = TutorialCatalog.expressionFor(
        step = step,
        isAnswerRevealed = isAnswerRevealed,
        remindersDeniedFollowup = tutorialState.remindersDeniedFollowup
    )
    val guideProp = TutorialCatalog.propFor(step)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    overlayOriginInRoot = coords.positionInRoot()
                }
            }
            .testTag("tutorial_overlay_${step.name.lowercase()}")
    ) {
        val isCompactHeight = maxHeight < 680.dp
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val padPx = with(density) { 10.dp.toPx() }
        val cornerPx = with(density) { 18.dp.toPx() }

        val cutoutRect = localRect?.let { rect ->
            Rect(
                left = (rect.left - padPx).coerceIn(0f, screenWidthPx),
                top = (rect.top - padPx).coerceIn(0f, screenHeightPx),
                right = (rect.right + padPx).coerceIn(0f, screenWidthPx),
                bottom = (rect.bottom + padPx).coerceIn(0f, screenHeightPx)
            )
        }

        // Soft dimmed backdrop with completely clear cutout around highlighted element + text
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.66f))
            if (cutoutRect != null && cutoutRect.width > 4f && cutoutRect.height > 4f) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(cutoutRect.left, cutoutRect.top),
                    size = Size(cutoutRect.width, cutoutRect.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = SaffronGold.copy(alpha = 0.28f * glowAlpha),
                    topLeft = Offset(cutoutRect.left, cutoutRect.top),
                    size = Size(cutoutRect.width, cutoutRect.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = 8.dp.toPx())
                )
                drawRoundRect(
                    color = SaffronGold.copy(alpha = glowAlpha),
                    topLeft = Offset(cutoutRect.left, cutoutRect.top),
                    size = Size(cutoutRect.width, cutoutRect.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = 3.5.dp.toPx())
                )
            }
        }

        // 4 outer tap blocker strips so taps inside cutout reach real button, taps outside stay blocked.
        // Uses physical AbsoluteAlignment.TopLeft + absoluteOffset because coords.positionInRoot()
        // and Canvas are physical LTR coordinates while the app theme sets LayoutDirection.Rtl.
        if (cutoutRect != null && cutoutRect.width > 4f && cutoutRect.height > 4f) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = AbsoluteAlignment.TopLeft
            ) {
                OuterBlockerStrips(
                    cutout = cutoutRect,
                    screenWidthPx = screenWidthPx,
                    screenHeightPx = screenHeightPx,
                    onTapOutside = onNudgeTap
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onNudgeTap
                    )
            )
        }

        // Top Step Indicator + Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF1F2A38).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "گام ${step.displayStepNumber.toPersianDigits()} از ${TutorialStep.TOTAL_DISPLAY_STEPS.toPersianDigits()}",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFE5B4),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Surface(
                onClick = onRequestSkip,
                shape = CircleShape,
                color = Color(0xFF1F2A38).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("tutorial_skip_button")
            ) {
                Text(
                    text = "رد کردن",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Modal dialog-style cards (WELCOME / REMINDERS / FINISH) or smart non-overlapping dock for target steps
        when (step) {
            TutorialStep.WELCOME -> {
                LibrarianModalActionCard(
                    message = message,
                    expression = LibrarianExpression.WAVING,
                    prop = LibrarianProp.LANTERN,
                    primaryButtonText = "شروع کنیم! ✨",
                    primaryButtonTag = "tutorial_welcome_start_button",
                    onTypeBlip = onTypeBlip,
                    onPrimaryClick = onWelcomeStart,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 18.dp)
                )
            }

            TutorialStep.REMINDERS -> {
                LibrarianReminderCard(
                    message = message,
                    expression = guideExpression,
                    declinedFollowup = tutorialState.remindersDeniedFollowup,
                    onTypeBlip = onTypeBlip,
                    onEnableReminders = onReminderEnableClick,
                    onDeclineReminders = onReminderDeclineClick,
                    onContinueAfterDecline = onReminderContinueAfterDecline,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 18.dp)
                )
            }

            TutorialStep.FINISH -> {
                LibrarianFinishCelebrationCard(
                    message = message,
                    onTypeBlip = onTypeBlip,
                    onFinish = onFinishTutorial,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 18.dp)
                )
            }

            else -> {
                val spaceAbovePx = cutoutRect?.top ?: (screenHeightPx * 0.65f)
                val spaceBelowPx = if (cutoutRect != null) (screenHeightPx - cutoutRect.bottom) else 0f
                val dockAboveCutout = spaceAbovePx >= spaceBelowPx

                // Ensure dock height strictly stays inside the non-overlapping half so it NEVER overlaps cutoutRect
                val availableZonePx = (if (dockAboveCutout) spaceAbovePx else spaceBelowPx)
                    .coerceAtLeast(with(density) { 150.dp.toPx() })
                val headerSafetyPx = with(density) { if (dockAboveCutout) 96.dp.toPx() else 56.dp.toPx() }
                val maxDockHeightDp = with(density) {
                    (availableZonePx - headerSafetyPx).coerceAtLeast(125.dp.toPx()).toDp()
                }

                val dockAlignment = if (dockAboveCutout) Alignment.TopCenter else Alignment.BottomCenter
                val topPadding = if (dockAboveCutout) {
                    if (isCompactHeight) 56.dp else 64.dp
                } else {
                    8.dp
                }
                val bottomPadding = if (dockAboveCutout) 8.dp else 18.dp

                Column(
                    modifier = Modifier
                        .align(dockAlignment)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(start = 12.dp, end = 12.dp, top = topPadding, bottom = bottomPadding)
                        .widthIn(max = 580.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompactHeight) 84.dp else 98.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    replayTipNonce++
                                    onTypeBlip(0)
                                }
                                .testTag("tutorial_librarian_avatar")
                        ) {
                            LibrarianBookwormAvatar(
                                expression = guideExpression,
                                prop = guideProp,
                                enterFromSide = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        TypewriterSpeechBubble(
                            fullText = if (replayTipNonce > 0) "$message " else message,
                            tailSide = SpeechTailSide.START,
                            showContinueArrow = false,
                            textSize = if (isCompactHeight) 16.sp else 16.5.sp,
                            maxContentHeight = maxDockHeightDp,
                            onTypeBlip = onTypeBlip,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OuterBlockerStrips(
    cutout: Rect,
    screenWidthPx: Float,
    screenHeightPx: Float,
    onTapOutside: () -> Unit
) {
    val density = LocalDensity.current

    val cutoutLeft = floor(cutout.left).coerceIn(0f, screenWidthPx)
    val cutoutTop = floor(cutout.top).coerceIn(0f, screenHeightPx)
    val cutoutRight = ceil(cutout.right).coerceIn(cutoutLeft, screenWidthPx)
    val cutoutBottom = ceil(cutout.bottom).coerceIn(cutoutTop, screenHeightPx)

    @Composable
    fun BlockerBox(leftPx: Float, topPx: Float, widthPx: Float, heightPx: Float) {
        if (widthPx <= 1f || heightPx <= 1f) return
        val wDp = with(density) { widthPx.toDp() }
        val hDp = with(density) { heightPx.toDp() }
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .absoluteOffset { IntOffset(leftPx.roundToInt(), topPx.roundToInt()) }
                .size(width = wDp, height = hDp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onTapOutside
                )
        )
    }

    BlockerBox(0f, 0f, screenWidthPx, cutoutTop)
    BlockerBox(0f, cutoutBottom, screenWidthPx, (screenHeightPx - cutoutBottom).coerceAtLeast(0f))
    BlockerBox(0f, cutoutTop, cutoutLeft, cutoutBottom - cutoutTop)
    BlockerBox(cutoutRight, cutoutTop, (screenWidthPx - cutoutRight).coerceAtLeast(0f), cutoutBottom - cutoutTop)
}

@Composable
private fun LibrarianModalActionCard(
    message: String,
    expression: LibrarianExpression,
    prop: LibrarianProp,
    primaryButtonText: String,
    primaryButtonTag: String,
    onTypeBlip: (Int) -> Unit,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noRipple = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFFFFBF2),
        border = BorderStroke(2.2.dp, SaffronGold),
        shadowElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 460.dp)
            .clickable(interactionSource = noRipple, indication = null, onClick = {})
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LibrarianBookwormAvatar(
                expression = expression,
                prop = prop,
                enterFromSide = true,
                modifier = Modifier.size(112.dp)
            )

            TypewriterSpeechBubble(
                fullText = message,
                tailSide = SpeechTailSide.NONE,
                showContinueArrow = false,
                textSize = 17.sp,
                onTypeBlip = onTypeBlip,
                onContinueTap = onPrimaryClick,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onPrimaryClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SaffronGold,
                    contentColor = Color(0xFF1A1204)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag(primaryButtonTag)
            ) {
                Text(
                    text = primaryButtonText,
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LibrarianReminderCard(
    message: String,
    expression: LibrarianExpression,
    declinedFollowup: Boolean,
    onTypeBlip: (Int) -> Unit,
    onEnableReminders: () -> Unit,
    onDeclineReminders: () -> Unit,
    onContinueAfterDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noRipple = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFFFFBF2),
        border = BorderStroke(2.2.dp, SaffronGold),
        shadowElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 460.dp)
            .clickable(interactionSource = noRipple, indication = null, onClick = {})
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LibrarianBookwormAvatar(
                expression = expression,
                prop = LibrarianProp.LANTERN,
                enterFromSide = !declinedFollowup,
                modifier = Modifier.size(104.dp)
            )

            TypewriterSpeechBubble(
                fullText = message,
                tailSide = SpeechTailSide.NONE,
                showContinueArrow = false,
                textSize = 16.5.sp,
                onTypeBlip = onTypeBlip,
                modifier = Modifier.fillMaxWidth()
            )

            if (!declinedFollowup) {
                Button(
                    onClick = onEnableReminders,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronGold,
                        contentColor = Color(0xFF1A1204)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("tutorial_reminder_enable_button")
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "بله، خبرم کن 🔔",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onDeclineReminders,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tutorial_reminder_decline_button")
                ) {
                    Text(
                        text = "الان نه",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2A211B)
                    )
                }
            } else {
                Button(
                    onClick = onContinueAfterDecline,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSage,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("tutorial_reminder_continue_button")
                ) {
                    Text(
                        text = "ادامه",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LibrarianFinishCelebrationCard(
    message: String,
    onTypeBlip: (Int) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noRipple = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFFFFBF2),
        border = BorderStroke(2.4.dp, SaffronGold),
        shadowElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 460.dp)
            .clickable(interactionSource = noRipple, indication = null, onClick = {})
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(SaffronGold.copy(alpha = 0.16f), Color.Transparent)))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LibrarianBookwormAvatar(
                expression = LibrarianExpression.CHEERING,
                prop = LibrarianProp.LANTERN,
                enterFromSide = true,
                modifier = Modifier.size(116.dp)
            )

            Surface(
                shape = CircleShape,
                color = SaffronGold.copy(alpha = 0.22f),
                border = BorderStroke(1.2.dp, SaffronGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoinBadgeIcon(modifier = Modifier.size(18.dp))
                    Text(
                        text = "+${TutorialCatalog.TUTORIAL_WELCOME_GIFT_COINS.toPersianDigits()} سکه هدیه‌ی خوش‌آمدگویی 🎁",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1204)
                    )
                }
            }

            TypewriterSpeechBubble(
                fullText = message,
                tailSide = SpeechTailSide.NONE,
                showContinueArrow = false,
                textSize = 16.5.sp,
                onTypeBlip = onTypeBlip,
                onContinueTap = onFinish,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSage,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("tutorial_finish_button")
            ) {
                Text(
                    text = "عالیه، شروع کنیم! 🚀",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TutorialSkipConfirmDialog(
    onConfirmSkip: () -> Unit,
    onContinueTutorial: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinueTutorial,
        containerColor = Color(0xFFFFFBF2),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LibrarianBookwormAvatar(
                    expression = LibrarianExpression.ENCOURAGING_SAD,
                    prop = LibrarianProp.LANTERN,
                    modifier = Modifier.size(50.dp)
                )
                Text(
                    text = "مطمئنی؟",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1204)
                )
            }
        },
        text = {
            Text(
                text = "هر وقت خواستی می‌تونی از «تنظیمات ← آموزش دوباره» یا دکمه‌ی ؟ بالای صفحه دوباره منو صدا بزنی ✨",
                fontFamily = VazirmatnFontFamily,
                fontSize = 16.sp,
                lineHeight = 25.sp,
                color = Color(0xFF281E14)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmSkip,
                modifier = Modifier.testTag("tutorial_skip_confirm_button")
            ) {
                Text(
                    text = "بله، رد کن",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onContinueTutorial,
                modifier = Modifier.testTag("tutorial_skip_cancel_button")
            ) {
                Text(
                    text = "ادامه‌ی آموزش",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
fun LibrarianScreenHintCard(
    hintId: ScreenHintId,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFFF9EA),
        border = BorderStroke(1.4.dp, SaffronGold.copy(alpha = 0.75f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("screen_hint_${hintId.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LibrarianBookwormAvatar(
                expression = LibrarianExpression.IDLE,
                prop = LibrarianProp.QUILL,
                modifier = Modifier.size(54.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "راهنمای کتابدار ✨",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF8A5600)
                )
                Text(
                    text = hintId.messagePersian,
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    color = Color(0xFF1A232E)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dismiss_screen_hint_${hintId.name.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "بستن نکته",
                    tint = Color(0xFF5D6B7A),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

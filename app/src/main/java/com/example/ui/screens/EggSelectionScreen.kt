package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CreatureSpecies
import com.example.domain.LibrarianExpression
import com.example.domain.LibrarianProp
import com.example.domain.TutorialCatalog
import com.example.domain.TutorialStep
import com.example.ui.components.BoxVelvetTheme
import com.example.ui.components.HandcraftedG5WoodenBox
import com.example.ui.components.LibrarianBookwormAvatar
import com.example.ui.components.MysteryEggCanvas
import com.example.ui.components.SpeechTailSide
import com.example.ui.components.TutorialBoundsRegistry
import com.example.ui.components.TypewriterSpeechBubble
import com.example.ui.components.drawCozyEveningDeskRoom
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VazirmatnFontFamily
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay

@Composable
fun EggSelectionScreen(
    onInspectEgg: (CreatureSpecies) -> Unit,
    onConfirmEgg: (CreatureSpecies) -> Unit,
    isTutorialActive: Boolean = false,
    onTypeBlip: (Int) -> Unit = {},
    onLibrarianCelebrate: () -> Unit = {},
    onRequestSkipTutorial: () -> Unit = {},
    tutorialBoundsRegistry: TutorialBoundsRegistry? = null,
    onPreviewedEggChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val speciesList = CreatureSpecies.entries
    var selectedIndex by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()

    var warmedEggSpecies by remember { mutableStateOf<CreatureSpecies?>(null) }
    var lastTappedSpeciesForTip by remember { mutableStateOf<CreatureSpecies?>(null) }
    var tipReplayNonce by remember { mutableIntStateOf(0) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    // Post-confirmation celebration beats when tutorial is active
    var confirmedTarget by remember { mutableStateOf<CreatureSpecies?>(null) }
    var postConfirmBeat by remember { mutableIntStateOf(0) } // 0 = choosing, 1 = Beat 1, 2 = Beat 2

    val currentSpecies = speciesList[selectedIndex.coerceIn(0, speciesList.lastIndex)]
    val isCurrentWarmed = warmedEggSpecies == currentSpecies

    val ambientTransition = rememberInfiniteTransition(label = "egg_box_ambient")
    val deskShimmer by ambientTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "desk_shimmer"
    )

    // Hint card gentle pulse animation when user taps an egg
    var hintPulseTrigger by remember { mutableIntStateOf(0) }
    val hintCardPulse = remember { Animatable(1f) }
    LaunchedEffect(hintPulseTrigger) {
        if (hintPulseTrigger > 0) {
            hintCardPulse.snapTo(1f)
            hintCardPulse.animateTo(1.035f, tween(170, easing = FastOutSlowInEasing))
            hintCardPulse.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(warmedEggSpecies) {
        onPreviewedEggChanged?.invoke(warmedEggSpecies != null)
    }

    // Non-tutorial quick confirm transition
    LaunchedEffect(confirmedTarget, isTutorialActive) {
        val target = confirmedTarget ?: return@LaunchedEffect
        if (!isTutorialActive) {
            delay(460L)
            onConfirmEgg(target)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1F2840))
            .testTag("egg_selection_screen")
    ) {
        // Cozy wooden desk & soft evening light room backdrop behind safe-drawing content
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCozyEveningDeskRoom(
                w = size.width,
                h = size.height,
                shimmer = deskShimmer
            )
            drawRect(color = Color(0xFF101524).copy(alpha = 0.24f))
        }

        val isCompactHeight = maxHeight < 680.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            if (postConfirmBeat > 0 && confirmedTarget != null) {
                // Post-confirm celebration: chosen egg glowing inside the open handcrafted G5 box
                val chosen = confirmedTarget!!
                val glowColor = Color(chosen.secondaryColorHex)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isTutorialActive) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TutorialStepPill(stepNumber = TutorialStep.CHOOSE_EGG.displayStepNumber)
                            TutorialSkipChip(onClick = onRequestSkipTutorial)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HandcraftedG5WoodenBox(
                                lidOpenFraction = 0.88f,
                                enableIdleAnimation = true,
                                velvetTheme = BoxVelvetTheme.BURGUNDY,
                                glowIntensity = 1.25f,
                                showFrontG5Plate = true,
                                modifier = Modifier.size(
                                    width = if (isCompactHeight) 244.dp else 284.dp,
                                    height = if (isCompactHeight) 184.dp else 214.dp
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = if (isCompactHeight) 64.dp else 76.dp)
                                        .size(if (isCompactHeight) 104.dp else 120.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    glowColor.copy(alpha = 0.45f),
                                                    Color.Transparent
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    MysteryEggCanvas(
                                        species = chosen,
                                        isPickedUp = true,
                                        modifier = Modifier.size(if (isCompactHeight) 82.dp else 94.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFFFFBF2),
                                border = BorderStroke(1.8.dp, glowColor),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = chosen.eggTitlePersian,
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1204),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Bottom celebration guide + speech bubble
                    val beatText = if (postConfirmBeat == 1) {
                        TutorialCatalog.EGG_CONFIRMED_LINE_1
                    } else {
                        TutorialCatalog.EGG_CONFIRMED_LINE_2
                    }
                    val beatExpr = if (postConfirmBeat == 1) {
                        LibrarianExpression.CHEERING
                    } else {
                        LibrarianExpression.WAVING
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LibrarianBookwormAvatar(
                            expression = beatExpr,
                            prop = LibrarianProp.LANTERN,
                            enterFromSide = true,
                            modifier = Modifier.size(if (isCompactHeight) 88.dp else 104.dp)
                        )

                        TypewriterSpeechBubble(
                            fullText = beatText,
                            tailSide = SpeechTailSide.START,
                            showContinueArrow = true,
                            continueLabel = if (postConfirmBeat == 1) "ادامه" else "بریم برای آموزش مرور!",
                            textSize = if (isCompactHeight) 16.sp else 17.sp,
                            onTypeBlip = onTypeBlip,
                            onContinueTap = {
                                if (postConfirmBeat == 1) {
                                    postConfirmBeat = 2
                                } else {
                                    onConfirmEgg(chosen)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("egg_post_confirm_bubble")
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isTutorialActive) {
                                TutorialStepPill(stepNumber = TutorialStep.CHOOSE_EGG.displayStepNumber)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SaffronGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "انتخاب تخم مرموز",
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFF2D6)
                                )
                            }
                        }

                        if (isTutorialActive) {
                            TutorialSkipChip(onClick = onRequestSkipTutorial)
                        }
                    }

                    // Scrollable Wooden Box with 5 Eggs + Selector Bar + Hint Card + Confirm Button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 7.dp else 10.dp)
                    ) {
                        // Open Handcrafted Wooden G5 Box displaying all 5 mystery eggs side by side on velvet
                        HandcraftedG5WoodenBox(
                            lidOpenFraction = 0.88f,
                            enableIdleAnimation = true,
                            velvetTheme = BoxVelvetTheme.BURGUNDY,
                            glowIntensity = 1.18f,
                            showFrontG5Plate = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 164.dp else 198.dp)
                                .testTag("egg_wooden_box")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = if (isCompactHeight) 56.dp else 68.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                speciesList.forEachIndexed { idx, species ->
                                    val isSelected = idx == selectedIndex
                                    val isWarmed = warmedEggSpecies == species
                                    val eggScale by animateFloatAsState(
                                        targetValue = when {
                                            isSelected && isWarmed -> 1.24f
                                            isSelected -> 1.14f
                                            else -> 0.84f
                                        },
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "egg_slot_scale_${species.id}"
                                    )
                                    val liftDp by animateDpAsState(
                                        targetValue = if (isSelected) (-9).dp else 0.dp,
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "egg_slot_lift_${species.id}"
                                    )
                                    val accentGlow = Color(species.secondaryColorHex)
                                    val eggSlotSize = if (isCompactHeight) 48.dp else 56.dp

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 48.dp)
                                            .height(if (isCompactHeight) 66.dp else 76.dp)
                                            .offset(y = liftDp)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                enabled = confirmedTarget == null
                                            ) {
                                                selectedIndex = idx
                                                warmedEggSpecies = species
                                                lastTappedSpeciesForTip = species
                                                hintPulseTrigger++
                                                onInspectEgg(species)
                                            }
                                            .testTag("egg_option_${species.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(eggSlotSize + 14.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.radialGradient(
                                                            colors = listOf(
                                                                accentGlow.copy(alpha = if (isWarmed) 0.72f else 0.50f),
                                                                Color.Transparent
                                                            )
                                                        )
                                                    )
                                            )
                                        }
                                        MysteryEggCanvas(
                                            species = species,
                                            wobblePhaseOffset = idx * 1.1f,
                                            isPickedUp = isSelected || isWarmed,
                                            modifier = Modifier
                                                .size(eggSlotSize)
                                                .scale(eggScale)
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Prev / 5 Indicator Dots / Next bar cleanly below the wooden box
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1F2A38).copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("egg_carousel_prev")
                            ) {
                                IconButton(
                                    onClick = {
                                        val prev = if (selectedIndex == 0) {
                                            speciesList.lastIndex
                                        } else {
                                            selectedIndex - 1
                                        }
                                        selectedIndex = prev
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "تخم قبلی",
                                        tint = SaffronGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                speciesList.forEachIndexed { idx, species ->
                                    val active = idx == selectedIndex
                                    val dotWidth by animateDpAsState(
                                        targetValue = if (active) 24.dp else 10.dp,
                                        animationSpec = tween(220),
                                        label = "dot_width_$idx"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .height(10.dp)
                                            .width(dotWidth)
                                            .clip(CircleShape)
                                            .background(
                                                if (active) Color(species.secondaryColorHex)
                                                else Color.White.copy(alpha = 0.40f)
                                            )
                                            .clickable {
                                                selectedIndex = idx
                                            }
                                            .testTag("egg_dot_$idx")
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1F2A38).copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("egg_carousel_next")
                            ) {
                                IconButton(
                                    onClick = {
                                        selectedIndex = (selectedIndex + 1) % speciesList.size
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = "تخم بعدی",
                                        tint = SaffronGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        // Bright, High-Contrast Hint Card under the box (NEVER obscured)
                        val accentColor = Color(currentSpecies.secondaryColorHex)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFFFFFBF2),
                            border = BorderStroke(
                                width = if (isCurrentWarmed) 2.5.dp else 1.8.dp,
                                color = accentColor
                            ),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(hintCardPulse.value)
                                .testTag("inspected_egg_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = 16.dp,
                                        vertical = if (isCompactHeight) 10.dp else 13.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isCurrentWarmed) {
                                            Icon(
                                                imageVector = Icons.Rounded.Favorite,
                                                contentDescription = null,
                                                tint = Color(0xFFE53935),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = currentSpecies.eggTitlePersian,
                                            fontFamily = VazirmatnFontFamily,
                                            fontSize = if (isCompactHeight) 17.5.sp else 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A1204)
                                        )
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = accentColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${(selectedIndex + 1).toPersianDigits()} از ۵",
                                            fontFamily = VazirmatnFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF3E2B14),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "«${currentSpecies.eggHintPersian}»",
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = if (isCompactHeight) 15.5.sp else 16.5.sp,
                                    lineHeight = 25.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF281E14),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("egg_hint_text")
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = if (isCurrentWarmed) {
                                        Color(0xFFFFEBEE)
                                    } else {
                                        SaffronGold.copy(alpha = 0.16f)
                                    },
                                    modifier = Modifier.clickable(enabled = confirmedTarget == null) {
                                        warmedEggSpecies = currentSpecies
                                        lastTappedSpeciesForTip = currentSpecies
                                        hintPulseTrigger++
                                        onInspectEgg(currentSpecies)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrentWarmed) Icons.Rounded.Favorite else Icons.Rounded.TouchApp,
                                            contentDescription = null,
                                            tint = if (isCurrentWarmed) Color(0xFFD32F2F) else Color(0xFF8A5600),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isCurrentWarmed) {
                                                "گرم شد! تپش قلبش رو حس کردی 💓"
                                            } else {
                                                "روی تخم ضربه بزن تا تپش قلبش رو حس کنی"
                                            },
                                            fontFamily = VazirmatnFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isCurrentWarmed) Color(0xFFB71C1C) else Color(0xFF6B4100)
                                        )
                                    }
                                }
                            }
                        }

                        // Big Confirm Choice Button
                        Button(
                            onClick = { showConfirmDialog = true },
                            enabled = confirmedTarget == null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronGold,
                                contentColor = Color(0xFF1A1204)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 48.dp else 52.dp)
                                .testTag("choose_egg_button")
                        ) {
                            Text(
                                text = "این یکی رو انتخاب می‌کنم",
                                fontFamily = VazirmatnFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bottom Corner Guide Dock (NEVER overlaps box, hint card, or button)
                    if (isTutorialActive) {
                        val guideText = lastTappedSpeciesForTip?.let {
                            TutorialCatalog.eggTapReactionFor(it)
                        } ?: TutorialCatalog.EGG_INITIAL_TIP
                        val guideExpression = if (lastTappedSpeciesForTip != null) {
                            LibrarianExpression.JUMPING_JOY
                        } else {
                            LibrarianExpression.THINKING
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .testTag("egg_screen_librarian_dock"),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCompactHeight) 78.dp else 92.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        tipReplayNonce++
                                        onInspectEgg(currentSpecies)
                                    }
                                    .testTag("egg_librarian_avatar_tap")
                            ) {
                                LibrarianBookwormAvatar(
                                    expression = guideExpression,
                                    prop = LibrarianProp.LANTERN,
                                    enterFromSide = tipReplayNonce >= 0,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            TypewriterSpeechBubble(
                                fullText = if (tipReplayNonce > 0) "$guideText " else guideText,
                                tailSide = SpeechTailSide.START,
                                showContinueArrow = false,
                                textSize = if (isCompactHeight) 15.5.sp else 16.sp,
                                maxContentHeight = if (isCompactHeight) 110.dp else 132.dp,
                                onTypeBlip = onTypeBlip,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        val target = currentSpecies
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = Color(0xFFFFFBF2),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LibrarianBookwormAvatar(
                        expression = LibrarianExpression.THINKING,
                        prop = LibrarianProp.LANTERN,
                        modifier = Modifier.size(54.dp)
                    )
                    Text(
                        text = TutorialCatalog.EGG_CONFIRM_PROMPT,
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1204)
                    )
                }
            },
            text = {
                Text(
                    text = "می‌خوای ${target.eggTitlePersian} همراه همیشگی تو توی جعبه‌ی جی ۵ بشه؟",
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = Color(0xFF2D241C)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        confirmedTarget = target
                        if (isTutorialActive) {
                            postConfirmBeat = 1
                            onLibrarianCelebrate()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSage,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_egg_dialog_button")
                ) {
                    Text(
                        text = TutorialCatalog.EGG_CONFIRM_YES,
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_egg_dialog_button")
                ) {
                    Text(
                        text = TutorialCatalog.EGG_CONFIRM_NO,
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF3E2B14)
                    )
                }
            },
            modifier = Modifier.testTag("confirm_egg_dialog")
        )
    }
}

@Composable
private fun TutorialStepPill(stepNumber: Int) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF1F2A38).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.6f))
    ) {
        Text(
            text = "گام ${stepNumber.toPersianDigits()} از ${TutorialStep.TOTAL_DISPLAY_STEPS.toPersianDigits()}",
            fontFamily = VazirmatnFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFE5B4),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TutorialSkipChip(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xFF1F2A38).copy(alpha = 0.90f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.40f)),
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

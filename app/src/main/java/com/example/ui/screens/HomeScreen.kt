package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CreatureProgress
import com.example.domain.CreatureSpecies
import com.example.domain.EquippedLoadout
import com.example.domain.GeeMood
import com.example.domain.TutorialHighlightTarget
import com.example.domain.TutorialStep
import com.example.ui.MainUiState
import com.example.ui.components.CoinBadgeIcon
import com.example.ui.components.GeeAnimationCue
import com.example.ui.components.GeeStageScene
import com.example.ui.components.MemoryStarIcon
import com.example.ui.components.StreakFlameBadge
import com.example.ui.components.SubtleStudyFogOverlay
import com.example.ui.components.TutorialBoundsRegistry
import com.example.ui.components.pressScale
import com.example.ui.components.tutorialTarget
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.SaffronGold
import com.example.util.formatTimePersian
import com.example.util.formatTimeUntilDuePersian
import com.example.util.toPersianDigits

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onTapGee: () -> Unit,
    onOpenCollection: () -> Unit,
    onStartReview: () -> Unit,
    onCreateCard: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onDismissStreakEncouragement: () -> Unit,
    onAdvanceTutorialStep: (TutorialStep) -> Unit = {},
    tutorialBoundsRegistry: TutorialBoundsRegistry? = null,
    modifier: Modifier = Modifier
) {
    val companionName = uiState.companionDisplayName
    val listState = rememberLazyListState()
    val tutorial = uiState.tutorialState
    val density = LocalDensity.current

    LaunchedEffect(tutorial.isActive, tutorial.currentStep) {
        if (!tutorial.isActive) return@LaunchedEffect
        val reviewOffsetPx = with(density) { 64.dp.roundToPx() }
        val starsOffsetPx = with(density) { 112.dp.roundToPx() }
        val hatchingOffsetPx = with(density) { 216.dp.roundToPx() }
        when (tutorial.currentStep) {
            TutorialStep.FIRST_REVIEW -> listState.animateScrollToItem(index = 3, scrollOffset = reviewOffsetPx)
            TutorialStep.STARS_AND_COINS -> listState.animateScrollToItem(index = 2, scrollOffset = starsOffsetPx)
            TutorialStep.HATCHING -> listState.animateScrollToItem(index = 2, scrollOffset = hatchingOffsetPx)
            TutorialStep.DAILY_STREAK -> listState.animateScrollToItem(index = 2, scrollOffset = 0)
            TutorialStep.FINISH,
            TutorialStep.REMINDERS -> listState.animateScrollToItem(index = 0, scrollOffset = 0)
            else -> Unit
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Soft subtle fog of forgetting behind content: gently appears when cards await review, clears when done
        SubtleStudyFogOverlay(
            dueCount = uiState.dueCards.size,
            modifier = Modifier.matchParentSize()
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .testTag("home_lazy_column"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeHeader(
                    companionName = companionName,
                    hasHatched = uiState.creatureProgress.currentStage.stage >= 2,
                    speciesLabel = uiState.chosenSpecies?.speciesLabelPersian,
                    reminderEnabled = uiState.reminderSettings.enabled,
                    reminderTimeText = formatTimePersian(
                        uiState.reminderSettings.hour,
                        uiState.reminderSettings.minute
                    ),
                    onOpenReminderSettings = onOpenReminderSettings,
                    onOpenHelp = onOpenHelp,
                    tutorialBoundsRegistry = tutorialBoundsRegistry
                )
            }

            item {
                AnimatedVisibility(
                    visible = uiState.streakEncouragement != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    uiState.streakEncouragement?.let { encouragement ->
                        StreakEncouragementBanner(
                            message = encouragement,
                            onDismiss = onDismissStreakEncouragement
                        )
                    }
                }
            }

            item {
                val activeTutorialStep = if (tutorial.isActive) tutorial.currentStep else null
                CreatureCompanionCenterpieceCard(
                    species = uiState.chosenSpecies,
                    creatureName = uiState.creatureName,
                    progress = uiState.creatureProgress,
                    mood = uiState.geeMood,
                    loadout = uiState.equippedLoadout,
                    speechBubble = uiState.homeGeeMessage,
                    tapCue = uiState.homeGeeCue,
                    tapTriggerId = uiState.homeGeeCueTriggerId,
                    currentStreak = uiState.currentStreak,
                    activeTutorialStep = activeTutorialStep,
                    tutorialBoundsRegistry = tutorialBoundsRegistry,
                    onTapGee = onTapGee,
                    onOpenCollection = onOpenCollection,
                    onAdvanceTutorialStep = onAdvanceTutorialStep
                )
            }

            item {
                DailyReviewHeroCard(
                    companionName = companionName,
                    totalCards = uiState.allCards.size,
                    newCardsCount = uiState.newCardsCount,
                    dueCount = uiState.dueCards.size,
                    nextUpcomingDueAtMillis = uiState.nextUpcomingDueAtMillis,
                    nowMillis = uiState.nowMillis,
                    onStartReview = onStartReview,
                    onCreateCard = onCreateCard,
                    tutorialBoundsRegistry = tutorialBoundsRegistry
                )
            }

            if (uiState.allCards.isEmpty()) {
                item {
                    StarLearningQuickGuideCard(companionName = companionName)
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    companionName: String,
    hasHatched: Boolean,
    speciesLabel: String?,
    reminderEnabled: Boolean,
    reminderTimeText: String,
    onOpenReminderSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    tutorialBoundsRegistry: TutorialBoundsRegistry?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "جعبه جی ۵",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatHomeSubtitle(
                    companionName = companionName,
                    hasHatched = hasHatched,
                    speciesLabel = speciesLabel
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        val reminderInteraction = remember { MutableInteractionSource() }
        val helpInteraction = remember { MutableInteractionSource() }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onOpenReminderSettings,
                interactionSource = reminderInteraction,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .pressScale(reminderInteraction)
                    .testTag("reminder_settings_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (reminderEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsOff
                        },
                        contentDescription = "تنظیمات یادآور",
                        tint = if (reminderEnabled) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (reminderEnabled) reminderTimeText else "خاموش",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = onOpenHelp,
                interactionSource = helpInteraction,
                shape = CircleShape,
                color = SaffronGold.copy(alpha = 0.16f),
                border = BorderStroke(1.2.dp, SaffronGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .size(48.dp)
                    .pressScale(helpInteraction)
                    .semantics { contentDescription = "راهنما و آموزش" }
                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.HELP_BUTTON)
                    .testTag("help_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "؟",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

internal fun formatHomeSubtitle(
    companionName: String,
    hasHatched: Boolean,
    speciesLabel: String?
): String {
    if (!hasHatched || speciesLabel.isNullOrBlank()) {
        return "همراه و کمک‌دست یادگیری تو"
    }
    fun normalize(value: String): String = value
        .replace("\u200C", "")
        .replace(Regex("[\u064B-\u065F\u0670\\s]+"), "")
        .trim()
    return if (normalize(companionName) == normalize(speciesLabel)) {
        speciesLabel
    } else {
        "$companionName • $speciesLabel"
    }
}

@Composable
private fun StreakEncouragementBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = SaffronGold.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("streak_encouragement_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "بستن پیام",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CreatureCompanionCenterpieceCard(
    species: CreatureSpecies?,
    creatureName: String,
    progress: CreatureProgress,
    mood: GeeMood,
    loadout: EquippedLoadout,
    speechBubble: String,
    tapCue: GeeAnimationCue,
    tapTriggerId: Long,
    currentStreak: Int,
    activeTutorialStep: TutorialStep?,
    tutorialBoundsRegistry: TutorialBoundsRegistry?,
    onTapGee: () -> Unit,
    onOpenCollection: () -> Unit,
    onAdvanceTutorialStep: (TutorialStep) -> Unit
) {
    val activeSpecies = species ?: CreatureSpecies.SPARK
    val animatedProgress by animateFloatAsState(
        targetValue = progress.progressFraction,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "creature_star_progress"
    )
    val isStarsStep = activeTutorialStep == TutorialStep.STARS_AND_COINS
    val currencyCelebrationScale by animateFloatAsState(
        targetValue = if (isStarsStep) 1.04f else 1.0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "tutorial_currency_pulse"
    )

    val stageAccent = Color(activeSpecies.accentColorHex)

    val moodBadge = when (mood) {
        GeeMood.HAPPY -> "سرحال و خوشحال ✨"
        GeeMood.COZY -> "آرام و آماده 😊"
        GeeMood.SLEEPY -> "خواب‌آلود 💤"
    }

    val stageHeaderLabel = if (progress.currentStage.stage <= 1) {
        "${activeSpecies.eggTitlePersian} • مرحله ۱"
    } else {
        val labelName = creatureName.ifBlank { activeSpecies.speciesLabelPersian }
        "$labelName • ${progress.currentStage.titlePersian}"
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, stageAccent.copy(alpha = 0.38f)),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gee_companion_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = stageAccent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = stageHeaderLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = moodBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.STREAK_FLAME)
                        .clip(CircleShape)
                        .clickable(enabled = activeTutorialStep == TutorialStep.DAILY_STREAK) {
                            onAdvanceTutorialStep(TutorialStep.DAILY_STREAK)
                        }
                        .testTag("streak_flame_badge")
                ) {
                    StreakFlameBadge(streakDays = currentStreak)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(202.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onTapGee)
                    .testTag("gee_stage_tap_area")
            ) {
                GeeStageScene(
                    species = activeSpecies,
                    stage = progress.currentStage.stage,
                    mood = mood,
                    loadout = loadout,
                    cue = tapCue,
                    cueTriggerId = tapTriggerId,
                    modifier = Modifier.matchParentSize()
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                ) {
                    AnimatedContent(
                        targetState = speechBubble,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(140)) +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(140)))
                                .togetherWith(fadeOut(animationSpec = tween(90)))
                        },
                        label = "tap_speech_bubble_text"
                    ) { bubbleText ->
                        Text(
                            text = bubbleText,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1B2430),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("home_speech_bubble_text")
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.36f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = if (progress.currentStage.stage <= 1) {
                            "برای حس کردن تپش قلب تخم لمس کن"
                        } else {
                            "برای بازی و شنیدن صداش لمسش کن!"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // Dual Currency Row: Memory Stars + Spendable Coins
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(currencyCelebrationScale)
                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.STARS_AND_COINS_ROW)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = isStarsStep) {
                        onAdvanceTutorialStep(TutorialStep.STARS_AND_COINS)
                    }
                    .testTag("stars_and_coins_row"),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFB703).copy(alpha = 0.14f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        MemoryStarIcon(modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${progress.totalStars.toPersianDigits()} ستاره خاطره",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("total_stars_text")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SaffronGold.copy(alpha = 0.14f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CoinBadgeIcon(modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${progress.coins.toPersianDigits()} سکه",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("total_coins_text")
                        )
                    }
                }
            }

            // Growth Progress Bar toward Next Stage or World
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(stageAccent, SaffronGold)
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (progress.nextStage != null) {
                            "${progress.starsRemainingForNext.toPersianDigits()} ستاره تا ${progress.nextMilestoneTitlePersian ?: "مرحله‌ی بعد"}"
                        } else {
                            "رشد کامل شد! 🌟"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (progress.nextStage != null) {
                            "${progress.totalStars.toPersianDigits()} / ${progress.starsTargetForNext.toPersianDigits()}"
                        } else {
                            "${progress.totalStars.toPersianDigits()} ⭐"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            val isShopLocked = progress.currentStage.stage <= 1
            val collectionButtonInteraction = remember { MutableInteractionSource() }
            OutlinedButton(
                onClick = {
                    if (activeTutorialStep == TutorialStep.HATCHING) {
                        onAdvanceTutorialStep(TutorialStep.HATCHING)
                    } else {
                        onOpenCollection()
                    }
                },
                interactionSource = collectionButtonInteraction,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .pressScale(collectionButtonInteraction)
                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.LOCKED_SHOP_BUTTON)
                    .testTag("open_collection_shortcut")
            ) {
                Icon(
                    imageVector = if (isShopLocked) Icons.Rounded.Lock else Icons.Rounded.Checkroom,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isShopLocked) "فروشگاه (قفل)" else "کمد و فروشگاه",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun DailyReviewHeroCard(
    companionName: String,
    totalCards: Int,
    newCardsCount: Int,
    dueCount: Int,
    nextUpcomingDueAtMillis: Long?,
    nowMillis: Long,
    onStartReview: () -> Unit,
    onCreateCard: () -> Unit,
    tutorialBoundsRegistry: TutorialBoundsRegistry?
) {
    if (dueCount > 0) {
        val olderDueCount = (dueCount - newCardsCount).coerceAtLeast(0)
        val breakdownText = when {
            newCardsCount > 0 && olderDueCount > 0 ->
                "${newCardsCount.toPersianDigits()} کارت جدید + ${olderDueCount.toPersianDigits()} کارت زمان‌رسیده"
            newCardsCount > 0 ->
                "${newCardsCount.toPersianDigits()} کارت جدید آماده اولین مرور است"
            else ->
                "${olderDueCount.toPersianDigits()} کارت به زمان مرور خود رسیده است"
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            shadowElevation = 4.dp,
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(DeepIndigo, Color(0xFF285580))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SaffronGold.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD18A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "ستاره‌های خاطره آماده‌ان",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFE4BA)
                                )
                            }
                        }

                        Text(
                            text = "${dueCount.toPersianDigits()} کارت",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Text(
                        text = "${dueCount.toPersianDigits()} فلش‌کارت برای مرور آماده است",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "$breakdownText. هر مرور ستاره‌ی خاطره و سکه برای $companionName می‌سازه!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    val startReviewInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onStartReview,
                        interactionSource = startReviewInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = Color(0xFF1A1204)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .pressScale(startReviewInteraction)
                            .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.START_REVIEW_BUTTON)
                            .testTag("start_review_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "شروع مرور و غذا دادن",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_study_complete_1796052247863),
                    contentDescription = "تصویر جعبه فلش‌کارت روی میز",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(MaterialTheme.shapes.medium)
                )

                Text(
                    text = if (totalCards == 0) {
                        "اولین کارتت را بساز!"
                    } else {
                        "فعلاً کارتی برای مرور آماده نیست"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = when {
                        totalCards == 0 ->
                            "پرسش و پاسخ خودت را بنویس و مرور کن تا با ستاره‌های خاطره به $companionName کمک کنی رشد کند!"
                        nextUpcomingDueAtMillis != null -> {
                            val nextLabel = formatTimeUntilDuePersian(nextUpcomingDueAtMillis, nowMillis)
                            "مرور بعدی تا $nextLabel آماده می‌شود. به محض رسیدن زمان، $companionName با پیام یادآور صدایت می‌زند."
                        }
                        else ->
                            "همه کارت‌های موجود مرور شده‌اند."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                val createCardInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onCreateCard,
                    interactionSource = createCardInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .pressScale(createCardInteraction)
                        .testTag("hero_create_card_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ساخت فلش‌کارت جدید")
                }
            }
        }
    }
}

@Composable
private fun StarLearningQuickGuideCard(companionName: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ستاره‌های خاطره و زمان‌بندی هوشمند",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "زمان مرور کارت‌ها به طور خودکار تنظیم می‌شود (سخت: ۲۰ دقیقه، متوسط: ۱ روز، آسان: ۲ روز) و هر مرور ستاره‌ی خاطره و سکه برای $companionName می‌سازد!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

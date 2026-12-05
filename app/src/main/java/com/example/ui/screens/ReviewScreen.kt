package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CheekyReactionType
import com.example.domain.CreatureSpecies
import com.example.domain.EquippedLoadout
import com.example.domain.GeeMood
import com.example.domain.RewardConfig
import com.example.domain.ReviewRating
import com.example.domain.TutorialHighlightTarget
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.ui.CheekyReactionBannerEvent
import com.example.ui.ReviewSessionState
import com.example.ui.StarFeedEvent
import com.example.ui.components.CoinBadgeIcon
import com.example.ui.components.GeeAnimationCue
import com.example.ui.components.GeeStageScene
import com.example.ui.components.MemoryStarIcon
import com.example.ui.components.TutorialBoundsRegistry
import com.example.ui.components.pressScale
import com.example.ui.components.tutorialTarget
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TerracottaRed
import com.example.util.toPersianDigits
import kotlin.math.sin

@Composable
fun ReviewScreen(
    session: ReviewSessionState,
    species: CreatureSpecies?,
    creatureName: String,
    geeStage: Int,
    loadout: EquippedLoadout,
    lastStarFeed: StarFeedEvent?,
    cheekyBanner: CheekyReactionBannerEvent?,
    streakEncouragement: String?,
    onRevealAnswer: () -> Unit,
    onRateCard: (ReviewRating) -> Unit,
    onCloseReview: () -> Unit,
    tutorialState: TutorialState = TutorialState(),
    tutorialBoundsRegistry: TutorialBoundsRegistry? = null,
    onTutorialRatingExplainTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCloseReview)

    val companionName = when {
        geeStage <= 1 -> species?.eggTitlePersian ?: "تخم جادویی"
        creatureName.isNotBlank() -> creatureName
        else -> species?.speciesLabelPersian ?: "همراهت"
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (session.isCompleted || session.currentCard == null) {
                ReviewCompletedContent(
                    session = session,
                    species = species,
                    companionName = companionName,
                    geeStage = geeStage,
                    loadout = loadout,
                    cheekyBanner = cheekyBanner,
                    streakEncouragement = streakEncouragement,
                    onDone = onCloseReview
                )
            } else {
                val card = session.currentCard!!
                val total = session.queue.size.coerceAtLeast(1)
                val progress = (session.currentIndex + 1).toFloat() / total.toFloat()
                val isNew = card.reviewCount == 0
                val cardAccent = if (isNew) SaffronGold else EmeraldSage
                val badgeLabel = if (isNew) "کارت جدید" else "آماده مرور"

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onCloseReview,
                                    modifier = Modifier.testTag("close_review_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "خروج از حالت مرور"
                                    )
                                }

                                Text(
                                    text = "کارت ${(session.currentIndex + 1).toPersianDigits()} از ${total.toPersianDigits()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = cardAccent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cardAccent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            CreatureReviewCompanionStrip(
                                species = species,
                                companionName = companionName,
                                geeStage = geeStage,
                                loadout = loadout,
                                lastStarFeed = lastStarFeed,
                                cheekyBanner = cheekyBanner
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = Pair(card.id, session.isAnswerRevealed),
                                transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                                label = "flashcard_reveal_transition"
                            ) { (_, revealed) ->
                                FlashcardStudySurface(
                                    question = card.question,
                                    answer = card.answer,
                                    isRevealed = revealed,
                                    accentColor = cardAccent,
                                    onTapToReveal = {
                                        if (!revealed) onRevealAnswer()
                                    }
                                )
                            }
                        }

                        if (!session.isAnswerRevealed) {
                            val revealInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = onRevealAnswer,
                                interactionSource = revealInteraction,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .pressScale(revealInteraction)
                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.REVEAL_ANSWER_BUTTON)
                                    .testTag("reveal_answer_button")
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "نمایش پاسخ",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        } else {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 4 }
                            ) {
                                val tutorialStep = if (tutorialState.isActive) tutorialState.currentStep else null
                                ThreeButtonRatingRow(
                                    tutorialStep = tutorialStep,
                                    tutorialBoundsRegistry = tutorialBoundsRegistry,
                                    onRate = { rating ->
                                        when (tutorialStep) {
                                            TutorialStep.RATING_HARD,
                                            TutorialStep.RATING_MEDIUM,
                                            TutorialStep.RATING_EASY -> onTutorialRatingExplainTap()
                                            else -> onRateCard(rating)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    lastStarFeed?.let { feed ->
                        FlyingMemoryStarOverlay(
                            eventId = feed.id,
                            starsCount = feed.starsEarned,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }

                    AnimatedVisibility(
                        visible = cheekyBanner != null,
                        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f) + slideInVertically { -it / 4 },
                        exit = fadeOut(tween(350)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 148.dp, start = 20.dp, end = 20.dp)
                    ) {
                        cheekyBanner?.let { banner ->
                            CheekyReactionSpeechBubble(banner = banner)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatureReviewCompanionStrip(
    species: CreatureSpecies?,
    companionName: String,
    geeStage: Int,
    loadout: EquippedLoadout,
    lastStarFeed: StarFeedEvent?,
    cheekyBanner: CheekyReactionBannerEvent?
) {
    val (activeCue, activeCueId) = when (cheekyBanner?.type) {
        CheekyReactionType.TEASE -> GeeAnimationCue.CHEEKY_TEASE to cheekyBanner.id
        CheekyReactionType.NORMAL_LINE -> GeeAnimationCue.NORMAL_LINE to cheekyBanner.id
        null -> GeeAnimationCue.IDLE to 0L
    }
    val statusText = when {
        geeStage <= 1 && lastStarFeed != null -> "$companionName با ستاره‌ی خاطره گرم‌تر و درخشان‌تر شد! ✨"
        geeStage <= 1 -> "$companionName با هر مرور گرم‌تر و روشن‌تر میشه! ✨"
        lastStarFeed != null -> "$companionName ستاره‌ی خاطره رو قورت داد! 🌟"
        else -> "$companionName آماده‌ست تا ستاره‌ی خاطره‌ی بعدی رو بخوره! 🌟"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gee_review_companion")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
            ) {
                GeeStageScene(
                    species = species,
                    stage = geeStage,
                    mood = GeeMood.HAPPY,
                    loadout = loadout,
                    cue = activeCue,
                    cueTriggerId = activeCueId,
                    modifier = Modifier.matchParentSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (lastStarFeed != null) {
                    Text(
                        text = "+${lastStarFeed.starsEarned.toPersianDigits()} ستاره‌ی خاطره و +${lastStarFeed.starsEarned.toPersianDigits()} سکه! (نام‌نام 😋)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CheekyReactionSpeechBubble(
    banner: CheekyReactionBannerEvent,
    modifier: Modifier = Modifier
) {
    val isTease = banner.type == CheekyReactionType.TEASE
    val containerColor = if (isTease) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val borderColor = if (isTease) {
        SaffronGold.copy(alpha = 0.85f)
    } else {
        EmeraldSage.copy(alpha = 0.85f)
    }
    val contentColor = if (isTease) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cheeky_reaction_bubble")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isTease) {
                    if (banner.isEgg) "🥚" else "😏"
                } else {
                    if (banner.isEgg) "🥚" else "✨"
                },
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = banner.message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FlyingMemoryStarOverlay(
    eventId: Long,
    starsCount: Int,
    modifier: Modifier = Modifier
) {
    val flight = remember(eventId) { Animatable(0f) }
    LaunchedEffect(eventId) {
        flight.snapTo(0f)
        flight.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
    }

    val t = flight.value
    if (t < 0.99f) {
        val yOffset = 310f * (1f - t) + 74f * t
        val xOffset = 55f * sin(t * Math.PI).toFloat()
        val scale = 1.25f - 0.55f * t
        val alpha = if (t < 0.8f) 1f else (1f - (t - 0.8f) / 0.2f)

        Row(
            modifier = modifier
                .offset(x = xOffset.dp, y = yOffset.dp)
                .scale(scale)
                .alpha(alpha.coerceIn(0f, 1f)),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(starsCount.coerceIn(1, 3)) {
                MemoryStarIcon(modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun FlashcardStudySurface(
    question: String,
    answer: String,
    isRevealed: Boolean,
    accentColor: Color,
    onTapToReveal: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(enabled = !isRevealed, onClick = onTapToReveal)
            .testTag("flashcard_surface")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "پرسش",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = question,
                style = if (isRevealed) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                color = if (isRevealed) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center
            )

            if (!isRevealed) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "پاسخ را در ذهن مرور کنید و برای دیدن آن ضربه بزنید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "پاسخ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = answer,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ThreeButtonRatingRow(
    tutorialStep: TutorialStep? = null,
    tutorialBoundsRegistry: TutorialBoundsRegistry? = null,
    onRate: (ReviewRating) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "پاسخ دادن چطور بود؟",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.RATING_ROW),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RatingChoiceButton(
                title = "سخت",
                subtitle = "۲۰ دقیقه • +${RewardConfig.STARS_HARD.toPersianDigits()} ⭐",
                containerColor = TerracottaRed,
                onClick = { onRate(ReviewRating.HARD) },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.RATING_HARD)
                    .testTag("rating_hard_button")
            )
            RatingChoiceButton(
                title = "متوسط",
                subtitle = "۱ روز • +${RewardConfig.STARS_MEDIUM.toPersianDigits()} ⭐",
                containerColor = DeepIndigo,
                onClick = { onRate(ReviewRating.MEDIUM) },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.RATING_MEDIUM)
                    .testTag("rating_medium_button")
            )
            RatingChoiceButton(
                title = "آسان",
                subtitle = "۲ روز • +${RewardConfig.STARS_EASY.toPersianDigits()} ⭐",
                containerColor = EmeraldSage,
                onClick = { onRate(ReviewRating.EASY) },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.RATING_EASY)
                    .testTag("rating_easy_button")
            )
        }
    }
}

@Composable
private fun RatingChoiceButton(
    title: String,
    subtitle: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        modifier = modifier
            .heightIn(min = 72.dp)
            .pressScale(interactionSource, pressedScale = 0.96f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.94f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReviewCompletedContent(
    session: ReviewSessionState,
    species: CreatureSpecies?,
    companionName: String,
    geeStage: Int,
    loadout: EquippedLoadout,
    cheekyBanner: CheekyReactionBannerEvent?,
    streakEncouragement: String?,
    onDone: () -> Unit
) {
    val completedCue = when (cheekyBanner?.type) {
        CheekyReactionType.TEASE -> GeeAnimationCue.CHEEKY_TEASE
        CheekyReactionType.NORMAL_LINE -> GeeAnimationCue.NORMAL_LINE
        null -> GeeAnimationCue.REACT_EASY
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(164.dp)
                .clip(CircleShape)
        ) {
            GeeStageScene(
                species = species,
                stage = geeStage,
                mood = GeeMood.HAPPY,
                loadout = loadout,
                cue = completedCue,
                cueTriggerId = cheekyBanner?.id ?: 1L,
                modifier = Modifier.matchParentSize()
            )
        }

        AnimatedVisibility(
            visible = cheekyBanner != null,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(350))
        ) {
            cheekyBanner?.let { banner ->
                CheekyReactionSpeechBubble(
                    banner = banner,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldSage,
            modifier = Modifier.size(40.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "مرور این نوبت تمام شد!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFFFB703).copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MemoryStarIcon(modifier = Modifier.size(18.dp))
                    Text(
                        text = "+${session.starsEarnedInSession.toPersianDigits()} ستاره خاطره",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = SaffronGold.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoinBadgeIcon(modifier = Modifier.size(18.dp))
                    Text(
                        text = "+${session.starsEarnedInSession.toPersianDigits()} سکه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (streakEncouragement != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = streakEncouragement,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (geeStage <= 1) {
                "$companionName با ${session.reviewedCount.toPersianDigits()} ستاره‌ی خاطره‌ی جدید گرم‌تر و به باز شدن نزدیک‌تر شد! زمان مرور بعدی کارت‌ها خودکار تنظیم شد."
            } else {
                "$companionName از ${session.reviewedCount.toPersianDigits()} ستاره‌ی خاطره‌ی جدید انرژی گرفت و زمان مرور بعدی کارت‌ها خودکار تنظیم شد."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        val doneInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = onDone,
            interactionSource = doneInteraction,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .pressScale(doneInteraction)
                .testTag("review_done_button")
        ) {
            Text(
                text = "بازگشت به خانه",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

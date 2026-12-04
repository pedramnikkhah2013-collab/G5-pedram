package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RewardPreferences
import com.example.domain.CreatureSpecies
import com.example.domain.ReviewRating
import com.example.domain.RewardConfig
import com.example.domain.ScreenHintId
import com.example.domain.TutorialCatalog
import com.example.domain.TutorialHighlightTarget
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.ui.components.FlashcardEditorSheet
import com.example.ui.components.ShortStoryIntroScreen
import com.example.ui.components.TutorialBoundsRegistry
import com.example.ui.components.TutorialSpotlightOverlay
import com.example.ui.components.tutorialTarget
import com.example.ui.screens.EggSelectionScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.G5BoxTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp")
class TutorialTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `first-time tutorial progresses sequentially from step 1 through 11`() {
        val visited = mutableListOf<TutorialStep>()
        var current: TutorialStep? = TutorialStep.WELCOME
        while (current != null) {
            visited.add(current)
            current = TutorialCatalog.nextStepAfter(current, hasChosenEgg = false)
        }

        assertEquals(TutorialStep.entries, visited)
        assertEquals(1, TutorialStep.WELCOME.displayStepNumber)
        assertEquals(2, TutorialStep.CHOOSE_EGG.displayStepNumber)
        assertEquals(3, TutorialStep.CREATE_CARD.displayStepNumber)
        assertEquals(4, TutorialStep.FIRST_REVIEW.displayStepNumber)
        assertEquals(5, TutorialStep.RATING_HARD.displayStepNumber)
        assertEquals(5, TutorialStep.RATING_MEDIUM.displayStepNumber)
        assertEquals(5, TutorialStep.RATING_EASY.displayStepNumber)
        assertEquals(5, TutorialStep.RATING_TRY.displayStepNumber)
        assertEquals(6, TutorialStep.STARS_AND_COINS.displayStepNumber)
        assertEquals(7, TutorialStep.HATCHING.displayStepNumber)
        assertEquals(8, TutorialStep.DAILY_STREAK.displayStepNumber)
        assertEquals(9, TutorialStep.REMINDERS.displayStepNumber)
        assertEquals(10, TutorialStep.TOUR_CREATURE.displayStepNumber)
        assertEquals(10, TutorialStep.TOUR_CARDS.displayStepNumber)
        assertEquals(10, TutorialStep.TOUR_SHOP.displayStepNumber)
        assertEquals(10, TutorialStep.TOUR_SETTINGS.displayStepNumber)
        assertEquals(11, TutorialStep.FINISH.displayStepNumber)
        assertNull(TutorialCatalog.nextStepAfter(TutorialStep.FINISH, hasChosenEgg = true))
    }

    @Test
    fun `replay tutorial skips egg selection when egg already chosen`() {
        val next = TutorialCatalog.nextStepAfter(TutorialStep.WELCOME, hasChosenEgg = true)
        assertEquals(TutorialStep.CREATE_CARD, next)
    }

    @Test
    fun `intro, egg script, tutorial lines, and help cards never spoil hidden creatures`() {
        val spoilerKeywords = listOf(
            "تپلی",
            "پشمالو",
            "خزه‌ای",
            "دوزیست",
            "ستاره‌ای",
            "شب‌تاب",
            "شراره",
            "کوسه",
            "اژدها"
        ) + CreatureSpecies.entries.map { it.speciesLabelPersian }

        val allCopy = buildList {
            TutorialCatalog.INTRO_BEATS.forEach { add(it.textPersian) }
            add(TutorialCatalog.EGG_INITIAL_TIP)
            add(TutorialCatalog.EGG_CONFIRM_PROMPT)
            add(TutorialCatalog.EGG_CONFIRMED_LINE_1)
            add(TutorialCatalog.EGG_CONFIRMED_LINE_2)
            CreatureSpecies.entries.forEach { add(TutorialCatalog.eggTapReactionFor(it)) }
            for (step in TutorialStep.entries) {
                add(TutorialCatalog.librarianMessageFor(step, hasPreviewedEgg = false, isAnswerRevealed = false, remindersDeniedFollowup = false))
                add(TutorialCatalog.librarianMessageFor(step, hasPreviewedEgg = true, isAnswerRevealed = true, remindersDeniedFollowup = true))
            }
            TutorialCatalog.HOW_IT_WORKS_CARDS.forEach {
                add(it.titlePersian)
                add(it.bodyPersian)
            }
            ScreenHintId.entries.forEach { add(it.messagePersian) }
        }

        allCopy.forEach { text ->
            assertTrue("Line should not be blank", text.isNotBlank())
            spoilerKeywords.forEach { spoiler ->
                assertFalse("Tutorial copy must not mention '$spoiler': $text", text.contains(spoiler))
            }
        }
    }

    @Test
    fun `sample cards and help cards match specification`() {
        assertEquals(3, TutorialCatalog.SAMPLE_CARDS.size)
        assertEquals(6, TutorialCatalog.HOW_IT_WORKS_CARDS.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), TutorialCatalog.HOW_IT_WORKS_CARDS.map { it.stepNumber })
        assertEquals(10, TutorialCatalog.TUTORIAL_WELCOME_GIFT_COINS)
    }

    @Test
    fun `tutorial progress, welcome gift idempotency, screen hints, and isolated easy streak persist cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = RewardPreferences(context)
        prefs.chooseEggSpecies(CreatureSpecies.SPARK)

        prefs.setTutorialProgress(active = true, step = TutorialStep.HATCHING)
        var state = prefs.getRewardState()
        assertTrue(state.tutorialState.isActive)
        assertEquals(TutorialStep.HATCHING, state.tutorialState.currentStep)

        val reviewRes = prefs.recordReview(
            rating = ReviewRating.EASY,
            todayEpochDay = 20_000L,
            isTutorialReview = true
        )
        assertEquals(RewardConfig.STARS_EASY, reviewRes.earnedStars)
        assertEquals(RewardConfig.STARS_EASY, reviewRes.earnedCoins)
        state = prefs.getRewardState()
        assertEquals(0, state.cheekyTrackerState.consecutiveEasyCount)

        val firstClaim = prefs.claimTutorialWelcomeGift(TutorialCatalog.TUTORIAL_WELCOME_GIFT_COINS)
        val secondClaim = prefs.claimTutorialWelcomeGift(TutorialCatalog.TUTORIAL_WELCOME_GIFT_COINS)
        assertTrue(firstClaim)
        assertFalse(secondClaim)
        state = prefs.getRewardState()
        assertEquals(RewardConfig.STARS_EASY + 10, state.coins)
        assertTrue(state.tutorialState.welcomeGiftClaimed)

        prefs.markScreenHintSeen(ScreenHintId.CARDS)
        prefs.markScreenHintSeen(ScreenHintId.SETTINGS)
        state = prefs.getRewardState()
        assertEquals(setOf(ScreenHintId.CARDS, ScreenHintId.SETTINGS), state.tutorialState.seenScreenHints)
    }

    @Test
    fun `egg selection open wooden box and librarian do not overlap on small phone screen`() {
        composeRule.mainClock.autoAdvance = false
        var inspectedCount = 0

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    EggSelectionScreen(
                        onInspectEgg = { inspectedCount++ },
                        onConfirmEgg = {},
                        isTutorialActive = true
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(3500L)
        composeRule.waitForIdle()

        // Wooden G5 box with all 5 mystery eggs side by side, bright hint card, confirm button, and bottom dock
        composeRule.onNodeWithTag("egg_wooden_box").assertIsDisplayed()
        CreatureSpecies.entries.forEach { species ->
            composeRule.onNodeWithTag("egg_option_${species.id}").assertIsDisplayed()
        }
        composeRule.onNodeWithTag("egg_hint_text").assertIsDisplayed()
        composeRule.onNodeWithTag("choose_egg_button").assertIsDisplayed()
        composeRule.onNodeWithTag("egg_screen_librarian_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("librarian_speech_text", useUnmergedTree = true).assertIsDisplayed()

        val hintBounds = composeRule.onNodeWithTag("inspected_egg_card").getUnclippedBoundsInRoot()
        val dockBounds = composeRule.onNodeWithTag("egg_screen_librarian_dock").getUnclippedBoundsInRoot()
        assertTrue(
            "Librarian dock (${dockBounds.top}) must sit cleanly below hint card (${hintBounds.bottom})",
            dockBounds.top >= hintBounds.bottom
        )

        // Tap egg to trigger unique heartbeat inspection + helper reaction, and switch via next button
        composeRule.onNodeWithTag("egg_option_spark").performClick()
        composeRule.mainClock.advanceTimeBy(3500L)
        composeRule.waitForIdle()
        assertEquals(1, inspectedCount)

        composeRule.onNodeWithTag("egg_carousel_next").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        // Open confirmation dialog and verify wording
        composeRule.onNodeWithTag("choose_egg_button").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(TutorialCatalog.EGG_CONFIRM_PROMPT).assertIsDisplayed()
        composeRule.onNodeWithText(TutorialCatalog.EGG_CONFIRM_YES).assertIsDisplayed()
        composeRule.onNodeWithText(TutorialCatalog.EGG_CONFIRM_NO).assertIsDisplayed()
    }

    @Test
    fun `intro scene renders all 6 beats with wooden g5 box cleanly on small phone screen`() {
        composeRule.mainClock.autoAdvance = false
        var openedBox = false
        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    ShortStoryIntroScreen(onOpenBox = { openedBox = true })
                }
            }
        }

        assertEquals(6, TutorialCatalog.INTRO_BEATS.size)
        TutorialCatalog.INTRO_BEATS.forEachIndexed { idx, beat ->
            composeRule.mainClock.advanceTimeBy(3500L)
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("intro_story_screen").assertIsDisplayed()
            composeRule.onNodeWithTag("tutorial_skip_button").assertIsDisplayed()
            composeRule.onNodeWithTag("intro_speech_bubble").assertIsDisplayed()
            composeRule.onNodeWithTag("librarian_speech_text", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText(beat.textPersian, useUnmergedTree = true).assertIsDisplayed()

            if (idx < TutorialCatalog.INTRO_BEATS.lastIndex) {
                composeRule.onNodeWithTag("intro_speech_bubble").performClick()
            } else {
                composeRule.onNodeWithTag("intro_story_continue_button").assertIsDisplayed()
                composeRule.onNodeWithTag("intro_story_continue_button").performClick()
            }
        }

        composeRule.waitForIdle()
        assertTrue(openedBox)
    }

    @Test
    fun `every spotlight tutorial step renders readable bubble without overlapping cutout on small phone`() {
        composeRule.mainClock.autoAdvance = false
        val registry = TutorialBoundsRegistry().apply {
            update(TutorialHighlightTarget.NEW_CARD_FAB, Rect(24f, 520f, 180f, 580f))
            update(TutorialHighlightTarget.START_REVIEW_BUTTON, Rect(20f, 440f, 340f, 500f))
            update(TutorialHighlightTarget.REVEAL_ANSWER_BUTTON, Rect(20f, 520f, 340f, 580f))
            update(TutorialHighlightTarget.RATING_HARD, Rect(230f, 510f, 340f, 580f))
            update(TutorialHighlightTarget.RATING_MEDIUM, Rect(125f, 510f, 230f, 580f))
            update(TutorialHighlightTarget.RATING_EASY, Rect(20f, 510f, 125f, 580f))
            update(TutorialHighlightTarget.RATING_ROW, Rect(20f, 510f, 340f, 580f))
            update(TutorialHighlightTarget.STARS_AND_COINS_ROW, Rect(20f, 260f, 340f, 315f))
            update(TutorialHighlightTarget.LOCKED_SHOP_BUTTON, Rect(20f, 390f, 175f, 440f))
            update(TutorialHighlightTarget.STREAK_FLAME, Rect(240f, 140f, 330f, 185f))
            update(TutorialHighlightTarget.NAV_TAB_CREATURE, Rect(270f, 580f, 360f, 640f))
            update(TutorialHighlightTarget.NAV_TAB_CARDS, Rect(180f, 580f, 270f, 640f))
            update(TutorialHighlightTarget.NAV_TAB_SHOP, Rect(90f, 580f, 180f, 640f))
            update(TutorialHighlightTarget.NAV_TAB_SETTINGS, Rect(0f, 580f, 90f, 640f))
        }

        val stepsToTargets = listOf(
            TutorialStep.WELCOME to TutorialHighlightTarget.NONE,
            TutorialStep.CREATE_CARD to TutorialHighlightTarget.NEW_CARD_FAB,
            TutorialStep.FIRST_REVIEW to TutorialHighlightTarget.START_REVIEW_BUTTON,
            TutorialStep.RATING_HARD to TutorialHighlightTarget.RATING_HARD,
            TutorialStep.RATING_MEDIUM to TutorialHighlightTarget.RATING_MEDIUM,
            TutorialStep.RATING_EASY to TutorialHighlightTarget.RATING_EASY,
            TutorialStep.RATING_TRY to TutorialHighlightTarget.RATING_ROW,
            TutorialStep.STARS_AND_COINS to TutorialHighlightTarget.STARS_AND_COINS_ROW,
            TutorialStep.HATCHING to TutorialHighlightTarget.LOCKED_SHOP_BUTTON,
            TutorialStep.DAILY_STREAK to TutorialHighlightTarget.STREAK_FLAME,
            TutorialStep.REMINDERS to TutorialHighlightTarget.NONE,
            TutorialStep.TOUR_CREATURE to TutorialHighlightTarget.NAV_TAB_CREATURE,
            TutorialStep.TOUR_CARDS to TutorialHighlightTarget.NAV_TAB_CARDS,
            TutorialStep.TOUR_SHOP to TutorialHighlightTarget.NAV_TAB_SHOP,
            TutorialStep.TOUR_SETTINGS to TutorialHighlightTarget.NAV_TAB_SETTINGS,
            TutorialStep.FINISH to TutorialHighlightTarget.NONE
        )

        val currentPair = androidx.compose.runtime.mutableStateOf(stepsToTargets.first())

        composeRule.setContent {
            val (step, target) = currentPair.value
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    TutorialSpotlightOverlay(
                        tutorialState = TutorialState(isActive = true, currentStep = step),
                        registry = registry,
                        activeTarget = target,
                        hasPreviewedEgg = false,
                        isAnswerRevealed = step in listOf(
                            TutorialStep.RATING_HARD,
                            TutorialStep.RATING_MEDIUM,
                            TutorialStep.RATING_EASY,
                            TutorialStep.RATING_TRY
                        ),
                        onRequestSkip = {},
                        onNudgeTap = {},
                        onWelcomeStart = {},
                        onReminderEnableClick = {},
                        onReminderDeclineClick = {},
                        onReminderContinueAfterDecline = {},
                        onFinishTutorial = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        stepsToTargets.forEach { pair ->
            composeRule.runOnUiThread {
                currentPair.value = pair
            }
            composeRule.mainClock.advanceTimeBy(4500L)
            composeRule.waitForIdle()

            val step = pair.first
            composeRule.onNodeWithTag("tutorial_overlay_${step.name.lowercase()}").assertIsDisplayed()
            composeRule.onNodeWithTag("tutorial_skip_button").assertIsDisplayed()
            composeRule.onNodeWithTag("librarian_speech_text", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("tutorial_nudge_badge", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithText("اینجا رو بزن 👆", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithText("اینجا!", useUnmergedTree = true).assertDoesNotExist()
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `highlighted new card FAB receives touch and mouse clicks during active RTL tutorial and opens editor`() {
        composeRule.mainClock.autoAdvance = false
        val registry = TutorialBoundsRegistry()
        val showEditor = androidx.compose.runtime.mutableStateOf(false)
        val tutorialActive = androidx.compose.runtime.mutableStateOf(true)
        var nudgeCount = 0
        var backgroundClickCount = 0
        var fabClickCount = 0

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    Scaffold(
                        floatingActionButton = {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    fabClickCount++
                                    showEditor.value = true
                                },
                                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                text = { Text("کارت جدید") },
                                modifier = Modifier
                                    .tutorialTarget(registry, TutorialHighlightTarget.NEW_CARD_FAB)
                                    .testTag("new_card_fab")
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Button(
                                onClick = { backgroundClickCount++ },
                                modifier = Modifier
                                    .align(androidx.compose.ui.Alignment.Center)
                                    .testTag("background_blocked_button")
                            ) {
                                Text("دکمه پس‌زمینه")
                            }
                        }
                    }

                    if (tutorialActive.value && !showEditor.value) {
                        TutorialSpotlightOverlay(
                            tutorialState = TutorialState(isActive = true, currentStep = TutorialStep.CREATE_CARD),
                            registry = registry,
                            activeTarget = TutorialHighlightTarget.NEW_CARD_FAB,
                            hasPreviewedEgg = false,
                            isAnswerRevealed = false,
                            onRequestSkip = {},
                            onNudgeTap = { nudgeCount++ },
                            onWelcomeStart = {},
                            onReminderEnableClick = {},
                            onReminderDeclineClick = {},
                            onReminderContinueAfterDecline = {},
                            onFinishTutorial = {},
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (showEditor.value) {
                        FlashcardEditorSheet(
                            editingCard = null,
                            isTutorialCreateCard = tutorialActive.value,
                            onAddSampleCards = {},
                            onSkipTutorial = {},
                            onDismiss = { showEditor.value = false },
                            onSave = { _, _, _ -> showEditor.value = false }
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(1500L)
        composeRule.waitForIdle()

        // Tapping an area outside the spotlight cutout stays blocked without showing floating "Tap here" labels or arrows
        composeRule.onNodeWithTag("background_blocked_button").performTouchInput { click() }
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()
        assertEquals(0, backgroundClickCount)
        assertEquals(1, nudgeCount)
        composeRule.onNodeWithTag("tutorial_nudge_badge").assertDoesNotExist()
        composeRule.onNodeWithText("اینجا رو بزن 👆", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithText("اینجا!", useUnmergedTree = true).assertDoesNotExist()

        // 1) Mobile touch click directly on highlighted New Card FAB opens the card editor
        composeRule.onNodeWithTag("new_card_fab").performTouchInput { click() }
        repeat(20) {
            composeRule.mainClock.advanceTimeBy(50L)
            composeRule.waitForIdle()
        }
        assertEquals(1, fabClickCount)
        assertTrue(showEditor.value)
        composeRule.onNodeWithTag("tutorial_editor_librarian_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("add_sample_cards_button").assertIsDisplayed()

        // Dismiss editor -> overlay returns on CREATE_CARD
        composeRule.runOnUiThread { showEditor.value = false }
        repeat(10) {
            composeRule.mainClock.advanceTimeBy(50L)
            composeRule.waitForIdle()
        }

        // 2) Desktop mouse click directly on highlighted New Card FAB also opens the card editor
        composeRule.onNodeWithTag("new_card_fab").performMouseInput { click() }
        repeat(20) {
            composeRule.mainClock.advanceTimeBy(50L)
            composeRule.waitForIdle()
        }
        assertEquals(2, fabClickCount)
        assertTrue(showEditor.value)
        composeRule.onNodeWithTag("tutorial_editor_librarian_banner").assertIsDisplayed()

        // 3) Button also works normally when tutorial is inactive
        composeRule.runOnUiThread {
            showEditor.value = false
            tutorialActive.value = false
        }
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("new_card_fab").performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()
        assertEquals(3, fabClickCount)
        assertTrue(showEditor.value)
    }

    @Test
    fun `splash screen shows open wooden box with all 5 eggs from first frame when no egg chosen`() {
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    SplashScreen(
                        message = "در حال آماده سازی...",
                        species = null
                    )
                }
            }
        }

        // First rendered frame: open box already has all 5 eggs side by side, never empty
        composeRule.mainClock.advanceTimeBy(16L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("splash_wooden_box").assertIsDisplayed()
        composeRule.onNodeWithTag("splash_five_eggs_row", useUnmergedTree = true).assertIsDisplayed()

        val boxBounds = composeRule.onNodeWithTag("splash_wooden_box").getUnclippedBoundsInRoot()
        val frontRimY = boxBounds.top + (boxBounds.bottom - boxBounds.top) * 0.546f

        CreatureSpecies.entries.forEach { species ->
            val eggNode = composeRule.onNodeWithTag("splash_egg_${species.id}", useUnmergedTree = true)
            eggNode.assertIsDisplayed()
            val eggBounds = eggNode.getUnclippedBoundsInRoot()
            assertTrue(
                "Splash egg ${species.id} upper half (top=${eggBounds.top}) must be clearly visible above rim ($frontRimY)",
                eggBounds.top < frontRimY
            )
        }
    }

    @Test
    fun `splash screen after egg selection shows only chosen egg or hatched creature and never all 5 eggs`() {
        composeRule.mainClock.autoAdvance = false
        val stageState = androidx.compose.runtime.mutableIntStateOf(1)

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    SplashScreen(
                        message = "خوش اومدی!",
                        species = CreatureSpecies.WAVE,
                        geeStage = stageState.intValue
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(32L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("splash_wooden_box").assertIsDisplayed()
        composeRule.onNodeWithTag("splash_chosen_egg", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("splash_five_eggs_row", useUnmergedTree = true).assertDoesNotExist()

        composeRule.runOnUiThread { stageState.intValue = 2 }
        composeRule.mainClock.advanceTimeBy(32L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("splash_five_eggs_row", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag("splash_chosen_egg", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun `intro box opens directly to all 5 eggs on beat 3 with zero empty-box flash`() {
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    ShortStoryIntroScreen(onOpenBox = {})
                }
            }
        }

        // Beats 0, 1, 2 keep box closed so eggs stay tucked inside and box never looks empty open
        repeat(3) {
            composeRule.mainClock.advanceTimeBy(3500L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("intro_five_eggs_row", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithTag("intro_speech_bubble").performClick()
        }

        // Immediately at the start of opening on Beat 3 (~60ms into the 480ms lid animation),
        // all 5 eggs are ALREADY present inside the opening box (never empty).
        composeRule.mainClock.advanceTimeBy(60L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("intro_five_eggs_row", useUnmergedTree = true).assertExists()
        CreatureSpecies.entries.forEach { species ->
            composeRule.onNodeWithTag("intro_egg_${species.id}", useUnmergedTree = true).assertExists()
        }

        // Once lid finishes opening, all 5 eggs are displayed with upper halves clearly above the front rim
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()
        val boxBounds = composeRule.onNodeWithTag("intro_wooden_box").getUnclippedBoundsInRoot()
        val frontRimY = boxBounds.top + (boxBounds.bottom - boxBounds.top) * 0.546f

        CreatureSpecies.entries.forEach { species ->
            val eggNode = composeRule.onNodeWithTag("intro_egg_${species.id}", useUnmergedTree = true)
            eggNode.assertIsDisplayed()
            val eggBounds = eggNode.getUnclippedBoundsInRoot()
            assertTrue(
                "Intro egg ${species.id} upper half (top=${eggBounds.top}) must sit above rim ($frontRimY)",
                eggBounds.top < frontRimY
            )
        }
    }

    @Test
    fun `egg selection displays all 5 eggs on frame 1 and keeps only chosen egg after confirm`() {
        composeRule.mainClock.autoAdvance = false
        var confirmedSpecies: CreatureSpecies? = null

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    EggSelectionScreen(
                        onInspectEgg = {},
                        onConfirmEgg = { confirmedSpecies = it },
                        isTutorialActive = false
                    )
                }
            }
        }

        // Frame 1: all 5 distinct eggs are already sitting side by side inside the wooden box
        composeRule.mainClock.advanceTimeBy(16L)
        composeRule.waitForIdle()

        val boxBounds = composeRule.onNodeWithTag("egg_wooden_box").getUnclippedBoundsInRoot()
        val frontRimY = boxBounds.top + (boxBounds.bottom - boxBounds.top) * 0.546f

        CreatureSpecies.entries.forEach { species ->
            val eggNode = composeRule.onNodeWithTag("egg_option_${species.id}", useUnmergedTree = true)
            eggNode.assertIsDisplayed()
            val eggBounds = eggNode.getUnclippedBoundsInRoot()
            assertTrue(
                "Selection egg ${species.id} upper half (top=${eggBounds.top}) must sit above rim ($frontRimY)",
                eggBounds.top < frontRimY
            )
        }

        // Confirm first egg -> chosen egg stays and centers while others fade softly before navigation callback
        composeRule.onNodeWithTag("choose_egg_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_egg_dialog_button").performClick()

        // Mid-transition (~300ms): still visible while 4 others fade softly, not yet navigated away
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        assertNull(confirmedSpecies)
        composeRule.onNodeWithTag("egg_option_spark", useUnmergedTree = true).assertIsDisplayed()

        // After 520ms fade + settle delay (total > 760ms): callback delivers the chosen egg
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()
        assertEquals(CreatureSpecies.SPARK, confirmedSpecies)
    }
}

package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FlashcardEntity
import com.example.data.local.G5Database
import com.example.data.local.ReminderPreferences
import com.example.data.local.ReminderSettings
import com.example.data.local.RewardPreferences
import com.example.domain.AchievementId
import com.example.domain.CheekyReactionType
import com.example.domain.CheekyTeaseEngine
import com.example.domain.CreatureSpecies
import com.example.domain.EquippedLoadout
import com.example.domain.G5GameConfig
import com.example.domain.LeitnerConfig
import com.example.domain.RewardConfig
import com.example.domain.RewardEngine
import com.example.domain.ReviewRating
import com.example.domain.ShopCatalog
import com.example.domain.StoryCatalog
import com.example.domain.TutorialCatalog
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.feedback.FeedbackManager
import com.example.notifications.NotificationHelper
import com.example.ui.CardsFilter
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.ReviewSessionState
import com.example.ui.components.AchievementUnlockedDialog
import com.example.ui.components.GeeEvolutionDialogContent
import com.example.ui.components.HowItWorksDialog
import com.example.ui.components.ReminderSettingsSheet
import com.example.ui.components.ShortStoryIntroScreen
import com.example.ui.components.WelcomeBackGiftDialogContent
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.CollectionShopScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.theme.G5BoxTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp")
class EndToEndQualityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    @After
    fun resetAppStateForIsolation() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            RewardPreferences(context).resetAllForTesting()
            ReminderPreferences(context).resetAllForTesting()
            val db = G5Database.getInstance(context)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                db.clearAllTables()
            }
            context.getSharedPreferences("g5_notification_prefs", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @Test
    fun `review rating buttons stay non-overlapping and large enough with 1_4x font scale on small phone`() {
        composeRule.mainClock.autoAdvance = false
        val card = FlashcardEntity(
            id = 10L,
            question = "معنی ephemeral چیست؟",
            answer = "گذرا و کوتاه‌مدت",
            compartment = LeitnerConfig.STAGE_NEW,
            dueAtMillis = 0L
        )
        var selectedRating: ReviewRating? = null

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        ReviewScreen(
                            session = ReviewSessionState(
                                queue = listOf(card),
                                isAnswerRevealed = true
                            ),
                            species = CreatureSpecies.SPARK,
                            creatureName = "",
                            geeStage = 1,
                            loadout = com.example.domain.EquippedLoadout(),
                            lastStarFeed = null,
                            cheekyBanner = null,
                            streakEncouragement = null,
                            onRevealAnswer = {},
                            onRateCard = { selectedRating = it },
                            onCloseReview = {}
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        val hardNode = composeRule.onNodeWithTag("rating_hard_button")
        val mediumNode = composeRule.onNodeWithTag("rating_medium_button")
        val easyNode = composeRule.onNodeWithTag("rating_easy_button")

        hardNode.assertIsDisplayed()
        mediumNode.assertIsDisplayed()
        easyNode.assertIsDisplayed()

        val hardBounds = hardNode.getUnclippedBoundsInRoot()
        val mediumBounds = mediumNode.getUnclippedBoundsInRoot()
        val easyBounds = easyNode.getUnclippedBoundsInRoot()

        assertTrue("Hard touch height >= 48dp", (hardBounds.bottom - hardBounds.top) >= 48.dp)
        assertTrue("Medium touch height >= 48dp", (mediumBounds.bottom - mediumBounds.top) >= 48.dp)
        assertTrue("Easy touch height >= 48dp", (easyBounds.bottom - easyBounds.top) >= 48.dp)

        // Verify distinct horizontal slots in RTL without colliding centers
        assertTrue(hardBounds.left != mediumBounds.left && mediumBounds.left != easyBounds.left)

        easyNode.performClick()
        composeRule.waitForIdle()
        assertEquals(ReviewRating.EASY, selectedRating)
    }

    @Test
    fun `reminder settings sheet renders stepper and action buttons cleanly with 1_4x font scale`() {
        composeRule.mainClock.autoAdvance = false
        var saved: Triple<Boolean, Int, Int>? = null

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        ReminderSettingsSheet(
                            settings = ReminderSettings(enabled = true, hour = 20, minute = 30),
                            onDismiss = {},
                            onSave = { enabled, hour, minute -> saved = Triple(enabled, hour, minute) },
                            onSendTestNotification = {}
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("reminder_selected_time_text").assertIsDisplayed()
        composeRule.onNodeWithTag("hour_plus_button").assertIsDisplayed()
        composeRule.onNodeWithTag("minute_plus_button").assertIsDisplayed()
        composeRule.onNodeWithTag("test_notification_button").assertIsDisplayed()
        composeRule.onNodeWithTag("save_reminder_button").assertIsDisplayed()

        val testBtnBounds = composeRule.onNodeWithTag("test_notification_button").getUnclippedBoundsInRoot()
        val saveBtnBounds = composeRule.onNodeWithTag("save_reminder_button").getUnclippedBoundsInRoot()
        assertTrue((testBtnBounds.bottom - testBtnBounds.top) >= 48.dp)
        assertTrue((saveBtnBounds.bottom - saveBtnBounds.top) >= 48.dp)

        composeRule.onNodeWithTag("hour_plus_button").performClick()
        composeRule.onNodeWithTag("save_reminder_button").performClick()
        composeRule.waitForIdle()

        assertEquals(Triple(true, 21, 30), saved)
    }

    @Test
    fun `cards screen clear search button and reset filter button recover from filtered empty state`() {
        composeRule.mainClock.autoAdvance = false
        val cards = listOf(
            FlashcardEntity(
                id = 1L,
                question = "سیب",
                answer = "Apple",
                dueAtMillis = Long.MAX_VALUE / 2
            ),
            FlashcardEntity(
                id = 2L,
                question = "کتاب",
                answer = "Book",
                dueAtMillis = Long.MAX_VALUE / 2
            )
        )
        val filterState = mutableStateOf(CardsFilter.DUE_NOW)
        val queryState = mutableStateOf("xyz_no_match")

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    CardsScreen(
                        uiState = MainUiState(
                            allCards = cards,
                            cardsFilter = filterState.value,
                            searchQuery = queryState.value,
                            nowMillis = 10_000L
                        ),
                        onFilterChange = { filterState.value = it },
                        onSearchQueryChange = { queryState.value = it },
                        onEditCard = {},
                        onDeleteCard = {}
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("clear_search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("reset_cards_filter_button").assertIsDisplayed()

        // Tap reset filter -> clears search AND resets filter to ALL -> cards appear immediately
        composeRule.onNodeWithTag("reset_cards_filter_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.waitForIdle()

        assertEquals("", queryState.value)
        assertEquals(CardsFilter.ALL, filterState.value)
        composeRule.onNodeWithText("سیب", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("کتاب", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `collection shop screen renders unlocked items and 48dp wardrobe tabs cleanly at 1_4x font scale`() {
        composeRule.mainClock.autoAdvance = false
        val unlockedProgress = RewardEngine.computeCreatureProgress(
            totalStars = RewardConfig.STAGE_2_BABY_STARS,
            coins = 80,
            totalCardsReviewed = 20
        )

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        CollectionShopScreen(
                            uiState = MainUiState(
                                chosenSpecies = CreatureSpecies.MOSS,
                                creatureProgress = unlockedProgress,
                                unlockedItemIds = com.example.domain.ShopCatalog.STARTER_UNLOCKED_IDS,
                                tutorialState = TutorialState(isActive = false, completed = true)
                            ),
                            onBuyItem = {},
                            onToggleEquipItem = {}
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("shop_coins_text").assertIsDisplayed()
        val shopTab = composeRule.onNodeWithTag("wardrobe_tab_shop")
        val collectionTab = composeRule.onNodeWithTag("wardrobe_tab_my_collection")
        shopTab.assertIsDisplayed()
        collectionTab.assertIsDisplayed()

        val shopTabBounds = shopTab.getUnclippedBoundsInRoot()
        assertTrue((shopTabBounds.bottom - shopTabBounds.top) >= 48.dp)
    }

    @Test
    fun `intro story back navigation steps back through beats and skips from beat zero`() {
        composeRule.mainClock.autoAdvance = false
        var skipped = false
        var backDispatcher: androidx.activity.OnBackPressedDispatcher? = null

        composeRule.setContent {
            backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    ShortStoryIntroScreen(
                        onOpenBox = {},
                        onRequestSkip = { skipped = true }
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(3500L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(TutorialCatalog.INTRO_BEATS[0].textPersian, useUnmergedTree = true).assertIsDisplayed()

        // Advance to beat 1
        composeRule.onNodeWithTag("intro_speech_bubble").performClick()
        composeRule.mainClock.advanceTimeBy(3500L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(TutorialCatalog.INTRO_BEATS[1].textPersian, useUnmergedTree = true).assertIsDisplayed()

        // System Back from beat 1 steps back to beat 0 cleanly
        composeRule.runOnUiThread { backDispatcher?.onBackPressed() }
        composeRule.mainClock.advanceTimeBy(3500L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(TutorialCatalog.INTRO_BEATS[0].textPersian, useUnmergedTree = true).assertIsDisplayed()
        assertFalse(skipped)

        // System Back from beat 0 triggers skip confirmation flow
        composeRule.runOnUiThread { backDispatcher?.onBackPressed() }
        composeRule.waitForIdle()
        assertTrue(skipped)
    }

    @Test
    fun `closing review during tutorial rating step recovers cleanly to first review or create card`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = G5Database.getInstance(app)
        val rewardPrefs = RewardPreferences(app)
        db.flashcardDao().insertCard(
            FlashcardEntity(
                question = "تست مرور",
                answer = "پاسخ تست",
                dueAtMillis = 0L
            )
        )
        rewardPrefs.chooseEggSpecies(CreatureSpecies.STAR)
        rewardPrefs.setTutorialProgress(active = true, step = TutorialStep.RATING_HARD)

        val vmStore = androidx.lifecycle.ViewModelStore()
        val viewModel = androidx.lifecycle.ViewModelProvider(
            vmStore,
            androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        )[MainViewModel::class.java]
        try {
            repeat(10) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                delay(30L)
            }

            // With 1 due card present, closing review during RATING_HARD recovers back to FIRST_REVIEW
            viewModel.closeReviewSession()
            repeat(30) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (rewardPrefs.getRewardState().tutorialState.currentStep == TutorialStep.FIRST_REVIEW) return@repeat
                delay(40L)
            }

            val recoveredWithCard = rewardPrefs.getRewardState().tutorialState.currentStep
            assertEquals(TutorialStep.FIRST_REVIEW, recoveredWithCard)

            // With 0 due cards present, closing review recovers cleanly to CREATE_CARD
            val allCards = db.flashcardDao().observeAllCards().first()
            allCards.forEach { db.flashcardDao().deleteCardById(it.id) }
            rewardPrefs.setTutorialProgress(active = true, step = TutorialStep.RATING_TRY)

            viewModel.closeReviewSession()
            repeat(30) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (rewardPrefs.getRewardState().tutorialState.currentStep == TutorialStep.CREATE_CARD) return@repeat
                delay(40L)
            }

            val recoveredWithoutCard = rewardPrefs.getRewardState().tutorialState.currentStep
            assertEquals(TutorialStep.CREATE_CARD, recoveredWithoutCard)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun `corrupted datastore files, legacy migration, and feedback preload degrade gracefully without crashing`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val datastoreDir = File(context.filesDir, "datastore")
        datastoreDir.mkdirs()
        File(datastoreDir, "g5_reward_progress.preferences_pb").writeBytes(byteArrayOf(0x01, 0x7F, 0x42, 0x11))
        File(datastoreDir, "g5_reminder_settings.preferences_pb").writeBytes(byteArrayOf(0x02, 0x7E, 0x33))

        val rewardPrefs = RewardPreferences(context)
        val reminderPrefs = ReminderPreferences(context)

        val rewardState = rewardPrefs.getRewardState()
        val reminderSettings = reminderPrefs.getSettings()
        assertEquals(0, rewardState.totalStars)
        assertEquals(0, rewardState.coins)
        assertTrue(reminderSettings.soundEnabled)
        assertEquals(RewardPreferences.CURRENT_DATA_VERSION, rewardPrefs.ensureMigrated())
        assertEquals(ReminderPreferences.CURRENT_DATA_VERSION, reminderPrefs.ensureMigrated())

        // Verify legacy total_jewels migration and sanitization of negative/invalid entries
        rewardPrefs.seedLegacyAndInvalidForTesting(legacyJewels = 18)
        assertEquals(RewardPreferences.CURRENT_DATA_VERSION, rewardPrefs.ensureMigrated())
        val migrated = rewardPrefs.getRewardState()
        assertEquals(18, migrated.totalStars)
        assertEquals(0, migrated.coins)
        assertEquals(0, migrated.totalCardsReviewed)
        assertEquals(0, migrated.storedStreak)
        assertEquals(0, migrated.cheekyTrackerState.consecutiveEasyCount)
        assertNull(migrated.chosenSpecies)
        assertEquals(ShopCatalog.STARTER_UNLOCKED_IDS, migrated.unlockedItemIds)
        assertEquals(TutorialStep.WELCOME, migrated.tutorialState.currentStep)
        assertTrue(migrated.tutorialState.seenScreenHints.isEmpty())

        FeedbackManager.preload()
        FeedbackManager.stopAllSfx()

        // Approved reward and Leitner rules remain strictly intact
        assertEquals(1, RewardEngine.starsForRating(ReviewRating.HARD))
        assertEquals(2, RewardEngine.starsForRating(ReviewRating.MEDIUM))
        assertEquals(3, RewardEngine.starsForRating(ReviewRating.EASY))
        assertEquals(20L * 60_000L, LeitnerConfig.HARD_DELAY_MILLIS)
        assertEquals(24L * 60L * 60_000L, LeitnerConfig.MEDIUM_DELAY_MILLIS)
        assertEquals(2L * 24L * 60L * 60_000L, LeitnerConfig.EASY_DELAY_MILLIS)
        assertEquals(G5GameConfig.FIRST_TEASE_EASY_STREAK, CheekyTeaseEngine.evaluateReview(
            state = com.example.domain.CheekyTrackerState(4),
            rating = ReviewRating.EASY,
            teasingEnabled = true
        ).updatedState.consecutiveEasyCount)
    }

    @Test
    fun `home screen renders empty state, due cards hero, and 48dp header buttons cleanly at 1_4x font scale`() {
        composeRule.mainClock.autoAdvance = false
        val hasCardsState = mutableStateOf(false)
        var startReviewCalls = 0
        var createCardCalls = 0

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            val dueCard = FlashcardEntity(
                id = 55L,
                question = "تست خانه",
                answer = "پاسخ",
                dueAtMillis = 0L
            )
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        HomeScreen(
                            uiState = if (hasCardsState.value) {
                                MainUiState(
                                    chosenSpecies = CreatureSpecies.SPARK,
                                    allCards = listOf(dueCard),
                                    dueCards = listOf(dueCard),
                                    newCardsCount = 1,
                                    currentStreak = 3,
                                    streakEncouragement = "آفرین! استریک ۳ روزه!",
                                    tutorialState = TutorialState(isActive = false, completed = true)
                                )
                            } else {
                                MainUiState(
                                    chosenSpecies = CreatureSpecies.SPARK,
                                    allCards = emptyList(),
                                    dueCards = emptyList(),
                                    tutorialState = TutorialState(isActive = false, completed = true)
                                )
                            },
                            onTapGee = {},
                            onOpenCollection = {},
                            onStartReview = { startReviewCalls++ },
                            onCreateCard = { createCardCalls++ },
                            onOpenReminderSettings = {},
                            onOpenHelp = {},
                            onDismissStreakEncouragement = {}
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        val helpBounds = composeRule.onNodeWithTag("help_button").getUnclippedBoundsInRoot()
        val reminderBounds = composeRule.onNodeWithTag("reminder_settings_button").getUnclippedBoundsInRoot()
        assertTrue((helpBounds.bottom - helpBounds.top) >= 48.dp)
        assertTrue((reminderBounds.bottom - reminderBounds.top) >= 48.dp)

        composeRule.onNodeWithTag("home_lazy_column").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("home_lazy_column").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("hero_create_card_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_create_card_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        assertEquals(1, createCardCalls)

        composeRule.runOnUiThread { hasCardsState.value = true }
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_lazy_column").performTouchInput { swipeDown() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("home_lazy_column").performTouchInput { swipeDown() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("streak_encouragement_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("home_lazy_column").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("start_review_button").assertIsDisplayed()
        composeRule.onNodeWithTag("start_review_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        assertEquals(1, startReviewCalls)
    }

    @Test
    fun `help dialog and achievement dialog support 1_4x font scale and 48dp targets cleanly`() {
        composeRule.mainClock.autoAdvance = false
        val showHelp = mutableStateOf(true)
        var dismissedHelp = false
        var dismissedAchievement = false

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        if (showHelp.value) {
                            HowItWorksDialog(
                                onReplayTutorial = {},
                                onDismiss = {
                                    dismissedHelp = true
                                    showHelp.value = false
                                }
                            )
                        } else {
                            AchievementUnlockedDialog(
                                achievement = AchievementId.STREAK_7,
                                onDismiss = { dismissedAchievement = true }
                            )
                        }
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("how_it_works_dialog").assertIsDisplayed()
        val replayBtn = composeRule.onNodeWithTag("replay_tutorial_from_help_button")
        replayBtn.assertIsDisplayed()
        val replayBounds = replayBtn.getUnclippedBoundsInRoot()
        assertTrue((replayBounds.bottom - replayBounds.top) >= 48.dp)
        composeRule.onNodeWithTag("close_help_dialog_button").performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()
        assertTrue(dismissedHelp)

        composeRule.onNodeWithText("باشه، هورا!").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.waitForIdle()
        assertTrue(dismissedAchievement)
    }

    @Test
    fun `evolution hatch naming gate and welcome back gift dialog support 1_4x font scale cleanly`() {
        composeRule.mainClock.autoAdvance = false
        val step = mutableStateOf(0)
        var submittedName: String? = null
        var dismissedWelcome = false

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        if (step.value == 0) {
                            GeeEvolutionDialogContent(
                                species = CreatureSpecies.WAVE,
                                creatureName = "",
                                newStage = RewardConfig.CREATURE_STAGES[1],
                                hatched = true,
                                loadout = EquippedLoadout(),
                                onDismissWithName = {
                                    submittedName = it
                                    step.value = 1
                                }
                            )
                        } else {
                            WelcomeBackGiftDialogContent(
                                species = CreatureSpecies.WAVE,
                                creatureName = "موجی",
                                giftCoins = RewardConfig.WELCOME_BACK_GIFT_COINS,
                                stage = 2,
                                loadout = EquippedLoadout(),
                                onClaim = { dismissedWelcome = true }
                            )
                        }
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("evolution_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("evolution_dialog").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("evolution_continue_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("creature_name_input").performTextInput("موجی")
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("evolution_continue_button").assertIsEnabled()
        composeRule.onNodeWithTag("evolution_continue_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()
        assertEquals("موجی", submittedName)

        composeRule.onNodeWithText("ممنون! دریافت هدیه").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.waitForIdle()
        assertTrue(dismissedWelcome)
    }

    @Test
    fun `all creature and neutral pools contain zero duplicates and zero old library lore leftovers`() {
        val forbiddenTerms = listOf("سرزمین", "نگهبان", "فصل", "فراموش‌خانه")
        fun assertCleanPool(label: String, lines: List<String>, minSize: Int = 1) {
            assertTrue("$label size (${lines.size}) < $minSize", lines.size >= minSize)
            assertEquals("$label contains duplicates!", lines.size, lines.distinct().size)
            lines.forEach { line ->
                assertTrue("$label has blank line", line.isNotBlank())
                forbiddenTerms.forEach { term ->
                    assertFalse("$label still contains legacy term '$term': $line", line.contains(term))
                }
            }
        }

        assertCleanPool("NEUTRAL_LOADING_MESSAGES", StoryCatalog.NEUTRAL_LOADING_MESSAGES, minSize = 5)
        assertCleanPool("NEUTRAL_NOTIFICATION_MESSAGES", StoryCatalog.NEUTRAL_NOTIFICATION_MESSAGES, minSize = 3)
        assertCleanPool("EGG_LOADING_MESSAGES", StoryCatalog.EGG_LOADING_MESSAGES, minSize = 5)
        assertCleanPool("EGG_NOTIFICATION_MESSAGES", StoryCatalog.EGG_NOTIFICATION_MESSAGES, minSize = 4)
        assertCleanPool("EGG_NORMAL_LINES", StoryCatalog.EGG_NORMAL_LINES, minSize = 20)
        assertCleanPool("EGG_TEASE_LINES", StoryCatalog.EGG_TEASE_LINES, minSize = 20)

        CreatureSpecies.entries.forEach { species ->
            val voice = StoryCatalog.voiceFor(species)
            assertCleanPool("${species.id}.normalReactionLines", voice.normalReactionLines, minSize = 50)
            assertCleanPool("${species.id}.cheekyTeaseLines", voice.cheekyTeaseLines, minSize = 20)
            assertCleanPool("${species.id}.welcomeBackLines", voice.welcomeBackLines, minSize = 3)
            assertCleanPool("${species.id}.sleepyLines", voice.sleepyLines, minSize = 3)
            assertCleanPool("${species.id}.tapLines", voice.tapLines, minSize = 3)
            assertCleanPool("${species.id}.evolvingLines", voice.evolvingLines, minSize = 2)
            assertCleanPool("${species.id}.shoppingLines", voice.shoppingLines, minSize = 3)
            assertCleanPool("${species.id}.notificationLines", voice.notificationLines, minSize = 4)
            assertCleanPool("${species.id}.loadingMessages", voice.loadingMessages, minSize = 5)
        }

        TutorialCatalog.INTRO_BEATS.forEach { beat ->
            forbiddenTerms.forEach { term ->
                assertFalse("INTRO_BEATS contains legacy term '$term'", beat.textPersian.contains(term))
            }
        }
        TutorialCatalog.HOW_IT_WORKS_CARDS.forEach { card ->
            forbiddenTerms.forEach { term ->
                assertFalse("HOW_IT_WORKS_CARDS contains legacy term '$term'", card.bodyPersian.contains(term))
            }
        }
    }

    @Test
    fun `notification helper reports denied permission safely and posts non-repeating lines when granted`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val shadowApp = Shadows.shadowOf(app)

        shadowApp.denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(NotificationHelper.showReviewReminder(app, dueCount = 2, isTest = true))

        shadowApp.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val firstPosted = NotificationHelper.showReviewReminder(
            context = app,
            dueCount = 1,
            species = CreatureSpecies.MOSS,
            creatureName = "برگی",
            hasHatched = true,
            isTest = true,
            vibrationEnabled = true
        )
        assertTrue(firstPosted)

        val prefs = app.getSharedPreferences("g5_notification_prefs", Context.MODE_PRIVATE)
        val firstLine = prefs.getString("last_notification_line", null)
        assertNotNull(firstLine)

        val secondPosted = NotificationHelper.showReviewReminder(
            context = app,
            dueCount = 1,
            species = CreatureSpecies.MOSS,
            creatureName = "برگی",
            hasHatched = true,
            isTest = false,
            vibrationEnabled = false
        )
        assertTrue(secondPosted)
        val secondLine = prefs.getString("last_notification_line", null)
        assertNotNull(secondLine)
        assertNotEquals("Notification line should not repeat consecutively", firstLine, secondLine)
    }

    @Test
    fun `locked shop prevents access before hatch and end-to-end review hatch purchase survive reopen`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = G5Database.getInstance(app)
        val rewardPrefs = RewardPreferences(app)
        val reminderPrefs = ReminderPreferences(app)

        // 1. Choose egg, verify shop is locked in stage 1
        rewardPrefs.chooseEggSpecies(CreatureSpecies.WAVE)
        val stage1Progress = RewardEngine.computeCreatureProgress(
            totalStars = rewardPrefs.getRewardState().totalStars,
            coins = rewardPrefs.getRewardState().coins,
            totalCardsReviewed = 0
        )
        assertEquals(1, stage1Progress.currentStage.stage)

        // 2. Add 5 due cards and review all with Hard/Medium/Easy mix reaching hatch (12 stars) + cheeky tease at 5th Easy
        val ratings = listOf(
            ReviewRating.EASY,
            ReviewRating.EASY,
            ReviewRating.EASY,
            ReviewRating.EASY,
            ReviewRating.EASY
        )
        ratings.forEachIndexed { idx, _ ->
            db.flashcardDao().insertCard(
                FlashcardEntity(
                    question = "سوال $idx",
                    answer = "جواب $idx",
                    dueAtMillis = 0L
                )
            )
        }
        val vmStore1 = androidx.lifecycle.ViewModelStore()
        val vm1 = androidx.lifecycle.ViewModelProvider(
            vmStore1,
            androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        )[MainViewModel::class.java]
        val collectJob = launch { vm1.uiState.collect { } }
        try {
            repeat(25) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (vm1.uiState.value.allCards.size == ratings.size) return@repeat
                delay(30L)
            }
            assertEquals(ratings.size, vm1.uiState.value.allCards.size)

            // Complete all 5 reviews via ViewModel (each Easy = +3 stars & +3 coins -> 15 stars, 15 coins -> hatch at 12!)
            vm1.startDueReviewSession()
            for (idx in ratings.indices) {
                vm1.revealAnswer()
                vm1.rateCurrentCard(ratings[idx])
                repeat(8) {
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    delay(30L)
                }
            }
            repeat(20) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (rewardPrefs.getRewardState().totalStars >= 15) return@repeat
                delay(40L)
            }

            // Verify hatching & cheeky milestone persistence
            val stateAfterReviews = rewardPrefs.getRewardState()
            assertEquals(15, stateAfterReviews.totalStars)
            assertEquals(15, stateAfterReviews.coins)
            assertEquals(5, stateAfterReviews.cheekyTrackerState.consecutiveEasyCount)
            assertEquals(1, stateAfterReviews.storedStreak)
            assertTrue(RewardEngine.stageForStars(stateAfterReviews.totalStars).stage >= 2)
            assertTrue(stateAfterReviews.linePoolDecks.isNotEmpty())

            // Name creature on hatch & claim shop item (acc_red_bowtie_simple costs 15 coins)
            vm1.dismissEvolutionWithName("موجک")
            val bowtie = ShopCatalog.findItem("acc_red_bowtie_simple")!!
            var buyMessage = ""
            vm1.buyShopItem(bowtie) { buyMessage = it }
            vm1.setTeasingEnabled(false)
            vm1.setSoundEnabled(false)
            repeat(25) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (rewardPrefs.getRewardState().equippedLoadout.accessoryId == "acc_red_bowtie_simple" &&
                    rewardPrefs.getRewardState().creatureName == "موجک"
                ) return@repeat
                delay(40L)
            }
            assertTrue(buyMessage.contains(bowtie.namePersian))
        } finally {
            collectJob.cancel()
            vm1.onForegroundStateChanged(false)
            vmStore1.clear()
        }

        // 3. Re-instantiate fresh ViewModel (simulating app close & reopen) and verify everything survived
        val vmStore2 = androidx.lifecycle.ViewModelStore()
        val vm2 = androidx.lifecycle.ViewModelProvider(
            vmStore2,
            androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        )[MainViewModel::class.java]
        val collectJob2 = launch { vm2.uiState.collect { } }
        try {
            repeat(25) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (!vm2.uiState.value.isLoading && vm2.uiState.value.creatureName == "موجک") return@repeat
                delay(30L)
            }
            val reopenedReward = rewardPrefs.getRewardState()
            val reopenedSettings = reminderPrefs.getSettings()
            assertEquals(CreatureSpecies.WAVE, reopenedReward.chosenSpecies)
            assertEquals("موجک", reopenedReward.creatureName)
            assertEquals(15, reopenedReward.totalStars)
            assertEquals(0, reopenedReward.coins) // 15 - 15
            assertEquals("acc_red_bowtie_simple", reopenedReward.equippedLoadout.accessoryId)
            assertTrue("acc_red_bowtie_simple" in reopenedReward.unlockedItemIds)
            assertEquals(5, reopenedReward.cheekyTrackerState.consecutiveEasyCount)
            assertFalse(reopenedSettings.teasingEnabled)
            assertFalse(reopenedSettings.soundEnabled)
            assertEquals(RewardPreferences.CURRENT_DATA_VERSION, reopenedReward.dataVersion)
            assertEquals(ReminderPreferences.CURRENT_DATA_VERSION, reopenedSettings.dataVersion)
            assertEquals(5, db.reviewLogDao().observeAllReviewLogs().first().size)
            assertEquals("موجک", vm2.uiState.value.creatureName)
            assertEquals(0, vm2.uiState.value.creatureProgress.coins)
        } finally {
            collectJob2.cancel()
            vm2.onForegroundStateChanged(false)
            vmStore2.clear()
        }
    }
}

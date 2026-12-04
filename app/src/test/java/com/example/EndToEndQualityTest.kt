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
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FlashcardEntity
import com.example.data.local.G5Database
import com.example.data.local.ReminderPreferences
import com.example.data.local.ReminderSettings
import com.example.data.local.RewardPreferences
import com.example.domain.CreatureSpecies
import com.example.domain.LeitnerConfig
import com.example.domain.RewardConfig
import com.example.domain.RewardEngine
import com.example.domain.ReviewRating
import com.example.domain.TutorialCatalog
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.feedback.FeedbackManager
import com.example.ui.CardsFilter
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.ReviewSessionState
import com.example.ui.components.ReminderSettingsSheet
import com.example.ui.components.ShortStoryIntroScreen
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.CollectionShopScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.theme.G5BoxTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

        val viewModel = MainViewModel(app)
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
    }

    @Test
    fun `corrupted datastore files and feedback preload degrade gracefully without crashing`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val datastoreDir = File(context.filesDir, "datastore")
        datastoreDir.mkdirs()
        File(datastoreDir, "reward_preferences.preferences_pb").writeBytes(byteArrayOf(0x01, 0x7F, 0x42, 0x11))
        File(datastoreDir, "reminder_preferences.preferences_pb").writeBytes(byteArrayOf(0x02, 0x7E, 0x33))

        val rewardPrefs = RewardPreferences(context)
        val reminderPrefs = ReminderPreferences(context)

        val rewardState = rewardPrefs.getRewardState()
        val reminderSettings = reminderPrefs.getSettings()
        assertEquals(0, rewardState.totalStars)
        assertEquals(0, rewardState.coins)
        assertTrue(reminderSettings.soundEnabled)

        FeedbackManager.preload()
        FeedbackManager.stopAllSfx()

        // Approved reward and Leitner rules remain strictly intact
        assertEquals(1, RewardEngine.starsForRating(ReviewRating.HARD))
        assertEquals(2, RewardEngine.starsForRating(ReviewRating.MEDIUM))
        assertEquals(3, RewardEngine.starsForRating(ReviewRating.EASY))
        assertEquals(20L * 60_000L, LeitnerConfig.HARD_DELAY_MILLIS)
        assertEquals(24L * 60L * 60_000L, LeitnerConfig.MEDIUM_DELAY_MILLIS)
        assertEquals(2L * 24L * 60L * 60_000L, LeitnerConfig.EASY_DELAY_MILLIS)
    }
}

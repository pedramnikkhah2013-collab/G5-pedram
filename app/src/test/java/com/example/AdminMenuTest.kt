package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ReminderSettings
import com.example.data.local.RewardPreferences
import com.example.domain.G5GameConfig
import com.example.domain.RewardEngine
import com.example.domain.ShopCatalog
import com.example.ui.components.AdminMenuDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.G5BoxTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdminMenuTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun accessCodeValidation_wrongCodeShowsFriendlyMessageOnly() {
        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(
                        settings = ReminderSettings(),
                        companionName = "جرقه",
                        onToggleSound = {},
                        onToggleVibration = {},
                        onToggleBgMusic = {},
                        onToggleTeasing = {},
                        onOpenReminderSettings = {},
                        onSendTestNotification = {}
                    )
                }
            }
        }

        // Scroll to access code section in settings list
        composeRule.onNodeWithTag("access_code_section").performScrollTo()

        // Initially no error message
        composeRule.onNodeWithTag("access_code_error_text").assertDoesNotExist()

        // Type wrong code (case sensitivity test)
        composeRule.onNodeWithTag("access_code_input").performScrollTo().performTextInput("anravagk11")
        composeRule.onNodeWithTag("access_code_submit_button").performScrollTo().performClick()

        // Verify friendly message
        composeRule.onNodeWithTag("access_code_error_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("کد درست نیست").assertIsDisplayed()
        // Admin dialog must NOT open
        composeRule.onNodeWithTag("admin_menu_dialog").assertDoesNotExist()
    }

    @Test
    fun accessCodeValidation_correctCodeOpensAdminMenuAndCanBeClosed() {
        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(
                        settings = ReminderSettings(),
                        companionName = "جرقه",
                        onToggleSound = {},
                        onToggleVibration = {},
                        onToggleBgMusic = {},
                        onToggleTeasing = {},
                        onOpenReminderSettings = {},
                        onSendTestNotification = {}
                    )
                }
            }
        }

        // Scroll to access code section
        composeRule.onNodeWithTag("access_code_section").performScrollTo()

        // Type exact code
        composeRule.onNodeWithTag("access_code_input").performScrollTo().performTextInput("aNRavaGk11")
        composeRule.onNodeWithTag("access_code_submit_button").performScrollTo().performClick()

        // Admin menu dialog opens
        composeRule.onNodeWithTag("admin_menu_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("منوی مدیریت").assertIsDisplayed()

        // Close button closes it
        composeRule.onNodeWithTag("admin_close_button").performClick()
        composeRule.onNodeWithTag("admin_menu_dialog").assertDoesNotExist()

        // Can be reopened again with correct code
        composeRule.onNodeWithTag("access_code_section").performScrollTo()
        composeRule.onNodeWithTag("access_code_input").performScrollTo().performTextInput("aNRavaGk11")
        composeRule.onNodeWithTag("access_code_submit_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("admin_menu_dialog").assertIsDisplayed()
    }

    @Test
    fun adminMenuDialog_uiButtonsAndInputsWorkCorrectly() {
        var addedStars = 0
        var setStars = 0
        var addedCoins = 0
        var setCoins = 0
        var setStage = 0
        var unlockedAll = false
        var resetItems = false

        composeRule.setContent {
            G5BoxTheme {
                AdminMenuDialog(
                    show = true,
                    onDismiss = {},
                    currentStars = 50,
                    currentCoins = 80,
                    currentStage = 2,
                    onAddStars = { amt, cb ->
                        addedStars = amt
                        cb("$amt ستاره اضافه شد ✅")
                    },
                    onSetStars = { total, cb ->
                        setStars = total
                        cb("مجموع ستاره‌ها روی $total تنظیم شد ✅")
                    },
                    onAddCoins = { amt, cb ->
                        addedCoins = amt
                        cb("$amt سکه اضافه شد ✅")
                    },
                    onSetCoins = { total, cb ->
                        setCoins = total
                        cb("مجموع سکه‌ها روی $total تنظیم شد ✅")
                    },
                    onSetStage = { st, cb ->
                        setStage = st
                        cb("سن موجود به مرحله $st تغییر یافت ✅")
                    },
                    onUnlockAllItems = { cb ->
                        unlockedAll = true
                        cb("همه‌ی آیتم‌ها باز شدند ✅")
                    },
                    onResetItems = { cb ->
                        resetItems = true
                        cb("آیتم‌ها به حالت عادی برگشتند ✅")
                    }
                )
            }
        }

        // Test quick stars button (+100)
        composeRule.onNodeWithTag("admin_stars_quick_100").performScrollTo().performClick()
        assertEquals(100, addedStars)
        composeRule.onNodeWithTag("admin_confirmation_message").assertIsDisplayed()

        // Test custom stars add
        composeRule.onNodeWithTag("admin_stars_add_input").performScrollTo().performTextInput("25")
        composeRule.onNodeWithTag("admin_stars_add_button").performScrollTo().performClick()
        assertEquals(25, addedStars)

        // Test stars set
        composeRule.onNodeWithTag("admin_stars_set_input").performScrollTo().performTextInput("500")
        composeRule.onNodeWithTag("admin_stars_set_button").performScrollTo().performClick()
        assertEquals(500, setStars)

        // Test quick coins (+10)
        composeRule.onNodeWithTag("admin_coins_quick_10").performScrollTo().performClick()
        assertEquals(10, addedCoins)

        // Test custom coins add
        composeRule.onNodeWithTag("admin_coins_add_input").performScrollTo().performTextInput("75")
        composeRule.onNodeWithTag("admin_coins_add_button").performScrollTo().performClick()
        assertEquals(75, addedCoins)

        // Test coins set
        composeRule.onNodeWithTag("admin_coins_set_input").performScrollTo().performTextInput("300")
        composeRule.onNodeWithTag("admin_coins_set_button").performScrollTo().performClick()
        assertEquals(300, setCoins)

        // Test stage buttons
        composeRule.onNodeWithTag("admin_stage_1_egg").performScrollTo().performClick()
        assertEquals(1, setStage)

        composeRule.onNodeWithTag("admin_stage_4_teen").performScrollTo().performClick()
        assertEquals(4, setStage)

        // Test shop buttons
        composeRule.onNodeWithTag("admin_unlock_all_items_button").performScrollTo().performClick()
        assertTrue(unlockedAll)

        composeRule.onNodeWithTag("admin_reset_items_button").performScrollTo().performClick()
        assertTrue(resetItems)
    }

    @Test
    fun rewardPreferences_adminOperationsPersistAndBehaveCorrectly() = runBlocking {
        val prefs = RewardPreferences(ApplicationProvider.getApplicationContext())
        prefs.resetAllForTesting()

        // 1. Initial state
        val initial = prefs.getRewardState()
        assertEquals(0, initial.totalStars)
        assertEquals(0, initial.coins)
        assertEquals(1, RewardEngine.stageForStars(initial.totalStars).stage)

        // 2. Add stars
        prefs.adminAddStars(50)
        val afterStars = prefs.getRewardState()
        assertEquals(50, afterStars.totalStars)

        // 3. Set stars directly
        prefs.adminSetStars(150)
        assertEquals(150, prefs.getRewardState().totalStars)

        // Negative numbers handled safely (never below 0)
        prefs.adminAddStars(-300)
        assertEquals(0, prefs.getRewardState().totalStars)

        // 4. Add & set coins
        prefs.adminAddCoins(200)
        assertEquals(200, prefs.getRewardState().coins)

        prefs.adminSetCoins(450)
        assertEquals(450, prefs.getRewardState().coins)

        prefs.adminAddCoins(-500)
        assertEquals(0, prefs.getRewardState().coins)

        // 5. Stage setting and automatic hatching
        // Stage 1 (Egg): 0 stars, stage 1, not hatched
        prefs.adminSetCreatureStage(1)
        var st = prefs.getRewardState()
        assertEquals(0, st.totalStars)
        var stageSpec = RewardEngine.stageForStars(st.totalStars)
        assertEquals(1, stageSpec.stage)
        assertFalse(stageSpec.stage >= 2)

        // Stage 2 (Baby): STAGE_2_BABY_STARS (12 stars), stage 2, hatched!
        prefs.adminSetCreatureStage(2)
        st = prefs.getRewardState()
        assertEquals(G5GameConfig.STAGE_2_BABY_STARS, st.totalStars)
        stageSpec = RewardEngine.stageForStars(st.totalStars)
        assertEquals(2, stageSpec.stage)
        assertTrue(stageSpec.stage >= 2)

        // Stage 3 (Kid)
        prefs.adminSetCreatureStage(3)
        st = prefs.getRewardState()
        assertEquals(G5GameConfig.STAGE_3_KID_STARS, st.totalStars)
        assertEquals(3, RewardEngine.stageForStars(st.totalStars).stage)

        // Stage 5 (Grown)
        prefs.adminSetCreatureStage(5)
        st = prefs.getRewardState()
        assertEquals(G5GameConfig.STAGE_5_GROWN_STARS, st.totalStars)
        assertEquals(5, RewardEngine.stageForStars(st.totalStars).stage)

        // Stage 6 (Legendary Guardian)
        prefs.adminSetCreatureStage(6)
        st = prefs.getRewardState()
        assertEquals(G5GameConfig.STAGE_6_LEGENDARY_STARS, st.totalStars)
        assertEquals(6, RewardEngine.stageForStars(st.totalStars).stage)

        // Pick Egg again -> returns to stage 1 (0 stars)
        prefs.adminSetCreatureStage(1)
        st = prefs.getRewardState()
        assertEquals(0, st.totalStars)
        assertEquals(1, RewardEngine.stageForStars(st.totalStars).stage)

        // 6. Unlock all shop items and reset to normal
        val allUnlocked = prefs.adminUnlockAllItems()
        st = prefs.getRewardState()
        assertEquals(allUnlocked, st.unlockedItemIds)
        // All items in catalog must be present
        ShopCatalog.ITEMS.forEach { item ->
            assertTrue("Item ${item.id} should be unlocked", item.id in st.unlockedItemIds)
        }

        // Reset to normal
        val normalUnlocked = prefs.adminResetItemsToNormal()
        st = prefs.getRewardState()
        assertEquals(normalUnlocked, st.unlockedItemIds)
        // Starter background must be unlocked
        assertTrue(ShopCatalog.DEFAULT_BACKGROUND_ID in st.unlockedItemIds)
        // Unearned items should be locked
        assertFalse("hat_chef should be locked again", "hat_chef" in st.unlockedItemIds)

        // 7. Verify non-interference: streak, review count, and cheeky count remain 0 and unchanged!
        assertEquals(0, st.storedStreak)
        assertEquals(0, st.totalCardsReviewed)
        assertEquals(0, st.cheekyTrackerState.consecutiveEasyCount)
    }
}

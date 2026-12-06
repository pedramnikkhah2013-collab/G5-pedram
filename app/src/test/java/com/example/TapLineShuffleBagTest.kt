package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.G5Database
import com.example.data.local.ReminderPreferences
import com.example.data.local.RewardPreferences
import com.example.domain.CreatureSpecies
import com.example.domain.GeeMood
import com.example.domain.ReviewRating
import com.example.domain.StoryCatalog
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.util.currentLocalEpochDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TapLineShuffleBagTest {

    private lateinit var app: Application
    private lateinit var rewardPrefs: RewardPreferences
    private lateinit var reminderPrefs: ReminderPreferences

    @Before
    fun setUp() {
        runBlocking {
            app = ApplicationProvider.getApplicationContext()
            rewardPrefs = RewardPreferences(app)
            reminderPrefs = ReminderPreferences(app)
            rewardPrefs.resetAllForTesting()
            reminderPrefs.resetAllForTesting()
            reminderPrefs.setSoundEnabled(false)
            reminderPrefs.setVibrationEnabled(false)
            reminderPrefs.setBgMusicEnabled(false)
            app.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE).edit().clear().commit()
            withContext(Dispatchers.IO) {
                G5Database.getInstance(app).clearAllTables()
            }
        }
    }

    @After
    fun tearDown() {
        runBlocking {
            withContext(Dispatchers.IO) {
                G5Database.getInstance(app).clearAllTables()
            }
            rewardPrefs.resetAllForTesting()
            reminderPrefs.resetAllForTesting()
        }
    }

    @Test
    fun allFiveCreaturesHaveExactly30UniqueTapLinesSeparateFromOtherPools() {
        val emojiAndPunctuationRegex = Regex("[^\\p{L}\\p{N}\\s]")
        CreatureSpecies.entries.forEach { species ->
            val voice = StoryCatalog.voiceFor(species)
            assertEquals("${species.id} must have exactly 30 tap lines", 30, voice.tapLines.size)
            assertEquals("${species.id} tap lines must have 0 exact duplicates", 30, voice.tapLines.distinct().size)

            val normalized = voice.tapLines.map { line ->
                line.replace(emojiAndPunctuationRegex, "")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }
            assertEquals(
                "${species.id} tap lines must have 0 near-duplicates after normalization",
                30,
                normalized.distinct().size
            )

            val otherPools = (
                voice.normalReactionLines +
                    voice.cheekyTeaseLines +
                    voice.sleepyLines +
                    voice.welcomeBackLines +
                    voice.evolvingLines +
                    voice.shoppingLines +
                    voice.notificationLines +
                    voice.loadingMessages +
                    StoryCatalog.EGG_NORMAL_LINES +
                    StoryCatalog.EGG_TEASE_LINES
                ).toSet()
            val overlap = voice.tapLines.toSet() intersect otherPools
            assertTrue("${species.id} tapLines must stay separate from other pools, overlap=$overlap", overlap.isEmpty())
        }
    }

    @Test
    fun thirtyFiveTapsPerCreatureExhaustAll30BeforeReshuffleAndNeverRepeatBoundary() {
        runBlocking {
            CreatureSpecies.entries.forEach { species ->
                rewardPrefs.resetAllForTesting()
                prepareHatchedCreature(species)

                val vmStore = ViewModelStore()
                val vm = ViewModelProvider(
                    vmStore,
                    ViewModelProvider.AndroidViewModelFactory.getInstance(app)
                )[MainViewModel::class.java]
                val collectJob = launch { vm.uiState.collect { } }
                try {
                    awaitViewModelReady(vm, species)

                    var fakeClock = 10_000L
                    vm.tapClockMillis = { fakeClock }

                    val voice = StoryCatalog.voiceFor(species)
                    val shownLines = mutableListOf<String>()

                    repeat(35) {
                        fakeClock += 1500L
                        vm.onTapGee()
                        Shadows.shadowOf(Looper.getMainLooper()).idle()
                        val currentBubble = vm.uiState.value.homeGeeMessage
                        assertTrue(
                            "${species.id}: bubble '$currentBubble' must come from tapLines",
                            currentBubble in voice.tapLines
                        )
                        shownLines.add(currentBubble)
                    }

                    val firstCycle = shownLines.take(30)
                    val secondCycleHead = shownLines.drop(30)

                    assertEquals(
                        "${species.id}: first 30 taps must all be distinct",
                        30,
                        firstCycle.distinct().size
                    )
                    assertEquals(
                        "${species.id}: first 30 taps must equal full tapLines set",
                        voice.tapLines.toSet(),
                        firstCycle.toSet()
                    )
                    assertNotEquals(
                        "${species.id}: 31st tap (first of new cycle) must differ from 30th tap",
                        firstCycle.last(),
                        secondCycleHead.first()
                    )
                    assertEquals(
                        "${species.id}: taps 31..35 must be distinct in cycle 2",
                        5,
                        secondCycleHead.distinct().size
                    )
                    awaitTapPersistIdle(vm)
                } finally {
                    collectJob.cancel()
                    vm.onForegroundStateChanged(false)
                    vmStore.clear()
                }
            }
        }
    }

    @Test
    fun shuffleBagPersistsAcrossAppRestartAndTabSwitchesWithoutResetting() {
        runBlocking {
            val species = CreatureSpecies.SPARK
            prepareHatchedCreature(species)
            val poolKey = StoryCatalog.tapPoolKeyFor(species)

            val beforeRestart = mutableListOf<String>()
            var fakeClock = 20_000L

            val vmStore1 = ViewModelStore()
            val vm1 = ViewModelProvider(
                vmStore1,
                ViewModelProvider.AndroidViewModelFactory.getInstance(app)
            )[MainViewModel::class.java]
            val collectJob1 = launch { vm1.uiState.collect { } }
            try {
                awaitViewModelReady(vm1, species)
                vm1.tapClockMillis = { fakeClock }

                repeat(10) {
                    fakeClock += 1500L
                    vm1.onTapGee()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    beforeRestart.add(vm1.uiState.value.homeGeeMessage)
                }

                // Switch to other tabs and back; shuffle bag must NOT reset
                vm1.selectTab(MainTab.CARDS)
                vm1.selectTab(MainTab.COLLECTION)
                vm1.selectTab(MainTab.BOX)
                Shadows.shadowOf(Looper.getMainLooper()).idle()

                repeat(5) {
                    fakeClock += 1500L
                    vm1.onTapGee()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    beforeRestart.add(vm1.uiState.value.homeGeeMessage)
                }

                // Wait for DataStore persistence of the 15th tap (15 remaining)
                for (attempt in 1..40) {
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    val deck = rewardPrefs.getRewardState().linePoolDecks[poolKey]
                    if (deck != null && deck.remainingIndices.size == 15) break
                    delay(25L)
                }
                assertEquals(15, rewardPrefs.getRewardState().linePoolDecks[poolKey]?.remainingIndices?.size)
            } finally {
                collectJob1.cancel()
                vm1.onForegroundStateChanged(false)
                vmStore1.clear()
            }

            // Reopen app with a brand-new MainViewModel instance
            val afterRestart = mutableListOf<String>()
            val vmStore2 = ViewModelStore()
            val vm2 = ViewModelProvider(
                vmStore2,
                ViewModelProvider.AndroidViewModelFactory.getInstance(app)
            )[MainViewModel::class.java]
            val collectJob2 = launch { vm2.uiState.collect { } }
            try {
                awaitViewModelReady(vm2, species)
                vm2.tapClockMillis = { fakeClock }

                // Idle bubble on reopen must NOT prematurely show or repeat any tap line
                val tapPool = StoryCatalog.voiceFor(species).tapLines
                assertTrue(
                    "Idle bubble after reopen should be neutral, not a tap line",
                    vm2.uiState.value.homeGeeMessage !in tapPool
                )

                repeat(15) {
                    fakeClock += 1500L
                    vm2.onTapGee()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    afterRestart.add(vm2.uiState.value.homeGeeMessage)
                }

                val combined30 = beforeRestart + afterRestart
                assertEquals(30, combined30.distinct().size)
                assertEquals(tapPool.toSet(), combined30.toSet())

                // 31st tap reshuffles without repeating the 30th tap
                fakeClock += 1500L
                vm2.onTapGee()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                val tap31 = vm2.uiState.value.homeGeeMessage
                assertNotEquals(combined30.last(), tap31)
                awaitTapPersistIdle(vm2)
            } finally {
                collectJob2.cancel()
                vm2.onForegroundStateChanged(false)
                vmStore2.clear()
            }
        }
    }

    @Test
    fun rapidTapsUnder300MsPlayAnimationWithoutSkippingWhileOver300MsAdvanceCrisply() {
        runBlocking {
            val species = CreatureSpecies.STAR
            prepareHatchedCreature(species)
            val poolKey = StoryCatalog.tapPoolKeyFor(species)

            val vmStore = ViewModelStore()
            val vm = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory.getInstance(app)
            )[MainViewModel::class.java]
            val collectJob = launch { vm.uiState.collect { } }
            try {
                awaitViewModelReady(vm, species)
                var fakeClock = 50_000L
                vm.tapClockMillis = { fakeClock }

                val shownLines = mutableListOf<String>()

                // Tap 1 at t = 50,000ms -> advances pointer to 1 (shows line 1)
                vm.onTapGee()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                val firstLine = vm.uiState.value.homeGeeMessage
                val firstTriggerId = vm.uiState.value.homeGeeCueTriggerId
                shownLines.add(firstLine)

                // 3 ultra-rapid taps at +80ms, +160ms, +250ms (<300ms) -> animation cue updates, bubble stays, pointer does NOT move
                listOf(80L, 80L, 90L).fold(firstTriggerId) { prevTriggerId, delta ->
                    fakeClock += delta
                    vm.onTapGee()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    val newTriggerId = vm.uiState.value.homeGeeCueTriggerId
                    assertNotEquals("Rapid tap should still trigger animation cue", prevTriggerId, newTriggerId)
                    assertEquals("Rapid tap <300ms must keep same speech bubble text", firstLine, vm.uiState.value.homeGeeMessage)
                    newTriggerId
                }

                // Verify persisted deck still has 29 remaining lines (none wasted!)
                for (attempt in 1..40) {
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    val deck = rewardPrefs.getRewardState().linePoolDecks[poolKey]
                    if (deck != null) break
                    delay(20L)
                }
                assertEquals(29, rewardPrefs.getRewardState().linePoolDecks[poolKey]?.remainingIndices?.size)

                // Advance past 300ms from Tap 1 (50,000 + 320 = 50,320ms) and complete remaining 29 taps at 320ms cadence
                fakeClock = 50_320L
                repeat(29) {
                    vm.onTapGee()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    shownLines.add(vm.uiState.value.homeGeeMessage)
                    fakeClock += 320L
                }

                assertEquals(30, shownLines.distinct().size)
                assertEquals(StoryCatalog.voiceFor(species).tapLines.toSet(), shownLines.toSet())
                awaitTapPersistIdle(vm)
            } finally {
                collectJob.cancel()
                vm.onForegroundStateChanged(false)
                vmStore.clear()
            }
        }
    }

    private suspend fun prepareHatchedCreature(species: CreatureSpecies) {
        rewardPrefs.chooseEggSpecies(species)
        rewardPrefs.recordReview(
            rating = ReviewRating.EASY,
            todayEpochDay = currentLocalEpochDay()
        )
        rewardPrefs.adminSetCreatureStage(2)
    }

    private suspend fun awaitViewModelReady(vm: MainViewModel, species: CreatureSpecies) {
        for (attempt in 1..60) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            val s = vm.uiState.value
            if (!s.isLoading &&
                s.chosenSpecies == species &&
                s.creatureProgress.currentStage.stage >= 2 &&
                s.geeMood != GeeMood.SLEEPY
            ) {
                return
            }
            delay(25L)
        }
        val finalState = vm.uiState.value
        assertEquals(species, finalState.chosenSpecies)
        assertTrue("Creature must be hatched", finalState.creatureProgress.currentStage.stage >= 2)
        assertNotEquals(GeeMood.SLEEPY, finalState.geeMood)
    }

    private suspend fun awaitTapPersistIdle(vm: MainViewModel) {
        for (attempt in 1..80) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (!vm.hasPendingTapSavesForTesting()) return
            delay(25L)
        }
    }
}

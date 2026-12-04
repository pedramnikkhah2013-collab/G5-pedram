package com.example

import com.example.domain.AchievementId
import com.example.domain.CreatureSpecies
import com.example.domain.GeeMood
import com.example.domain.RewardConfig
import com.example.domain.RewardEngine
import com.example.domain.ReviewRating
import com.example.domain.StoryCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardEngineTest {
    @Test
    fun starsForRating_matchesHardMediumEasyValues() {
        assertEquals(1, RewardEngine.starsForRating(ReviewRating.HARD))
        assertEquals(2, RewardEngine.starsForRating(ReviewRating.MEDIUM))
        assertEquals(3, RewardEngine.starsForRating(ReviewRating.EASY))
    }

    @Test
    fun stageForStars_evolvesAcrossAllSixStages() {
        val babyStars = RewardConfig.STAGE_2_BABY_STARS
        assertEquals(1, RewardEngine.stageForStars(0).stage)
        assertEquals(1, RewardEngine.stageForStars(babyStars - 1).stage)
        assertEquals(2, RewardEngine.stageForStars(babyStars).stage)
        assertEquals(3, RewardEngine.stageForStars(100).stage)
        assertEquals(4, RewardEngine.stageForStars(250).stage)
        assertEquals(5, RewardEngine.stageForStars(500).stage)
        assertEquals(6, RewardEngine.stageForStars(1000).stage)
    }

    @Test
    fun computeCreatureProgress_advancesAcrossSixVisualStagesAndCapsAtStageSix() {
        val babyStars = RewardConfig.STAGE_2_BABY_STARS
        val eggMid = RewardEngine.computeCreatureProgress(
            totalStars = babyStars / 2,
            coins = 10,
            totalCardsReviewed = 3
        )
        assertEquals(1, eggMid.currentStage.stage)
        assertEquals(2, eggMid.nextStage?.stage)
        assertEquals(0.5f, eggMid.progressFraction, 0.001f)

        val maxed = RewardEngine.computeCreatureProgress(totalStars = 1200, coins = 300, totalCardsReviewed = 500)
        assertEquals(6, maxed.currentStage.stage)
        assertNull(maxed.nextStage)
        assertEquals(1.0f, maxed.progressFraction, 0.001f)
    }

    @Test
    fun applyReviewReward_hatchesEggAwardsDualCurrencyAndChecksAchievements() {
        val today = 20_500L
        val babyStars = RewardConfig.STAGE_2_BABY_STARS
        val hatchResult = RewardEngine.applyReviewReward(
            species = CreatureSpecies.STAR,
            creatureName = "",
            currentTotalStars = babyStars - 2,
            currentCoins = 10,
            currentTotalCardsReviewed = 99,
            storedStreak = 6,
            lastReviewEpochDay = today - 1L,
            unlockedAchievementIds = emptySet(),
            rating = ReviewRating.EASY,
            todayEpochDay = today
        )
        assertEquals(3, hatchResult.earnedStars)
        assertEquals(3, hatchResult.earnedCoins)
        assertEquals(babyStars + 1, hatchResult.newTotalStars)
        assertEquals(13, hatchResult.newCoins)
        assertEquals(100, hatchResult.newTotalCardsReviewed)
        assertTrue(hatchResult.evolved)
        assertTrue(hatchResult.hatched)
        assertEquals(2, hatchResult.newStage.stage)
        assertEquals(7, hatchResult.newStreak)
        assertTrue(hatchResult.streakIncreased)
        assertTrue(AchievementId.STREAK_7 in hatchResult.newlyUnlockedAchievements)
        assertTrue(AchievementId.REVIEWS_100 in hatchResult.newlyUnlockedAchievements)
        assertNotNull(hatchResult.streakEncouragementPersian)

        // Same day review keeps streak without re-triggering encouragement
        val sameDayResult = RewardEngine.applyReviewReward(
            species = CreatureSpecies.STAR,
            creatureName = "شهاب",
            currentTotalStars = babyStars + 1,
            currentCoins = 13,
            currentTotalCardsReviewed = 100,
            storedStreak = 7,
            lastReviewEpochDay = today,
            unlockedAchievementIds = setOf(AchievementId.STREAK_7.id, AchievementId.REVIEWS_100.id),
            rating = ReviewRating.HARD,
            todayEpochDay = today
        )
        assertEquals(7, sameDayResult.newStreak)
        assertFalse(sameDayResult.streakIncreased)
        assertNull(sameDayResult.streakEncouragementPersian)
        assertTrue(sameDayResult.newlyUnlockedAchievements.isEmpty())
    }

    @Test
    fun allFiveSpeciesHaveDistinctLinesForEveryStudySituation() {
        CreatureSpecies.entries.forEach { species ->
            val voice = StoryCatalog.voiceFor(species)
            assertEquals("${species.id} normalReactionLines", 50, voice.normalReactionLines.distinct().size)
            assertEquals("${species.id} cheekyTeaseLines", 20, voice.cheekyTeaseLines.distinct().size)
            assertTrue("${species.id} welcomeBackLines", voice.welcomeBackLines.count { it.isNotBlank() } >= 10)
            assertTrue("${species.id} sleepyLines", voice.sleepyLines.count { it.isNotBlank() } >= 10)
            assertTrue("${species.id} tapLines", voice.tapLines.count { it.isNotBlank() } >= 10)
            assertTrue("${species.id} evolvingLines", voice.evolvingLines.count { it.isNotBlank() } >= 10)
            assertTrue("${species.id} shoppingLines", voice.shoppingLines.count { it.isNotBlank() } >= 10)
            assertTrue("${species.id} notificationLines", voice.notificationLines.count { it.isNotBlank() } >= 10)
            assertTrue("${species.id} loadingMessages", voice.loadingMessages.count { it.isNotBlank() } >= 10)
        }
    }

    @Test
    fun moodAndWelcomeBackGift_neverPunishAndRewardReturn() {
        val today = 20_500L
        assertEquals(GeeMood.HAPPY, RewardEngine.computeMood(today, today, today))
        assertEquals(GeeMood.COZY, RewardEngine.computeMood(today - 1L, today - 1L, today))
        assertEquals(GeeMood.SLEEPY, RewardEngine.computeMood(today - 3L, today - 3L, today))

        assertFalse(RewardEngine.shouldGiveWelcomeBackGift(today - 1L, today))
        assertTrue(RewardEngine.shouldGiveWelcomeBackGift(today - 2L, today))
    }

    @Test
    fun effectiveStreak_resetsToZeroWhenFullDayMissed() {
        val today = 20_500L
        assertEquals(6, RewardEngine.effectiveStreak(6, today, today))
        assertEquals(6, RewardEngine.effectiveStreak(6, today - 1L, today))
        assertEquals(0, RewardEngine.effectiveStreak(6, today - 2L, today))
    }

    @Test
    fun preHatchCopyAndStreakEncouragement_neverSpoilCreatureSpecies() {
        val today = 20_500L
        val speciesLabels = CreatureSpecies.entries.map { it.speciesLabelPersian }

        assertTrue(StoryCatalog.EGG_LOADING_MESSAGES.isNotEmpty())
        assertTrue(StoryCatalog.EGG_NOTIFICATION_MESSAGES.isNotEmpty())
        (StoryCatalog.EGG_LOADING_MESSAGES + StoryCatalog.EGG_NOTIFICATION_MESSAGES).forEach { msg ->
            speciesLabels.forEach { label ->
                assertFalse("Pre-hatch copy leaked $label: $msg", msg.contains(label))
            }
        }

        CreatureSpecies.entries.forEach { species ->
            val preHatchResult = RewardEngine.applyReviewReward(
                species = species,
                creatureName = "",
                currentTotalStars = 0,
                currentCoins = 0,
                currentTotalCardsReviewed = 0,
                storedStreak = 0,
                lastReviewEpochDay = 0L,
                unlockedAchievementIds = emptySet(),
                rating = ReviewRating.EASY,
                todayEpochDay = today
            )
            assertEquals(1, preHatchResult.newStage.stage)
            val streakBanner = preHatchResult.streakEncouragementPersian
            assertNotNull(streakBanner)
            assertTrue(streakBanner!!.contains(species.eggTitlePersian))
            assertFalse(streakBanner.contains(species.speciesLabelPersian))
        }

        assertTrue(StoryCatalog.EGG_NORMAL_LINES.distinct().size >= 20)
        assertTrue(StoryCatalog.EGG_TEASE_LINES.distinct().size >= 20)
        (StoryCatalog.EGG_NORMAL_LINES + StoryCatalog.EGG_TEASE_LINES).forEach { eggLine ->
            assertTrue(eggLine.isNotBlank())
            speciesLabels.forEach { label ->
                assertFalse("Egg reaction leaked $label: $eggLine", eggLine.contains(label))
            }
        }
    }
}

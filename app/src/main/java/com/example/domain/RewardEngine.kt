package com.example.domain

import com.example.util.toPersianDigits

enum class GeeMood {
    HAPPY,
    COZY,
    SLEEPY
}

data class CreatureProgress(
    val currentStage: CreatureStageSpec,
    val nextStage: CreatureStageSpec?,
    val totalStars: Int,
    val coins: Int,
    val totalCardsReviewed: Int,
    val progressFraction: Float,
    val nextMilestoneTitlePersian: String?,
    val starsRemainingForNext: Int,
    val starsTargetForNext: Int
)

data class RewardReviewResult(
    val earnedStars: Int,
    val earnedCoins: Int,
    val newTotalStars: Int,
    val newCoins: Int,
    val newTotalCardsReviewed: Int,
    val previousStage: CreatureStageSpec,
    val newStage: CreatureStageSpec,
    val evolved: Boolean,
    val hatched: Boolean,
    val newlyUnlockedAchievements: List<AchievementId>,
    val newStreak: Int,
    val streakIncreased: Boolean,
    val streakEncouragementPersian: String?
)

object RewardEngine {
    fun starsForRating(rating: ReviewRating): Int = when (rating) {
        ReviewRating.HARD -> RewardConfig.STARS_HARD
        ReviewRating.MEDIUM -> RewardConfig.STARS_MEDIUM
        ReviewRating.EASY -> RewardConfig.STARS_EASY
    }

    fun stageForStars(totalStars: Int): CreatureStageSpec {
        val safeStars = totalStars.coerceAtLeast(0)
        return RewardConfig.CREATURE_STAGES.lastOrNull { safeStars >= it.minStars }
            ?: RewardConfig.CREATURE_STAGES.first()
    }

    fun computeCreatureProgress(
        totalStars: Int,
        coins: Int,
        totalCardsReviewed: Int
    ): CreatureProgress {
        val safeStars = totalStars.coerceAtLeast(0)
        val stage = stageForStars(safeStars)
        val nextStage = RewardConfig.CREATURE_STAGES.firstOrNull { it.stage == stage.stage + 1 }

        return if (nextStage != null) {
            val span = (nextStage.minStars - stage.minStars).coerceAtLeast(1)
            val earned = (safeStars - stage.minStars).coerceIn(0, span)
            CreatureProgress(
                currentStage = stage,
                nextStage = nextStage,
                totalStars = safeStars,
                coins = coins,
                totalCardsReviewed = totalCardsReviewed,
                progressFraction = (earned.toFloat() / span.toFloat()).coerceIn(0f, 1f),
                nextMilestoneTitlePersian = if (nextStage.stage == 2) "باز شدن تخم!" else nextStage.titlePersian,
                starsRemainingForNext = (nextStage.minStars - safeStars).coerceAtLeast(0),
                starsTargetForNext = nextStage.minStars
            )
        } else {
            CreatureProgress(
                currentStage = stage,
                nextStage = null,
                totalStars = safeStars,
                coins = coins,
                totalCardsReviewed = totalCardsReviewed,
                progressFraction = 1f,
                nextMilestoneTitlePersian = null,
                starsRemainingForNext = 0,
                starsTargetForNext = stage.minStars
            )
        }
    }

    fun effectiveStreak(
        storedStreak: Int,
        lastReviewEpochDay: Long,
        todayEpochDay: Long
    ): Int {
        if (storedStreak <= 0 || lastReviewEpochDay < 0L) return 0
        return if (lastReviewEpochDay == todayEpochDay || lastReviewEpochDay == todayEpochDay - 1L) {
            storedStreak
        } else {
            0
        }
    }

    fun computeMood(
        lastReviewEpochDay: Long,
        lastOpenedEpochDay: Long,
        todayEpochDay: Long
    ): GeeMood {
        if (lastReviewEpochDay == todayEpochDay) return GeeMood.HAPPY
        val referenceDay = maxOf(lastReviewEpochDay, lastOpenedEpochDay)
        if (referenceDay >= 0L && (todayEpochDay - referenceDay) >= RewardConfig.SLEEPY_AFTER_MISSED_DAYS) {
            return GeeMood.SLEEPY
        }
        if (lastReviewEpochDay >= 0L &&
            (todayEpochDay - lastReviewEpochDay) >= G5GameConfig.SLEEPY_WITHOUT_REVIEW_DAYS
        ) {
            return GeeMood.SLEEPY
        }
        return GeeMood.COZY
    }

    fun shouldGiveWelcomeBackGift(
        lastOpenedEpochDay: Long,
        todayEpochDay: Long
    ): Boolean {
        return lastOpenedEpochDay >= 0L &&
            (todayEpochDay - lastOpenedEpochDay) >= RewardConfig.WELCOME_BACK_MIN_MISSED_DAYS
    }

    fun evaluateNewAchievements(
        newStreak: Int,
        newTotalCardsReviewed: Int,
        alreadyUnlockedIds: Set<String>
    ): List<AchievementId> {
        val unlockedNow = mutableListOf<AchievementId>()
        if (newStreak >= G5GameConfig.ACHIEVEMENT_STREAK_7 && AchievementId.STREAK_7.id !in alreadyUnlockedIds) {
            unlockedNow.add(AchievementId.STREAK_7)
        }
        if (newStreak >= G5GameConfig.ACHIEVEMENT_STREAK_30 && AchievementId.STREAK_30.id !in alreadyUnlockedIds) {
            unlockedNow.add(AchievementId.STREAK_30)
        }
        if (newStreak >= G5GameConfig.ACHIEVEMENT_STREAK_100 && AchievementId.STREAK_100.id !in alreadyUnlockedIds) {
            unlockedNow.add(AchievementId.STREAK_100)
        }
        if (newTotalCardsReviewed >= G5GameConfig.ACHIEVEMENT_REVIEWS_100 &&
            AchievementId.REVIEWS_100.id !in alreadyUnlockedIds
        ) {
            unlockedNow.add(AchievementId.REVIEWS_100)
        }
        return unlockedNow
    }

    fun applyReviewReward(
        species: CreatureSpecies?,
        creatureName: String,
        currentTotalStars: Int,
        currentCoins: Int,
        currentTotalCardsReviewed: Int,
        storedStreak: Int,
        lastReviewEpochDay: Long,
        unlockedAchievementIds: Set<String>,
        rating: ReviewRating,
        todayEpochDay: Long
    ): RewardReviewResult {
        val earned = starsForRating(rating)
        val oldStage = stageForStars(currentTotalStars)
        val newTotalStars = currentTotalStars + earned
        val newCoins = currentCoins + earned
        val newTotalCardsReviewed = currentTotalCardsReviewed + 1
        val newStage = stageForStars(newTotalStars)
        val evolved = newStage.stage > oldStage.stage
        val hatched = oldStage.stage == 1 && newStage.stage >= 2

        val activeBefore = effectiveStreak(storedStreak, lastReviewEpochDay, todayEpochDay)
        val (newStreak, streakIncreased) = when {
            lastReviewEpochDay == todayEpochDay -> maxOf(activeBefore, 1) to false
            lastReviewEpochDay == todayEpochDay - 1L -> (activeBefore + 1) to true
            else -> 1 to true
        }

        val encouragement = if (streakIncreased) {
            val spLabel = when {
                newStage.stage <= 1 -> species?.eggTitlePersian ?: "تخم مرموزت"
                creatureName.isNotBlank() -> creatureName
                else -> species?.speciesLabelPersian ?: "همراهت"
            }
            if (newStreak == 1) {
                "شروع عالی! روز ۱ استمرار با $spLabel ثبت شد 🔥"
            } else {
                "${newStreak.toPersianDigits()} روز پشت سر هم! $spLabel بهت افتخار می‌کنه 🔥"
            }
        } else {
            null
        }

        val newAchievements = evaluateNewAchievements(
            newStreak = newStreak,
            newTotalCardsReviewed = newTotalCardsReviewed,
            alreadyUnlockedIds = unlockedAchievementIds
        )

        return RewardReviewResult(
            earnedStars = earned,
            earnedCoins = earned,
            newTotalStars = newTotalStars,
            newCoins = newCoins,
            newTotalCardsReviewed = newTotalCardsReviewed,
            previousStage = oldStage,
            newStage = newStage,
            evolved = evolved,
            hatched = hatched,
            newlyUnlockedAchievements = newAchievements,
            newStreak = newStreak,
            streakIncreased = streakIncreased,
            streakEncouragementPersian = encouragement
        )
    }
}

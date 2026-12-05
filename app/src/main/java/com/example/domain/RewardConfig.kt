package com.example.domain

data class CreatureStageSpec(
    val stage: Int,
    val titlePersian: String,
    val subtitlePersian: String,
    val minStars: Int
)

/**
 * Central configuration for creature visual growth stages
 * and memory star / coin rewards.
 */
object RewardConfig {
    const val STARS_HARD = G5GameConfig.STARS_HARD
    const val STARS_MEDIUM = G5GameConfig.STARS_MEDIUM
    const val STARS_EASY = G5GameConfig.STARS_EASY

    const val WELCOME_BACK_MIN_MISSED_DAYS = G5GameConfig.WELCOME_BACK_MIN_MISSED_DAYS
    const val WELCOME_BACK_GIFT_COINS = G5GameConfig.WELCOME_BACK_GIFT_COINS
    const val SLEEPY_AFTER_MISSED_DAYS = G5GameConfig.SLEEPY_AFTER_MISSED_DAYS

    // Hatching occurs after the first few reviews (12 stars)
    const val STAGE_2_BABY_STARS = G5GameConfig.STAGE_2_BABY_STARS
    const val STAGE_3_KID_STARS = G5GameConfig.STAGE_3_KID_STARS
    const val STAGE_4_TEEN_STARS = G5GameConfig.STAGE_4_TEEN_STARS
    const val STAGE_5_GROWN_STARS = G5GameConfig.STAGE_5_GROWN_STARS
    const val STAGE_6_LEGENDARY_STARS = G5GameConfig.STAGE_6_LEGENDARY_STARS

    val CREATURE_STAGES: List<CreatureStageSpec> = listOf(
        CreatureStageSpec(
            stage = 1,
            titlePersian = "تخم مرموز",
            subtitlePersian = "درون جعبه‌ی چوبی جی ۵ می‌درخشد",
            minStars = 0
        ),
        CreatureStageSpec(
            stage = 2,
            titlePersian = "همراه نوزاد",
            subtitlePersian = "تازه از تخم بیرون آمده و با شوق کمکت می‌کند",
            minStars = STAGE_2_BABY_STARS
        ),
        CreatureStageSpec(
            stage = 3,
            titlePersian = "همراه کوچک",
            subtitlePersian = "پرانرژی و آماده برای تشویق در مرورهای روزانه",
            minStars = STAGE_3_KID_STARS
        ),
        CreatureStageSpec(
            stage = 4,
            titlePersian = "همراه نوجوان",
            subtitlePersian = "هم‌قدم و یادآور مطمئن برای کارت‌های درسی تو",
            minStars = STAGE_4_TEEN_STARS
        ),
        CreatureStageSpec(
            stage = 5,
            titlePersian = "همراه بزرگ",
            subtitlePersian = "یار دانا و پرانرژی که مه فراموشی را دور می‌کند",
            minStars = STAGE_5_GROWN_STARS
        ),
        CreatureStageSpec(
            stage = 6,
            titlePersian = "همراه کامل",
            subtitlePersian = "کمک‌دست وفادار که نور یادگیری را روشن نگه می‌دارد",
            minStars = STAGE_6_LEGENDARY_STARS
        )
    )
}

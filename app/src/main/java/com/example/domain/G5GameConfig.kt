package com.example.domain

/**
 * Single source of truth for all configurable game, spaced-repetition, reward,
 * achievement, teasing, statistics, reminder, and UI-timing constants in G5 Box.
 */
object G5GameConfig {
    // 1. Spaced-repetition compartments & intervals (approved rules: 20m, 1d, 2d)
    const val STAGE_NEW = 0
    const val STAGE_HARD = 1
    const val STAGE_MEDIUM = 2
    const val STAGE_EASY = 3

    const val HARD_DELAY_MINUTES = 20L
    const val MEDIUM_DELAY_HOURS = 24L
    const val EASY_DELAY_HOURS = 48L

    // 2. Memory stars & coins earned per review
    const val STARS_HARD = 1
    const val STARS_MEDIUM = 2
    const val STARS_EASY = 3

    // 3. Creature growth thresholds
    const val STAGE_2_BABY_STARS = 12
    const val STAGE_3_KID_STARS = 100
    const val STAGE_4_TEEN_STARS = 250
    const val STAGE_5_GROWN_STARS = 500
    const val STAGE_6_LEGENDARY_STARS = 1000

    // 4. Welcome back, mood, and tutorial gifts
    const val WELCOME_BACK_MIN_MISSED_DAYS = 2L
    const val WELCOME_BACK_GIFT_COINS = 15
    const val SLEEPY_AFTER_MISSED_DAYS = 2L
    const val SLEEPY_WITHOUT_REVIEW_DAYS = 3L
    const val TUTORIAL_WELCOME_GIFT_COINS = 10

    // 5. Achievement unlock thresholds
    const val ACHIEVEMENT_STREAK_7 = 7
    const val ACHIEVEMENT_STREAK_30 = 30
    const val ACHIEVEMENT_STREAK_100 = 100
    const val ACHIEVEMENT_REVIEWS_100 = 100

    // 6. Teasing cadence (5, 15, 25, ... consecutive Easy answers)
    const val FIRST_TEASE_EASY_STREAK = 5
    const val REPEAT_TEASE_INTERVAL = 10

    // 7. Statistics thresholds
    const val STATS_MIN_ACTIVE_DAYS_FOR_CHARTS = 2
    const val STATS_MAX_HARDEST_CARDS = 5
    const val STATS_TREND_DELTA_THRESHOLD = 4f
    const val STATS_HIGH_MASTERY_THRESHOLD = 75f
    const val STATS_RECENT_WEEK_LOOKBACK_DAYS = 6L

    // 8. Default reminder schedule
    const val DEFAULT_REMINDER_ENABLED = true
    const val DEFAULT_REMINDER_HOUR = 19
    const val DEFAULT_REMINDER_MINUTE = 0

    // 9. UI & review timing
    const val SPLASH_DURATION_MS = 1850L
    const val REVIEW_TIME_TICK_MS = 15_000L
    const val CHEEKY_BANNER_DURATION_MS = 3100L
    const val TAP_BUBBLE_COOLDOWN_MS = 1000L
    const val TAP_BUBBLE_DURATION_MS = 3000L
}

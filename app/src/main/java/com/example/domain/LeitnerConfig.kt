package com.example.domain

/**
 * Central configuration for the G5 Box spaced-repetition intervals.
 * All review delays are defined here so they are easy to adjust.
 */
object LeitnerConfig {
    const val STAGE_NEW = G5GameConfig.STAGE_NEW
    const val STAGE_HARD = G5GameConfig.STAGE_HARD
    const val STAGE_MEDIUM = G5GameConfig.STAGE_MEDIUM
    const val STAGE_EASY = G5GameConfig.STAGE_EASY

    const val HARD_DELAY_MINUTES = G5GameConfig.HARD_DELAY_MINUTES
    const val MEDIUM_DELAY_HOURS = G5GameConfig.MEDIUM_DELAY_HOURS
    const val EASY_DELAY_HOURS = G5GameConfig.EASY_DELAY_HOURS

    const val HARD_DELAY_MILLIS = HARD_DELAY_MINUTES * 60_000L
    const val MEDIUM_DELAY_MILLIS = MEDIUM_DELAY_HOURS * 60L * 60_000L
    const val EASY_DELAY_MILLIS = EASY_DELAY_HOURS * 60L * 60_000L
}

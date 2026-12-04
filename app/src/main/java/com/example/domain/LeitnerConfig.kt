package com.example.domain

/**
 * Central configuration for the G5 Box spaced-repetition intervals.
 * All review delays are defined here so they are easy to adjust.
 */
object LeitnerConfig {
    const val STAGE_NEW = 0
    const val STAGE_HARD = 1
    const val STAGE_MEDIUM = 2
    const val STAGE_EASY = 3

    const val HARD_DELAY_MINUTES = 20L
    const val MEDIUM_DELAY_HOURS = 24L
    const val EASY_DELAY_HOURS = 48L

    const val HARD_DELAY_MILLIS = HARD_DELAY_MINUTES * 60_000L
    const val MEDIUM_DELAY_MILLIS = MEDIUM_DELAY_HOURS * 60L * 60_000L
    const val EASY_DELAY_MILLIS = EASY_DELAY_HOURS * 60L * 60_000L
}

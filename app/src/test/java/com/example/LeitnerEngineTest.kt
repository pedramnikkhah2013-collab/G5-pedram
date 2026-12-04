package com.example

import com.example.domain.LeitnerConfig
import com.example.domain.LeitnerEngine
import com.example.domain.ReviewRating
import org.junit.Assert.assertEquals
import org.junit.Test

class LeitnerEngineTest {
    private val now = 1_700_000_000_000L

    @Test
    fun hard_schedulesCardIn20Minutes() {
        val outcome = LeitnerEngine.evaluate(rating = ReviewRating.HARD, nowMillis = now)
        assertEquals(LeitnerConfig.STAGE_HARD, outcome.nextStage)
        assertEquals(20L * 60_000L, outcome.delayMillis)
        assertEquals(now + 20L * 60_000L, outcome.nextDueAtMillis)
    }

    @Test
    fun medium_schedulesCardIn1Day() {
        val outcome = LeitnerEngine.evaluate(rating = ReviewRating.MEDIUM, nowMillis = now)
        assertEquals(LeitnerConfig.STAGE_MEDIUM, outcome.nextStage)
        assertEquals(24L * 60L * 60_000L, outcome.delayMillis)
        assertEquals(now + 24L * 60L * 60_000L, outcome.nextDueAtMillis)
    }

    @Test
    fun easy_schedulesCardIn2Days() {
        val outcome = LeitnerEngine.evaluate(rating = ReviewRating.EASY, nowMillis = now)
        assertEquals(LeitnerConfig.STAGE_EASY, outcome.nextStage)
        assertEquals(48L * 60L * 60_000L, outcome.delayMillis)
        assertEquals(now + 48L * 60L * 60_000L, outcome.nextDueAtMillis)
    }
}

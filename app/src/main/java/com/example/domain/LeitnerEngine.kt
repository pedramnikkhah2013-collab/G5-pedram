package com.example.domain

enum class ReviewRating {
    HARD,
    MEDIUM,
    EASY
}

data class ReviewOutcome(
    val nextStage: Int,
    val delayMillis: Long,
    val nextDueAtMillis: Long
)

object LeitnerEngine {
    fun evaluate(
        rating: ReviewRating,
        nowMillis: Long
    ): ReviewOutcome {
        val (stage, delayMillis) = when (rating) {
            ReviewRating.HARD -> LeitnerConfig.STAGE_HARD to LeitnerConfig.HARD_DELAY_MILLIS
            ReviewRating.MEDIUM -> LeitnerConfig.STAGE_MEDIUM to LeitnerConfig.MEDIUM_DELAY_MILLIS
            ReviewRating.EASY -> LeitnerConfig.STAGE_EASY to LeitnerConfig.EASY_DELAY_MILLIS
        }

        return ReviewOutcome(
            nextStage = stage,
            delayMillis = delayMillis,
            nextDueAtMillis = nowMillis + delayMillis
        )
    }
}

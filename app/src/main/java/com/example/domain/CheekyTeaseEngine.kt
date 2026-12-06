package com.example.domain

import kotlin.random.Random

object CheekyTeaseConfig {
    const val FIRST_TEASE_EASY_STREAK = G5GameConfig.FIRST_TEASE_EASY_STREAK
    const val REPEAT_TEASE_INTERVAL = G5GameConfig.REPEAT_TEASE_INTERVAL
}

enum class CheekyReactionType {
    TEASE,
    NORMAL_LINE
}

data class CheekyTrackerState(
    val consecutiveEasyCount: Int = 0
)

data class CheekyEvaluationResult(
    val updatedState: CheekyTrackerState,
    val reactionType: CheekyReactionType
)

object CheekyTeaseEngine {
    fun evaluateReview(
        state: CheekyTrackerState,
        rating: ReviewRating,
        teasingEnabled: Boolean
    ): CheekyEvaluationResult {
        val nextEasyStreak = if (rating == ReviewRating.EASY) {
            state.consecutiveEasyCount + 1
        } else {
            0
        }

        val isTeaseMilestone = nextEasyStreak >= CheekyTeaseConfig.FIRST_TEASE_EASY_STREAK &&
            (nextEasyStreak - CheekyTeaseConfig.FIRST_TEASE_EASY_STREAK) %
            CheekyTeaseConfig.REPEAT_TEASE_INTERVAL == 0

        val reactionType = if (teasingEnabled && isTeaseMilestone) {
            CheekyReactionType.TEASE
        } else {
            CheekyReactionType.NORMAL_LINE
        }

        return CheekyEvaluationResult(
            updatedState = CheekyTrackerState(consecutiveEasyCount = nextEasyStreak),
            reactionType = reactionType
        )
    }
}

data class LinePoolState(
    val remainingIndices: List<Int> = emptyList(),
    val lastShownIndex: Int? = null
) {
    fun serialize(): String {
        val lastPart = lastShownIndex?.toString() ?: ""
        val queuePart = remainingIndices.joinToString(",")
        return "$lastPart|$queuePart"
    }

    companion object {
        fun deserialize(raw: String?): LinePoolState {
            if (raw.isNullOrBlank()) return LinePoolState()
            val parts = raw.split("|", limit = 2)
            val last = parts.getOrNull(0)?.toIntOrNull()
            val queue = parts.getOrNull(1)
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?: emptyList()
            return LinePoolState(remainingIndices = queue, lastShownIndex = last)
        }
    }
}

data class LinePickResult(
    val line: String,
    val nextState: LinePoolState
)

object LinePoolDeck {
    fun pickNext(
        pool: List<String>,
        state: LinePoolState,
        random: Random = Random.Default
    ): LinePickResult {
        require(pool.isNotEmpty()) { "Line pool must not be empty" }
        val validRemaining = state.remainingIndices
            .filter { it in pool.indices }
            .distinct()
            .toMutableList()
        val queue = if (validRemaining.isNotEmpty()) {
            if (validRemaining.size > 1 && validRemaining.first() == state.lastShownIndex) {
                val swapIdx = 1 + random.nextInt(validRemaining.size - 1)
                val first = validRemaining[0]
                validRemaining[0] = validRemaining[swapIdx]
                validRemaining[swapIdx] = first
            }
            validRemaining
        } else {
            val reshuffled = pool.indices.shuffled(random).toMutableList()
            if (pool.size > 1 && state.lastShownIndex != null && reshuffled.first() == state.lastShownIndex) {
                val swapIdx = 1 + random.nextInt(pool.size - 1)
                val first = reshuffled[0]
                reshuffled[0] = reshuffled[swapIdx]
                reshuffled[swapIdx] = first
            }
            reshuffled
        }
        val chosenIdx = queue.first()
        return LinePickResult(
            line = pool[chosenIdx],
            nextState = LinePoolState(
                remainingIndices = queue.drop(1),
                lastShownIndex = chosenIdx
            )
        )
    }
}

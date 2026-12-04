package com.example

import com.example.domain.CheekyReactionType
import com.example.domain.CheekyTeaseEngine
import com.example.domain.CheekyTrackerState
import com.example.domain.CreatureSpecies
import com.example.domain.LinePoolDeck
import com.example.domain.LinePoolState
import com.example.domain.ReviewRating
import com.example.domain.StoryCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CheekyTeaseEngineTest {

    @Test
    fun everyReviewShowsEitherNormalLineOrTeaseAndTeasesAt5_15_25() {
        var state = CheekyTrackerState()
        val teaseCounts = mutableListOf<Int>()
        val normalCounts = mutableListOf<Int>()

        for (count in 1..30) {
            val res = CheekyTeaseEngine.evaluateReview(
                state = state,
                rating = ReviewRating.EASY,
                teasingEnabled = true
            )
            when (res.reactionType) {
                CheekyReactionType.TEASE -> teaseCounts.add(count)
                CheekyReactionType.NORMAL_LINE -> normalCounts.add(count)
            }
            state = res.updatedState
            assertEquals(count, state.consecutiveEasyCount)
        }

        assertEquals(listOf(5, 15, 25), teaseCounts)
        assertEquals(27, normalCounts.size)
    }

    @Test
    fun mediumOrHardShowsNormalLineAndResetsCounterAndTeasePattern() {
        var state = CheekyTrackerState()

        // Reach 5 Easy -> first tease
        repeat(4) {
            val res = CheekyTeaseEngine.evaluateReview(state, ReviewRating.EASY, true)
            assertEquals(CheekyReactionType.NORMAL_LINE, res.reactionType)
            state = res.updatedState
        }
        val fifth = CheekyTeaseEngine.evaluateReview(state, ReviewRating.EASY, true)
        assertEquals(CheekyReactionType.TEASE, fifth.reactionType)
        state = fifth.updatedState

        // 3 more Easy (now at 8) -> all show NORMAL_LINE
        repeat(3) {
            val res = CheekyTeaseEngine.evaluateReview(state, ReviewRating.EASY, true)
            assertEquals(CheekyReactionType.NORMAL_LINE, res.reactionType)
            state = res.updatedState
        }
        assertEquals(8, state.consecutiveEasyCount)

        // Pressing MEDIUM shows NORMAL_LINE and resets counter & pattern to 0
        val med = CheekyTeaseEngine.evaluateReview(state, ReviewRating.MEDIUM, true)
        assertEquals(CheekyReactionType.NORMAL_LINE, med.reactionType)
        state = med.updatedState
        assertEquals(0, state.consecutiveEasyCount)

        // Next 4 Easy show NORMAL_LINE, 5th Easy teases again
        repeat(4) {
            val res = CheekyTeaseEngine.evaluateReview(state, ReviewRating.EASY, true)
            assertEquals(CheekyReactionType.NORMAL_LINE, res.reactionType)
            state = res.updatedState
        }
        val fifthAfterMedium = CheekyTeaseEngine.evaluateReview(state, ReviewRating.EASY, true)
        assertEquals(CheekyReactionType.TEASE, fifthAfterMedium.reactionType)

        // Pressing HARD also shows NORMAL_LINE and resets counter to 0
        val hard = CheekyTeaseEngine.evaluateReview(fifthAfterMedium.updatedState, ReviewRating.HARD, true)
        assertEquals(CheekyReactionType.NORMAL_LINE, hard.reactionType)
        assertEquals(0, hard.updatedState.consecutiveEasyCount)
    }

    @Test
    fun tenEasyAnswersInARowProduceTenDistinctLinesNineNormalAndOneTease() {
        var tracker = CheekyTrackerState()
        var normalDeck = LinePoolState()
        var teaseDeck = LinePoolState()
        val shownLines = mutableListOf<String>()
        var teaseCount = 0
        var normalCount = 0
        val species = CreatureSpecies.SPARK
        val random = Random(123)

        repeat(10) {
            val eval = CheekyTeaseEngine.evaluateReview(tracker, ReviewRating.EASY, teasingEnabled = true)
            tracker = eval.updatedState
            if (eval.reactionType == CheekyReactionType.TEASE) {
                teaseCount++
                val pick = LinePoolDeck.pickNext(StoryCatalog.teasePoolFor(species, isEgg = false), teaseDeck, random)
                teaseDeck = pick.nextState
                shownLines.add(pick.line)
            } else {
                normalCount++
                val pick = LinePoolDeck.pickNext(StoryCatalog.normalPoolFor(species, isEgg = false), normalDeck, random)
                normalDeck = pick.nextState
                shownLines.add(pick.line)
            }
        }

        assertEquals(1, teaseCount)
        assertEquals(9, normalCount)
        assertEquals(10, shownLines.distinct().size)
    }

    @Test
    fun whenTeasingDisabledEveryReviewShowsNormalLineAndTeasesNeverFire() {
        var state = CheekyTrackerState()
        for (i in 1..30) {
            val res = CheekyTeaseEngine.evaluateReview(
                state = state,
                rating = ReviewRating.EASY,
                teasingEnabled = false
            )
            assertEquals("Card $i must show NORMAL_LINE when teasing is off", CheekyReactionType.NORMAL_LINE, res.reactionType)
            state = res.updatedState
        }
    }

    @Test
    fun shuffleDeckExhaustsAllLinesBeforeReshuffleAndNeverRepeatsAcrossBoundary() {
        val random = Random(42)
        CreatureSpecies.entries.forEach { species ->
            val voice = StoryCatalog.voiceFor(species)
            assertEquals("${species.id} must have 50 distinct normal lines", 50, voice.normalReactionLines.distinct().size)
            assertEquals("${species.id} must have 20 distinct tease lines", 20, voice.cheekyTeaseLines.distinct().size)

            var normalDeck = LinePoolState()
            val firstNormalCycle = mutableListOf<String>()
            repeat(50) {
                val pick = LinePoolDeck.pickNext(voice.normalReactionLines, normalDeck, random)
                firstNormalCycle.add(pick.line)
                normalDeck = pick.nextState
            }
            assertEquals(50, firstNormalCycle.distinct().size)
            val afterNormalReshuffle = LinePoolDeck.pickNext(voice.normalReactionLines, normalDeck, random)
            assertNotEquals(
                "First line after normal reshuffle must not equal last line before reshuffle",
                firstNormalCycle.last(),
                afterNormalReshuffle.line
            )

            var teaseDeck = LinePoolState()
            val firstTeaseCycle = mutableListOf<String>()
            repeat(20) {
                val pick = LinePoolDeck.pickNext(voice.cheekyTeaseLines, teaseDeck, random)
                firstTeaseCycle.add(pick.line)
                teaseDeck = pick.nextState
            }
            assertEquals(20, firstTeaseCycle.distinct().size)
            val afterTeaseReshuffle = LinePoolDeck.pickNext(voice.cheekyTeaseLines, teaseDeck, random)
            assertNotEquals(
                "First line after tease reshuffle must not equal last line before reshuffle",
                firstTeaseCycle.last(),
                afterTeaseReshuffle.line
            )
        }
    }

    @Test
    fun linePoolStatePersistsProgressAcrossRestartAndNeverRepeatsBeforeExhaustion() {
        val pool = StoryCatalog.normalPoolFor(CreatureSpecies.MOSS, isEgg = false)
        val random = Random(99)
        var deck = LinePoolState()
        val seenBeforeRestart = mutableListOf<String>()

        // Use 25 lines, then "close and reopen app" by serializing/deserializing
        repeat(25) {
            val pick = LinePoolDeck.pickNext(pool, deck, random)
            seenBeforeRestart.add(pick.line)
            deck = pick.nextState
        }
        val persistedRaw = deck.serialize()
        var restoredDeck = LinePoolState.deserialize(persistedRaw)

        val seenAfterRestart = mutableListOf<String>()
        repeat(25) {
            val pick = LinePoolDeck.pickNext(pool, restoredDeck, random)
            seenAfterRestart.add(pick.line)
            restoredDeck = pick.nextState
        }

        val combined50 = seenBeforeRestart + seenAfterRestart
        assertEquals("All 50 lines must be unique across app restart", 50, combined50.distinct().size)
    }

    @Test
    fun preHatchEggHasAtLeast20NeutralLinesAndNoRepeatsAndNeverRevealsCreature() {
        assertTrue(StoryCatalog.EGG_TEASE_LINES.contains("تخم یه چیزی حس می‌کنه... 🥚🤨"))
        assertTrue(StoryCatalog.EGG_TEASE_LINES.distinct().size >= 20)
        assertTrue(StoryCatalog.EGG_NORMAL_LINES.distinct().size >= 20)

        val creatureRevealHints = listOf("روباه", "گوزن", "لاک‌پشت", "نهنگ", "جغد", "شبح", "عروس دریایی", "جرقه", "خزه", "سایه")
        (StoryCatalog.EGG_TEASE_LINES + StoryCatalog.EGG_NORMAL_LINES).forEach { line ->
            creatureRevealHints.forEach { hint ->
                assertFalse("Egg line should never reveal creature '$hint': $line", line.contains(hint))
            }
        }

        val random = Random(7)
        var eggDeck = LinePoolState()
        val eggCycle = mutableListOf<String>()
        repeat(StoryCatalog.EGG_NORMAL_LINES.size) {
            val pick = LinePoolDeck.pickNext(StoryCatalog.EGG_NORMAL_LINES, eggDeck, random)
            eggCycle.add(pick.line)
            eggDeck = pick.nextState
        }
        assertEquals(StoryCatalog.EGG_NORMAL_LINES.size, eggCycle.distinct().size)
    }
}

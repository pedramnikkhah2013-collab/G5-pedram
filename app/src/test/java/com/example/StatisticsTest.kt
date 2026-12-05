package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.FlashcardRepository
import com.example.data.local.FlashcardEntity
import com.example.data.local.G5Database
import com.example.data.local.ReviewLogEntity
import com.example.domain.LeitnerConfig
import com.example.domain.ReviewRating
import com.example.domain.StatisticsEngine
import com.example.domain.StatsTimeRange
import com.example.ui.components.computeCleanYAxisTicks
import com.example.ui.screens.StatisticsScreen
import com.example.ui.theme.G5BoxTheme
import com.example.util.civilToEpochDay
import com.example.util.epochDayToCivil
import com.example.util.epochDayToJalali
import com.example.util.formatJalaliShortDate
import com.example.util.persianWeekdayFull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp")
class StatisticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `jalali and civil date conversions and weekday formatters are accurate`() {
        val nowruzEpoch = civilToEpochDay(2024, 3, 20)
        assertEquals(Triple(2024, 3, 20), epochDayToCivil(nowruzEpoch))
        assertEquals(Triple(1403, 1, 1), epochDayToJalali(nowruzEpoch))
        assertEquals("۱ فروردین", formatJalaliShortDate(nowruzEpoch))
        assertEquals("چهارشنبه", persianWeekdayFull(nowruzEpoch))

        val dec5Epoch = civilToEpochDay(2026, 12, 5)
        assertEquals(Triple(1405, 9, 14), epochDayToJalali(dec5Epoch))
        assertEquals("۱۴ آذر", formatJalaliShortDate(dec5Epoch))
        assertEquals("شنبه", persianWeekdayFull(dec5Epoch))
    }

    @Test
    fun `computeCleanYAxisTicks always yields clean readable integers`() {
        assertEquals(listOf(0, 50, 100), computeCleanYAxisTicks(95, isPercent = true))
        assertEquals(listOf(0, 1, 2, 3), computeCleanYAxisTicks(2, isPercent = false))
        assertEquals(listOf(0, 2, 4, 6), computeCleanYAxisTicks(5, isPercent = false))
        assertEquals(listOf(0, 10, 20, 30), computeCleanYAxisTicks(28, isPercent = false))
    }

    @Test
    fun `statistics engine handles no data with friendly empty state`() {
        val today = civilToEpochDay(2026, 12, 5)
        val summary = StatisticsEngine.compute(
            cards = emptyList(),
            reviewLogs = emptyList(),
            todayEpochDay = today,
            currentStreak = 0,
            totalMemoryStars = 0,
            totalCardsReviewedFallback = 0
        )

        assertFalse(summary.hasEnoughChartData)
        assertEquals(0, summary.todayReviewsCount)
        assertEquals(0, summary.ratingsShare.total)
        assertEquals(7, summary.points7Days.size)
        assertEquals(30, summary.points30Days.size)
        assertTrue(summary.points7Days.all { it.reviewCount == 0 && it.masteryPercent == 0f })
        assertTrue(summary.points30Days.all { it.reviewCount == 0 && it.masteryPercent == 0f })
    }

    @Test
    fun `statistics engine handles a little data with zero gap days and positive trend`() {
        val today = civilToEpochDay(2026, 12, 5)
        val cards = listOf(
            FlashcardEntity(id = 1L, question = "کارت اول", answer = "پاسخ ۱", compartment = 2, dueAtMillis = 0L, reviewCount = 2),
            FlashcardEntity(id = 2L, question = "کارت دوم", answer = "پاسخ ۲", compartment = 5, dueAtMillis = 0L, reviewCount = 3)
        )
        val logs = listOf(
            // 4 days ago: 2 HARD (0% mastery)
            ReviewLogEntity(id = 1L, cardId = 1L, cardQuestion = "کارت اول", rating = ReviewRating.HARD.name, reviewedAtMillis = 1000L, epochDay = today - 4),
            ReviewLogEntity(id = 2L, cardId = 1L, cardQuestion = "کارت اول", rating = ReviewRating.HARD.name, reviewedAtMillis = 2000L, epochDay = today - 4),
            // Today: 2 EASY (100% mastery)
            ReviewLogEntity(id = 3L, cardId = 2L, cardQuestion = "کارت دوم", rating = ReviewRating.EASY.name, reviewedAtMillis = 3000L, epochDay = today),
            ReviewLogEntity(id = 4L, cardId = 1L, cardQuestion = "کارت اول", rating = ReviewRating.MEDIUM.name, reviewedAtMillis = 4000L, epochDay = today)
        )

        val summary = StatisticsEngine.compute(
            cards = cards,
            reviewLogs = logs,
            todayEpochDay = today,
            currentStreak = 1,
            totalMemoryStars = 7,
            totalCardsReviewedFallback = 4
        )

        assertTrue(summary.hasEnoughChartData)
        assertEquals(2, summary.todayReviewsCount)
        assertEquals(100, summary.todayMasteryPercent)
        assertEquals(7, summary.points7Days.size)

        // Gap days (today - 3, today - 2, today - 1) stay cleanly at zero
        val gapDay = summary.points7Days.first { it.epochDay == today - 2 }
        assertEquals(0, gapDay.reviewCount)
        assertEquals(0f, gapDay.masteryPercent, 0.001f)

        // Hardest card identified
        assertEquals(1, summary.hardestCards.size)
        assertEquals("کارت اول", summary.hardestCards[0].question)
        assertEquals(2, summary.hardestCards[0].hardCount)
        assertEquals(1, summary.masteredCardsCount)
        assertTrue(summary.trendMessage7Days.contains("📈"))
    }

    @Test
    fun `statistics engine handles lots of data across 30 days and encouraging lower trend message`() {
        val today = civilToEpochDay(2026, 12, 5)
        val cards = (1L..10L).map { idx ->
            FlashcardEntity(
                id = idx,
                question = "پرسش شماره $idx",
                answer = "پاسخ $idx",
                compartment = if (idx <= 3L) LeitnerConfig.STAGE_EASY else LeitnerConfig.STAGE_MEDIUM,
                dueAtMillis = 0L,
                reviewCount = 5
            )
        }
        val logs = mutableListOf<ReviewLogEntity>()
        var logId = 1L
        // Older 20 days: high mastery (mostly EASY), varied counts
        for (offset in 29 downTo 10) {
            val day = today - offset.toLong()
            val count = (offset % 5) + 4
            repeat(count) { i ->
                val rating = if (i == 0 && offset % 4 == 0) ReviewRating.HARD else ReviewRating.EASY
                logs.add(
                    ReviewLogEntity(
                        id = logId++,
                        cardId = ((i % 10) + 1).toLong(),
                        cardQuestion = "پرسش شماره ${(i % 10) + 1}",
                        rating = rating.name,
                        reviewedAtMillis = logId * 1000L,
                        epochDay = day
                    )
                )
            }
        }
        // Recent 7 days: lower mastery (mix with more HARD) to verify gentle non-shaming encouragement
        for (offset in 6 downTo 0) {
            val day = today - offset.toLong()
            val count = 6 + (offset % 4)
            repeat(count) { i ->
                val rating = if (i < 4) ReviewRating.HARD else ReviewRating.MEDIUM
                logs.add(
                    ReviewLogEntity(
                        id = logId++,
                        cardId = 1L,
                        cardQuestion = "پرسش شماره 1",
                        rating = rating.name,
                        reviewedAtMillis = logId * 1000L,
                        epochDay = day
                    )
                )
            }
        }

        val summary = StatisticsEngine.compute(
            cards = cards,
            reviewLogs = logs,
            todayEpochDay = today,
            currentStreak = 7,
            totalMemoryStars = 280,
            totalCardsReviewedFallback = logs.size
        )

        assertTrue(summary.hasEnoughChartData)
        assertEquals(30, summary.pointsFor(StatsTimeRange.DAYS_30).size)
        assertEquals(logs.size, summary.totalReviewsCount)
        assertEquals(1L, summary.hardestCards.first().cardId)
        assertTrue(summary.trendMessage30Days.isNotBlank())
        assertTrue(summary.trendMessage30Days.contains("💛"))
    }

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.gentleScrollDown(pixels: Float) {
        onNodeWithTag("statistics_lazy_column").performTouchInput {
            val start = Offset(centerX, bottom * 0.8f)
            down(start)
            val steps = 8
            val stepY = pixels / steps
            for (i in 1..steps) {
                moveTo(Offset(centerX, start.y - stepY * i), delayMillis = 20L)
            }
            // Hold briefly before releasing so fling velocity decays to zero
            moveTo(Offset(centerX, start.y - pixels), delayMillis = 120L)
            up()
        }
        mainClock.advanceTimeBy(150L)
        waitForIdle()
    }

    @Test
    fun `statistics screen renders friendly empty state with no data at 1_4x font scale`() {
        composeRule.mainClock.autoAdvance = false
        val today = civilToEpochDay(2026, 12, 5)
        val emptySummary = StatisticsEngine.compute(
            cards = emptyList(),
            reviewLogs = emptyList(),
            todayEpochDay = today,
            currentStreak = 0,
            totalMemoryStars = 0,
            totalCardsReviewedFallback = 0
        )

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.4f)
            ) {
                G5BoxTheme {
                    Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                        StatisticsScreen(
                            summary = emptySummary,
                            companionName = "شراره"
                        )
                    }
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stats_today_card").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_streak_card").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_range_7d").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_range_30d").assertIsDisplayed()
        composeRule.onNodeWithTag("reviews_per_day_card").assertIsDisplayed()
        composeRule.gentleScrollDown(240f)
        composeRule.onAllNodesWithText(StatisticsEngine.EMPTY_CHARTS_MESSAGE, useUnmergedTree = true)
            .assertCountEquals(2)
    }

    @Test
    fun `statistics screen with a little data renders smooth line charts and shows tooltip on tap`() {
        val today = civilToEpochDay(2026, 12, 5)
        val cards = listOf(
            FlashcardEntity(id = 1L, question = "معنی resilience؟", answer = "تاب‌آوری", compartment = 3, dueAtMillis = 0L, reviewCount = 4)
        )
        val logs = listOf(
            ReviewLogEntity(id = 1L, cardId = 1L, cardQuestion = "معنی resilience؟", rating = ReviewRating.HARD.name, reviewedAtMillis = 100L, epochDay = today - 3),
            ReviewLogEntity(id = 2L, cardId = 1L, cardQuestion = "معنی resilience؟", rating = ReviewRating.MEDIUM.name, reviewedAtMillis = 200L, epochDay = today - 1),
            ReviewLogEntity(id = 3L, cardId = 1L, cardQuestion = "معنی resilience؟", rating = ReviewRating.EASY.name, reviewedAtMillis = 300L, epochDay = today),
            ReviewLogEntity(id = 4L, cardId = 1L, cardQuestion = "معنی resilience؟", rating = ReviewRating.EASY.name, reviewedAtMillis = 400L, epochDay = today)
        )
        val summary = StatisticsEngine.compute(
            cards = cards,
            reviewLogs = logs,
            todayEpochDay = today,
            currentStreak = 2,
            totalMemoryStars = 9,
            totalCardsReviewedFallback = 4
        )

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    StatisticsScreen(summary = summary, companionName = "جرقه‌کوچولو")
                }
            }
        }

        composeRule.waitForIdle()

        val reviewsChart = composeRule.onNodeWithTag("reviews_per_day_chart")
        reviewsChart.assertIsDisplayed()

        // Tap near the right edge of the plot -> tooltip appears
        reviewsChart.performTouchInput {
            click(Offset(width * 0.72f, height * 0.5f))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reviews_chart_tooltip").assertIsDisplayed()

        // Scroll to mastery trend chart and verify it displays + tooltip works
        composeRule.gentleScrollDown(360f)
        composeRule.waitForIdle()

        val masteryChart = composeRule.onNodeWithTag("mastery_trend_chart")
        masteryChart.assertIsDisplayed()
        composeRule.gentleScrollDown(80f)
        composeRule.onNodeWithTag("mastery_trend_sentence").assertIsDisplayed()

        masteryChart.performTouchInput {
            click(Offset(width * 0.72f, height * 0.5f))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mastery_chart_tooltip").assertIsDisplayed()
    }

    @Test
    fun `statistics screen with lots of data switches between 7d and 30d and displays all sections`() {
        composeRule.mainClock.autoAdvance = false
        val today = civilToEpochDay(2026, 12, 5)
        val cards = (1L..5L).map { id ->
            FlashcardEntity(id = id, question = "سوال $id", answer = "پاسخ $id", compartment = 5, dueAtMillis = 0L, reviewCount = 10)
        }
        val logs = mutableListOf<ReviewLogEntity>()
        var logId = 1L
        for (offset in 29 downTo 0) {
            val day = today - offset
            val count = ((29 - offset) % 7) + 1
            repeat(count) { i ->
                val rating = when {
                    offset > 14 && i % 2 == 0 -> ReviewRating.HARD
                    i % 3 == 0 -> ReviewRating.MEDIUM
                    else -> ReviewRating.EASY
                }
                logs.add(
                    ReviewLogEntity(
                        id = logId++,
                        cardId = ((i % 5) + 1).toLong(),
                        cardQuestion = "سوال ${(i % 5) + 1}",
                        rating = rating.name,
                        reviewedAtMillis = logId * 1000L,
                        epochDay = day
                    )
                )
            }
        }
        val summary = StatisticsEngine.compute(
            cards = cards,
            reviewLogs = logs,
            todayEpochDay = today,
            currentStreak = 30,
            totalMemoryStars = 350,
            totalCardsReviewedFallback = logs.size
        )

        composeRule.setContent {
            G5BoxTheme {
                Box(modifier = Modifier.width(360.dp).height(640.dp)) {
                    StatisticsScreen(summary = summary, companionName = "نور")
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()

        // Switch to 30 days
        composeRule.onNodeWithTag("stats_range_30d").performClick()
        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("reviews_per_day_chart").assertIsDisplayed()

        // Scroll through the rest of Statistics sections (mastery trend, ratings share, hardest cards, totals)
        composeRule.gentleScrollDown(360f)
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mastery_trend_chart").assertIsDisplayed()
        composeRule.gentleScrollDown(80f)
        composeRule.onNodeWithTag("mastery_trend_sentence").assertIsDisplayed()

        composeRule.gentleScrollDown(260f)
        composeRule.onNodeWithTag("stats_ratings_share_card").assertIsDisplayed()

        composeRule.gentleScrollDown(260f)
        composeRule.onNodeWithTag("stats_hardest_cards_card").assertIsDisplayed()

        composeRule.gentleScrollDown(260f)
        composeRule.onNodeWithTag("stats_totals_card").assertIsDisplayed()
    }

    @Test
    fun `submitting review records review log entry accurately in Room`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, G5Database::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = FlashcardRepository(db.flashcardDao(), db.reviewLogDao())

        val cardId = db.flashcardDao().insertCard(
            FlashcardEntity(
                question = "تست ثبت مرور",
                answer = "پاسخ",
                dueAtMillis = 0L
            )
        )
        val savedCard = db.flashcardDao().observeAllCards().first().first { it.id == cardId }
        val fixedNow = 1_765_000_000_000L
        repo.submitReview(savedCard, ReviewRating.EASY, nowMillis = fixedNow)

        val logs = repo.allReviewLogs.first()
        assertEquals(1, logs.size)
        assertEquals(cardId, logs[0].cardId)
        assertEquals(ReviewRating.EASY.name, logs[0].rating)
        assertEquals(fixedNow, logs[0].reviewedAtMillis)

        db.close()
    }
}

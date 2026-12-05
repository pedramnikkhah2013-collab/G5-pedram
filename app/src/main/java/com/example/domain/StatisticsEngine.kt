package com.example.domain

import com.example.data.local.FlashcardEntity
import com.example.data.local.ReviewLogEntity
import com.example.util.epochDayToJalali
import com.example.util.formatJalaliFullDateWithWeekday
import com.example.util.formatJalaliShortDate
import com.example.util.persianWeekdayCompact
import com.example.util.persianWeekdayFull
import com.example.util.toPersianDigits
import kotlin.math.roundToInt

enum class StatsTimeRange(val days: Int, val labelPersian: String) {
    DAYS_7(7, "۷ روز"),
    DAYS_30(30, "۳۰ روز")
}

data class DailyStatsPoint(
    val epochDay: Long,
    val reviewCount: Int,
    val masteryPercent: Float,
    val easyOrMediumCount: Int,
    val hardCount: Int,
    val weekdayFull: String,
    val weekdayCompact: String,
    val jalaliDayNumberPersian: String,
    val jalaliShortDate: String,
    val tooltipDateLabel: String
)

data class RatingsShare(
    val easyCount: Int = 0,
    val mediumCount: Int = 0,
    val hardCount: Int = 0
) {
    val total: Int get() = easyCount + mediumCount + hardCount

    val easyPercent: Int
        get() = if (total == 0) 0 else ((easyCount * 100f) / total).roundToInt()

    val mediumPercent: Int
        get() = if (total == 0) 0 else ((mediumCount * 100f) / total).roundToInt()

    val hardPercent: Int
        get() = if (total == 0) 0 else (100 - easyPercent - mediumPercent).coerceIn(0, 100)
}

data class HardestCardStat(
    val cardId: Long,
    val question: String,
    val hardCount: Int,
    val totalReviews: Int
)

data class StatisticsSummary(
    val todayReviewsCount: Int = 0,
    val todayMasteryPercent: Int? = null,
    val currentStreak: Int = 0,
    val ratingsShare: RatingsShare = RatingsShare(),
    val hardestCards: List<HardestCardStat> = emptyList(),
    val totalCardsCount: Int = 0,
    val totalReviewsCount: Int = 0,
    val masteredCardsCount: Int = 0,
    val totalMemoryStars: Int = 0,
    val hasEnoughChartData: Boolean = false,
    val points7Days: List<DailyStatsPoint> = emptyList(),
    val points30Days: List<DailyStatsPoint> = emptyList(),
    val trendMessage7Days: String = "",
    val trendMessage30Days: String = ""
) {
    fun pointsFor(range: StatsTimeRange): List<DailyStatsPoint> = when (range) {
        StatsTimeRange.DAYS_7 -> points7Days
        StatsTimeRange.DAYS_30 -> points30Days
    }

    fun trendMessageFor(range: StatsTimeRange): String = when (range) {
        StatsTimeRange.DAYS_7 -> trendMessage7Days
        StatsTimeRange.DAYS_30 -> trendMessage30Days
    }
}

object StatisticsEngine {

    const val EMPTY_CHARTS_MESSAGE =
        "هنوز داده‌ی کافی نیست، چند روز دیگه مرور کن تا نمودارت رو ببینی 📊"

    fun compute(
        cards: List<FlashcardEntity>,
        reviewLogs: List<ReviewLogEntity>,
        todayEpochDay: Long,
        currentStreak: Int,
        totalMemoryStars: Int,
        totalCardsReviewedFallback: Int
    ): StatisticsSummary {
        val logsByDay = reviewLogs.groupBy { it.epochDay }
        val activeDaysCount = logsByDay.count { it.value.isNotEmpty() }

        val todayLogs = logsByDay[todayEpochDay].orEmpty()
        val todayReviewsCount = todayLogs.size
        val todayGoodCount = todayLogs.count {
            it.rating == ReviewRating.EASY.name || it.rating == ReviewRating.MEDIUM.name
        }
        val todayMasteryPercent = if (todayReviewsCount > 0) {
            ((todayGoodCount * 100f) / todayReviewsCount).roundToInt().coerceIn(0, 100)
        } else {
            null
        }

        val easyTotal = reviewLogs.count { it.rating == ReviewRating.EASY.name }
        val mediumTotal = reviewLogs.count { it.rating == ReviewRating.MEDIUM.name }
        val hardTotal = reviewLogs.count { it.rating == ReviewRating.HARD.name }

        val cardsById = cards.associateBy { it.id }
        val hardestCards = reviewLogs
            .groupBy { it.cardId }
            .mapNotNull { (cardId, cardLogs) ->
                val hardCount = cardLogs.count { it.rating == ReviewRating.HARD.name }
                if (hardCount <= 0) return@mapNotNull null
                val question = cardsById[cardId]?.question
                    ?: cardLogs.lastOrNull()?.cardQuestion
                    ?: return@mapNotNull null
                HardestCardStat(
                    cardId = cardId,
                    question = question,
                    hardCount = hardCount,
                    totalReviews = cardLogs.size
                )
            }
            .sortedWith(
                compareByDescending<HardestCardStat> { it.hardCount }
                    .thenByDescending { it.totalReviews }
                    .thenBy { it.cardId }
            )
            .take(G5GameConfig.STATS_MAX_HARDEST_CARDS)

        val points7 = buildDailySeries(
            logsByDay = logsByDay,
            todayEpochDay = todayEpochDay,
            daysCount = StatsTimeRange.DAYS_7.days
        )
        val points30 = buildDailySeries(
            logsByDay = logsByDay,
            todayEpochDay = todayEpochDay,
            daysCount = StatsTimeRange.DAYS_30.days
        )

        val hasEnoughData = activeDaysCount >= G5GameConfig.STATS_MIN_ACTIVE_DAYS_FOR_CHARTS

        return StatisticsSummary(
            todayReviewsCount = todayReviewsCount,
            todayMasteryPercent = todayMasteryPercent,
            currentStreak = currentStreak,
            ratingsShare = RatingsShare(
                easyCount = easyTotal,
                mediumCount = mediumTotal,
                hardCount = hardTotal
            ),
            hardestCards = hardestCards,
            totalCardsCount = cards.size,
            totalReviewsCount = maxOf(reviewLogs.size, totalCardsReviewedFallback),
            masteredCardsCount = cards.count { it.compartment >= LeitnerConfig.STAGE_EASY },
            totalMemoryStars = totalMemoryStars,
            hasEnoughChartData = hasEnoughData,
            points7Days = points7,
            points30Days = points30,
            trendMessage7Days = if (hasEnoughData) {
                computeTrendMessage(points7, todayEpochDay = todayEpochDay, isThirtyDay = false)
            } else {
                ""
            },
            trendMessage30Days = if (hasEnoughData) {
                computeTrendMessage(points30, todayEpochDay = todayEpochDay, isThirtyDay = true)
            } else {
                ""
            }
        )
    }

    private fun buildDailySeries(
        logsByDay: Map<Long, List<ReviewLogEntity>>,
        todayEpochDay: Long,
        daysCount: Int
    ): List<DailyStatsPoint> {
        val startDay = todayEpochDay - (daysCount - 1).toLong()
        return (0 until daysCount).map { offset ->
            val day = startDay + offset.toLong()
            val dayLogs = logsByDay[day].orEmpty()
            val total = dayLogs.size
            val good = dayLogs.count {
                it.rating == ReviewRating.EASY.name || it.rating == ReviewRating.MEDIUM.name
            }
            val hard = dayLogs.count { it.rating == ReviewRating.HARD.name }
            val mastery = if (total == 0) {
                0f
            } else {
                ((good.toFloat() / total.toFloat()) * 100f).coerceIn(0f, 100f)
            }
            val (_, _, jd) = epochDayToJalali(day)
            DailyStatsPoint(
                epochDay = day,
                reviewCount = total,
                masteryPercent = mastery,
                easyOrMediumCount = good,
                hardCount = hard,
                weekdayFull = persianWeekdayFull(day),
                weekdayCompact = persianWeekdayCompact(day),
                jalaliDayNumberPersian = jd.toPersianDigits(),
                jalaliShortDate = formatJalaliShortDate(day),
                tooltipDateLabel = formatJalaliFullDateWithWeekday(day)
            )
        }
    }

    internal fun computeTrendMessage(
        points: List<DailyStatsPoint>,
        todayEpochDay: Long,
        isThirtyDay: Boolean
    ): String {
        val activePoints = points.filter { it.reviewCount > 0 }
        if (activePoints.isEmpty()) return ""
        if (activePoints.size == 1) {
            return if (activePoints.first().masteryPercent >= G5GameConfig.STATS_HIGH_MASTERY_THRESHOLD) {
                "شروع عالی با تسلط بالا؛ چند روز دیگه نمودار کامل‌تر می‌شه ✨"
            } else {
                "شروع خوبیه! با تکرار کارت‌ها تسلطت روزبه‌روز بیشتر می‌شه 🌱"
            }
        }

        val (earlier, recent) = if (isThirtyDay) {
            val recentWeek = activePoints.filter {
                it.epochDay >= todayEpochDay - G5GameConfig.STATS_RECENT_WEEK_LOOKBACK_DAYS
            }
            val priorDays = activePoints.filter {
                it.epochDay < todayEpochDay - G5GameConfig.STATS_RECENT_WEEK_LOOKBACK_DAYS
            }
            if (recentWeek.isNotEmpty() && priorDays.isNotEmpty()) {
                priorDays to recentWeek
            } else {
                val mid = activePoints.size / 2
                activePoints.take(mid) to activePoints.drop(mid)
            }
        } else {
            val mid = activePoints.size / 2
            activePoints.take(mid) to activePoints.drop(mid)
        }

        val earlierMastery = weightedMastery(earlier)
        val recentMastery = weightedMastery(recent)
        val delta = recentMastery - earlierMastery

        return when {
            delta >= G5GameConfig.STATS_TREND_DELTA_THRESHOLD -> if (isThirtyDay) {
                "نسبت به هفته‌ی پیش پیشرفت کردی! 📈"
            } else {
                "تسلطت نسبت به روزهای قبل پیشرفت کرده! 📈"
            }
            delta > -G5GameConfig.STATS_TREND_DELTA_THRESHOLD -> if (
                recentMastery >= G5GameConfig.STATS_HIGH_MASTERY_THRESHOLD
            ) {
                "تسلطت عالی و پایداره؛ همین‌طور با آرامش ادامه بده ✨"
            } else {
                "روندت ثابت و آرومه؛ با مرور منظم کم‌کم تسلطت بالاتر میره 🌱"
            }
            else ->
                "کارت‌های سخت یعنی داری چیزهای تازه می‌آموزی؛ با یکی‌دو مرور دیگه جا می‌افته 💛"
        }
    }

    private fun weightedMastery(points: List<DailyStatsPoint>): Float {
        val totalReviews = points.sumOf { it.reviewCount }
        if (totalReviews <= 0) return 0f
        val totalGood = points.sumOf { it.easyOrMediumCount }
        return (totalGood.toFloat() / totalReviews.toFloat()) * 100f
    }
}

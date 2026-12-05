package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.HardestCardStat
import com.example.domain.RatingsShare
import com.example.domain.StatisticsSummary
import com.example.domain.StatsTimeRange
import com.example.ui.components.ChartEmptyStateBox
import com.example.ui.components.CozySmoothLineChart
import com.example.ui.components.MemoryStarIcon
import com.example.ui.components.pressScale
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TerracottaRed
import com.example.util.formatPercentagePersian
import com.example.util.toPersianDigits

@Composable
fun StatisticsScreen(
    summary: StatisticsSummary,
    companionName: String,
    modifier: Modifier = Modifier
) {
    var selectedRange by rememberSaveable { mutableStateOf(StatsTimeRange.DAYS_7) }
    val activePoints = remember(summary, selectedRange) {
        summary.pointsFor(selectedRange)
    }
    val trendMessage = remember(summary, selectedRange) {
        summary.trendMessageFor(selectedRange)
    }

    val reviewsLineColor = MaterialTheme.colorScheme.secondary
    val masteryLineColor = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("statistics_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .testTag("statistics_lazy_column"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "آمار و پیشرفت",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "گزارش مرورها و روند تسلط همراه با $companionName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Today & Streak cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HighlightMetricCard(
                        icon = Icons.Rounded.Today,
                        accent = MaterialTheme.colorScheme.primary,
                        label = "امروز",
                        value = "${summary.todayReviewsCount.toPersianDigits()} مرور",
                        caption = summary.todayMasteryPercent?.let {
                            "${formatPercentagePersian(it)} تسلط امروز"
                        } ?: "آماده برای مرور",
                        tag = "stats_today_card",
                        modifier = Modifier.weight(1f)
                    )
                    HighlightMetricCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = SaffronGold,
                        label = "زنجیره روزانه",
                        value = "${summary.currentStreak.toPersianDigits()} روز",
                        caption = if (summary.currentStreak > 0) "شعله‌ات روشنه!" else "از امروز شروع کن",
                        tag = "stats_streak_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7-day / 30-day switch above the charts
            item {
                StatsTimeRangeSwitch(
                    selectedRange = selectedRange,
                    onSelectRange = { selectedRange = it }
                )
            }

            // Chart 1: Reviews Per Day (smooth line chart)
            item {
                CozyStatsSectionCard(
                    title = "مرور در روز",
                    subtitle = if (selectedRange == StatsTimeRange.DAYS_7) {
                        "تعداد کارت‌های مرور شده در ۷ روز اخیر"
                    } else {
                        "تعداد کارت‌های مرور شده در ۳۰ روز اخیر"
                    },
                    icon = Icons.Rounded.AutoGraph,
                    accent = reviewsLineColor,
                    modifier = Modifier.testTag("reviews_per_day_card")
                ) {
                    if (!summary.hasEnoughChartData) {
                        ChartEmptyStateBox(accentColor = reviewsLineColor)
                    } else {
                        CozySmoothLineChart(
                            points = activePoints,
                            timeRange = selectedRange,
                            isPercentChart = false,
                            lineColor = reviewsLineColor,
                            chartTestTag = "reviews_per_day_chart",
                            tooltipTestTag = "reviews_chart_tooltip"
                        )
                    }
                }
            }

            // Chart 2: Understanding Trend / Mastery Level (new smooth line chart)
            item {
                CozyStatsSectionCard(
                    title = "میزان تسلط",
                    subtitle = "درصد پاسخ‌های «آسان» و «متوسط» در هر روز",
                    icon = Icons.Rounded.Psychology,
                    accent = masteryLineColor,
                    modifier = Modifier.testTag("mastery_trend_card")
                ) {
                    if (!summary.hasEnoughChartData) {
                        ChartEmptyStateBox(accentColor = masteryLineColor)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CozySmoothLineChart(
                                points = activePoints,
                                timeRange = selectedRange,
                                isPercentChart = true,
                                lineColor = masteryLineColor,
                                chartTestTag = "mastery_trend_chart",
                                tooltipTestTag = "mastery_chart_tooltip"
                            )

                            if (trendMessage.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = masteryLineColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, masteryLineColor.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mastery_trend_sentence")
                                ) {
                                    Text(
                                        text = trendMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ratings Share
            item {
                RatingsShareCard(share = summary.ratingsShare)
            }

            // Hardest Cards
            item {
                HardestCardsSection(hardestCards = summary.hardestCards)
            }

            // Totals
            item {
                TotalsGridCard(summary = summary)
            }
        }
    }
}

@Composable
private fun HighlightMetricCard(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String,
    caption: String,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.36f)),
        tonalElevation = 1.dp,
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.15f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatsTimeRangeSwitch(
    selectedRange: StatsTimeRange,
    onSelectRange: (StatsTimeRange) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_range_switch")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatsTimeRange.entries.forEach { range ->
                val isSelected = selectedRange == range
                val interactionSource = remember(range) { MutableInteractionSource() }
                val tag = if (range == StatsTimeRange.DAYS_7) "stats_range_7d" else "stats_range_30d"
                Surface(
                    onClick = { onSelectRange(range) },
                    interactionSource = interactionSource,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressScale(interactionSource)
                        .testTag(tag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = range.labelPersian,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CozyStatsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            content()
        }
    }
}

@Composable
private fun RatingsShareCard(share: RatingsShare) {
    CozyStatsSectionCard(
        title = "سهم پاسخ‌ها",
        subtitle = "توزیع امتیازهای «آسان»، «متوسط» و «سخت»",
        icon = Icons.Rounded.CheckCircleOutline,
        accent = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("stats_ratings_share_card")
    ) {
        if (share.total == 0) {
            Text(
                text = "هنوز پاسخی ثبت نشده است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (share.easyCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(share.easyCount.toFloat())
                                .fillMaxHeight()
                                .background(EmeraldSage)
                        )
                    }
                    if (share.mediumCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(share.mediumCount.toFloat())
                                .fillMaxHeight()
                                .background(SaffronGold)
                        )
                    }
                    if (share.hardCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(share.hardCount.toFloat())
                                .fillMaxHeight()
                                .background(TerracottaRed)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RatingSharePill(
                        label = "آسان",
                        percent = share.easyPercent,
                        count = share.easyCount,
                        color = EmeraldSage,
                        modifier = Modifier.weight(1f)
                    )
                    RatingSharePill(
                        label = "متوسط",
                        percent = share.mediumPercent,
                        count = share.mediumCount,
                        color = SaffronGold,
                        modifier = Modifier.weight(1f)
                    )
                    RatingSharePill(
                        label = "سخت",
                        percent = share.hardPercent,
                        count = share.hardCount,
                        color = TerracottaRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingSharePill(
    label: String,
    percent: Int,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = formatPercentagePersian(percent),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
            Text(
                text = "${count.toPersianDigits()} بار",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HardestCardsSection(hardestCards: List<HardestCardStat>) {
    CozyStatsSectionCard(
        title = "سخت‌ترین کارت‌ها",
        subtitle = "کارت‌هایی که بیشتر به تکرار نیاز داشته‌اند",
        icon = Icons.Rounded.School,
        accent = TerracottaRed,
        modifier = Modifier.testTag("stats_hardest_cards_card")
    ) {
        if (hardestCards.isEmpty()) {
            Text(
                text = "فعلاً کارت سختی ثبت نشده؛ آفرین!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                hardestCards.forEach { card ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = card.question,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = TerracottaRed.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${card.hardCount.toPersianDigits()} بار سخت",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TerracottaRed,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalsGridCard(summary: StatisticsSummary) {
    CozyStatsSectionCard(
        title = "آمار کلی",
        subtitle = "خلاصه فعالیت تو در جعبه‌ی جی ۵",
        icon = Icons.Rounded.Style,
        accent = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("stats_totals_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TotalStatCell(
                    label = "کل کارت‌ها",
                    value = summary.totalCardsCount.toPersianDigits(),
                    modifier = Modifier.weight(1f)
                )
                TotalStatCell(
                    label = "کل مرورها",
                    value = summary.totalReviewsCount.toPersianDigits(),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TotalStatCell(
                    label = "کارت‌های مسلط",
                    value = summary.masteredCardsCount.toPersianDigits(),
                    modifier = Modifier.weight(1f)
                )
                TotalStatCell(
                    label = "ستاره‌های خاطره",
                    value = summary.totalMemoryStars.toPersianDigits(),
                    leadingStar = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TotalStatCell(
    label: String,
    value: String,
    leadingStar: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingStar) {
                    MemoryStarIcon(modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

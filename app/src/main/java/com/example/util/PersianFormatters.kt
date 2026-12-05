package com.example.util

import java.util.Calendar
import kotlin.math.ceil

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(PERSIAN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun Long.toPersianDigits(): String = toString().toPersianDigits()

fun currentLocalEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return civilToEpochDay(year, month, day)
}

fun civilToEpochDay(year: Int, month: Int, day: Int): Long {
    val y = year - if (month <= 2) 1 else 0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val mAdjusted = month + if (month > 2) -3 else 9
    val doy = (153 * mAdjusted + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097L + doe - 719468L
}

fun formatTimeUntilDuePersian(dueAtMillis: Long, nowMillis: Long): String {
    val diffMillis = dueAtMillis - nowMillis
    if (diffMillis <= 0L) return "آماده مرور"

    val totalMinutes = ceil(diffMillis / 60_000.0).toLong().coerceAtLeast(1L)
    if (totalMinutes < 60L) {
        return "${totalMinutes.toPersianDigits()} دقیقه دیگر"
    }

    val totalHours = totalMinutes / 60L
    if (totalHours < 24L) {
        return "${totalHours.toPersianDigits()} ساعت دیگر"
    }

    val days = ceil(diffMillis / 86_400_000.0).toLong().coerceAtLeast(1L)
    return "${days.toPersianDigits()} روز دیگر"
}

fun formatTimePersian(hour: Int, minute: Int): String {
    val hh = hour.toString().padStart(2, '0').toPersianDigits()
    val mm = minute.toString().padStart(2, '0').toPersianDigits()
    return "$hh:$mm"
}

fun epochDayToCivil(epochDay: Long): Triple<Int, Int, Int> {
    val z = epochDay + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + if (mp < 10L) 3L else -9L
    val finalY = y + if (m <= 2L) 1L else 0L
    return Triple(finalY.toInt(), m.toInt(), d.toInt())
}

fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + (days / 31)
        jd = 1 + (days % 31)
    } else {
        jm = 7 + ((days - 186) / 30)
        jd = 1 + ((days - 186) % 30)
    }
    return Triple(jy, jm, jd)
}

fun epochDayToJalali(epochDay: Long): Triple<Int, Int, Int> {
    val (gy, gm, gd) = epochDayToCivil(epochDay)
    return gregorianToJalali(gy, gm, gd)
}

private val JALALI_MONTH_NAMES = listOf(
    "فروردین",
    "اردیبهشت",
    "خرداد",
    "تیر",
    "مرداد",
    "شهریور",
    "مهر",
    "آبان",
    "آذر",
    "دی",
    "بهمن",
    "اسفند"
)

fun jalaliMonthNamePersian(month: Int): String =
    JALALI_MONTH_NAMES.getOrElse(month - 1) { "" }

// epochDay = 0 (1970-01-01) was Thursday
fun persianWeekdayFull(epochDay: Long): String = when (((epochDay % 7L) + 7L) % 7L) {
    0L -> "پنج‌شنبه"
    1L -> "جمعه"
    2L -> "شنبه"
    3L -> "یک‌شنبه"
    4L -> "دوشنبه"
    5L -> "سه‌شنبه"
    else -> "چهارشنبه"
}

fun persianWeekdayCompact(epochDay: Long): String = when (((epochDay % 7L) + 7L) % 7L) {
    0L -> "۵شنبه"
    1L -> "جمعه"
    2L -> "شنبه"
    3L -> "۱شنبه"
    4L -> "۲شنبه"
    5L -> "۳شنبه"
    else -> "۴شنبه"
}

fun formatJalaliShortDate(epochDay: Long): String {
    val (_, jm, jd) = epochDayToJalali(epochDay)
    return "${jd.toPersianDigits()} ${jalaliMonthNamePersian(jm)}"
}

fun formatJalaliFullDateWithWeekday(epochDay: Long): String {
    return "${persianWeekdayFull(epochDay)} ${formatJalaliShortDate(epochDay)}"
}

fun formatPercentagePersian(percent: Int): String =
    "${percent.coerceIn(0, 100).toPersianDigits()}٪"


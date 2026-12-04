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

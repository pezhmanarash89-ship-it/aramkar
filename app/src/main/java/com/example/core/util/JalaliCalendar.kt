package com.example.core.util

import java.util.Calendar
import java.util.Locale

data class JalaliDate(val year: Int, val month: Int, val day: Int)

object JalaliCalendar {
    private val monthNames = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val weekDayNames = arrayOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    private val weekDayShortNames = arrayOf(
        "ش", "ی", "د", "س", "چ", "پ", "ج"
    )

    fun monthName(month: Int): String = monthNames[(month - 1).coerceIn(0, 11)]
    fun weekDayName(persianIndex: Int): String = weekDayNames[persianIndex.coerceIn(0, 6)]
    fun weekDayShortName(persianIndex: Int): String = weekDayShortNames[persianIndex.coerceIn(0, 6)]

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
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
        return JalaliDate(jy, jm, jd)
    }

    fun isJalaliLeap(jy: Int): Boolean {
        val mod = (jy + 38) * 31 % 128
        return mod < 31
    }

    fun daysInJalaliMonth(jy: Int, jm: Int): Int = when {
        jm in 1..6 -> 31
        jm in 7..11 -> 30
        isJalaliLeap(jy) -> 30
        else -> 29
    }

    fun todayDayKey(): Int {
        val cal = Calendar.getInstance()
        return calendarToDayKey(cal)
    }

    fun epochToDayKey(epochMs: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        return calendarToDayKey(cal)
    }

    fun calendarToDayKey(cal: Calendar): Int {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return y * 10000 + m * 100 + d
    }

    fun dayKeyToCalendar(dayKey: Int): Calendar {
        val y = dayKey / 10000
        val m = (dayKey % 10000) / 100
        val d = dayKey % 100
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m - 1)
            set(Calendar.DAY_OF_MONTH, d)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun addDays(dayKey: Int, delta: Int): Int {
        val cal = dayKeyToCalendar(dayKey)
        cal.add(Calendar.DAY_OF_MONTH, delta)
        return calendarToDayKey(cal)
    }

    fun dayOfWeekPersianIndex(dayKey: Int): Int {
        val cal = dayKeyToCalendar(dayKey)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun weekStartDayKey(dayKey: Int): Int {
        val offset = dayOfWeekPersianIndex(dayKey)
        return addDays(dayKey, -offset)
    }

    fun weekDayKeys(anchorDayKey: Int): List<Int> {
        val start = weekStartDayKey(anchorDayKey)
        return (0..6).map { addDays(start, it) }
    }

    fun dayKeyToJalali(dayKey: Int): JalaliDate {
        val y = dayKey / 10000
        val m = (dayKey % 10000) / 100
        val d = dayKey % 100
        return gregorianToJalali(y, m, d)
    }

    fun formatFullDayFa(dayKey: Int): String {
        val j = dayKeyToJalali(dayKey)
        val wd = weekDayName(dayOfWeekPersianIndex(dayKey))
        return "$wd، ${j.day.toFa()} ${monthName(j.month)} ${j.year.toFa()}"
    }

    fun formatShortDayFa(dayKey: Int): String {
        val j = dayKeyToJalali(dayKey)
        return "${j.day.toFa()} ${monthName(j.month)}"
    }

    fun formatEpochDateFa(epochMs: Long): String {
        val j = dayKeyToJalali(epochToDayKey(epochMs))
        return "${j.day.toFa()} ${monthName(j.month)} ${j.year.toFa()}"
    }

    fun formatEpochDateTimeFa(epochMs: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        val h = String.format(Locale.US, "%02d", cal.get(Calendar.HOUR_OF_DAY)).toFa()
        val m = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE)).toFa()
        return "${formatEpochDateFa(epochMs)} • $h:$m"
    }

    fun formatMonthYearFa(dayKey: Int): String {
        val j = dayKeyToJalali(dayKey)
        return "${monthName(j.month)} ${j.year.toFa()}"
    }

    fun jalaliMonthDayKeys(anchorDayKey: Int): List<Int> {
        val target = dayKeyToJalali(anchorDayKey)
        val firstDayCandidate = (-31..0).map { addDays(anchorDayKey, it) }
            .firstOrNull {
                val j = dayKeyToJalali(it)
                j.year == target.year && j.month == target.month && j.day == 1
            } ?: anchorDayKey
        val totalDays = daysInJalaliMonth(target.year, target.month)
        return (0 until totalDays).map { addDays(firstDayCandidate, it) }
    }

    fun quarterTagForDayKey(dayKey: Int): String {
        val j = dayKeyToJalali(dayKey)
        val q = ((j.month - 1) / 3) + 1
        return "${j.year}-Q$q"
    }

    fun quarterLabelFa(tag: String): String {
        val parts = tag.split("-Q")
        val year = parts.getOrNull(0)?.toFa() ?: "۱۴۰۵"
        return when (parts.getOrNull(1)) {
            "1" -> "فروردین تا خرداد $year"
            "2" -> "تیر تا شهریور $year"
            "3" -> "مهر تا آذر $year"
            else -> "دی تا اسفند $year"
        }
    }

    val defaultAnnualQuarters = listOf("1405-Q4", "1406-Q1", "1406-Q2", "1406-Q3")
}

fun String.toFa(): String {
    val map = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(length)
    for (c in this) {
        if (c in '0'..'9') sb.append(map[c - '0']) else sb.append(c)
    }
    return sb.toString()
}

fun Int.toFa(): String = this.toString().toFa()
fun Long.toFa(): String = this.toString().toFa()

fun formatMinutesFa(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return when {
        h == 0 -> "${m.toFa()} دقیقه"
        m == 0 -> "${h.toFa()} ساعت"
        else -> "${h.toFa()}:${String.format(Locale.US, "%02d", m).toFa()} ساعت"
    }
}

fun formatHoursCompactFa(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return if (m == 0) "${h.toFa()} ساعت" else "${h.toFa()}س ${m.toFa()}د"
}

fun formatTimerSecondsFa(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s).toFa()
}

package com.example.expensetrackerapp.core.util

import java.time.LocalDate

object DateUtils {
    fun currentMonthRange(): Pair<Long, Long> {
        val now = LocalDate.now()
        val start = now.withDayOfMonth(1)
        val end = now.withDayOfMonth(now.lengthOfMonth())
        return start.toEpochDay() to end.toEpochDay()
    }

    fun monthStart(date: LocalDate): LocalDate = date.withDayOfMonth(1)

    fun sevenMonthsBack(): List<LocalDate> {
        val now = LocalDate.now()
        return (6 downTo 0).map { monthStart(now.minusMonths(it.toLong())) }
    }
}

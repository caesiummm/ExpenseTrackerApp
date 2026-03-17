package com.example.expensetrackerapp.domain.usecase.overview

import com.example.expensetrackerapp.core.util.DateUtils
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.TrendPoint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class GetMonthlyTrendUseCase(
    private val expenseRepo: ExpenseEntryRepository
) {
    operator fun invoke(): Flow<List<TrendPoint>> {
        val months = DateUtils.sevenMonthsBack()
        return expenseRepo.observeAllRegular().distinctUntilChanged().map { entries ->
            val grouped = entries.groupBy { entry ->
                entry.date.withDayOfMonth(1)
            }
            months.map { month ->
                TrendPoint(
                    month = month,
                    totalSpent = grouped[month]?.sumOf { it.amount } ?: 0.0
                )
            }
        }
    }
}

package com.nagp.financetracker.domain.usecase

import com.nagp.financetracker.data.repository.TransactionRepository
import com.nagp.financetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class GetMonthlyTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    /**
     * Returns a Flow of transactions in the current billing period.
     *
     * The billing period starts on [monthStartDay] of every month.
     * Example: startDay=5, today=July 3 → period is June 5 – July 4.
     *          startDay=5, today=July 10 → period is July 5 – August 4.
     */
    operator fun invoke(
        monthStartDay: Int,
        categoryFilter: String? = null
    ): Flow<List<Transaction>> {
        val (start, end) = currentPeriod(monthStartDay)
        val startMs = start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMs = end.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 86_399_999L

        return if (categoryFilter != null) {
            transactionRepository.getTransactionsByCategory(startMs, endMs, categoryFilter)
        } else {
            transactionRepository.getTransactionsInPeriod(startMs, endMs)
        }
    }

    companion object {
        fun currentPeriod(startDay: Int): Pair<LocalDate, LocalDate> {
            val today = LocalDate.now()
            val clampedStartDay = startDay.coerceIn(1, 28)

            val periodStart = if (today.dayOfMonth >= clampedStartDay) {
                today.withDayOfMonth(clampedStartDay)
            } else {
                today.minusMonths(1).withDayOfMonth(clampedStartDay)
            }
            val periodEnd = periodStart.plusMonths(1).minusDays(1)
            return Pair(periodStart, periodEnd)
        }

        fun previousPeriod(startDay: Int): Pair<LocalDate, LocalDate> {
            val current = currentPeriod(startDay)
            val prevEnd = current.first.minusDays(1)
            val prevStart = prevEnd.withDayOfMonth(startDay.coerceIn(1, 28))
            return Pair(prevStart, prevEnd)
        }
    }
}

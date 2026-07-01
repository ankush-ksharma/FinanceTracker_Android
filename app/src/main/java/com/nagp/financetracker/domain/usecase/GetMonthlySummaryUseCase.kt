package com.nagp.financetracker.domain.usecase

import com.nagp.financetracker.data.repository.TransactionRepository
import com.nagp.financetracker.domain.model.MonthlySummary
import com.nagp.financetracker.domain.usecase.GetMonthlyTransactionsUseCase.Companion.currentPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.ZoneId
import javax.inject.Inject

class GetMonthlySummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val getMonthlyTransactions: GetMonthlyTransactionsUseCase
) {
    operator fun invoke(monthStartDay: Int): Flow<MonthlySummary> {
        val (start, end) = currentPeriod(monthStartDay)
        val startMs = start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMs = end.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 86_399_999L

        val transactionsFlow = getMonthlyTransactions(monthStartDay)
        val categoryTotalsFlow = transactionRepository.getCategoryTotals(startMs, endMs)

        return combine(transactionsFlow, categoryTotalsFlow) { transactions, categoryTotals ->
            val totalDebits = transactions.filter { it.isDebit }.sumOf { it.amount }
            val totalCredits = transactions.filter { !it.isDebit }.sumOf { it.amount }
            val salaryCredit = transactions
                .filter { !it.isDebit && it.category == "Salary" }
                .sumOf { it.amount }

            MonthlySummary(
                periodStart = startMs,
                periodEnd = endMs,
                totalDebits = totalDebits,
                totalCredits = totalCredits,
                salaryCredit = salaryCredit,
                categoryBreakdown = categoryTotals,
                transactionCount = transactions.size
            )
        }
    }
}

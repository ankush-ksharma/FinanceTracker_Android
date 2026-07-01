package com.nagp.financetracker.domain.model

data class MonthlySummary(
    val periodStart: Long,
    val periodEnd: Long,
    val totalDebits: Double,
    val totalCredits: Double,
    val salaryCredit: Double,
    val categoryBreakdown: Map<String, Double>,
    val transactionCount: Int
) {
    val netSavings: Double get() = totalCredits - totalDebits
    val savingsRate: Double get() = if (salaryCredit > 0) (netSavings / salaryCredit) * 100 else 0.0
}

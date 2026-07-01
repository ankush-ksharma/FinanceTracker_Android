package com.nagp.financetracker.data.sms

import com.nagp.financetracker.domain.model.Category

/**
 * Rule-based categorizer. Matches merchant text against category keyword lists.
 * Falls back to "Others" when no keyword matches.
 */
object CategoryEngine {

    private const val CATEGORY_OTHERS = "Others"
    private const val CATEGORY_SALARY = "Salary"

    /**
     * Determines the category for a transaction.
     *
     * @param merchant  Extracted merchant/payee name
     * @param amount    Transaction amount
     * @param isDebit   true = money out, false = money in
     * @param categories  All categories from the DB (including user-defined ones)
     * @param salaryMinAmount  Minimum credit amount to consider as salary
     * @param salarySenderHint Optional sender keyword hint for salary detection
     * @param sender    Bank sender identifier
     */
    fun categorize(
        merchant: String,
        amount: Double,
        isDebit: Boolean,
        categories: List<Category>,
        salaryMinAmount: Double = 10_000.0,
        salarySenderHint: String = "",
        sender: String = ""
    ): String {
        val searchText = buildString {
            append(merchant.lowercase())
            if (sender.isNotBlank()) {
                append(" ")
                append(sender.lowercase())
            }
        }

        // Salary detection for credits
        if (!isDebit && amount >= salaryMinAmount) {
            if (salarySenderHint.isBlank() ||
                searchText.contains(salarySenderHint.lowercase()) ||
                searchText.contains("salary") ||
                searchText.contains("payroll")
            ) {
                return CATEGORY_SALARY
            }
        }

        // Skip the "Others" and "Salary" catch-all categories during keyword matching
        val orderedCategories = categories.sortedByDescending { it.keywords.size }
        for (category in orderedCategories) {
            if (category.name == CATEGORY_OTHERS || category.name == CATEGORY_SALARY) continue
            if (category.keywords.any { keyword ->
                    keyword.isNotBlank() && searchText.contains(keyword.lowercase())
                }) {
                return category.name
            }
        }

        return CATEGORY_OTHERS
    }

    /**
     * Re-categorizes all transactions when the user edits category keywords.
     * Only re-categorizes transactions that have NOT been manually recategorized.
     */
    fun recategorizeMerchant(
        merchant: String,
        sender: String,
        amount: Double,
        isDebit: Boolean,
        isManuallyRecategorized: Boolean,
        categories: List<Category>,
        salaryMinAmount: Double,
        salarySenderHint: String
    ): String? {
        if (isManuallyRecategorized) return null  // null = do not change
        return categorize(merchant, amount, isDebit, categories, salaryMinAmount, salarySenderHint, sender)
    }
}

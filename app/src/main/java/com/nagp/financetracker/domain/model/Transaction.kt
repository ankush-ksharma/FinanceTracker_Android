package com.nagp.financetracker.domain.model

data class Transaction(
    val id: Long = 0,
    val smsId: Long,
    val amount: Double,
    val isDebit: Boolean,
    val merchant: String,
    val category: String,
    val bankSender: String,
    val last4Digits: String,
    val timestamp: Long,
    val isManuallyRecategorized: Boolean = false
)

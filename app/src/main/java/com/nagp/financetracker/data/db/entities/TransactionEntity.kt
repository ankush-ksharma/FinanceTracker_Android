package com.nagp.financetracker.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nagp.financetracker.domain.model.Transaction

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["sms_id"], unique = true),
        Index(value = ["timestamp"]),
        Index(value = ["category"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "sms_id")
    val smsId: Long,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "is_debit")
    val isDebit: Boolean,

    @ColumnInfo(name = "merchant")
    val merchant: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "bank_sender")
    val bankSender: String,

    @ColumnInfo(name = "last_4_digits")
    val last4Digits: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "is_manually_recategorized")
    val isManuallyRecategorized: Boolean = false
)

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    smsId = smsId,
    amount = amount,
    isDebit = isDebit,
    merchant = merchant,
    category = category,
    bankSender = bankSender,
    last4Digits = last4Digits,
    timestamp = timestamp,
    isManuallyRecategorized = isManuallyRecategorized
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    smsId = smsId,
    amount = amount,
    isDebit = isDebit,
    merchant = merchant,
    category = category,
    bankSender = bankSender,
    last4Digits = last4Digits,
    timestamp = timestamp,
    isManuallyRecategorized = isManuallyRecategorized
)

package com.nagp.financetracker.domain.usecase

import com.nagp.financetracker.data.repository.SmsRepository
import com.nagp.financetracker.data.repository.TransactionRepository
import javax.inject.Inject

class SyncSmsUseCase @Inject constructor(
    private val smsRepository: SmsRepository,
    private val transactionRepository: TransactionRepository
) {
    sealed class Result {
        data class Success(val newTransactions: Int) : Result()
        data class Error(val message: String) : Result()
    }

    suspend operator fun invoke(): Result {
        return try {
            transactionRepository.seedDefaultCategoriesIfEmpty()
            val count = smsRepository.syncSms()
            Result.Success(count)
        } catch (e: SecurityException) {
            Result.Error("SMS permission not granted")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error during sync")
        }
    }
}

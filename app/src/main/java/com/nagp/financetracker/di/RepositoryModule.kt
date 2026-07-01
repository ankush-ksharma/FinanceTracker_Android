package com.nagp.financetracker.di

import com.nagp.financetracker.data.db.CategoryDao
import com.nagp.financetracker.data.db.TransactionDao
import com.nagp.financetracker.data.preferences.UserPreferencesDataStore
import com.nagp.financetracker.data.repository.SmsRepository
import com.nagp.financetracker.data.repository.TransactionRepository
import com.nagp.financetracker.data.sms.SmsReader
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSmsRepository(
        smsReader: SmsReader,
        transactionDao: TransactionDao,
        categoryDao: CategoryDao,
        preferencesDataStore: UserPreferencesDataStore
    ): SmsRepository = SmsRepository(smsReader, transactionDao, categoryDao, preferencesDataStore)

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        categoryDao: CategoryDao
    ): TransactionRepository = TransactionRepository(transactionDao, categoryDao)
}

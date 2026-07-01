package com.nagp.financetracker.data.repository;

import com.nagp.financetracker.data.db.CategoryDao;
import com.nagp.financetracker.data.db.TransactionDao;
import com.nagp.financetracker.data.preferences.UserPreferencesDataStore;
import com.nagp.financetracker.data.sms.SmsReader;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class SmsRepository_Factory implements Factory<SmsRepository> {
  private final Provider<SmsReader> smsReaderProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  private final Provider<UserPreferencesDataStore> preferencesDataStoreProvider;

  public SmsRepository_Factory(Provider<SmsReader> smsReaderProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<CategoryDao> categoryDaoProvider,
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider) {
    this.smsReaderProvider = smsReaderProvider;
    this.transactionDaoProvider = transactionDaoProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.preferencesDataStoreProvider = preferencesDataStoreProvider;
  }

  @Override
  public SmsRepository get() {
    return newInstance(smsReaderProvider.get(), transactionDaoProvider.get(), categoryDaoProvider.get(), preferencesDataStoreProvider.get());
  }

  public static SmsRepository_Factory create(Provider<SmsReader> smsReaderProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<CategoryDao> categoryDaoProvider,
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider) {
    return new SmsRepository_Factory(smsReaderProvider, transactionDaoProvider, categoryDaoProvider, preferencesDataStoreProvider);
  }

  public static SmsRepository newInstance(SmsReader smsReader, TransactionDao transactionDao,
      CategoryDao categoryDao, UserPreferencesDataStore preferencesDataStore) {
    return new SmsRepository(smsReader, transactionDao, categoryDao, preferencesDataStore);
  }
}

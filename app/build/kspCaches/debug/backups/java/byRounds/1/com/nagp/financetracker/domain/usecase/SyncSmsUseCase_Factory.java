package com.nagp.financetracker.domain.usecase;

import com.nagp.financetracker.data.repository.SmsRepository;
import com.nagp.financetracker.data.repository.TransactionRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class SyncSmsUseCase_Factory implements Factory<SyncSmsUseCase> {
  private final Provider<SmsRepository> smsRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  public SyncSmsUseCase_Factory(Provider<SmsRepository> smsRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.smsRepositoryProvider = smsRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public SyncSmsUseCase get() {
    return newInstance(smsRepositoryProvider.get(), transactionRepositoryProvider.get());
  }

  public static SyncSmsUseCase_Factory create(Provider<SmsRepository> smsRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new SyncSmsUseCase_Factory(smsRepositoryProvider, transactionRepositoryProvider);
  }

  public static SyncSmsUseCase newInstance(SmsRepository smsRepository,
      TransactionRepository transactionRepository) {
    return new SyncSmsUseCase(smsRepository, transactionRepository);
  }
}

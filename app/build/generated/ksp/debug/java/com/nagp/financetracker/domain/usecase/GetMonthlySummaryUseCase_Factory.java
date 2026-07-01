package com.nagp.financetracker.domain.usecase;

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
public final class GetMonthlySummaryUseCase_Factory implements Factory<GetMonthlySummaryUseCase> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider;

  public GetMonthlySummaryUseCase_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.getMonthlyTransactionsProvider = getMonthlyTransactionsProvider;
  }

  @Override
  public GetMonthlySummaryUseCase get() {
    return newInstance(transactionRepositoryProvider.get(), getMonthlyTransactionsProvider.get());
  }

  public static GetMonthlySummaryUseCase_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider) {
    return new GetMonthlySummaryUseCase_Factory(transactionRepositoryProvider, getMonthlyTransactionsProvider);
  }

  public static GetMonthlySummaryUseCase newInstance(TransactionRepository transactionRepository,
      GetMonthlyTransactionsUseCase getMonthlyTransactions) {
    return new GetMonthlySummaryUseCase(transactionRepository, getMonthlyTransactions);
  }
}

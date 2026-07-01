package com.nagp.financetracker.ui.transactions;

import com.nagp.financetracker.data.preferences.UserPreferencesDataStore;
import com.nagp.financetracker.data.repository.TransactionRepository;
import com.nagp.financetracker.domain.usecase.GetMonthlyTransactionsUseCase;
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
public final class TransactionListViewModel_Factory implements Factory<TransactionListViewModel> {
  private final Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<UserPreferencesDataStore> preferencesDataStoreProvider;

  public TransactionListViewModel_Factory(
      Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider) {
    this.getMonthlyTransactionsProvider = getMonthlyTransactionsProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.preferencesDataStoreProvider = preferencesDataStoreProvider;
  }

  @Override
  public TransactionListViewModel get() {
    return newInstance(getMonthlyTransactionsProvider.get(), transactionRepositoryProvider.get(), preferencesDataStoreProvider.get());
  }

  public static TransactionListViewModel_Factory create(
      Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider) {
    return new TransactionListViewModel_Factory(getMonthlyTransactionsProvider, transactionRepositoryProvider, preferencesDataStoreProvider);
  }

  public static TransactionListViewModel newInstance(
      GetMonthlyTransactionsUseCase getMonthlyTransactions,
      TransactionRepository transactionRepository, UserPreferencesDataStore preferencesDataStore) {
    return new TransactionListViewModel(getMonthlyTransactions, transactionRepository, preferencesDataStore);
  }
}

package com.nagp.financetracker.ui.dashboard;

import com.nagp.financetracker.data.preferences.UserPreferencesDataStore;
import com.nagp.financetracker.domain.usecase.GetMonthlySummaryUseCase;
import com.nagp.financetracker.domain.usecase.GetMonthlyTransactionsUseCase;
import com.nagp.financetracker.domain.usecase.SyncSmsUseCase;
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
public final class DashboardViewModel_Factory implements Factory<DashboardViewModel> {
  private final Provider<GetMonthlySummaryUseCase> getMonthlySummaryProvider;

  private final Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider;

  private final Provider<SyncSmsUseCase> syncSmsUseCaseProvider;

  private final Provider<UserPreferencesDataStore> preferencesDataStoreProvider;

  public DashboardViewModel_Factory(Provider<GetMonthlySummaryUseCase> getMonthlySummaryProvider,
      Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider,
      Provider<SyncSmsUseCase> syncSmsUseCaseProvider,
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider) {
    this.getMonthlySummaryProvider = getMonthlySummaryProvider;
    this.getMonthlyTransactionsProvider = getMonthlyTransactionsProvider;
    this.syncSmsUseCaseProvider = syncSmsUseCaseProvider;
    this.preferencesDataStoreProvider = preferencesDataStoreProvider;
  }

  @Override
  public DashboardViewModel get() {
    return newInstance(getMonthlySummaryProvider.get(), getMonthlyTransactionsProvider.get(), syncSmsUseCaseProvider.get(), preferencesDataStoreProvider.get());
  }

  public static DashboardViewModel_Factory create(
      Provider<GetMonthlySummaryUseCase> getMonthlySummaryProvider,
      Provider<GetMonthlyTransactionsUseCase> getMonthlyTransactionsProvider,
      Provider<SyncSmsUseCase> syncSmsUseCaseProvider,
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider) {
    return new DashboardViewModel_Factory(getMonthlySummaryProvider, getMonthlyTransactionsProvider, syncSmsUseCaseProvider, preferencesDataStoreProvider);
  }

  public static DashboardViewModel newInstance(GetMonthlySummaryUseCase getMonthlySummary,
      GetMonthlyTransactionsUseCase getMonthlyTransactions, SyncSmsUseCase syncSmsUseCase,
      UserPreferencesDataStore preferencesDataStore) {
    return new DashboardViewModel(getMonthlySummary, getMonthlyTransactions, syncSmsUseCase, preferencesDataStore);
  }
}

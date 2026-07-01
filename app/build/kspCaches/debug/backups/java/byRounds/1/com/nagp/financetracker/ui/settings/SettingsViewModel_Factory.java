package com.nagp.financetracker.ui.settings;

import com.nagp.financetracker.data.preferences.UserPreferencesDataStore;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<UserPreferencesDataStore> preferencesDataStoreProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  public SettingsViewModel_Factory(Provider<UserPreferencesDataStore> preferencesDataStoreProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.preferencesDataStoreProvider = preferencesDataStoreProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(preferencesDataStoreProvider.get(), transactionRepositoryProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<UserPreferencesDataStore> preferencesDataStoreProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new SettingsViewModel_Factory(preferencesDataStoreProvider, transactionRepositoryProvider);
  }

  public static SettingsViewModel newInstance(UserPreferencesDataStore preferencesDataStore,
      TransactionRepository transactionRepository) {
    return new SettingsViewModel(preferencesDataStore, transactionRepository);
  }
}

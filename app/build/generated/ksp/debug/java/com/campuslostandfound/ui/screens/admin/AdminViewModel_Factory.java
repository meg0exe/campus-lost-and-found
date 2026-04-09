package com.campuslostandfound.ui.screens.admin;

import com.campuslostandfound.data.repository.ItemRepository;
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
public final class AdminViewModel_Factory implements Factory<AdminViewModel> {
  private final Provider<ItemRepository> itemRepositoryProvider;

  public AdminViewModel_Factory(Provider<ItemRepository> itemRepositoryProvider) {
    this.itemRepositoryProvider = itemRepositoryProvider;
  }

  @Override
  public AdminViewModel get() {
    return newInstance(itemRepositoryProvider.get());
  }

  public static AdminViewModel_Factory create(Provider<ItemRepository> itemRepositoryProvider) {
    return new AdminViewModel_Factory(itemRepositoryProvider);
  }

  public static AdminViewModel newInstance(ItemRepository itemRepository) {
    return new AdminViewModel(itemRepository);
  }
}

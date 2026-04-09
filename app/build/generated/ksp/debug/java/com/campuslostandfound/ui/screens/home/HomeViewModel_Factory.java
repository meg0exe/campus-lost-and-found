package com.campuslostandfound.ui.screens.home;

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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<ItemRepository> itemRepositoryProvider;

  public HomeViewModel_Factory(Provider<ItemRepository> itemRepositoryProvider) {
    this.itemRepositoryProvider = itemRepositoryProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(itemRepositoryProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<ItemRepository> itemRepositoryProvider) {
    return new HomeViewModel_Factory(itemRepositoryProvider);
  }

  public static HomeViewModel newInstance(ItemRepository itemRepository) {
    return new HomeViewModel(itemRepository);
  }
}

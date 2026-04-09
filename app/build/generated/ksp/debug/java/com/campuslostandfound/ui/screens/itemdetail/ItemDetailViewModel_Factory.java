package com.campuslostandfound.ui.screens.itemdetail;

import com.campuslostandfound.data.repository.AuthRepository;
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
public final class ItemDetailViewModel_Factory implements Factory<ItemDetailViewModel> {
  private final Provider<ItemRepository> itemRepositoryProvider;

  private final Provider<AuthRepository> authRepositoryProvider;

  public ItemDetailViewModel_Factory(Provider<ItemRepository> itemRepositoryProvider,
      Provider<AuthRepository> authRepositoryProvider) {
    this.itemRepositoryProvider = itemRepositoryProvider;
    this.authRepositoryProvider = authRepositoryProvider;
  }

  @Override
  public ItemDetailViewModel get() {
    return newInstance(itemRepositoryProvider.get(), authRepositoryProvider.get());
  }

  public static ItemDetailViewModel_Factory create(Provider<ItemRepository> itemRepositoryProvider,
      Provider<AuthRepository> authRepositoryProvider) {
    return new ItemDetailViewModel_Factory(itemRepositoryProvider, authRepositoryProvider);
  }

  public static ItemDetailViewModel newInstance(ItemRepository itemRepository,
      AuthRepository authRepository) {
    return new ItemDetailViewModel(itemRepository, authRepository);
  }
}

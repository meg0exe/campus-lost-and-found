package com.campuslostandfound.ui.screens.additem;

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
public final class AddItemViewModel_Factory implements Factory<AddItemViewModel> {
  private final Provider<ItemRepository> itemRepositoryProvider;

  public AddItemViewModel_Factory(Provider<ItemRepository> itemRepositoryProvider) {
    this.itemRepositoryProvider = itemRepositoryProvider;
  }

  @Override
  public AddItemViewModel get() {
    return newInstance(itemRepositoryProvider.get());
  }

  public static AddItemViewModel_Factory create(Provider<ItemRepository> itemRepositoryProvider) {
    return new AddItemViewModel_Factory(itemRepositoryProvider);
  }

  public static AddItemViewModel newInstance(ItemRepository itemRepository) {
    return new AddItemViewModel(itemRepository);
  }
}

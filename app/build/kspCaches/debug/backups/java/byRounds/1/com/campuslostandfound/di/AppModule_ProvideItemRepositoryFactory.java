package com.campuslostandfound.di;

import com.campuslostandfound.data.repository.ItemRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class AppModule_ProvideItemRepositoryFactory implements Factory<ItemRepository> {
  @Override
  public ItemRepository get() {
    return provideItemRepository();
  }

  public static AppModule_ProvideItemRepositoryFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ItemRepository provideItemRepository() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideItemRepository());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideItemRepositoryFactory INSTANCE = new AppModule_ProvideItemRepositoryFactory();
  }
}

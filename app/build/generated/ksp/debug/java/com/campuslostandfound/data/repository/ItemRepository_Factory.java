package com.campuslostandfound.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ItemRepository_Factory implements Factory<ItemRepository> {
  @Override
  public ItemRepository get() {
    return newInstance();
  }

  public static ItemRepository_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ItemRepository newInstance() {
    return new ItemRepository();
  }

  private static final class InstanceHolder {
    private static final ItemRepository_Factory INSTANCE = new ItemRepository_Factory();
  }
}

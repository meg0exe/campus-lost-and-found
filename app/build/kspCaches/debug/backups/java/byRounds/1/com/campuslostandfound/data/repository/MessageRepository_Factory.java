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
public final class MessageRepository_Factory implements Factory<MessageRepository> {
  @Override
  public MessageRepository get() {
    return newInstance();
  }

  public static MessageRepository_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static MessageRepository newInstance() {
    return new MessageRepository();
  }

  private static final class InstanceHolder {
    private static final MessageRepository_Factory INSTANCE = new MessageRepository_Factory();
  }
}

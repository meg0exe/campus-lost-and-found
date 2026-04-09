package com.campuslostandfound.di;

import com.campuslostandfound.data.repository.MessageRepository;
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
public final class AppModule_ProvideMessageRepositoryFactory implements Factory<MessageRepository> {
  @Override
  public MessageRepository get() {
    return provideMessageRepository();
  }

  public static AppModule_ProvideMessageRepositoryFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static MessageRepository provideMessageRepository() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideMessageRepository());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideMessageRepositoryFactory INSTANCE = new AppModule_ProvideMessageRepositoryFactory();
  }
}

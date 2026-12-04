package com.nawfumi.tempo.di

import com.nawfumi.tempo.core.common.dispatchers.DefaultDispatcherProvider
import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.common.id.IdProvider
import com.nawfumi.tempo.core.common.id.UuidProvider
import com.nawfumi.tempo.core.common.time.SystemTimeProvider
import com.nawfumi.tempo.core.common.time.TimeProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Application-level bindings for shared abstractions.
 *
 * Platform-specific implementations stay in `:platform:android`; repository
 * bindings live in [DataModule].
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideTimeProvider(): TimeProvider = SystemTimeProvider()

    @Provides
    @Singleton
    fun provideIdProvider(): IdProvider = UuidProvider()
}

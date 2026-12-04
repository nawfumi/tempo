package com.nawfumi.tempo.di

import com.nawfumi.tempo.core.common.dispatchers.DefaultDispatcherProvider
import com.nawfumi.tempo.core.common.dispatchers.DispatcherProvider
import com.nawfumi.tempo.core.common.time.SystemTimeProvider
import com.nawfumi.tempo.core.common.time.TimeProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Application-level bindings.
 *
 * Repository bindings are added here once the domain contracts exist in
 * Phase 2. Platform-specific implementations stay in `:platform:android`.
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
}

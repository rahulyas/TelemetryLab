package com.rahul.telemetrylab.di

import android.app.Application
import android.content.Context
import com.rahul.telemetrylab.data.repository.TelemetryRepositoryImpl
import com.rahul.telemetrylab.domain.repository.TelemetryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTelemetryRepository(
        impl: TelemetryRepositoryImpl
    ): TelemetryRepository = impl

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }
}
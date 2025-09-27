package com.rahul.telemetrylab.di

import com.rahul.telemetrylab.data.service.ComputeEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ServiceComponent

@Module
@InstallIn(ServiceComponent::class)
object ServiceModule {

    @Provides
    fun provideComputeEngine(): ComputeEngine = ComputeEngine()
}
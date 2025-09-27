package com.rahul.telemetrylab.domain.repository

import com.rahul.telemetrylab.domain.model.TelemetryData
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    val telemetryData: Flow<TelemetryData>
    val isRunning: Flow<Boolean>

    suspend fun startTelemetry(computeLoad: Int)
    suspend fun stopTelemetry()
    suspend fun updateComputeLoad(load: Int)
}
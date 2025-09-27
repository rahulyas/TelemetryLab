package com.rahul.telemetrylab.domain.model

import androidx.compose.runtime.Stable

@Stable
data class TelemetryData(
    val currentLatency: Long = 0L,
    val averageLatency: Long = 0L,
    val jankPercentage: Float = 0f,
    val jankFrameCount: Int = 0,
    val computeResult: ComputeResult? = null,
    val computeLoad: Int = 0
)
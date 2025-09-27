package com.rahul.telemetrylab.presentation.state

import com.rahul.telemetrylab.domain.model.TelemetryData

data class TelemetryUiState(
    val isRunning: Boolean = false,
    val computeLoad: Int = 2,
    val isPowerSaveMode: Boolean = false,
    val telemetryData: TelemetryData = TelemetryData(),
    val frameCounter: List<Int> = emptyList()
)
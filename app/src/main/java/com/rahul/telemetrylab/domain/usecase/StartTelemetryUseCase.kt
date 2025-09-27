package com.rahul.telemetrylab.domain.usecase

import com.rahul.telemetrylab.domain.repository.TelemetryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StartTelemetryUseCase @Inject constructor(
    private val repository: TelemetryRepository
) {
    suspend operator fun invoke(computeLoad: Int) {
        repository.startTelemetry(computeLoad)
    }
}
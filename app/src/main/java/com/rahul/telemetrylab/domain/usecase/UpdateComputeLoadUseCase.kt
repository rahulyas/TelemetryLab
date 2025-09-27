package com.rahul.telemetrylab.domain.usecase

import com.rahul.telemetrylab.domain.repository.TelemetryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateComputeLoadUseCase @Inject constructor(
    private val repository: TelemetryRepository
) {
    suspend operator fun invoke(load: Int) {
        repository.updateComputeLoad(load)
    }
}
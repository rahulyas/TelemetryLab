package com.rahul.telemetrylab.domain.model

data class ComputeResult(
    val mean: Float,
    val standardDeviation: Float,
    val executionTimeMs: Double,
    val computeLoad: Int
)
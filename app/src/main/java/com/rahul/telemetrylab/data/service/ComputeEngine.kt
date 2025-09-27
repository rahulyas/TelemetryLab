package com.rahul.telemetrylab.data.service

import com.rahul.telemetrylab.domain.model.ComputeResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt
import kotlin.random.Random
import kotlin.math.pow


@Singleton
class ComputeEngine @Inject constructor() {

    private val convolutionKernel = arrayOf(
        floatArrayOf(-1f, -1f, -1f),
        floatArrayOf(-1f, 8f, -1f),
        floatArrayOf(-1f, -1f, -1f)
    )

    suspend fun performConvolution(computeLoad: Int): ComputeResult = withContext(Dispatchers.Default) {
        val startTime = System.nanoTime()

        // Create 256x256 float array
        val inputArray = Array(256) { FloatArray(256) { Random.nextFloat() } }
        var resultArray = inputArray

        // Perform N convolution passes based on compute load
        repeat(computeLoad) {
            resultArray = convolve2D(resultArray)
        }

        val endTime = System.nanoTime()
        val executionTime = (endTime - startTime) / 1_000_000.0 // Convert to milliseconds

        // Calculate summary statistics - Fix flatten() issue
        val flatArray = mutableListOf<Float>()
        for (row in resultArray) {
            for (value in row) {
                flatArray.add(value)
            }
        }

        val mean = flatArray.average()
        val variance = flatArray.map { (it - mean).pow(2) }.average()
        val std = sqrt(variance)

        ComputeResult(
            mean = mean.toFloat(),
            standardDeviation = std.toFloat(),
            executionTimeMs = executionTime,
            computeLoad = computeLoad
        )
    }

    private fun convolve2D(input: Array<FloatArray>): Array<FloatArray> {
        val height = input.size
        val width = input[0].size
        val result = Array(height) { FloatArray(width) }

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                var sum = 0f
                for (ky in -1..1) {
                    for (kx in -1..1) {
                        sum += input[y + ky][x + kx] * convolutionKernel[ky + 1][kx + 1]
                    }
                }
                result[y][x] = sum
            }
        }

        return result
    }
}
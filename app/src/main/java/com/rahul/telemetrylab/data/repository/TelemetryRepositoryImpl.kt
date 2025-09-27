package com.rahul.telemetrylab.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.ComponentName
import android.os.Build
import android.os.IBinder
import com.rahul.telemetrylab.data.monitoring.JankStatsManager
import com.rahul.telemetrylab.data.service.ComputeEngine
import com.rahul.telemetrylab.data.service.TelemetryForegroundService
import com.rahul.telemetrylab.domain.model.TelemetryData
import com.rahul.telemetrylab.domain.repository.TelemetryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryRepositoryImpl @Inject constructor(
    private val context: Context,
    private val jankStatsManager: JankStatsManager,
) : TelemetryRepository {

    private val _telemetryData = MutableStateFlow(TelemetryData())
    override val telemetryData: StateFlow<TelemetryData> = _telemetryData.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    override val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var serviceConnection: ServiceConnection? = null
    private var telemetryService: TelemetryForegroundService? = null
    private var dataCollectionJob: Job? = null

    private val latencyHistory = mutableListOf<Long>()
    private val maxHistorySize = 100 // Keep last 100 measurements

    override suspend fun startTelemetry(computeLoad: Int) {
        if (_isRunning.value) return

        // Start foreground service
        val serviceIntent = Intent(context, TelemetryForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        }

        // Bind to service
        bindToService()

        // Start data collection
        startDataCollection()

        _isRunning.value = true
    }

    override suspend fun stopTelemetry() {
        if (!_isRunning.value) return

        // Stop data collection
        dataCollectionJob?.cancel()
        dataCollectionJob = null

        // Unbind from service
        serviceConnection?.let { connection ->
            context.unbindService(connection)
            serviceConnection = null
        }

        // Stop foreground service
        val serviceIntent = Intent(context, TelemetryForegroundService::class.java)
        context.stopService(serviceIntent)

        telemetryService = null
        _isRunning.value = false

        // Reset data
        _telemetryData.value = TelemetryData()
        latencyHistory.clear()
    }

    override suspend fun updateComputeLoad(load: Int) {
        telemetryService?.updateComputeLoad(load)
    }

    private fun bindToService() {
        val serviceIntent = Intent(context, TelemetryForegroundService::class.java)

        serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as TelemetryForegroundService.LocalBinder
                telemetryService = binder.getService()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                telemetryService = null
            }
        }

        context.bindService(serviceIntent, serviceConnection!!, Context.BIND_AUTO_CREATE)
    }

    private fun startDataCollection() {
        dataCollectionJob = CoroutineScope(Dispatchers.Default).launch {
            while (_isRunning.value) {
                val computeResult = telemetryService?.getLastComputeResult()

                val frameLatency = computeResult?.executionTimeMs?.toLong() ?: 0L

                // Update latency history
                if (frameLatency > 0) {
                    synchronized(latencyHistory) {
                        latencyHistory.add(frameLatency)
                        if (latencyHistory.size > maxHistorySize) {
                            latencyHistory.removeAt(0)
                        }
                    }
                }

                // Calculate metrics
                val avgLatency = synchronized(latencyHistory) {
                    if (latencyHistory.isNotEmpty()) {
                        latencyHistory.average().toLong()
                    } else {
                        0L
                    }
                }

                val jankPercentage = jankStatsManager.getJankPercentage()
                val jankFrameCount = jankStatsManager.getJankFrameCount()
                // Update telemetry data
                _telemetryData.value = TelemetryData(
                    currentLatency = frameLatency,
                    averageLatency = avgLatency,
                    jankPercentage = jankPercentage,
                    jankFrameCount = jankFrameCount,
                    computeResult = computeResult,
                    computeLoad = computeResult?.computeLoad ?: 0
                )

                // Wait for next update (20Hz = 50ms intervals)
                delay(50)
            }
        }
    }

    private suspend fun measureFrameLatency(): Long {
        // This simulates measuring the actual compute work latency
        // In a real implementation, this would be integrated with the compute engine results
        val startTime = System.currentTimeMillis()

        val endTime = System.currentTimeMillis()
        return endTime - startTime
    }
}
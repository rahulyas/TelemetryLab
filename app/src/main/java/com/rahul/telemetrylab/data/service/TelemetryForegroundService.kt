package com.rahul.telemetrylab.data.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.rahul.telemetrylab.R
import com.rahul.telemetrylab.data.monitoring.JankStatsManager
import com.rahul.telemetrylab.domain.model.ComputeResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TelemetryForegroundService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "telemetry_channel"
        private const val DEFAULT_FRAME_RATE_HZ = 20
        private const val POWER_SAVE_FRAME_RATE_HZ = 10
    }

    @Inject
    lateinit var computeEngine: ComputeEngine

    @Inject
    lateinit var jankStatsManager: JankStatsManager

    private val binder = LocalBinder()
    private var computeJob: Job? = null
    private var currentComputeLoad = 2
    private var lastComputeLatency: Long = 0L
    private val powerManager by lazy {
        getSystemService(Context.POWER_SERVICE) as PowerManager
    }
    private var lastComputeResult: ComputeResult? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)

        // Get initial compute load from intent
        currentComputeLoad = intent?.getIntExtra("compute_load", 2) ?: 2

        startComputeWork()
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    private fun startComputeWork() {
        computeJob = CoroutineScope(Dispatchers.Default).launch {
            while (true) {
                val startTime = System.currentTimeMillis()

                // Perform actual compute work using injected ComputeEngine
                val adjustedLoad = if (powerManager.isPowerSaveMode) {
                    maxOf(1, currentComputeLoad - 1)
                } else {
                    currentComputeLoad
                }

                val result = computeEngine.performConvolution(adjustedLoad)
                lastComputeResult = result
                val endTime = System.currentTimeMillis()
                lastComputeLatency = endTime - startTime

                // Log compute result summary (mean/std) - don't spam UI
                Log.d("TelemetryService", "Compute completed: " +
                        "Load=$adjustedLoad, " +
                        "Latency=${lastComputeLatency}ms, " +
                        "Mean=${result.mean}, " +
                        "Std=${result.standardDeviation}")
                updateNotification(result)

                // Determine frame rate based on power save mode
                val frameRate = if (powerManager.isPowerSaveMode) {
                    POWER_SAVE_FRAME_RATE_HZ
                } else {
                    DEFAULT_FRAME_RATE_HZ
                }

                delay(1000L / frameRate)
            }
        }
    }

    fun updateComputeLoad(load: Int) {
        currentComputeLoad = if (powerManager.isPowerSaveMode) {
            maxOf(1, load - 1)
        } else {
            load
        }
        Log.d("TVM", "updateComputeLoad:-2=$currentComputeLoad ")
    }

    // Method for repository to get latest compute latency
    fun getLastComputeLatency(): Long? {
        return lastComputeResult?.executionTimeMs?.toLong()
    }

    fun getLastComputeResult(): ComputeResult? {
        return lastComputeResult
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Telemetry Lab")
            .setContentText("Running performance analysis - Load: $currentComputeLoad")
            .setSmallIcon(R.drawable.baseline_notifications_24)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }
    private fun updateNotification(result: ComputeResult) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Telemetry Lab")
            .setContentText("Load: ${result.computeLoad} | Time: ${String.format("%.1f", result.executionTimeMs)}ms")
            .setSmallIcon(R.drawable.baseline_notifications_24)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Telemetry Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background telemetry processing"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        computeJob?.cancel()
    }

    inner class LocalBinder : Binder() {
        fun getService(): TelemetryForegroundService = this@TelemetryForegroundService
    }
}
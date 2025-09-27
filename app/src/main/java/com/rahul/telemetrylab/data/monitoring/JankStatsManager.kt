package com.rahul.telemetrylab.data.monitoring

import android.app.Activity
import androidx.metrics.performance.FrameData
import androidx.metrics.performance.JankStats
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JankStatsManager @Inject constructor() {

    private var jankStats: JankStats? = null
    private val jankMetrics = mutableListOf<FrameData>()
    private val maxMetricsAge = 30_000L // 30 seconds

    fun initialize(activity: Activity) {
        jankStats = JankStats.createAndTrack(
            activity.window
        ) { frameData ->
            synchronized(jankMetrics) {
                jankMetrics.add(frameData)
                val now = System.currentTimeMillis()
                jankMetrics.removeAll { frame ->
                    now - frame.frameStartNanos / 1_000_000 > maxMetricsAge
                }
            }
        }
    }

    fun getJankPercentage(): Float {
        synchronized(jankMetrics) {
            if (jankMetrics.isEmpty()) return 0f

            val jankFrames = jankMetrics.count { frame -> frame.isJank }
            return (jankFrames.toFloat() / jankMetrics.size) * 100f
        }
    }

    fun getJankFrameCount(): Int {
        synchronized(jankMetrics) {
            return jankMetrics.count { frame -> frame.isJank }
        }
    }

    fun cleanup() {
        jankStats = null
        jankMetrics.clear()
    }
}
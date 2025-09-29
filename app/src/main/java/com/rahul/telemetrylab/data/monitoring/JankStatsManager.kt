package com.rahul.telemetrylab.data.monitoring

import android.app.Activity
import android.os.Build
import android.util.Log
import androidx.metrics.performance.FrameData
import androidx.metrics.performance.JankStats
import java.util.LinkedList
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JankStatsManager @Inject constructor() {

    private var jankStats: JankStats? = null
    private val jankMetrics = mutableListOf<FrameData>()
    private val maxMetricsAge = 30_000L
    private val jankHistory = LinkedList<Boolean>()

    fun initialize(activity: Activity) {
        jankStats = JankStats.createAndTrack(
            activity.window
        ) { frameData ->
            synchronized(jankMetrics) {
                val now = System.currentTimeMillis()

                // add new frame
                jankMetrics.add(frameData)
                jankHistory.addLast(frameData.isJank)

                // remove expired frames (older than 30s)
                while (jankMetrics.isNotEmpty() &&
                    jankHistory.isNotEmpty() &&
                    now - jankMetrics.first().frameStartNanos / 1_000_000 > maxMetricsAge
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        jankMetrics.removeFirst()
                    }
                    jankHistory.removeFirst()
                }

                Log.d(
                    "JankStats",
                    "Frame jank=${frameData.isJank}, start=${frameData.frameStartNanos}"
                )
            }
        }
    }


/*    fun getJankPercentage(): Float {
        synchronized(jankMetrics) {
            Log.i("GetJankPercentage", "getJankPercentage:- ${jankMetrics.size}")
            if (jankMetrics.isEmpty()) return 0f
            val jankFrames = jankMetrics.count { frame -> frame.isJank }
            Log.i("GetJankPercentage", "jankFrames:- ${jankFrames}")
            return (jankFrames.toFloat() / jankMetrics.size) * 100f
        }
    }*/
    fun getJankPercentage(): Float {
        if (jankHistory.isEmpty()) return 0f
        val jankCount = jankHistory.count { it }
        Log.i("GetJankPercentage", "getJankPercentage=007:= ${jankCount} = ${jankHistory.size}")
        return (jankCount.toFloat() / jankHistory.size) * 100f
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
package com.rahul.telemetrylab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import com.rahul.telemetrylab.data.monitoring.JankStatsManager
import com.rahul.telemetrylab.presentation.screen.TelemetryScreen
import com.rahul.telemetrylab.ui.theme.TelemetryLabTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var jankStatsManager: JankStatsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TelemetryLabTheme {
                TelemetryScreen()

                LaunchedEffect(Unit) {
                    window.decorView.post {
                        jankStatsManager = JankStatsManager()
                        jankStatsManager.initialize(this@MainActivity)
                    }
                }
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        jankStatsManager.cleanup()
    }
}

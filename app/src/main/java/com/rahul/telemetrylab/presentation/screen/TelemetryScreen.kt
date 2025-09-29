package com.rahul.telemetrylab.presentation.screen

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.rahul.telemetrylab.domain.model.TelemetryData
import com.rahul.telemetrylab.presentation.viewmodel.TelemetryViewModel

@Preview(name = "Phone" , device = Devices.PIXEL)
@Composable
fun TelemetryScreen(
    viewModel: TelemetryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current


    LaunchedEffect(Unit) {
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                context as Activity,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Power Save Mode Banner
        if(uiState.isPowerSaveMode){
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    "Power save mode",
                    modifier = Modifier.padding(8.dp),
                    color = Color.Black
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Telemetry Status",
                style = MaterialTheme.typography.headlineSmall
            )
            Switch(
                checked = uiState.isRunning,
                onCheckedChange = {
                    if (it) viewModel.startTelemetry() else viewModel.stopTelemetry()
                }
            )
        }
        Column {
            Text("Compute Load: ${uiState.computeLoad}")
            Slider(
                value = uiState.computeLoad.toFloat(),
                onValueChange = { viewModel.updateComputeLoad(it.toInt()) },
                valueRange = 1f..5f,
                steps = 3
            )
        }
        // Real-time Dashboard
        TelemetryDashboard(uiState.telemetryData)

        // Scrolling List for UI Work Visualization
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(uiState.frameCounter) { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        "Frame ${index + 1} - ${System.currentTimeMillis()}",
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PowerSaveMode(){
    val data = TelemetryData()
    TelemetryDashboard(data)
}

@Composable
fun TelemetryDashboard(data: TelemetryData) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Performance Metrics",
                style = MaterialTheme.typography.headlineSmall
            )

            // Frame Performance Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Frame Latency", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${data.currentLatency}ms",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text("Avg Latency", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${data.averageLatency}ms",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Jank Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Jank % (30s)", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.1f", data.jankPercentage)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (data.jankPercentage > 5)
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text("Jank Frames", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${data.jankFrameCount}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Compute Result Metrics
            data.computeResult?.let { result ->
                HorizontalDivider()

                Text(
                    "Compute Analysis (Load: ${result.computeLoad})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Execution Time", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${String.format("%.2f", result.executionTimeMs)}ms",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (result.executionTimeMs > 50)
                                MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text("Conv Passes", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${result.computeLoad}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Result Mean", style = MaterialTheme.typography.labelMedium)
                        Text(
                            String.format("%.3f", result.mean),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column {
                        Text("Std Deviation", style = MaterialTheme.typography.labelMedium)
                        Text(
                            String.format("%.3f", result.standardDeviation),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Compute Performance Indicator
                val computeEfficiency = when {
                    result.executionTimeMs < 20 -> "Excellent"
                    result.executionTimeMs < 50 -> "Good"
                    result.executionTimeMs < 100 -> "Fair"
                    else -> "Poor"
                }

                val efficiencyColor = when (computeEfficiency) {
                    "Excellent" -> MaterialTheme.colorScheme.primary
                    "Good" -> MaterialTheme.colorScheme.tertiary
                    "Fair" -> Color(0xFFFF9800) // Orange
                    else -> MaterialTheme.colorScheme.error
                }

                Text(
                    "Compute Efficiency: $computeEfficiency",
                    style = MaterialTheme.typography.labelLarge,
                    color = efficiencyColor,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } ?: run {
                HorizontalDivider()
                Text(
                    "No compute data available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
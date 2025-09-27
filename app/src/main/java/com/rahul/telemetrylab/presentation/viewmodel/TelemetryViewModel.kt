package com.rahul.telemetrylab.presentation.viewmodel

import android.app.Application
import android.content.Context
import android.os.PowerManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahul.telemetrylab.domain.repository.TelemetryRepository
import com.rahul.telemetrylab.domain.usecase.StartTelemetryUseCase
import com.rahul.telemetrylab.domain.usecase.StopTelemetryUseCase
import com.rahul.telemetrylab.domain.usecase.UpdateComputeLoadUseCase
import com.rahul.telemetrylab.presentation.state.TelemetryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TelemetryViewModel @Inject constructor(
    private val startTelemetryUseCase: StartTelemetryUseCase,
    private val stopTelemetryUseCase: StopTelemetryUseCase,
    private val updateComputeLoadUseCase: UpdateComputeLoadUseCase,
    private val telemetryRepository: TelemetryRepository,
    private val context: Application
) : ViewModel() {
    private val _uiState = MutableStateFlow(TelemetryUiState())
    val uiState: StateFlow<TelemetryUiState> = _uiState.asStateFlow()

    private var frameCounterJob: Job? = null
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    init {
        // Monitor power save mode
        viewModelScope.launch {
            while (true) {
                val isPowerSaveMode = powerManager.isPowerSaveMode
                _uiState.update { it.copy(isPowerSaveMode = isPowerSaveMode) }
                delay(1000)
            }
        }

        // Collect telemetry data
        viewModelScope.launch {
            telemetryRepository.telemetryData.collect { data ->
                _uiState.update { currentState ->
                    currentState.copy(telemetryData = data)
                }
            }
        }
    }

    fun startTelemetry() {
        viewModelScope.launch {
            startTelemetryUseCase(_uiState.value.computeLoad)
            _uiState.update { it.copy(isRunning = true) }
            startFrameCounter()
        }
    }

    fun stopTelemetry() {
        viewModelScope.launch {
            stopTelemetryUseCase()
            _uiState.update { it.copy(isRunning = false) }
            frameCounterJob?.cancel()
        }
    }

    fun updateComputeLoad(load: Int) {
        val adjustedLoad = if (_uiState.value.isPowerSaveMode) {
            maxOf(1, load - 1)
        } else {
            load
        }
        Log.i("TVM", "updateComputeLoad:- $adjustedLoad ")
        viewModelScope.launch {
            updateComputeLoadUseCase(adjustedLoad)
            _uiState.update { it.copy(computeLoad = adjustedLoad) }
        }
    }

    private fun startFrameCounter() {
        frameCounterJob = viewModelScope.launch {
            var counter = 0
            while (true) {
                delay(50) // 20 Hz
                _uiState.update {
                    it.copy(frameCounter = (0..counter).toList())
                }
                counter++
            }
        }
    }
}
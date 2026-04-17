package com.example.biometricos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.biometricos.data.repository.WorkoutRepositoryImpl
import com.example.biometricos.domain.model.WorkoutEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.regex.Pattern

class WorkoutViewModel(private val repository: WorkoutRepositoryImpl) : ViewModel() {

    private val _workouts = MutableStateFlow<List<WorkoutEntry>>(emptyList())
    val workouts: StateFlow<List<WorkoutEntry>> = _workouts.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _currentText = MutableStateFlow("")
    val currentText: StateFlow<String> = _currentText.asStateFlow()

    private val _extractedMetrics = MutableStateFlow<Pair<Double, Int>?>(null)
    val extractedMetrics: StateFlow<Pair<Double, Int>?> = _extractedMetrics.asStateFlow()

    fun loadWorkouts() {
        viewModelScope.launch {
            repository.getWorkouts().collect {
                _workouts.value = it
            }
        }
    }

    fun updateText(text: String) {
        _currentText.value = text
        extractMetrics(text)
    }

    fun setRecording(recording: Boolean) {
        _isRecording.value = recording
    }

    private fun extractMetrics(text: String) {
        val lowercaseText = text.lowercase()
        
        // Regex for distance (e.g., "5 km", "10.5 kilometros")
        val distancePattern = Pattern.compile("(\\d+(\\.\\d+)?)\\s*(km|kil[oó]metros?)")
        val distanceMatcher = distancePattern.matcher(lowercaseText)
        var distance = 0.0
        if (distanceMatcher.find()) {
            distance = distanceMatcher.group(1)?.toDoubleOrNull() ?: 0.0
        }

        // Regex for time (e.g., "30 min", "1 hora", "1h 20m")
        var totalMinutes = 0
        
        val hoursPattern = Pattern.compile("(\\d+)\\s*(h|horas?)")
        val hoursMatcher = hoursPattern.matcher(lowercaseText)
        if (hoursMatcher.find()) {
            totalMinutes += (hoursMatcher.group(1)?.toIntOrNull() ?: 0) * 60
        }

        val minutesPattern = Pattern.compile("(\\d+)\\s*(m|min|minutos?)")
        val minutesMatcher = minutesPattern.matcher(lowercaseText)
        if (minutesMatcher.find()) {
            totalMinutes += minutesMatcher.group(1)?.toIntOrNull() ?: 0
        }

        if (distance > 0 || totalMinutes > 0) {
            _extractedMetrics.value = Pair(distance, totalMinutes)
        } else {
            _extractedMetrics.value = null
        }
    }

    fun saveWorkout() {
        val metrics = _extractedMetrics.value ?: return
        val entry = WorkoutEntry(
            rawText = _currentText.value,
            distanceKm = metrics.first,
            durationMin = metrics.second
        )
        viewModelScope.launch {
            repository.saveWorkout(entry).onSuccess {
                loadWorkouts()
                _currentText.value = ""
                _extractedMetrics.value = null
            }
        }
    }
}

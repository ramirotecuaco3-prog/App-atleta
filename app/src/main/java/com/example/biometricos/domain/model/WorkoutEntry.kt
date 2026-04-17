package com.example.biometricos.domain.model

data class WorkoutEntry(
    val id: String? = null,
    val rawText: String,
    val distanceKm: Double,
    val durationMin: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val dateDisplay: String = ""
)

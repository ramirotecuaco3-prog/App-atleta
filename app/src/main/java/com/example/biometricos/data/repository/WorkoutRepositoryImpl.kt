package com.example.biometricos.data.repository

import com.example.biometricos.data.remote.WorkoutApi
import com.example.biometricos.domain.model.WorkoutEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WorkoutRepositoryImpl(private val api: WorkoutApi) {
    fun getWorkouts(): Flow<List<WorkoutEntry>> = flow {
        try {
            emit(api.getWorkouts())
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    suspend fun saveWorkout(entry: WorkoutEntry): Result<WorkoutEntry> {
        return try {
            Result.success(api.saveWorkout(entry))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

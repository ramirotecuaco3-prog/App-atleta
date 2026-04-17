package com.example.biometricos.data.remote

import com.example.biometricos.domain.model.WorkoutEntry
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface WorkoutApi {
    @GET("workouts")
    suspend fun getWorkouts(): List<WorkoutEntry>

    @POST("workouts")
    suspend fun saveWorkout(@Body entry: WorkoutEntry): WorkoutEntry

    companion object {
        const val BASE_URL = "https://tu-api-backend.herokuapp.com/api/" // Reemplazar con URL real
    }
}

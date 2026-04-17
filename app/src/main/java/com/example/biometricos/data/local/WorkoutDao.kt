package com.example.biometricos.data.local

import androidx.room.*
import com.example.biometricos.domain.model.WorkoutEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts ORDER BY timestamp DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntry)

    @Query("SELECT * FROM workouts WHERE isSynced = 0")
    suspend fun getUnsyncedWorkouts(): List<WorkoutEntry>

    @Update
    suspend fun updateWorkout(workout: WorkoutEntry)
    
    @Query("DELETE FROM workouts")
    suspend fun deleteAll()
}

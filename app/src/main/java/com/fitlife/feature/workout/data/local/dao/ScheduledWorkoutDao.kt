package com.fitlife.feature.workout.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.fitlife.feature.workout.data.local.entity.ScheduledWorkoutEntity
import com.fitlife.feature.workout.data.local.entity.ScheduledWorkoutWithWorkout
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduledWorkoutDao {

    @Transaction
    @Query("SELECT * FROM scheduled_workouts WHERE scheduledDate = :date ORDER BY id ASC")
    fun getScheduledWorkoutsForDate(date: Long): Flow<List<ScheduledWorkoutWithWorkout>>

    @Transaction
    @Query("SELECT * FROM scheduled_workouts WHERE scheduledDate BETWEEN :startDate AND :endDate ORDER BY scheduledDate ASC")
    fun getScheduledWorkoutsForDateRange(startDate: Long, endDate: Long): Flow<List<ScheduledWorkoutWithWorkout>>

    @Transaction
    @Query("SELECT * FROM scheduled_workouts WHERE isCompleted = 0 ORDER BY scheduledDate ASC LIMIT :limit")
    fun getUpcomingWorkouts(limit: Int = 7): Flow<List<ScheduledWorkoutWithWorkout>>

    @Query("SELECT * FROM scheduled_workouts WHERE id = :id")
    suspend fun getScheduledWorkoutById(id: Long): ScheduledWorkoutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scheduledWorkout: ScheduledWorkoutEntity): Long

    @Update
    suspend fun update(scheduledWorkout: ScheduledWorkoutEntity)

    @Delete
    suspend fun delete(scheduledWorkout: ScheduledWorkoutEntity)

    @Query("DELETE FROM scheduled_workouts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE scheduled_workouts SET isCompleted = 1, completedAt = :completedAt WHERE id = :id")
    suspend fun markAsCompleted(id: Long, completedAt: Long = System.currentTimeMillis())

    @Query("UPDATE scheduled_workouts SET isCompleted = 0, completedAt = NULL WHERE id = :id")
    suspend fun markAsIncomplete(id: Long)
}

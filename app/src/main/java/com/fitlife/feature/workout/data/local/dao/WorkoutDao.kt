package com.fitlife.feature.workout.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.fitlife.feature.workout.data.local.entity.WorkoutEntity
import com.fitlife.feature.workout.data.local.entity.WorkoutExerciseCrossRef
import com.fitlife.feature.workout.data.local.entity.WorkoutExerciseDetail
import com.fitlife.feature.workout.data.local.entity.WorkoutWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workouts ORDER BY name ASC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE isTemplate = 1 ORDER BY name ASC")
    fun getWorkoutTemplates(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE isCustom = 1 ORDER BY createdAt DESC")
    fun getCustomWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getWorkoutById(id: Long): WorkoutEntity?

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getWorkoutWithExercises(id: Long): WorkoutWithExercises?

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    fun getWorkoutWithExercisesFlow(id: Long): Flow<WorkoutWithExercises?>

    @Transaction
    @Query("SELECT * FROM workout_exercise_cross_ref WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    fun getWorkoutExerciseDetails(workoutId: Long): Flow<List<WorkoutExerciseDetail>>

    @Query("SELECT * FROM workouts WHERE name LIKE :query ORDER BY name ASC")
    fun searchByName(query: String): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workouts: List<WorkoutEntity>)

    @Update
    suspend fun update(workout: WorkoutEntity)

    @Delete
    suspend fun delete(workout: WorkoutEntity)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Cross reference operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutExercise(crossRef: WorkoutExerciseCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutExercises(crossRefs: List<WorkoutExerciseCrossRef>)

    @Delete
    suspend fun deleteWorkoutExercise(crossRef: WorkoutExerciseCrossRef)

    @Query("DELETE FROM workout_exercise_cross_ref WHERE workoutId = :workoutId")
    suspend fun deleteAllExercisesFromWorkout(workoutId: Long)

    @Query("SELECT COUNT(*) FROM workouts")
    suspend fun getCount(): Int
}

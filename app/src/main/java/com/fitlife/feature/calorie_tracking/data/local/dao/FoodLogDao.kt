package com.fitlife.feature.calorie_tracking.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.fitlife.feature.calorie_tracking.data.local.entity.FoodLogEntity
import com.fitlife.feature.calorie_tracking.data.local.entity.FoodLogWithFood
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {

    @Transaction
    @Query("SELECT * FROM food_logs WHERE date = :date ORDER BY createdAt ASC")
    fun getLogsForDate(date: Long): Flow<List<FoodLogWithFood>>

    @Transaction
    @Query("SELECT * FROM food_logs WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, createdAt ASC")
    fun getLogsForDateRange(startDate: Long, endDate: Long): Flow<List<FoodLogWithFood>>

    @Transaction
    @Query("SELECT * FROM food_logs WHERE date = :date AND mealType = :mealType ORDER BY createdAt ASC")
    fun getLogsForDateAndMeal(date: Long, mealType: String): Flow<List<FoodLogWithFood>>

    @Query("SELECT * FROM food_logs WHERE id = :id")
    suspend fun getLogById(id: Long): FoodLogEntity?

    @Query("""
        SELECT SUM(f.calories * fl.servings)
        FROM food_logs fl
        INNER JOIN foods f ON fl.foodId = f.id
        WHERE fl.date = :date
    """)
    fun getTotalCaloriesForDate(date: Long): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FoodLogEntity): Long

    @Update
    suspend fun update(log: FoodLogEntity)

    @Delete
    suspend fun delete(log: FoodLogEntity)

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM food_logs WHERE date = :date")
    suspend fun deleteAllForDate(date: Long)
}

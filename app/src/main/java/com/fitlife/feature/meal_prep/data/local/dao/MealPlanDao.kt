package com.fitlife.feature.meal_prep.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.fitlife.feature.meal_prep.data.local.entity.MealPlanEntity
import com.fitlife.feature.meal_prep.data.local.entity.MealPlanWithMeals
import com.fitlife.feature.meal_prep.data.local.entity.PlannedMealEntity
import com.fitlife.feature.meal_prep.data.local.entity.PlannedMealWithRecipe
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    @Query("SELECT * FROM meal_plans ORDER BY weekStartDate DESC")
    fun getAllMealPlans(): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plans WHERE weekStartDate = :weekStartDate")
    suspend fun getMealPlanByWeekStart(weekStartDate: Long): MealPlanEntity?

    @Query("SELECT * FROM meal_plans WHERE id = :id")
    suspend fun getMealPlanById(id: Long): MealPlanEntity?

    @Transaction
    @Query("SELECT * FROM meal_plans WHERE id = :id")
    suspend fun getMealPlanWithMeals(id: Long): MealPlanWithMeals?

    @Transaction
    @Query("SELECT * FROM meal_plans WHERE weekStartDate = :weekStartDate")
    fun getMealPlanWithMealsByWeekStart(weekStartDate: Long): Flow<MealPlanWithMeals?>

    @Transaction
    @Query("SELECT * FROM planned_meals WHERE mealPlanId = :mealPlanId ORDER BY dayOfWeek ASC, mealType ASC")
    fun getPlannedMealsForPlan(mealPlanId: Long): Flow<List<PlannedMealWithRecipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mealPlan: MealPlanEntity): Long

    @Update
    suspend fun update(mealPlan: MealPlanEntity)

    @Delete
    suspend fun delete(mealPlan: MealPlanEntity)

    @Query("DELETE FROM meal_plans WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Planned meal operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlannedMeal(plannedMeal: PlannedMealEntity): Long

    @Update
    suspend fun updatePlannedMeal(plannedMeal: PlannedMealEntity)

    @Delete
    suspend fun deletePlannedMeal(plannedMeal: PlannedMealEntity)

    @Query("DELETE FROM planned_meals WHERE id = :id")
    suspend fun deletePlannedMealById(id: Long)

    @Query("DELETE FROM planned_meals WHERE mealPlanId = :mealPlanId")
    suspend fun deleteAllPlannedMealsForPlan(mealPlanId: Long)

    @Query("DELETE FROM planned_meals WHERE mealPlanId = :mealPlanId AND dayOfWeek = :dayOfWeek AND mealType = :mealType")
    suspend fun deletePlannedMealForSlot(mealPlanId: Long, dayOfWeek: Int, mealType: String)
}

package com.fitlife.feature.meal_prep.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fitlife.feature.meal_prep.data.local.entity.ShoppingItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingItemDao {

    @Query("SELECT * FROM shopping_items WHERE mealPlanId = :mealPlanId ORDER BY category ASC, ingredientName ASC")
    fun getShoppingItemsForMealPlan(mealPlanId: Long): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items WHERE mealPlanId = :mealPlanId AND isChecked = 0 ORDER BY category ASC, ingredientName ASC")
    fun getUncheckedShoppingItems(mealPlanId: Long): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items WHERE id = :id")
    suspend fun getShoppingItemById(id: Long): ShoppingItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ShoppingItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShoppingItemEntity>)

    @Update
    suspend fun update(item: ShoppingItemEntity)

    @Delete
    suspend fun delete(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM shopping_items WHERE mealPlanId = :mealPlanId")
    suspend fun deleteAllForMealPlan(mealPlanId: Long)

    @Query("UPDATE shopping_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun setChecked(id: Long, isChecked: Boolean)

    @Query("UPDATE shopping_items SET isChecked = 0 WHERE mealPlanId = :mealPlanId")
    suspend fun uncheckAllForMealPlan(mealPlanId: Long)

    @Query("SELECT COUNT(*) FROM shopping_items WHERE mealPlanId = :mealPlanId")
    suspend fun getCountForMealPlan(mealPlanId: Long): Int

    @Query("SELECT COUNT(*) FROM shopping_items WHERE mealPlanId = :mealPlanId AND isChecked = 1")
    suspend fun getCheckedCountForMealPlan(mealPlanId: Long): Int
}

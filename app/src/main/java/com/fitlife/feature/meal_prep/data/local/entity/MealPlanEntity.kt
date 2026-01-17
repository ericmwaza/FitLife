package com.fitlife.feature.meal_prep.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val weekStartDate: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "planned_meals",
    foreignKeys = [
        ForeignKey(
            entity = MealPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealPlanId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mealPlanId"]),
        Index(value = ["recipeId"])
    ]
)
data class PlannedMealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mealPlanId: Long,
    val recipeId: Long,
    val dayOfWeek: Int,
    val mealType: String,
    val servings: Int = 1
)

data class PlannedMealWithRecipe(
    @Embedded val plannedMeal: PlannedMealEntity,
    @Relation(
        parentColumn = "recipeId",
        entityColumn = "id"
    )
    val recipe: RecipeEntity
)

data class MealPlanWithMeals(
    @Embedded val mealPlan: MealPlanEntity,
    @Relation(
        entity = PlannedMealEntity::class,
        parentColumn = "id",
        entityColumn = "mealPlanId"
    )
    val plannedMeals: List<PlannedMealWithRecipe>
)

package com.fitlife.app.di

import android.content.Context
import com.fitlife.core.database.FitLifeDatabase
import com.fitlife.feature.calorie_tracking.data.local.dao.FoodDao
import com.fitlife.feature.calorie_tracking.data.local.dao.FoodLogDao
import com.fitlife.feature.workout.data.local.dao.ExerciseDao
import com.fitlife.feature.workout.data.local.dao.WorkoutDao
import com.fitlife.feature.workout.data.local.dao.ScheduledWorkoutDao
import com.fitlife.feature.meal_prep.data.local.dao.RecipeDao
import com.fitlife.feature.meal_prep.data.local.dao.MealPlanDao
import com.fitlife.feature.meal_prep.data.local.dao.ShoppingItemDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFitLifeDatabase(
        @ApplicationContext context: Context
    ): FitLifeDatabase {
        return FitLifeDatabase.getInstance(context)
    }

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    // Calorie Tracking DAOs
    @Provides
    fun provideFoodDao(database: FitLifeDatabase): FoodDao = database.foodDao()

    @Provides
    fun provideFoodLogDao(database: FitLifeDatabase): FoodLogDao = database.foodLogDao()

    // Workout DAOs
    @Provides
    fun provideExerciseDao(database: FitLifeDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    fun provideWorkoutDao(database: FitLifeDatabase): WorkoutDao = database.workoutDao()

    @Provides
    fun provideScheduledWorkoutDao(database: FitLifeDatabase): ScheduledWorkoutDao = database.scheduledWorkoutDao()

    // Meal Prep DAOs
    @Provides
    fun provideRecipeDao(database: FitLifeDatabase): RecipeDao = database.recipeDao()

    @Provides
    fun provideMealPlanDao(database: FitLifeDatabase): MealPlanDao = database.mealPlanDao()

    @Provides
    fun provideShoppingItemDao(database: FitLifeDatabase): ShoppingItemDao = database.shoppingItemDao()
}

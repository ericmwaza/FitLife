package com.fitlife.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fitlife.core.common.Constants
import com.fitlife.feature.calorie_tracking.data.local.dao.FoodDao
import com.fitlife.feature.calorie_tracking.data.local.dao.FoodLogDao
import com.fitlife.feature.calorie_tracking.data.local.entity.FoodEntity
import com.fitlife.feature.calorie_tracking.data.local.entity.FoodLogEntity
import com.fitlife.feature.meal_prep.data.local.dao.MealPlanDao
import com.fitlife.feature.meal_prep.data.local.dao.RecipeDao
import com.fitlife.feature.meal_prep.data.local.dao.ShoppingItemDao
import com.fitlife.feature.meal_prep.data.local.entity.MealPlanEntity
import com.fitlife.feature.meal_prep.data.local.entity.PlannedMealEntity
import com.fitlife.feature.meal_prep.data.local.entity.RecipeEntity
import com.fitlife.feature.meal_prep.data.local.entity.RecipeIngredientEntity
import com.fitlife.feature.meal_prep.data.local.entity.ShoppingItemEntity
import com.fitlife.feature.workout.data.local.dao.ExerciseDao
import com.fitlife.feature.workout.data.local.dao.ScheduledWorkoutDao
import com.fitlife.feature.workout.data.local.dao.WorkoutDao
import com.fitlife.feature.workout.data.local.entity.ExerciseEntity
import com.fitlife.feature.workout.data.local.entity.ScheduledWorkoutEntity
import com.fitlife.feature.workout.data.local.entity.WorkoutEntity
import com.fitlife.feature.workout.data.local.entity.WorkoutExerciseCrossRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        // Calorie Tracking
        FoodEntity::class,
        FoodLogEntity::class,
        // Workout
        ExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutExerciseCrossRef::class,
        ScheduledWorkoutEntity::class,
        // Meal Prep
        RecipeEntity::class,
        RecipeIngredientEntity::class,
        MealPlanEntity::class,
        PlannedMealEntity::class,
        ShoppingItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class FitLifeDatabase : RoomDatabase() {

    // Calorie Tracking DAOs
    abstract fun foodDao(): FoodDao
    abstract fun foodLogDao(): FoodLogDao

    // Workout DAOs
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun scheduledWorkoutDao(): ScheduledWorkoutDao

    // Meal Prep DAOs
    abstract fun recipeDao(): RecipeDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun shoppingItemDao(): ShoppingItemDao

    companion object {
        @Volatile
        private var INSTANCE: FitLifeDatabase? = null

        fun getInstance(context: Context): FitLifeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitLifeDatabase::class.java,
                    Constants.DATABASE_NAME
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulateDatabase(database)
                }
            }
        }

        private suspend fun prepopulateDatabase(database: FitLifeDatabase) {
            // Prepopulate foods
            database.foodDao().insertAll(getDefaultFoods())

            // Prepopulate exercises
            database.exerciseDao().insertAll(getDefaultExercises())

            // Prepopulate workout templates
            val workoutDao = database.workoutDao()
            getDefaultWorkoutTemplates().forEach { (workout, exercises) ->
                val workoutId = workoutDao.insert(workout)
                val crossRefs = exercises.mapIndexed { index, (exerciseId, sets, reps) ->
                    WorkoutExerciseCrossRef(
                        workoutId = workoutId,
                        exerciseId = exerciseId,
                        orderIndex = index,
                        sets = sets,
                        reps = reps
                    )
                }
                workoutDao.insertWorkoutExercises(crossRefs)
            }

            // Prepopulate recipes
            val recipeDao = database.recipeDao()
            getDefaultRecipes().forEach { (recipe, ingredients) ->
                val recipeId = recipeDao.insert(recipe)
                val ingredientEntities = ingredients.map { it.copy(recipeId = recipeId) }
                recipeDao.insertIngredients(ingredientEntities)
            }
        }

        private fun getDefaultFoods(): List<FoodEntity> = listOf(
            // Proteins
            FoodEntity(id = 1, name = "Chicken Breast", calories = 165, protein = 31f, carbs = 0f, fat = 3.6f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 2, name = "Salmon", calories = 208, protein = 20f, carbs = 0f, fat = 13f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 3, name = "Eggs", calories = 155, protein = 13f, carbs = 1.1f, fat = 11f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 4, name = "Ground Beef (lean)", calories = 250, protein = 26f, carbs = 0f, fat = 15f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 5, name = "Turkey Breast", calories = 135, protein = 30f, carbs = 0f, fat = 1f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 6, name = "Tuna (canned)", calories = 116, protein = 26f, carbs = 0f, fat = 1f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 7, name = "Greek Yogurt", calories = 100, protein = 17f, carbs = 6f, fat = 0.7f, servingSize = 170f, servingUnit = "g"),
            FoodEntity(id = 8, name = "Cottage Cheese", calories = 98, protein = 11f, carbs = 3.4f, fat = 4.3f, servingSize = 100f, servingUnit = "g"),

            // Carbs
            FoodEntity(id = 9, name = "Brown Rice", calories = 216, protein = 5f, carbs = 45f, fat = 1.8f, servingSize = 195f, servingUnit = "g"),
            FoodEntity(id = 10, name = "White Rice", calories = 206, protein = 4.3f, carbs = 45f, fat = 0.4f, servingSize = 158f, servingUnit = "g"),
            FoodEntity(id = 11, name = "Oatmeal", calories = 158, protein = 6f, carbs = 27f, fat = 3.2f, servingSize = 234f, servingUnit = "g"),
            FoodEntity(id = 12, name = "Sweet Potato", calories = 103, protein = 2.3f, carbs = 24f, fat = 0.1f, servingSize = 130f, servingUnit = "g"),
            FoodEntity(id = 13, name = "Quinoa", calories = 222, protein = 8f, carbs = 39f, fat = 3.6f, servingSize = 185f, servingUnit = "g"),
            FoodEntity(id = 14, name = "Whole Wheat Bread", calories = 81, protein = 4f, carbs = 14f, fat = 1.1f, servingSize = 30f, servingUnit = "g"),
            FoodEntity(id = 15, name = "Pasta", calories = 220, protein = 8f, carbs = 43f, fat = 1.3f, servingSize = 140f, servingUnit = "g"),

            // Vegetables
            FoodEntity(id = 16, name = "Broccoli", calories = 55, protein = 3.7f, carbs = 11f, fat = 0.6f, servingSize = 156f, servingUnit = "g"),
            FoodEntity(id = 17, name = "Spinach", calories = 23, protein = 2.9f, carbs = 3.6f, fat = 0.4f, servingSize = 100f, servingUnit = "g"),
            FoodEntity(id = 18, name = "Bell Pepper", calories = 31, protein = 1f, carbs = 6f, fat = 0.3f, servingSize = 119f, servingUnit = "g"),
            FoodEntity(id = 19, name = "Carrots", calories = 52, protein = 1.2f, carbs = 12f, fat = 0.3f, servingSize = 128f, servingUnit = "g"),
            FoodEntity(id = 20, name = "Tomatoes", calories = 22, protein = 1.1f, carbs = 4.8f, fat = 0.2f, servingSize = 123f, servingUnit = "g"),

            // Fruits
            FoodEntity(id = 21, name = "Banana", calories = 105, protein = 1.3f, carbs = 27f, fat = 0.4f, servingSize = 118f, servingUnit = "g"),
            FoodEntity(id = 22, name = "Apple", calories = 95, protein = 0.5f, carbs = 25f, fat = 0.3f, servingSize = 182f, servingUnit = "g"),
            FoodEntity(id = 23, name = "Orange", calories = 62, protein = 1.2f, carbs = 15f, fat = 0.2f, servingSize = 131f, servingUnit = "g"),
            FoodEntity(id = 24, name = "Blueberries", calories = 84, protein = 1.1f, carbs = 21f, fat = 0.5f, servingSize = 148f, servingUnit = "g"),
            FoodEntity(id = 25, name = "Strawberries", calories = 49, protein = 1f, carbs = 12f, fat = 0.5f, servingSize = 152f, servingUnit = "g"),

            // Fats
            FoodEntity(id = 26, name = "Avocado", calories = 234, protein = 2.9f, carbs = 12f, fat = 21f, servingSize = 146f, servingUnit = "g"),
            FoodEntity(id = 27, name = "Almonds", calories = 164, protein = 6f, carbs = 6f, fat = 14f, servingSize = 28f, servingUnit = "g"),
            FoodEntity(id = 28, name = "Peanut Butter", calories = 188, protein = 8f, carbs = 6f, fat = 16f, servingSize = 32f, servingUnit = "g"),
            FoodEntity(id = 29, name = "Olive Oil", calories = 119, protein = 0f, carbs = 0f, fat = 14f, servingSize = 14f, servingUnit = "ml"),
            FoodEntity(id = 30, name = "Walnuts", calories = 185, protein = 4.3f, carbs = 3.9f, fat = 18f, servingSize = 28f, servingUnit = "g"),

            // Dairy
            FoodEntity(id = 31, name = "Milk (2%)", calories = 122, protein = 8f, carbs = 12f, fat = 5f, servingSize = 244f, servingUnit = "ml"),
            FoodEntity(id = 32, name = "Cheddar Cheese", calories = 113, protein = 7f, carbs = 0.4f, fat = 9f, servingSize = 28f, servingUnit = "g"),
            FoodEntity(id = 33, name = "Mozzarella Cheese", calories = 85, protein = 6f, carbs = 1f, fat = 6f, servingSize = 28f, servingUnit = "g"),

            // Common meals
            FoodEntity(id = 34, name = "Protein Shake", calories = 120, protein = 24f, carbs = 3f, fat = 1f, servingSize = 1f, servingUnit = "scoop"),
            FoodEntity(id = 35, name = "Energy Bar", calories = 200, protein = 10f, carbs = 25f, fat = 8f, servingSize = 1f, servingUnit = "bar")
        )

        private fun getDefaultExercises(): List<ExerciseEntity> = listOf(
            // Chest
            ExerciseEntity(id = 1, name = "Bench Press", description = "Barbell bench press targeting chest muscles", muscleGroup = "CHEST", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=rT7DgCr-3pg"),
            ExerciseEntity(id = 2, name = "Incline Dumbbell Press", description = "Incline press targeting upper chest", muscleGroup = "CHEST", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=8iPEnn-ltC8"),
            ExerciseEntity(id = 3, name = "Push-ups", description = "Bodyweight exercise for chest and triceps", muscleGroup = "CHEST", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=IODxDxX7oi4"),
            ExerciseEntity(id = 4, name = "Dumbbell Flyes", description = "Isolation exercise for chest", muscleGroup = "CHEST", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=eozdVDA78K0"),
            ExerciseEntity(id = 5, name = "Cable Crossover", description = "Cable exercise for chest definition", muscleGroup = "CHEST", equipment = "CABLE", videoUrl = "https://www.youtube.com/watch?v=taI4XduLpTk"),

            // Back
            ExerciseEntity(id = 6, name = "Deadlift", description = "Compound movement for back and legs", muscleGroup = "BACK", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=op9kVnSso6Q"),
            ExerciseEntity(id = 7, name = "Pull-ups", description = "Bodyweight back exercise", muscleGroup = "BACK", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=eGo4IYlbE5g"),
            ExerciseEntity(id = 8, name = "Barbell Rows", description = "Rowing movement for back thickness", muscleGroup = "BACK", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=FWJR5Ve8bnQ"),
            ExerciseEntity(id = 9, name = "Lat Pulldown", description = "Machine exercise for lats", muscleGroup = "BACK", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=CAwf7n6Luuc"),
            ExerciseEntity(id = 10, name = "Dumbbell Rows", description = "Single arm rowing for back", muscleGroup = "BACK", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=pYcpY20QaE8"),

            // Legs
            ExerciseEntity(id = 11, name = "Squats", description = "Compound leg exercise", muscleGroup = "LEGS", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=ultWZbUMPL8"),
            ExerciseEntity(id = 12, name = "Leg Press", description = "Machine exercise for quads and glutes", muscleGroup = "LEGS", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=IZxyjW7MPJQ"),
            ExerciseEntity(id = 13, name = "Romanian Deadlift", description = "Hamstring focused deadlift variation", muscleGroup = "LEGS", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=JCXUYuzwNrM"),
            ExerciseEntity(id = 14, name = "Leg Curl", description = "Isolation exercise for hamstrings", muscleGroup = "LEGS", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=1Tq3QdYUuHs"),
            ExerciseEntity(id = 15, name = "Leg Extension", description = "Isolation exercise for quads", muscleGroup = "LEGS", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=YyvSfVjQeL0"),
            ExerciseEntity(id = 16, name = "Calf Raises", description = "Exercise for calf muscles", muscleGroup = "LEGS", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=gwLzBJYoWlI"),
            ExerciseEntity(id = 17, name = "Lunges", description = "Unilateral leg exercise", muscleGroup = "LEGS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=QOVaHwm-Q6U"),

            // Shoulders
            ExerciseEntity(id = 18, name = "Overhead Press", description = "Compound shoulder exercise", muscleGroup = "SHOULDERS", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=2yjwXTZQDDI"),
            ExerciseEntity(id = 19, name = "Lateral Raises", description = "Isolation for side delts", muscleGroup = "SHOULDERS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=3VcKaXpzqRo"),
            ExerciseEntity(id = 20, name = "Front Raises", description = "Isolation for front delts", muscleGroup = "SHOULDERS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=-t7fuZ0KhDA"),
            ExerciseEntity(id = 21, name = "Rear Delt Flyes", description = "Isolation for rear delts", muscleGroup = "SHOULDERS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=EA7u4Q_8HQ0"),
            ExerciseEntity(id = 22, name = "Arnold Press", description = "Rotating shoulder press", muscleGroup = "SHOULDERS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=6Z15_WdXmVw"),

            // Arms
            ExerciseEntity(id = 23, name = "Barbell Curl", description = "Bicep curl with barbell", muscleGroup = "ARMS", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=kwG2ipFRgfo"),
            ExerciseEntity(id = 24, name = "Hammer Curl", description = "Neutral grip bicep curl", muscleGroup = "ARMS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=zC3nLlEvin4"),
            ExerciseEntity(id = 25, name = "Tricep Pushdown", description = "Cable exercise for triceps", muscleGroup = "ARMS", equipment = "CABLE", videoUrl = "https://www.youtube.com/watch?v=2-LAMcpzODU"),
            ExerciseEntity(id = 26, name = "Skull Crushers", description = "Lying tricep extension", muscleGroup = "ARMS", equipment = "BARBELL", videoUrl = "https://www.youtube.com/watch?v=d_KZxkY_0cM"),
            ExerciseEntity(id = 27, name = "Dips", description = "Bodyweight tricep exercise", muscleGroup = "ARMS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=2z8JmcrW-As"),
            ExerciseEntity(id = 28, name = "Preacher Curl", description = "Isolation bicep curl", muscleGroup = "ARMS", equipment = "DUMBBELL", videoUrl = "https://www.youtube.com/watch?v=fIWP-FRFNU0"),

            // Abs (dedicated abs section)
            ExerciseEntity(id = 29, name = "Plank", description = "Isometric core hold for stability", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=ASdvN_XEl_c"),
            ExerciseEntity(id = 30, name = "Crunches", description = "Classic upper ab exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=Xyd_fa5zoEU"),
            ExerciseEntity(id = 31, name = "Russian Twists", description = "Oblique and rotational core exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=wkD8rjkodUI"),
            ExerciseEntity(id = 32, name = "Leg Raises", description = "Lower ab focused exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=JB2oyawG9KI"),
            ExerciseEntity(id = 33, name = "Bicycle Crunches", description = "Dynamic ab exercise targeting obliques", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=9FGilxCbdz8"),
            ExerciseEntity(id = 34, name = "Mountain Climbers", description = "Dynamic core and cardio exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=nmwgirgXLYM"),
            ExerciseEntity(id = 35, name = "Dead Bug", description = "Anti-extension core exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=I5xbsA71v1A"),
            ExerciseEntity(id = 36, name = "Hanging Leg Raises", description = "Advanced lower ab exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=hdng3Nm1x_E"),
            ExerciseEntity(id = 37, name = "Ab Wheel Rollout", description = "Advanced core stability exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=rqiTPdK1c_I"),
            ExerciseEntity(id = 38, name = "Cable Woodchop", description = "Rotational core movement", muscleGroup = "ABS", equipment = "CABLE", videoUrl = "https://www.youtube.com/watch?v=pAplQXk3dkU"),
            ExerciseEntity(id = 39, name = "V-Ups", description = "Full range ab contraction", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=iP2fjvG0g3w"),
            ExerciseEntity(id = 40, name = "Flutter Kicks", description = "Lower ab endurance exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=ANVdMDaYRts"),
            ExerciseEntity(id = 41, name = "Side Plank", description = "Oblique stability exercise", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=K2VljzCC16g"),
            ExerciseEntity(id = 42, name = "Reverse Crunches", description = "Lower ab focused crunch variation", muscleGroup = "ABS", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=hyv14e2QDq0"),

            // Cardio
            ExerciseEntity(id = 43, name = "Treadmill Running", description = "Cardio on treadmill", muscleGroup = "CARDIO", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=8iPEnn-ltC8"),
            ExerciseEntity(id = 44, name = "Cycling", description = "Stationary bike cardio", muscleGroup = "CARDIO", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=gCjRdqLxPfs"),
            ExerciseEntity(id = 45, name = "Rowing Machine", description = "Full body cardio", muscleGroup = "CARDIO", equipment = "MACHINE", videoUrl = "https://www.youtube.com/watch?v=H0r2tGppU_g"),
            ExerciseEntity(id = 46, name = "Jump Rope", description = "High intensity cardio", muscleGroup = "CARDIO", equipment = "NONE", videoUrl = "https://www.youtube.com/watch?v=u3zgHI8QnqE"),
            ExerciseEntity(id = 47, name = "Burpees", description = "Full body cardio exercise", muscleGroup = "CARDIO", equipment = "BODYWEIGHT", videoUrl = "https://www.youtube.com/watch?v=TU8QYVW0gDU")
        )

        private fun getDefaultWorkoutTemplates(): List<Pair<WorkoutEntity, List<Triple<Long, Int, Int>>>> = listOf(
            // Push Day
            WorkoutEntity(id = 1, name = "Push Day", description = "Chest, shoulders, and triceps", isTemplate = true, estimatedMinutes = 60) to listOf(
                Triple(1L, 4, 8),   // Bench Press
                Triple(2L, 3, 10),  // Incline DB Press
                Triple(18L, 3, 10), // Overhead Press
                Triple(19L, 3, 12), // Lateral Raises
                Triple(25L, 3, 12), // Tricep Pushdown
                Triple(27L, 3, 10)  // Dips
            ),
            // Pull Day
            WorkoutEntity(id = 2, name = "Pull Day", description = "Back and biceps", isTemplate = true, estimatedMinutes = 60) to listOf(
                Triple(6L, 4, 5),   // Deadlift
                Triple(7L, 3, 8),   // Pull-ups
                Triple(8L, 3, 10),  // Barbell Rows
                Triple(9L, 3, 10),  // Lat Pulldown
                Triple(23L, 3, 10), // Barbell Curl
                Triple(24L, 3, 12)  // Hammer Curl
            ),
            // Leg Day
            WorkoutEntity(id = 3, name = "Leg Day", description = "Quads, hamstrings, and calves", isTemplate = true, estimatedMinutes = 60) to listOf(
                Triple(11L, 4, 8),  // Squats
                Triple(12L, 3, 10), // Leg Press
                Triple(13L, 3, 10), // Romanian Deadlift
                Triple(14L, 3, 12), // Leg Curl
                Triple(15L, 3, 12), // Leg Extension
                Triple(16L, 4, 15)  // Calf Raises
            ),
            // Full Body
            WorkoutEntity(id = 4, name = "Full Body", description = "Complete body workout", isTemplate = true, estimatedMinutes = 75) to listOf(
                Triple(11L, 3, 8),  // Squats
                Triple(1L, 3, 8),   // Bench Press
                Triple(8L, 3, 10),  // Barbell Rows
                Triple(18L, 3, 10), // Overhead Press
                Triple(23L, 2, 10), // Barbell Curl
                Triple(25L, 2, 12)  // Tricep Pushdown
            ),
            // Abs Workout
            WorkoutEntity(id = 5, name = "Abs Burner", description = "Complete abs and core workout", isTemplate = true, estimatedMinutes = 25) to listOf(
                Triple(29L, 3, 45), // Plank (45 seconds)
                Triple(30L, 3, 20), // Crunches
                Triple(33L, 3, 20), // Bicycle Crunches
                Triple(32L, 3, 15), // Leg Raises
                Triple(31L, 3, 20), // Russian Twists
                Triple(40L, 3, 30)  // Flutter Kicks
            ),
            // Advanced Abs
            WorkoutEntity(id = 6, name = "Advanced Abs", description = "Intense ab workout for experienced", isTemplate = true, estimatedMinutes = 30) to listOf(
                Triple(36L, 3, 12), // Hanging Leg Raises
                Triple(37L, 3, 10), // Ab Wheel Rollout
                Triple(39L, 3, 15), // V-Ups
                Triple(41L, 3, 30), // Side Plank (each side)
                Triple(38L, 3, 12), // Cable Woodchop
                Triple(34L, 3, 30)  // Mountain Climbers
            )
        )

        private fun getDefaultRecipes(): List<Pair<RecipeEntity, List<RecipeIngredientEntity>>> = listOf(
            // Grilled Chicken Salad
            RecipeEntity(
                id = 1, name = "Grilled Chicken Salad", description = "Healthy protein-packed salad",
                instructions = "1. Season chicken breast with salt and pepper\n2. Grill chicken for 6-7 minutes per side\n3. Let rest for 5 minutes, then slice\n4. Arrange greens in bowl\n5. Top with chicken, tomatoes, and dressing",
                prepTimeMinutes = 10, cookTimeMinutes = 15, servings = 1,
                calories = 350, protein = 35f, carbs = 15f, fat = 18f, category = "LUNCH"
            ) to listOf(
                RecipeIngredientEntity(recipeId = 1, name = "Chicken Breast", quantity = 150f, unit = "g", category = "MEAT"),
                RecipeIngredientEntity(recipeId = 1, name = "Mixed Greens", quantity = 100f, unit = "g", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 1, name = "Cherry Tomatoes", quantity = 50f, unit = "g", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 1, name = "Olive Oil", quantity = 15f, unit = "ml", category = "CONDIMENTS")
            ),
            // Overnight Oats
            RecipeEntity(
                id = 2, name = "Overnight Oats", description = "Easy make-ahead breakfast",
                instructions = "1. Combine oats and milk in jar\n2. Add yogurt and honey\n3. Mix well and refrigerate overnight\n4. Top with berries before serving",
                prepTimeMinutes = 5, cookTimeMinutes = 0, servings = 1,
                calories = 380, protein = 18f, carbs = 55f, fat = 10f, category = "BREAKFAST"
            ) to listOf(
                RecipeIngredientEntity(recipeId = 2, name = "Rolled Oats", quantity = 50f, unit = "g", category = "GRAINS"),
                RecipeIngredientEntity(recipeId = 2, name = "Milk", quantity = 120f, unit = "ml", category = "DAIRY"),
                RecipeIngredientEntity(recipeId = 2, name = "Greek Yogurt", quantity = 100f, unit = "g", category = "DAIRY"),
                RecipeIngredientEntity(recipeId = 2, name = "Honey", quantity = 15f, unit = "ml", category = "CONDIMENTS"),
                RecipeIngredientEntity(recipeId = 2, name = "Blueberries", quantity = 50f, unit = "g", category = "PRODUCE")
            ),
            // Salmon with Quinoa
            RecipeEntity(
                id = 3, name = "Salmon with Quinoa", description = "Omega-3 rich dinner",
                instructions = "1. Cook quinoa according to package\n2. Season salmon with herbs\n3. Pan-sear salmon 4 min per side\n4. Steam broccoli\n5. Plate and serve",
                prepTimeMinutes = 10, cookTimeMinutes = 20, servings = 1,
                calories = 520, protein = 40f, carbs = 40f, fat = 22f, category = "DINNER"
            ) to listOf(
                RecipeIngredientEntity(recipeId = 3, name = "Salmon Fillet", quantity = 150f, unit = "g", category = "SEAFOOD"),
                RecipeIngredientEntity(recipeId = 3, name = "Quinoa", quantity = 80f, unit = "g", category = "GRAINS"),
                RecipeIngredientEntity(recipeId = 3, name = "Broccoli", quantity = 100f, unit = "g", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 3, name = "Olive Oil", quantity = 10f, unit = "ml", category = "CONDIMENTS"),
                RecipeIngredientEntity(recipeId = 3, name = "Lemon", quantity = 0.5f, unit = "piece", category = "PRODUCE")
            ),
            // Protein Smoothie
            RecipeEntity(
                id = 4, name = "Protein Smoothie", description = "Post-workout recovery drink",
                instructions = "1. Add all ingredients to blender\n2. Blend until smooth\n3. Add ice if desired\n4. Serve immediately",
                prepTimeMinutes = 5, cookTimeMinutes = 0, servings = 1,
                calories = 350, protein = 30f, carbs = 40f, fat = 8f, category = "SNACK"
            ) to listOf(
                RecipeIngredientEntity(recipeId = 4, name = "Protein Powder", quantity = 1f, unit = "scoop", category = "OTHER"),
                RecipeIngredientEntity(recipeId = 4, name = "Banana", quantity = 1f, unit = "piece", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 4, name = "Milk", quantity = 240f, unit = "ml", category = "DAIRY"),
                RecipeIngredientEntity(recipeId = 4, name = "Peanut Butter", quantity = 15f, unit = "g", category = "CONDIMENTS")
            ),
            // Turkey Wrap
            RecipeEntity(
                id = 5, name = "Turkey Wrap", description = "Quick and portable lunch",
                instructions = "1. Lay tortilla flat\n2. Spread hummus\n3. Layer turkey, lettuce, tomato\n4. Add avocado slices\n5. Roll tightly and cut in half",
                prepTimeMinutes = 10, cookTimeMinutes = 0, servings = 1,
                calories = 420, protein = 32f, carbs = 35f, fat = 18f, category = "LUNCH"
            ) to listOf(
                RecipeIngredientEntity(recipeId = 5, name = "Whole Wheat Tortilla", quantity = 1f, unit = "piece", category = "GRAINS"),
                RecipeIngredientEntity(recipeId = 5, name = "Turkey Breast", quantity = 100f, unit = "g", category = "MEAT"),
                RecipeIngredientEntity(recipeId = 5, name = "Lettuce", quantity = 30f, unit = "g", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 5, name = "Tomato", quantity = 50f, unit = "g", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 5, name = "Avocado", quantity = 50f, unit = "g", category = "PRODUCE"),
                RecipeIngredientEntity(recipeId = 5, name = "Hummus", quantity = 30f, unit = "g", category = "CONDIMENTS")
            )
        )
    }
}

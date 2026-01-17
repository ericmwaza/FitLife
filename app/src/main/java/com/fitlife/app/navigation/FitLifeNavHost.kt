package com.fitlife.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fitlife.feature.calorie_tracking.presentation.add_food.AddFoodScreen
import com.fitlife.feature.calorie_tracking.presentation.barcode.BarcodeScannerScreen
import com.fitlife.feature.calorie_tracking.presentation.food_log.FoodLogScreen
import com.fitlife.feature.calorie_tracking.presentation.food_search.FoodSearchScreen
import com.fitlife.feature.meal_prep.presentation.meal_planner.MealPlannerScreen
import com.fitlife.feature.meal_prep.presentation.recipe_builder.RecipeBuilderScreen
import com.fitlife.feature.meal_prep.presentation.recipe_detail.RecipeDetailScreen
import com.fitlife.feature.meal_prep.presentation.recipe_list.RecipeListScreen
import com.fitlife.feature.meal_prep.presentation.shopping_list.ShoppingListScreen
import com.fitlife.feature.workout.presentation.exercise_picker.ExercisePickerScreen
import com.fitlife.feature.workout.presentation.schedule.WorkoutCalendarScreen
import com.fitlife.feature.workout.presentation.workout_builder.WorkoutBuilderScreen
import com.fitlife.feature.workout.presentation.workout_detail.WorkoutDetailScreen
import com.fitlife.feature.workout.presentation.workout_list.WorkoutListScreen

@Composable
fun FitLifeNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.FoodLog.route,
        modifier = modifier
    ) {
        // ==================== FOOD LOG TAB ====================
        composable(Screen.FoodLog.route) {
            FoodLogScreen(
                onAddFood = { navController.navigate(Screen.FoodSearch.route) },
                onScanBarcode = { navController.navigate(Screen.BarcodeScanner.route) }
            )
        }

        composable(Screen.FoodSearch.route) {
            FoodSearchScreen(
                onFoodSelected = { navController.popBackStack() },
                onAddCustomFood = { navController.navigate(Screen.AddFood.createRoute()) },
                onScanBarcode = { navController.navigate(Screen.BarcodeScanner.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.BarcodeScanner.route) {
            BarcodeScannerScreen(
                onBarcodeScanned = { barcode ->
                    navController.navigate(Screen.AddFood.createRoute(barcode)) {
                        popUpTo(Screen.FoodLog.route)
                    }
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AddFood.route,
            arguments = listOf(
                navArgument("barcode") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            AddFoodScreen(
                onFoodAdded = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        // ==================== WORKOUTS TAB ====================
        composable(Screen.Workouts.route) {
            WorkoutListScreen(
                onWorkoutClick = { id ->
                    navController.navigate(Screen.WorkoutDetail.createRoute(id))
                },
                onCreateWorkout = {
                    navController.navigate(Screen.WorkoutBuilder.createRoute())
                },
                onViewCalendar = {
                    navController.navigate(Screen.WorkoutCalendar.route)
                }
            )
        }

        composable(
            route = Screen.WorkoutDetail.route,
            arguments = listOf(navArgument("workoutId") { type = NavType.LongType })
        ) {
            WorkoutDetailScreen(
                onStartWorkout = { /* TODO: Active workout screen */ },
                onEditWorkout = { id ->
                    navController.navigate(Screen.WorkoutBuilder.createRoute(id))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.WorkoutBuilder.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            WorkoutBuilderScreen(
                onAddExercise = {
                    navController.navigate(Screen.ExercisePicker.route)
                },
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screen.ExercisePicker.route) {
            ExercisePickerScreen(
                onExerciseSelected = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.WorkoutCalendar.route) {
            WorkoutCalendarScreen(
                onWorkoutClick = { id ->
                    navController.navigate(Screen.WorkoutDetail.createRoute(id))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ==================== MEAL PREP TAB ====================
        composable(Screen.MealPrep.route) {
            RecipeListScreen(
                onRecipeClick = { id ->
                    navController.navigate(Screen.RecipeDetail.createRoute(id))
                },
                onCreateRecipe = {
                    navController.navigate(Screen.RecipeBuilder.route)
                },
                onMealPlanner = {
                    navController.navigate(Screen.MealPlanner.route)
                }
            )
        }

        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
        ) {
            RecipeDetailScreen(
                onAddToMealPlan = { navController.navigate(Screen.MealPlanner.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.RecipeBuilder.route) {
            RecipeBuilderScreen(
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screen.MealPlanner.route) {
            MealPlannerScreen(
                onSelectRecipe = { _, _ -> /* Show recipe picker */ },
                onViewShoppingList = { mealPlanId ->
                    navController.navigate(Screen.ShoppingList.createRoute(mealPlanId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ShoppingList.route,
            arguments = listOf(navArgument("mealPlanId") { type = NavType.LongType })
        ) {
            ShoppingListScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

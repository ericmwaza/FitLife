package com.fitlife.app.navigation

sealed class Screen(val route: String) {
    // Bottom nav destinations
    object FoodLog : Screen("food_log")
    object Workouts : Screen("workouts")
    object MealPrep : Screen("meal_prep")

    // Food tracking nested screens
    object FoodSearch : Screen("food_search")
    object BarcodeScanner : Screen("barcode_scanner")
    object AddFood : Screen("add_food?barcode={barcode}") {
        fun createRoute(barcode: String? = null): String =
            if (barcode != null) "add_food?barcode=$barcode" else "add_food"
    }

    // Workout nested screens
    object WorkoutDetail : Screen("workout/{workoutId}") {
        fun createRoute(workoutId: Long): String = "workout/$workoutId"
    }
    object WorkoutBuilder : Screen("workout_builder?templateId={templateId}") {
        fun createRoute(templateId: Long? = null): String =
            if (templateId != null) "workout_builder?templateId=$templateId" else "workout_builder"
    }
    object ExercisePicker : Screen("exercise_picker")
    object WorkoutCalendar : Screen("workout_calendar")

    // Meal prep nested screens
    object RecipeDetail : Screen("recipe/{recipeId}") {
        fun createRoute(recipeId: Long): String = "recipe/$recipeId"
    }
    object RecipeBuilder : Screen("recipe_builder")
    object MealPlanner : Screen("meal_planner")
    object ShoppingList : Screen("shopping_list/{mealPlanId}") {
        fun createRoute(mealPlanId: Long): String = "shopping_list/$mealPlanId"
    }
}

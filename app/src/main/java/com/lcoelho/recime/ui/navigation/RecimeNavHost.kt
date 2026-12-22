package com.lcoelho.recime.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lcoelho.recime.ui.recipedetail.RecipeDetailScreen
import com.lcoelho.recime.ui.recipelist.RecipeListScreen
import kotlinx.serialization.Serializable

@Serializable
data object RecipeListRoute

/** [recipeId] is read by name in RecipeDetailViewModel (RECIPE_ID_ARG). */
@Serializable
data class RecipeDetailRoute(val recipeId: String)

@Composable
fun RecimeNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = RecipeListRoute, modifier = modifier) {
        composable<RecipeListRoute> { entry ->
            RecipeListScreen(
                onRecipeClick = { id ->
                    // A second tap during the transition would open the recipe twice.
                    if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                        navController.navigate(RecipeDetailRoute(id))
                    }
                },
            )
        }
        composable<RecipeDetailRoute> {
            // navigateUp never pops the list, so a double tap on Back cannot empty the stack.
            RecipeDetailScreen(onBack = { navController.navigateUp() })
        }
    }
}

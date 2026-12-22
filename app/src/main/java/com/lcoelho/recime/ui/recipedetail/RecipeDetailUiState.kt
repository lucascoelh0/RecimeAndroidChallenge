package com.lcoelho.recime.ui.recipedetail

import com.lcoelho.recime.model.Recipe

/** Nothing persists across states here, so the whole state is one sealed type. */
sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data class Content(val recipe: Recipe) : RecipeDetailUiState
    data object Error : RecipeDetailUiState
    data object NotFound : RecipeDetailUiState
}

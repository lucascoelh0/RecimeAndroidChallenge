package com.lcoelho.recime.ui.recipelist

import androidx.lifecycle.ViewModel
import com.lcoelho.recime.data.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    fun onQueryChange(text: String) = Unit
    fun onInstructionsTextChange(text: String) = Unit
    fun onVegetarianToggle(enabled: Boolean) = Unit
    fun onServingsChange(min: Int?, max: Int?) = Unit
    fun onIncludeIngredientAdd(name: String) = Unit
    fun onIncludeIngredientRemove(name: String) = Unit
    fun onExcludeIngredientAdd(name: String) = Unit
    fun onExcludeIngredientRemove(name: String) = Unit
    fun onRetry() = Unit
}

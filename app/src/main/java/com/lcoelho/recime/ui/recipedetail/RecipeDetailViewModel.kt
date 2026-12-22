package com.lcoelho.recime.ui.recipedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lcoelho.recime.data.RecipeRepository
import com.lcoelho.recime.data.remote.RecipeNotFoundException
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The argument name of the detail route, as Navigation stores it in the
 * [SavedStateHandle]. Must match `RecipeDetailRoute.recipeId`.
 */
internal const val RECIPE_ID_ARG = "recipeId"

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: RecipeRepository,
) : ViewModel() {

    private val recipeId: String = checkNotNull(savedStateHandle[RECIPE_ID_ARG])

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    private var loading: Job? = null

    init {
        load()
    }

    fun onRetry() = load()

    private fun load() {
        loading?.cancel()
        _uiState.value = RecipeDetailUiState.Loading
        loading = viewModelScope.launch {
            _uiState.value = repository.getRecipe(recipeId).fold(
                onSuccess = { RecipeDetailUiState.Content(it) },
                onFailure = { error ->
                    // Retrying an id the server does not know cannot succeed.
                    if (error is RecipeNotFoundException) {
                        RecipeDetailUiState.NotFound
                    } else {
                        RecipeDetailUiState.Error
                    }
                },
            )
        }
    }
}

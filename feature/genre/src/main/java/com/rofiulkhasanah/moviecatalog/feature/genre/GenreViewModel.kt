package com.rofiulkhasanah.moviecatalog.feature.genre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetGenresUseCase
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import com.rofiulkhasanah.moviecatalog.core.ui.state.toUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GenreUiState(
    val genres: UiState<List<Genre>> = UiState.Loading,
    val isRefreshing: Boolean = false,
    val refreshError: AppError? = null
)

@HiltViewModel
class GenreViewModel @Inject constructor(
    private val  getGenres: GetGenresUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow(GenreUiState())
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    init {
        loadGenres()
    }

    fun loadGenres() {
        viewModelScope.launch {
            _uiState.update { it.copy(genres = UiState.Loading) }
            val genres = getGenres().toUiState { it.isEmpty() }
            _uiState.update { it.copy(genres = genres) }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = getGenres()
            _uiState.update { state ->
                if(result is AppResult.Failure && state.genres is UiState.Content) {
                    state.copy(isRefreshing = false, refreshError = result.error)
                } else {
                    state.copy(isRefreshing = false, genres = result.toUiState { it.isEmpty() })
                }
            }
        }
    }

    fun onRefreshErrorShown() {
        _uiState.update { it.copy(refreshError = null) }

    }
}
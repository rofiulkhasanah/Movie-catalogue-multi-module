package com.rofiulkhasanah.moviecatalog.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetMovieDetailUseCase
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetReviewPreviewUseCase
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetTrailerUseCase
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import com.rofiulkhasanah.moviecatalog.core.ui.state.toUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

internal const val KEY_MOVIE_ID = "movieId"

data class DetailUiState(
    val detail: UiState<MovieDetail> = UiState.Loading,
    val trailer: UiState<Trailer> = UiState.Loading,
    val reviews: UiState<List<Review>> = UiState.Loading,
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetail: GetMovieDetailUseCase,
    private val getTrailer: GetTrailerUseCase,
    private val getReviewPreview: GetReviewPreviewUseCase,
) : ViewModel() {
    val movieId: Int = checkNotNull(savedStateHandle[KEY_MOVIE_ID])

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
        loadTrailer()
        loadReviews()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(detail = UiState.Loading) }
            val detail = getMovieDetail(movieId).toUiState()
            _uiState.update { it.copy(detail = detail) }
        }
    }

    fun loadTrailer() {
        viewModelScope.launch {
            _uiState.update { it.copy(trailer = UiState.Loading) }
            val trailer = when (val result = getTrailer(movieId)) {
                is AppResult.Success -> result.data?.let { UiState.Content(it) } ?: UiState.Empty
                is AppResult.Failure -> UiState.Error(result.error)
            }
            _uiState.update { it.copy(trailer = trailer) }
        }
    }

    fun loadReviews() {
        viewModelScope.launch {
            _uiState.update { it.copy(reviews = UiState.Loading) }
            val reviews = getReviewPreview(movieId).toUiState { it.isEmpty() }
            _uiState.update { it.copy(reviews = reviews) }
        }
    }
}
package com.rofiulkhasanah.moviecatalog.feature.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetMoviesByGenreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val KEY_GENRE_ID = "genreId"
private const val KEY_GENRE_NAME = "genreName"

@HiltViewModel
class MoviesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getMoviesByGenre: GetMoviesByGenreUseCase,
) : ViewModel() {
    private val genreId: Int = checkNotNull(savedStateHandle[KEY_GENRE_ID])

    val genreName: String = savedStateHandle[KEY_GENRE_NAME] ?: ""

    val movies: Flow<PagingData<Movie>> = getMoviesByGenre(genreId).cachedIn(viewModelScope)
}
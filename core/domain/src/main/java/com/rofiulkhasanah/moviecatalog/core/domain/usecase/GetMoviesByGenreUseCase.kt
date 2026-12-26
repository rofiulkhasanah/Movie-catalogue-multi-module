package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import androidx.paging.PagingData
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMoviesByGenreUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    operator fun invoke(genreId: Int): Flow<PagingData<Movie>> = repository.discoverMovies(genreId)
}
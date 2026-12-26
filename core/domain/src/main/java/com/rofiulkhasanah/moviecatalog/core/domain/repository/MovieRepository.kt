package com.rofiulkhasanah.moviecatalog.core.domain.repository

import androidx.paging.PagingData
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun discoverMovies(genreId: Int): Flow<PagingData<Movie>>
    suspend fun getMovieDetail(movieId: Int): AppResult<MovieDetail>
    suspend fun getTrailer(movieId: Int): AppResult<Trailer?>
    suspend fun getReviewPreview(movieId: Int): AppResult<List<Review>>
    fun getReviews(movieId: Int): Flow<PagingData<Review>>
}
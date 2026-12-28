package com.rofiulkhasanah.moviecatalog.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingData
import com.rofiulkhasanah.moviecatalog.core.data.mapper.toDomain
import com.rofiulkhasanah.moviecatalog.core.data.mapper.toDomainOrNull
import com.rofiulkhasanah.moviecatalog.core.data.mapper.toTrailerOrNull
import com.rofiulkhasanah.moviecatalog.core.data.paging.FIRST_PAGE
import com.rofiulkhasanah.moviecatalog.core.data.paging.MoviePagingSource
import com.rofiulkhasanah.moviecatalog.core.data.paging.ReviewPagingSource
import com.rofiulkhasanah.moviecatalog.core.data.paging.tmdbPagingConfig
import com.rofiulkhasanah.moviecatalog.core.data.remote.TmdbApi
import com.rofiulkhasanah.moviecatalog.core.data.remote.handleApiCall
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val REVIEW_PREVIEW_COUNT= 3

internal class MovieRepositoryImpl @Inject constructor(private val tmdbApi: TmdbApi) : MovieRepository {
    override fun discoverMovies(genreId: Int): Flow<PagingData<Movie>> =
        Pager(config = tmdbPagingConfig) { MoviePagingSource(tmdbApi, genreId) }.flow

    override suspend fun getMovieDetail(movieId: Int): AppResult<MovieDetail> =
        handleApiCall { tmdbApi.getMovieDetail(movieId).toDomain(movieId) }

    override suspend fun getTrailer(movieId: Int): AppResult<Trailer?> =
        handleApiCall { tmdbApi.getVideos(movieId).results.orEmpty().toTrailerOrNull() }

    override suspend fun getReviewPreview(movieId: Int): AppResult<List<Review>> =
        handleApiCall { tmdbApi.getReviews(movieId, FIRST_PAGE).results.orEmpty().mapNotNull { it.toDomainOrNull() }.take(REVIEW_PREVIEW_COUNT) }

    override fun getReviews(movieId: Int): Flow<PagingData<Review>> =
        Pager(config = tmdbPagingConfig) { ReviewPagingSource(tmdbApi, movieId) }.flow
}
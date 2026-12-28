package com.rofiulkhasanah.moviecatalog.core.data.remote

import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.GenreListDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.MovieDetailDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.MovieDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.PageDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.ReviewDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.VideoListDto
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface TmdbApi {
    @GET("genre/movie/list")
    suspend fun getGenres(): GenreListDto

    @GET("discover/movie?include_adult=false")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
    ): PageDto<MovieDto>

    @GET("movie/{id}")
    suspend fun getMovieDetail(@Path("id") movieId: Int): MovieDetailDto

    @GET("movie/{id}/reviews")
    suspend fun getReviews(
        @Path("id") movieId: Int,
        @Query("page") page: Int,
    ): PageDto<ReviewDto>

    @GET("movie/{id}/videos")
    suspend fun getVideos(@Path("id") movieId: Int): VideoListDto
}

internal fun createTmdbApi(baseUrl: String, client: OkHttpClient, json: Json): TmdbApi =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()
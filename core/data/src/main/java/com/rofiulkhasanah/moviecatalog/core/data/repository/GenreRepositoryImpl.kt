package com.rofiulkhasanah.moviecatalog.core.data.repository

import com.rofiulkhasanah.moviecatalog.core.data.mapper.toDomainOrNull
import com.rofiulkhasanah.moviecatalog.core.data.remote.TmdbApi
import com.rofiulkhasanah.moviecatalog.core.data.remote.handleApiCall
import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.repository.GenreRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import javax.inject.Inject

internal  class GenreRepositoryImpl @Inject constructor(private val tmdbApi: TmdbApi) : GenreRepository {
    override suspend fun getGenres(): AppResult<List<Genre>> {
        return handleApiCall {
            tmdbApi.getGenres().genres.orEmpty().mapNotNull { it.toDomainOrNull() }
        }
    }
}
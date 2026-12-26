package com.rofiulkhasanah.moviecatalog.core.domain.repository

import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult

interface GenreRepository {
    suspend fun getGenres(): AppResult<List<Genre>>
}
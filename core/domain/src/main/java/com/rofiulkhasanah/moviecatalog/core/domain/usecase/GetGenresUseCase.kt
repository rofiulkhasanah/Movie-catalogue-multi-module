package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.repository.GenreRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import javax.inject.Inject

class GetGenresUseCase @Inject constructor(
    private val repository: GenreRepository,
) {
    suspend operator fun invoke(): AppResult<List<Genre>> = repository.getGenres()
}
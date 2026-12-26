package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import javax.inject.Inject

class GetTrailerUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(movieId: Int): AppResult<Trailer?> = repository.getTrailer(movieId)
}
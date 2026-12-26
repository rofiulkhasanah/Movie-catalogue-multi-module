package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import javax.inject.Inject

class GetReviewPreviewUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(movieId: Int): AppResult<List<Review>> = repository.getReviewPreview(movieId)
}
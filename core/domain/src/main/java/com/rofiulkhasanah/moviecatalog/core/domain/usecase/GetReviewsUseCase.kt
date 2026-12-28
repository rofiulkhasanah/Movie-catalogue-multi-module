package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import androidx.paging.PagingData
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetReviewsUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    operator fun invoke(movieId: Int): Flow<PagingData<Review>> = repository.getReviews(movieId)
}
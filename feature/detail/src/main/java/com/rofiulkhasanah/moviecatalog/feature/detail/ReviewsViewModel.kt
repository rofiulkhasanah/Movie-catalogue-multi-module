package com.rofiulkhasanah.moviecatalog.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetReviewsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getReviews: GetReviewsUseCase,
) : ViewModel() {
    private val movieId: Int = checkNotNull(savedStateHandle[KEY_MOVIE_ID])

    val reviews: Flow<PagingData<Review>> = getReviews(movieId).cachedIn(viewModelScope)
}
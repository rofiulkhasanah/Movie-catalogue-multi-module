package com.rofiulkhasanah.moviecatalog.core.ui.state

import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppException

fun <T : Any> LazyPagingItems<T>.toUiState(): UiState<LazyPagingItems<T>> {
    val refresh = loadState.refresh
    return when {
        itemCount > 0 -> UiState.Content(this)
        refresh is LoadState.Error -> UiState.Error(refresh.toAppError())
        refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached -> UiState.Empty
        else -> UiState.Loading
    }
}

fun LoadState.Error.toAppError(): AppError = (error as? AppException)?.error ?: AppError.Unknown
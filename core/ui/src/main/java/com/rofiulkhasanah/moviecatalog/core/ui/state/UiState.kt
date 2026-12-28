package com.rofiulkhasanah.moviecatalog.core.ui.state

import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Error(val error: AppError) : UiState<Nothing>
    data class Content<out T>(val data: T) : UiState<T>
}

fun <T> AppResult<T>.toUiState(isEmpty: (T) -> Boolean = { false }): UiState<T> = when (this) {
    is AppResult.Success -> if (isEmpty(data)) UiState.Empty else UiState.Content(data)
    is AppResult.Failure -> UiState.Error(error)
}
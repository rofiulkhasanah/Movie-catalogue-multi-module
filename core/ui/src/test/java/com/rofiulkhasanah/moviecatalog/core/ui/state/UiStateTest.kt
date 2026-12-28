package com.rofiulkhasanah.moviecatalog.core.ui.state

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import org.junit.Test

class UiStateTest {
    @Test
    fun `success becomes content or empty`() {
        val filled: AppResult<List<Int>> = AppResult.Success(listOf(1))
        val blank: AppResult<List<Int>> = AppResult.Success(emptyList())

        assertThat(filled.toUiState { it.isEmpty() }).isEqualTo(UiState.Content(listOf(1)))
        assertThat(blank.toUiState { it.isEmpty() }).isEqualTo(UiState.Empty)
    }

    @Test
    fun `failure keeps its error`() {
        val failed: AppResult<List<Int>> = AppResult.Failure(AppError.Timeout)

        assertThat(failed.toUiState()).isEqualTo(UiState.Error(AppError.Timeout))
    }

    @Test
    fun `every error has its own message`() {
        val errors = listOf(
            AppError.NoConnection,
            AppError.Timeout,
            AppError.Unauthorized,
            AppError.NotFound,
            AppError.TooManyRequests,
            AppError.Server,
            AppError.Unknown,
        )

        assertThat(errors.map { it.messageRes() }.toSet().size).isEqualTo(errors.size)
    }
}
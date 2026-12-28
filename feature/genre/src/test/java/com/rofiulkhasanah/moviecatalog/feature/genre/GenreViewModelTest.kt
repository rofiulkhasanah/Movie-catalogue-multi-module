package com.rofiulkhasanah.moviecatalog.feature.genre

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.repository.GenreRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetGenresUseCase
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GenreViewModelTest {
    private val repository = mockk<GenreRepository>()
    private val genres = listOf(Genre(id = 28, name = "Action"))

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shows genres when loading succeeds`() {
        coEvery { repository.getGenres() } returns AppResult.Success(genres)

        assertThat(createViewModel().uiState.value.genres).isEqualTo(UiState.Content(genres))
    }

    @Test
    fun `shows empty when there are no genres`() {
        coEvery { repository.getGenres() } returns AppResult.Success(emptyList())

        assertThat(createViewModel().uiState.value.genres).isEqualTo(UiState.Empty)
    }

    @Test
    fun `retry recovers from an error`() {
        coEvery { repository.getGenres() } returns AppResult.Failure(AppError.NoConnection)
        val viewModel = createViewModel()
        assertThat(viewModel.uiState.value.genres).isEqualTo(UiState.Error(AppError.NoConnection))

        coEvery { repository.getGenres() } returns AppResult.Success(genres)
        viewModel.loadGenres()

        assertThat(viewModel.uiState.value.genres).isEqualTo(UiState.Content(genres))
    }

    @Test
    fun `failed refresh keeps the old genres`() {
        coEvery { repository.getGenres() } returns AppResult.Success(genres)
        val viewModel = createViewModel()

        coEvery { repository.getGenres() } returns AppResult.Failure(AppError.Timeout)
        viewModel.refresh()

        val state = viewModel.uiState.value
        assertThat(state.genres).isEqualTo(UiState.Content(genres))
        assertThat(state.refreshError).isEqualTo(AppError.Timeout)
        assertThat(state.isRefreshing).isFalse()
    }

    private fun createViewModel() = GenreViewModel(GetGenresUseCase(repository))
}
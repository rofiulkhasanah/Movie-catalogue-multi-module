package com.rofiulkhasanah.moviecatalog.feature.detail

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail
import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetMovieDetailUseCase
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetReviewPreviewUseCase
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetTrailerUseCase
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import io.mockk.coEvery
import io.mockk.coVerify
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
class DetailViewModelTest {
    private val repository = mockk<MovieRepository>()
    private val trailer = Trailer(youtubeKey = "abc", name = "Official Trailer")
    private val detail = MovieDetail(
        id = 1,
        title = "Heat",
        tagline = null,
        overview = null,
        posterUrl = null,
        backdropUrl = null,
        releaseDate = null,
        runtimeMinutes = null,
        rating = 7.9,
        voteCount = 10,
        genres = emptyList(),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { repository.getMovieDetail(1) } returns AppResult.Success(detail)
        coEvery { repository.getTrailer(1) } returns AppResult.Success(trailer)
        coEvery { repository.getReviewPreview(1) } returns AppResult.Success(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a failed trailer does not affect the other sections`() {
        coEvery { repository.getTrailer(1) } returns AppResult.Failure(AppError.Server)

        val state = createViewModel().uiState.value

        assertThat(state.trailer).isEqualTo(UiState.Error(AppError.Server))
        assertThat(state.detail).isEqualTo(UiState.Content(detail))
        assertThat(state.reviews).isEqualTo(UiState.Empty)
    }

    @Test
    fun `a movie without trailer shows empty instead of an error`() {
        coEvery { repository.getTrailer(1) } returns AppResult.Success(null)

        assertThat(createViewModel().uiState.value.trailer).isEqualTo(UiState.Empty)
    }

    @Test
    fun `retrying the trailer does not reload the detail`() {
        coEvery { repository.getTrailer(1) } returns AppResult.Failure(AppError.Timeout)
        val viewModel = createViewModel()

        coEvery { repository.getTrailer(1) } returns AppResult.Success(trailer)
        viewModel.loadTrailer()

        assertThat(viewModel.uiState.value.trailer).isEqualTo(UiState.Content(trailer))
        coVerify(exactly = 1) { repository.getMovieDetail(1) }
    }

    private fun createViewModel() = DetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf("movieId" to 1)),
        getMovieDetail = GetMovieDetailUseCase(repository),
        getTrailer = GetTrailerUseCase(repository),
        getReviewPreview = GetReviewPreviewUseCase(repository),
    )
}
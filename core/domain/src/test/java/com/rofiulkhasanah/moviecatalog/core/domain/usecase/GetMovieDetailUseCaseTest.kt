package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetMovieDetailUseCaseTest {
    private val repository = mockk<MovieRepository>()
    private val useCase = GetMovieDetailUseCase(repository)

    @Test
    fun `returns detail when repository succeeds`() = runTest {
        val detail = MovieDetail(
            id = 27205,
            title = "Inception",
            tagline = null,
            overview = null,
            posterUrl = null,
            backdropUrl = null,
            releaseDate = "2010-07-15",
            runtimeMinutes = 148,
            rating = 8.4,
            voteCount = 100,
            genres = listOf(Genre(id = 28, name = "Action")),
        )
        coEvery { repository.getMovieDetail(27205) } returns AppResult.Success(detail)

        val result = useCase(27205)

        assertThat(result).isEqualTo(AppResult.Success(detail))
    }

    @Test
    fun `keeps the error when repository fails`() = runTest {
        coEvery { repository.getMovieDetail(27205) } returns AppResult.Failure(AppError.NotFound)

        val result = useCase(27205)

        assertThat(result).isEqualTo(AppResult.Failure(AppError.NotFound))
    }
}
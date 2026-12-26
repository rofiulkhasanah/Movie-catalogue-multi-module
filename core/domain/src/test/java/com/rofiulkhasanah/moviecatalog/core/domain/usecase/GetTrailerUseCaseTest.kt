package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetTrailerUseCaseTest {
    private val repository = mockk<MovieRepository>()
    private val useCase = GetTrailerUseCase(repository)

    @Test
    fun `missing trailer is a success with null data`() = runTest {
        coEvery { repository.getTrailer(1) } returns AppResult.Success(null)

        val result = useCase(1)

        assertThat(result).isEqualTo(AppResult.Success(null))
    }

    @Test
    fun `failed request stays a failure`() = runTest {
        coEvery { repository.getTrailer(1) } returns AppResult.Failure(AppError.NoConnection)

        val result = useCase(1)

        assertThat(result).isEqualTo(AppResult.Failure(AppError.NoConnection))
    }
}
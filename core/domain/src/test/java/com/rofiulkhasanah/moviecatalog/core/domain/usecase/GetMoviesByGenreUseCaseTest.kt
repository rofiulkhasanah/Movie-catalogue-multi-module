package com.rofiulkhasanah.moviecatalog.core.domain.usecase

import androidx.paging.PagingData
import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class GetMoviesByGenreUseCaseTest {
    private val repository = mockk<MovieRepository>()
    private val useCase = GetMoviesByGenreUseCase(repository)

    @Test
    fun `returns the paging flow of the requested genre`() {
        val actionMovies = flowOf(PagingData.empty<Movie>())
        val comedyMovies = flowOf(PagingData.empty<Movie>())
        every { repository.discoverMovies(28) } returns actionMovies
        every { repository.discoverMovies(35) } returns comedyMovies

        assertThat(useCase(28)).isSameInstanceAs(actionMovies)
        assertThat(useCase(35)).isSameInstanceAs(comedyMovies)
    }
}
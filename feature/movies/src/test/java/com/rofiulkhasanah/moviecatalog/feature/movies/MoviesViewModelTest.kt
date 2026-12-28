package com.rofiulkhasanah.moviecatalog.feature.movies

import androidx.lifecycle.SavedStateHandle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import com.rofiulkhasanah.moviecatalog.core.domain.usecase.GetMoviesByGenreUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoviesViewModelTest {
    private val repository = mockk<MovieRepository>()
    private val movie = Movie(id = 1, title = "Heat", posterUrl = null, releaseDate = null, rating = 7.9)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads movies of the genre from the arguments`() = runTest {
        // cachedIn never completes, so the finished load states have to be given explicitly.
        val done = LoadState.NotLoading(endOfPaginationReached = true)
        every { repository.discoverMovies(28) } returns
                flowOf(PagingData.from(listOf(movie), sourceLoadStates = LoadStates(done, done, done)))

        val viewModel = createViewModel(mapOf("genreId" to 28, "genreName" to "Action"))

        assertThat(viewModel.genreName).isEqualTo("Action")
        assertThat(viewModel.movies.asSnapshot()).isEqualTo(listOf(movie))
    }

    @Test
    fun `fails fast when the genre id is missing`() {
        assertThrows(IllegalStateException::class.java) { createViewModel(emptyMap()) }
    }

    private fun createViewModel(arguments: Map<String, Any?>) =
        MoviesViewModel(SavedStateHandle(arguments), GetMoviesByGenreUseCase(repository))
}
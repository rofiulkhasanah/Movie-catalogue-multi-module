package com.rofiulkhasanah.moviecatalog.core.data.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.data.remote.TmdbApi
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.MovieDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.PageDto
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppException
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class MoviePagingSourceTest {
    private val api = mockk<TmdbApi>()
    private val source = MoviePagingSource(api, genreId = 28)

    @Test
    fun `removes a movie that already appeared on an earlier page`() = runTest {
        coEvery { api.discoverMovies(28, 1) } returns page(ids = listOf(1, 2), totalPages = 2)
        coEvery { api.discoverMovies(28, 2) } returns page(ids = listOf(2, 3), totalPages = 2)

        val first = load(page = null) as LoadResult.Page
        val second = load(page = 2) as LoadResult.Page

        assertThat(first.data.map { it.id }).isEqualTo(listOf(1, 2))
        assertThat(second.data.map { it.id }).isEqualTo(listOf(3))
    }

    @Test
    fun `next key is null on the last page`() = runTest {
        coEvery { api.discoverMovies(28, 1) } returns page(ids = listOf(1), totalPages = 2)
        coEvery { api.discoverMovies(28, 2) } returns page(ids = listOf(2), totalPages = 2)

        val first = load(page = 1) as LoadResult.Page
        val last = load(page = 2) as LoadResult.Page

        assertThat(first.nextKey).isEqualTo(2)
        assertThat(last.nextKey).isNull()
    }

    @Test
    fun `wraps a failure in AppException`() = runTest {
        coEvery { api.discoverMovies(28, 1) } throws IOException()

        val error = load(page = 1) as LoadResult.Error

        assertThat((error.throwable as AppException).error).isEqualTo(AppError.NoConnection)
    }

    private suspend fun load(page: Int?): LoadResult<Int, Movie> =
        source.load(LoadParams.Refresh(key = page, loadSize = 20, placeholdersEnabled = false))

    private fun page(ids: List<Int>, totalPages: Int) = PageDto(
        results = ids.map { MovieDto(id = it, title = "Movie $it") },
        totalPages = totalPages,
    )
}
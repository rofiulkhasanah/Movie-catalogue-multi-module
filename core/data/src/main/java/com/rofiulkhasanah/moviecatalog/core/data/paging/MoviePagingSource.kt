package com.rofiulkhasanah.moviecatalog.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rofiulkhasanah.moviecatalog.core.data.mapper.toDomainOrNull
import com.rofiulkhasanah.moviecatalog.core.data.remote.TmdbApi
import com.rofiulkhasanah.moviecatalog.core.data.remote.handleApiCall
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppException
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult

internal class MoviePagingSource(
    private val api: TmdbApi,
    private val genreId: Int
): PagingSource<Int, Movie>() {
    private val seenIds = mutableSetOf<Int>()

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE
        return when (val result = handleApiCall { api.discoverMovies(genreId, page) }) {
            is AppResult.Failure -> LoadResult.Error(AppException(result.error))
            is AppResult.Success -> LoadResult.Page(
                data = result.data.results.orEmpty()
                    .mapNotNull { it.toDomainOrNull() }
                    .filter { seenIds.add(it.id) },
                prevKey = null,
                nextKey = result.data.nextPageAfter(page),
            )
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = null

}
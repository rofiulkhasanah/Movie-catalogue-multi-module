package com.rofiulkhasanah.moviecatalog.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rofiulkhasanah.moviecatalog.core.data.mapper.toDomainOrNull
import com.rofiulkhasanah.moviecatalog.core.data.remote.TmdbApi
import com.rofiulkhasanah.moviecatalog.core.data.remote.handleApiCall
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppException
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult

internal class ReviewPagingSource(
    private val api: TmdbApi,
    private val movieId: Int
): PagingSource<Int, Review>() {
    private val seenIds = mutableSetOf<String>()

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Review> {
        val page = params.key ?: FIRST_PAGE
        return when (val result = handleApiCall { api.getReviews(movieId, page) }) {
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

    override fun getRefreshKey(state: PagingState<Int, Review>): Int? = null

}
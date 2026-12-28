package com.rofiulkhasanah.moviecatalog.core.data.paging

import androidx.paging.PagingConfig
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.PageDto

internal const val FIRST_PAGE = 1
private const val PAGE_SIZE = 20
private const val MAX_PAGE = 500

internal val tmdbPagingConfig = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)

internal fun PageDto<*>.nextPageAfter(page: Int): Int? {
    val lastPage = minOf(totalPages ?: page, MAX_PAGE)
    return if (page < lastPage) page + 1 else null
}
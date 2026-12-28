package com.rofiulkhasanah.moviecatalog.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PageDto<T>(
    val results: List<T>? = null,
    @SerialName("total_pages") val totalPages: Int? = null,
)
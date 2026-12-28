package com.rofiulkhasanah.moviecatalog.core.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GenreListDto(
    val genres: List<GenreDto>? = null,
)

@Serializable
internal data class GenreDto(
    val id: Int? = null,
    val name: String? = null,
)
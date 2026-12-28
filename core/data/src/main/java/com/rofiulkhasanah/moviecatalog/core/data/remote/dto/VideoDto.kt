package com.rofiulkhasanah.moviecatalog.core.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class VideoListDto(
    val results: List<VideoDto>? = null,
)

@Serializable
internal data class VideoDto(
    val key: String? = null,
    val name: String? = null,
    val site: String? = null,
    val type: String? = null,
    val official: Boolean? = null,
)
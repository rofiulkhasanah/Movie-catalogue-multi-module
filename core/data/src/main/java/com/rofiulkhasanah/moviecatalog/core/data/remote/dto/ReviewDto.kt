package com.rofiulkhasanah.moviecatalog.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ReviewDto(
    val id: String? = null,
    val author: String? = null,
    @SerialName("author_details") val authorDetails: AuthorDetailsDto? = null,
    val content: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
internal data class AuthorDetailsDto(
    @SerialName("avatar_path") val avatarPath: String? = null,
    val rating: Double? = null,
)
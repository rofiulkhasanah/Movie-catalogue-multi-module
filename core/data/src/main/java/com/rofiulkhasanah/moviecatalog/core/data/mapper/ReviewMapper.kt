package com.rofiulkhasanah.moviecatalog.core.data.mapper

import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.ReviewDto
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review

internal fun ReviewDto.toDomainOrNull(): Review? {
    val id = id ?: return null
    val content = content.nullIfBlank() ?: return null
    return Review(
        id = id,
        author = author.orEmpty(),
        avatarUrl = avatarUrl(authorDetails?.avatarPath),
        rating = authorDetails?.rating,
        content = content,
        createdAt = createdAt.nullIfBlank(),
    )
}

private fun avatarUrl(path: String?): String? =
    if (path != null && path.startsWith("/http")) path.drop(1) else imageUrl(path, SIZE_AVATAR)
package com.rofiulkhasanah.moviecatalog.core.data.mapper

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"

internal const val SIZE_POSTER = "w342"
internal const val SIZE_BACKDROP = "w780"
internal const val SIZE_AVATAR = "w185"

internal fun imageUrl(path: String?, size: String): String? =
    path.nullIfBlank()?.let { "$IMAGE_BASE_URL$size$it" }

internal fun String?.nullIfBlank(): String? = this?.takeIf { it.isNotBlank() }
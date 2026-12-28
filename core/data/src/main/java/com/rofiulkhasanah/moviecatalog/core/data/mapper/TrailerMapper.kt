package com.rofiulkhasanah.moviecatalog.core.data.mapper

import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.VideoDto
import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer

private const val SITE_YOUTUBE = "YouTube"
private const val TYPE_TRAILER = "Trailer"
private const val TYPE_TEASER = "Teaser"

internal fun List<VideoDto>.toTrailerOrNull(): Trailer? {
    val videos = filter { it.site == SITE_YOUTUBE && !it.key.isNullOrBlank() }
    val best = videos.firstOrNull { it.type == TYPE_TRAILER && it.official == true }
        ?: videos.firstOrNull { it.type == TYPE_TRAILER }
        ?: videos.firstOrNull { it.type == TYPE_TEASER }
        ?: return null
    return Trailer(youtubeKey = best.key.orEmpty(), name = best.name.orEmpty())
}
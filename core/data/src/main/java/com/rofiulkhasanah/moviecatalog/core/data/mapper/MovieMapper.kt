package com.rofiulkhasanah.moviecatalog.core.data.mapper

import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.GenreDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.MovieDetailDto
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.MovieDto
import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail

internal fun GenreDto.toDomainOrNull(): Genre? {
    val id = id ?: return null
    val name = name.nullIfBlank() ?: return null
    return Genre(id = id, name = name)
}

internal fun MovieDto.toDomainOrNull(): Movie? {
    val id = id ?: return null
    val title = title.nullIfBlank() ?: return null
    return Movie(
        id = id,
        title = title,
        posterUrl = imageUrl(posterPath, SIZE_POSTER),
        releaseDate = releaseDate.nullIfBlank(),
        rating = voteAverage ?: 0.0,
    )
}

internal fun MovieDetailDto.toDomain(movieId: Int): MovieDetail = MovieDetail(
    id = movieId,
    title = title.orEmpty(),
    tagline = tagline.nullIfBlank(),
    overview = overview.nullIfBlank(),
    posterUrl = imageUrl(posterPath, SIZE_POSTER),
    backdropUrl = imageUrl(backdropPath, SIZE_BACKDROP),
    releaseDate = releaseDate.nullIfBlank(),
    runtimeMinutes = runtime?.takeIf { it > 0 },
    rating = voteAverage ?: 0.0,
    voteCount = voteCount ?: 0,
    genres = genres.orEmpty().mapNotNull { it.toDomainOrNull() },
)
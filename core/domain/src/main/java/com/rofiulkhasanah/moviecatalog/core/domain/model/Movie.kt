package com.rofiulkhasanah.moviecatalog.core.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val rating: Double,
)
package com.rofiulkhasanah.moviecatalog.core.ui.navigation

interface Navigator {
    fun openMovies(genreId: Int, genreName: String)
    fun openMovieDetail(movieId: Int)
    fun openReviews(movieId: Int)
    fun back()
}
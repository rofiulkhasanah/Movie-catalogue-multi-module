package com.rofiulkhasanah.moviecatalog.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.createGraph
import androidx.navigation.fragment.fragment
import com.rofiulkhasanah.moviecatalog.feature.detail.DetailFragment
import com.rofiulkhasanah.moviecatalog.feature.detail.ReviewsFragment
import com.rofiulkhasanah.moviecatalog.feature.genre.GenreFragment
import com.rofiulkhasanah.moviecatalog.feature.movies.MoviesFragment

fun NavController.createMovieCatalogGraph(): NavGraph = createGraph(startDestination = GenresRoute) {
    fragment<GenreFragment, GenresRoute>()
    fragment<MoviesFragment, MoviesRoute>()
    fragment<DetailFragment, MovieDetailRoute>()
    fragment<ReviewsFragment, ReviewsRoute>()
}
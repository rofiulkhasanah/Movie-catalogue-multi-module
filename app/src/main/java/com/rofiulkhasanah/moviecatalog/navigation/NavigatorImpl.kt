package com.rofiulkhasanah.moviecatalog.navigation

import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.rofiulkhasanah.moviecatalog.R
import com.rofiulkhasanah.moviecatalog.core.ui.navigation.Navigator
import javax.inject.Inject

class NavigatorImpl @Inject constructor(
    private val activity: FragmentActivity,
) : Navigator {
    private val navController: NavController
        get() {
            val host = activity.supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
            return host.navController
        }

    override fun openMovies(genreId: Int, genreName: String) = navigateTo(MoviesRoute(genreId, genreName))

    override fun openMovieDetail(movieId: Int) = navigateTo(MovieDetailRoute(movieId))

    override fun openReviews(movieId: Int) = navigateTo(ReviewsRoute(movieId))

    override fun back() {
        navController.popBackStack()
    }

    private fun navigateTo(route: Any) {
        navController.navigate(route) { launchSingleTop = true }
    }
}
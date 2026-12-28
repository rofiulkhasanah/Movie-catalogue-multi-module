package com.rofiulkhasanah.moviecatalog.feature.genre

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.compose.content
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rofiulkhasanah.moviecatalog.core.ui.navigation.Navigator
import com.rofiulkhasanah.moviecatalog.core.ui.theme.MovieCatalogTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class GenreFragment : Fragment() {
    @Inject
    lateinit var navigator: Navigator

    private val viewModel: GenreViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = content {
        MovieCatalogTheme {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            GenreScreen(
                uiState = uiState,
                onRetry = viewModel::loadGenres,
                onRefresh = viewModel::refresh,
                onRefreshErrorShown = viewModel::onRefreshErrorShown,
                onGenreClick = { navigator.openMovies(genreId = it.id, genreName = it.name) },
            )
        }
    }
}
package com.rofiulkhasanah.moviecatalog.feature.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.compose.content
import androidx.paging.compose.collectAsLazyPagingItems
import com.rofiulkhasanah.moviecatalog.core.ui.navigation.Navigator
import com.rofiulkhasanah.moviecatalog.core.ui.theme.MovieCatalogTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ReviewsFragment : Fragment() {
    @Inject
    lateinit var navigator: Navigator

    private val viewModel: ReviewsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = content {
        MovieCatalogTheme {
            ReviewsScreen(
                reviews = viewModel.reviews.collectAsLazyPagingItems(),
                onBack = navigator::back,
            )
        }
    }
}
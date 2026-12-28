package com.rofiulkhasanah.moviecatalog.feature.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnPreDraw
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback
import com.rofiulkhasanah.moviecatalog.core.domain.model.MovieDetail
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.domain.model.Trailer
import com.rofiulkhasanah.moviecatalog.core.ui.navigation.Navigator
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import com.rofiulkhasanah.moviecatalog.core.ui.text.readableDate
import com.rofiulkhasanah.moviecatalog.feature.detail.databinding.FragmentDetailBinding
import com.rofiulkhasanah.moviecatalog.feature.detail.databinding.ItemReviewBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.rofiulkhasanah.moviecatalog.core.ui.R as CoreUiR

private const val YOUTUBE_WATCH_URL = "https://www.youtube.com/watch?v="
private const val KEY_SCROLL_Y = "scrollY"

@AndroidEntryPoint
class DetailFragment : Fragment() {
    @Inject
    lateinit var navigator: Navigator

    private val viewModel: DetailViewModel by viewModels()

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = checkNotNull(_binding)

    // Not zero while a saved position is still waiting for the content to be tall enough.
    private var pendingScrollY = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingScrollY = savedInstanceState?.getInt(KEY_SCROLL_Y) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { navigator.back() }
        binding.allReviews.setOnClickListener { navigator.openReviews(viewModel.movieId) }
        viewLifecycleOwner.lifecycle.addObserver(binding.youtubePlayer)

        ViewCompat.setOnApplyWindowInsetsListener(binding.scroll) { scroll, insets ->
            scroll.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderDetail(state.detail)
                    renderTrailer(state.trailer)
                    renderReviews(state.reviews)
                    restoreScroll(state)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SCROLL_Y, currentScrollY())
    }

    override fun onDestroyView() {
        pendingScrollY = currentScrollY()
        super.onDestroyView()
        _binding = null
    }

    private fun currentScrollY(): Int = pendingScrollY.takeIf { it > 0 } ?: _binding?.scroll?.scrollY ?: 0

    private fun restoreScroll(state: DetailUiState) {
        val target = pendingScrollY
        val loading = listOf(state.detail, state.trailer, state.reviews).any { it is UiState.Loading }
        if (target == 0 || loading) return

        pendingScrollY = 0
        val scroll = binding.scroll
        scroll.doOnPreDraw { scroll.scrollTo(0, target) }
    }

    private fun renderDetail(state: UiState<MovieDetail>) {
        binding.detailState.render(state, getString(R.string.detail_empty), viewModel::loadDetail)
        binding.detailContent.isVisible = state is UiState.Content
        val detail = (state as? UiState.Content)?.data ?: return

        binding.collapsingToolbar.title = detail.title
        binding.title.text = detail.title
        binding.tagline.text = detail.tagline
        binding.tagline.isVisible = detail.tagline != null
        binding.rating.rating = detail.rating.toFloat()
        binding.rating.isVisible = detail.voteCount > 0
        binding.meta.text = metaOf(detail)
        binding.overview.text = detail.overview ?: getString(R.string.detail_overview_empty)
        binding.backdrop.load(detail.backdropUrl ?: detail.posterUrl) {
            placeholder(R.drawable.ic_backdrop_placeholder)
            error(R.drawable.ic_backdrop_placeholder)
        }
    }

    private fun metaOf(detail: MovieDetail): String {
        val release = listOfNotNull(
            readableDate(detail.releaseDate),
            detail.runtimeMinutes?.let { getString(R.string.detail_runtime, it) },
        ).joinToString()
        val genres = detail.genres.joinToString { it.name }
        val votes = if (detail.voteCount > 0) {
            getString(R.string.detail_votes, detail.voteCount)
        } else {
            getString(R.string.detail_votes_empty)
        }
        return listOf(genres, release, votes).filter { it.isNotEmpty() }.joinToString("\n")
    }

    private fun renderTrailer(state: UiState<Trailer>) {
        binding.trailerState.render(state, getString(R.string.detail_trailer_empty), viewModel::loadTrailer)
        val trailer = (state as? UiState.Content)?.data ?: return

        val player = binding.youtubePlayer
        if (player.tag == trailer.youtubeKey) return
        player.tag = trailer.youtubeKey
        player.isVisible = true

        val embedError = binding.embedError
        binding.openYoutube.setOnClickListener { openYouTube(trailer.youtubeKey) }
        player.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                player.isVisible = false
                embedError.isVisible = true
            }
        })
        player.getYouTubePlayerWhenReady(object : YouTubePlayerCallback {
            override fun onYouTubePlayer(youTubePlayer: YouTubePlayer) {
                youTubePlayer.cueVideo(trailer.youtubeKey, 0f)
            }
        })
    }

    private fun renderReviews(state: UiState<List<Review>>) {
        binding.reviewsState.render(state, getString(R.string.detail_reviews_empty), viewModel::loadReviews)
        binding.allReviews.isVisible = state is UiState.Content
        binding.reviewList.removeAllViews()
        val reviews = (state as? UiState.Content)?.data.orEmpty()
        reviews.forEach { review ->
            val item = ItemReviewBinding.inflate(layoutInflater, binding.reviewList, true)
            item.author.text = review.author
            item.content.text = review.content
        }
    }

    private fun openYouTube(key: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, "$YOUTUBE_WATCH_URL$key".toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.detail_youtube_unavailable, Toast.LENGTH_SHORT).show()
        }
    }
}
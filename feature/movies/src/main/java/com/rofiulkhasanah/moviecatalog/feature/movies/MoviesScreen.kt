package com.rofiulkhasanah.moviecatalog.feature.movies

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.rofiulkhasanah.moviecatalog.core.domain.model.Movie
import com.rofiulkhasanah.moviecatalog.core.ui.component.PagingFooter
import com.rofiulkhasanah.moviecatalog.core.ui.component.RestorePagedScroll
import com.rofiulkhasanah.moviecatalog.core.ui.component.StateContent
import com.rofiulkhasanah.moviecatalog.core.ui.state.toUiState
import com.rofiulkhasanah.moviecatalog.core.ui.R as CoreUiR

private const val POSTER_RATIO = 2f / 3f
private const val YEAR_LENGTH = 4

@Composable
fun MoviesScreen(
    genreName: String,
    movies: LazyPagingItems<Movie>,
    onMovieClick: (Movie) -> Unit,
    onBack: () -> Unit,
) {
    // Kept outside the loading state so the saved position survives until the grid is back.
    val gridState = rememberLazyGridState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = genreName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        StateContent(
            state = movies.toUiState(),
            emptyMessage = stringResource(R.string.movies_empty),
            onRetry = movies::retry,
            modifier = Modifier.padding(padding),
        ) { items ->
            RestorePagedScroll(items = items, savedIndex = { gridState.firstVisibleItemIndex }) {
                MovieGrid(movies = items, state = gridState, onMovieClick = onMovieClick)
            }
        }
    }
}

@Composable
private fun MovieGrid(
    movies: LazyPagingItems<Movie>,
    state: LazyGridState,
    onMovieClick: (Movie) -> Unit,
) {
    LazyVerticalGrid(
        state = state,
        columns = GridCells.Adaptive(minSize = 100.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(count = movies.itemCount, key = movies.itemKey { it.id }) { index ->
            movies[index]?.let { movie -> MovieItem(movie = movie, onClick = { onMovieClick(movie) }) }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PagingFooter(appendState = movies.loadState.append, onRetry = movies::retry)
        }
    }
}

@Composable
private fun MovieItem(movie: Movie, onClick: () -> Unit) {
    val placeholder = painterResource(CoreUiR.drawable.ic_poster_placeholder)

    Column(modifier = Modifier.clickable(onClick = onClick)) {
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(POSTER_RATIO).clip(RoundedCornerShape(4.dp)),
            placeholder = placeholder,
            error = placeholder,
            contentScale = ContentScale.Crop,
        )
        Text(
            text = movie.title,
            modifier = Modifier.padding(top = 6.dp),
            overflow = TextOverflow.Ellipsis,
            minLines = 2,
            maxLines = 2,
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = movie.releaseDate?.take(YEAR_LENGTH).orEmpty(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = if (movie.rating > 0) {
                    stringResource(R.string.movies_rating, movie.rating)
                } else {
                    stringResource(R.string.movies_rating_empty)
                },
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
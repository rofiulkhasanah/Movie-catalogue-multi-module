package com.rofiulkhasanah.moviecatalog.feature.genre

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rofiulkhasanah.moviecatalog.core.domain.model.Genre
import com.rofiulkhasanah.moviecatalog.core.ui.component.StateContent
import com.rofiulkhasanah.moviecatalog.core.ui.state.messageRes

@Composable
fun GenreScreen(
    uiState: GenreUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorShown: () -> Unit,
    onGenreClick: (Genre) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshMessage = uiState.refreshError?.let { stringResource(it.messageRes()) }

    LaunchedEffect(refreshMessage) {
        if (refreshMessage != null) {
            snackbarHostState.showSnackbar(refreshMessage)
            onRefreshErrorShown()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.genre_title)) }) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            StateContent(
                state = uiState.genres,
                emptyMessage = stringResource(R.string.genre_empty),
                onRetry = onRetry
            ) { genres ->
                GenreGrid(genres = genres, onGenreClick = onGenreClick)
            }
        }
    }

}

@Composable
private fun GenreGrid(genres: List<Genre>, onGenreClick: (Genre) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = genres, key = { it.id }) { genre ->
            Card(onClick = { onGenreClick(genre) }) {
                Text(
                    text = genre.name,
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { TmdbCredits() }
    }
}

@Composable
private fun TmdbCredits() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(modifier = Modifier.padding(bottom = 6.dp))
        Image(
            painter = painterResource(R.drawable.ic_tmdb_logo),
            contentDescription = stringResource(R.string.tmdb_logo_description),
        )
        Text(
            text = stringResource(R.string.tmdb_notice),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
    }
}

package com.rofiulkhasanah.moviecatalog.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.rofiulkhasanah.moviecatalog.core.domain.model.Review
import com.rofiulkhasanah.moviecatalog.core.ui.component.ExpandableText
import com.rofiulkhasanah.moviecatalog.core.ui.component.PagingFooter
import com.rofiulkhasanah.moviecatalog.core.ui.component.RestorePagedScroll
import com.rofiulkhasanah.moviecatalog.core.ui.component.StateContent
import com.rofiulkhasanah.moviecatalog.core.ui.state.toUiState
import com.rofiulkhasanah.moviecatalog.core.ui.text.readableDate
import com.rofiulkhasanah.moviecatalog.core.ui.R as CoreUiR

@Composable
fun ReviewsScreen(reviews: LazyPagingItems<Review>, onBack: () -> Unit) {
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.detail_reviews_title)) },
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
            state = reviews.toUiState(),
            emptyMessage = stringResource(R.string.detail_reviews_empty),
            onRetry = reviews::retry,
            modifier = Modifier.padding(padding),
        ) { items ->
            RestorePagedScroll(items = items, savedIndex = { listState.firstVisibleItemIndex }) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    items(count = items.itemCount, key = items.itemKey { it.id }) { index ->
                        items[index]?.let { ReviewItem(review = it) }
                        HorizontalDivider()
                    }
                    item { PagingFooter(appendState = items.loadState.append, onRetry = items::retry) }
                }
            }
        }
    }
}

@Composable
private fun ReviewItem(review: Review) {
    val placeholder = painterResource(CoreUiR.drawable.ic_poster_placeholder)
    val date = remember(review.createdAt) { readableDate(review.createdAt) }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = review.avatarUrl,
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape),
                placeholder = placeholder,
                error = placeholder,
                contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = review.author, style = MaterialTheme.typography.titleSmall)
                if (date != null) {
                    Text(
                        text = date,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            review.rating?.let {
                Text(
                    text = stringResource(R.string.reviews_rating, it),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        ExpandableText(text = review.content)
    }
}
package com.rofiulkhasanah.moviecatalog.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems

private const val RESTORE_MARGIN = 20

/**
 * Holds the list back until paging has loaded past the saved position. After process death only
 * the first page is there, and a list measured that early would drop the saved position.
 */
@Composable
fun <T : Any> RestorePagedScroll(
    items: LazyPagingItems<T>,
    savedIndex: () -> Int,
    content: @Composable () -> Unit,
) {
    val requiredCount = remember {
        val index = Snapshot.withoutReadObservation { savedIndex() }
        if (index == 0) 0 else index + RESTORE_MARGIN
    }
    var ready by remember { mutableStateOf(false) }
    val append = items.loadState.append

    if (ready || items.itemCount >= requiredCount || append is LoadState.Error || append.endOfPaginationReached) {
        SideEffect { ready = true }
        content()
    } else {
        // Reading the last item is what makes Paging fetch the next page.
        LaunchedEffect(items.itemCount) { if (items.itemCount > 0) items[items.itemCount - 1] }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

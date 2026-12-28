package com.rofiulkhasanah.moviecatalog.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import com.rofiulkhasanah.moviecatalog.core.ui.R
import com.rofiulkhasanah.moviecatalog.core.ui.state.messageRes
import com.rofiulkhasanah.moviecatalog.core.ui.state.toAppError

@Composable
fun PagingFooter(appendState: LoadState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (appendState) {
            is LoadState.Loading -> CircularProgressIndicator()
            is LoadState.Error -> {
                Text(
                    text = stringResource(appendState.toAppError().messageRes()),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = onRetry) { Text(text = stringResource(R.string.action_retry)) }
            }
            is LoadState.NotLoading -> Unit
        }
    }
}
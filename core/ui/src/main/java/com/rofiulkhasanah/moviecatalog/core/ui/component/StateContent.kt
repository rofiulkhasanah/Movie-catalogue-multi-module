package com.rofiulkhasanah.moviecatalog.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rofiulkhasanah.moviecatalog.core.ui.R
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import com.rofiulkhasanah.moviecatalog.core.ui.state.messageRes

@Composable
fun <T> StateContent(
    state: UiState<T>,
    emptyMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state) {
            UiState.Loading -> CircularProgressIndicator()
            UiState.Empty -> Message(text = emptyMessage, onRetry = null)
            is UiState.Error -> Message(text = stringResource(state.error.messageRes()), onRetry = onRetry)
            is UiState.Content -> content(state.data)
        }
    }
}

@Composable
private fun Message(text: String, onRetry: (() -> Unit)?) {
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = text, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
        if (onRetry != null) {
            Button(onClick = onRetry) { Text(text = stringResource(R.string.action_retry)) }
        }
    }
}
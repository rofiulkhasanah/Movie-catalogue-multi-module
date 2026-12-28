package com.rofiulkhasanah.moviecatalog.core.ui.view

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.rofiulkhasanah.moviecatalog.core.ui.databinding.ViewStateBinding
import com.rofiulkhasanah.moviecatalog.core.ui.state.UiState
import com.rofiulkhasanah.moviecatalog.core.ui.state.messageRes

class StateView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val binding = ViewStateBinding.inflate(LayoutInflater.from(context), this)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
    }

    fun render(state: UiState<*>, emptyMessage: String, onRetry: () -> Unit) {
        isVisible = state !is UiState.Content
        binding.progress.isVisible = state is UiState.Loading
        binding.message.isVisible = state is UiState.Empty || state is UiState.Error
        binding.message.text = when (state) {
            is UiState.Error -> resources.getString(state.error.messageRes())
            else -> emptyMessage
        }
        binding.retry.isVisible = state is UiState.Error
        binding.retry.setOnClickListener { onRetry() }
    }
}
package com.rofiulkhasanah.moviecatalog.core.ui.state

import androidx.annotation.StringRes
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.ui.R

@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.NoConnection -> R.string.error_no_connection
    AppError.Timeout -> R.string.error_timeout
    AppError.Unauthorized -> R.string.error_unauthorized
    AppError.NotFound -> R.string.error_not_found
    AppError.TooManyRequests -> R.string.error_too_many_requests
    AppError.Server -> R.string.error_server
    AppError.Unknown -> R.string.error_unknown
}
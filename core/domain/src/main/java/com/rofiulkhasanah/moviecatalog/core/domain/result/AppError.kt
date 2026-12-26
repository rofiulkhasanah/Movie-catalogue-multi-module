package com.rofiulkhasanah.moviecatalog.core.domain.result

sealed interface AppError {
    data object NoConnection : AppError
    data object Timeout : AppError
    data object Unauthorized : AppError
    data object NotFound : AppError
    data object TooManyRequests : AppError
    data object Server : AppError
    data object Unknown : AppError
}
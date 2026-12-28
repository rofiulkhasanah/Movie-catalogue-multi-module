package com.rofiulkhasanah.moviecatalog.core.data.remote

import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException

@Suppress("TooGenericExceptionCaught")
internal suspend fun <T> handleApiCall(block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(e.toAppError())
    }

internal fun Throwable.toAppError(): AppError = when (this) {
    is HttpException -> httpCodeToAppError(code())
    is InterruptedIOException -> AppError.Timeout
    is IOException -> AppError.NoConnection
    else -> AppError.Unknown
}

private fun httpCodeToAppError(code: Int): AppError = when (code) {
    401 -> AppError.Unauthorized
    404 -> AppError.NotFound
    429 -> AppError.TooManyRequests
    in 500..599 -> AppError.Server
    else -> AppError.Unknown
}
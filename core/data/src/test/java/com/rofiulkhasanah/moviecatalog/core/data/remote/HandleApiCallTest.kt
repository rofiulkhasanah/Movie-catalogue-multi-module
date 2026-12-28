package com.rofiulkhasanah.moviecatalog.core.data.remote

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppError
import com.rofiulkhasanah.moviecatalog.core.domain.result.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class HandleApiCallTest {
    @Test
    fun `returns success when the call succeeds`() = runTest {
        assertThat(handleApiCall { "ok" }).isEqualTo(AppResult.Success("ok"))
    }

    @Test
    fun `maps http codes to app errors`() {
        assertThat(httpError(401).toAppError()).isEqualTo(AppError.Unauthorized)
        assertThat(httpError(404).toAppError()).isEqualTo(AppError.NotFound)
        assertThat(httpError(429).toAppError()).isEqualTo(AppError.TooManyRequests)
        assertThat(httpError(503).toAppError()).isEqualTo(AppError.Server)
        assertThat(httpError(418).toAppError()).isEqualTo(AppError.Unknown)
    }

    @Test
    fun `timeout is not reported as no connection`() {
        assertThat(SocketTimeoutException().toAppError()).isEqualTo(AppError.Timeout)
        assertThat(IOException().toAppError()).isEqualTo(AppError.NoConnection)
    }

    @Test
    fun `cancellation is rethrown`() = runTest {
        try {
            handleApiCall<Unit> { throw CancellationException("screen closed") }
            fail("Expected CancellationException")
        } catch (e: CancellationException) {
            assertThat(e.message).isEqualTo("screen closed")
        }
    }

    private fun httpError(code: Int) = HttpException(Response.error<Unit>(code, "".toResponseBody()))
}
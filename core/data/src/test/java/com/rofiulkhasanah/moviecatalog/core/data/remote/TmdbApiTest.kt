package com.rofiulkhasanah.moviecatalog.core.data.remote

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.MovieDto
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test

class TmdbApiTest {
    private val server = MockWebServer()
    private lateinit var api: TmdbApi

    @Before
    fun setUp() {
        server.start()
        api = createTmdbApi(
            baseUrl = server.url("/3/").toString(),
            client = OkHttpClient.Builder().addInterceptor(AuthInterceptor("test-token")).build(),
            json = Json { ignoreUnknownKeys = true },
        )
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `parses a page with missing and unknown fields`() = runTest {
        server.enqueue(
            MockResponse(
                body = """
                    {
                      "page": 1,
                      "results": [{ "id": 27205, "title": "Inception", "poster_path": null, "popularity": 9.1 }],
                      "total_pages": 7
                    }
                """.trimIndent(),
            ),
        )

        val page = api.discoverMovies(genreId = 28, page = 1)

        assertThat(page.totalPages).isEqualTo(7)
        assertThat(page.results).isEqualTo(listOf(MovieDto(id = 27205, title = "Inception")))
    }

    @Test
    fun `sends the token and the expected query`() = runTest {
        server.enqueue(MockResponse(body = "{}"))

        api.discoverMovies(genreId = 28, page = 3)

        val request = server.takeRequest()
        assertThat(request.headers["Authorization"]).isEqualTo("Bearer test-token")
        assertThat(request.url.encodedPath).isEqualTo("/3/discover/movie")
        assertThat(request.url.queryParameter("with_genres")).isEqualTo("28")
        assertThat(request.url.queryParameter("page")).isEqualTo("3")
        assertThat(request.url.queryParameter("include_adult")).isEqualTo("false")
    }
}
package com.rofiulkhasanah.moviecatalog.core.data.mapper

import com.google.common.truth.Truth.assertThat
import com.rofiulkhasanah.moviecatalog.core.data.remote.dto.VideoDto
import org.junit.Test

class TrailerMapperTest {
    private val teaser = VideoDto(key = "teaser", site = "YouTube", type = "Teaser", official = true)
    private val fanTrailer = VideoDto(key = "fan", site = "YouTube", type = "Trailer", official = false)
    private val officialTrailer = VideoDto(key = "official", site = "YouTube", type = "Trailer", official = true)

    @Test
    fun `official trailer wins over other videos`() {
        val videos = listOf(teaser, fanTrailer, officialTrailer)

        assertThat(videos.toTrailerOrNull()?.youtubeKey).isEqualTo("official")
    }

    @Test
    fun `falls back to other trailer and then teaser`() {
        assertThat(listOf(teaser, fanTrailer).toTrailerOrNull()?.youtubeKey).isEqualTo("fan")
        assertThat(listOf(teaser).toTrailerOrNull()?.youtubeKey).isEqualTo("teaser")
    }

    @Test
    fun `returns null when there is no usable YouTube video`() {
        val vimeo = officialTrailer.copy(site = "Vimeo")
        val clip = officialTrailer.copy(type = "Clip")

        assertThat(listOf(vimeo, clip).toTrailerOrNull()).isNull()
    }
}
package com.rofiulkhasanah.moviecatalog.core.ui.text

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DateTextTest {
    @Test
    fun `formats a release date`() {
        assertThat(readableDate("2024-08-16")).isEqualTo("16 Agustus 2024")
    }

    @Test
    fun `formats the date part of a review timestamp`() {
        assertThat(readableDate("2018-06-09T17:51:53.359Z")).isEqualTo("9 Juni 2018")
    }

    @Test
    fun `returns null when there is no usable date`() {
        assertThat(readableDate(null)).isNull()
        assertThat(readableDate("")).isNull()
        assertThat(readableDate("soon")).isNull()
    }
}
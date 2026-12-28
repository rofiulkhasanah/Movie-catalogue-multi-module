package com.rofiulkhasanah.moviecatalog.core.ui.text

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

private val INDONESIAN = Locale.forLanguageTag("id-ID")

fun readableDate(isoDate: String?): String? {
    if (isoDate.isNullOrBlank()) return null
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(isoDate)
            ?.let { SimpleDateFormat("d MMMM yyyy", INDONESIAN).format(it) }
    } catch (_: ParseException) {
        null
    }
}
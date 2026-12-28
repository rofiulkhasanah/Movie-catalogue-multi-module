package com.rofiulkhasanah.moviecatalog.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.rofiulkhasanah.moviecatalog.core.ui.R

@Composable
fun MovieCatalogTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val surfaceContainer = colorResource(R.color.surface_container)
    val colors = base.copy(
        primary = colorResource(R.color.primary),
        onPrimary = colorResource(R.color.on_primary),
        background = colorResource(R.color.background),
        onBackground = colorResource(R.color.on_background),
        surface = colorResource(R.color.surface),
        onSurface = colorResource(R.color.on_surface),
        surfaceVariant = colorResource(R.color.surface_variant),
        onSurfaceVariant = colorResource(R.color.on_surface_variant),
        outlineVariant = colorResource(R.color.surface_variant),
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainer,
        surfaceContainerHighest = surfaceContainer,
        error = colorResource(R.color.error),
        onError = colorResource(R.color.on_error),
    )
    MaterialTheme(colorScheme = colors, content = content)
}
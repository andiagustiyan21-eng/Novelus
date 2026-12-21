package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserEditorSettings
import com.example.data.local.WallpaperOption
import java.io.File

@Composable
fun WallpaperBackground(
    settings: UserEditorSettings,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val contentColor = MaterialTheme.colorScheme.onBackground
    val isDark = bgColor.luminance() < 0.5f
    val effectiveOverlayAlpha = if (isDark) {
        when (settings.wallpaperOption) {
            WallpaperOption.PARCHMENT, WallpaperOption.BOTANICAL ->
                settings.wallpaperOverlayAlpha.coerceAtLeast(0.85f)
            WallpaperOption.CUSTOM ->
                settings.wallpaperOverlayAlpha.coerceAtLeast(0.78f)
            WallpaperOption.TWILIGHT ->
                settings.wallpaperOverlayAlpha.coerceAtLeast(0.55f)
            WallpaperOption.NONE -> 0f
        }
    } else {
        settings.wallpaperOverlayAlpha
    }

    Box(modifier = modifier.fillMaxSize().background(bgColor)) {
        when (settings.wallpaperOption) {
            WallpaperOption.NONE -> Unit
            WallpaperOption.PARCHMENT -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_parchment_1797575153990),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.TWILIGHT -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_twilight_1797575155558),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.BOTANICAL -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_botanical_1797575155329),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.CUSTOM -> {
                val file = File(settings.customWallpaperPath)
                if (settings.customWallpaperPath.isNotBlank() && file.exists()) {
                    AsyncImage(
                        model = file,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (settings.wallpaperOption != WallpaperOption.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor.copy(alpha = effectiveOverlayAlpha))
            )
        }

        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

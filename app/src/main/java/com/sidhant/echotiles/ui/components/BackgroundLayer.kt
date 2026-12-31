package com.sidhant.echotiles.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.sidhant.echotiles.ui.theme.LocalEchoTheme

@Composable
fun rememberBackgroundImageBitmap(path: String?): ImageBitmap? {
    return remember(path) {
        if (path.isNullOrBlank()) {
            null
        } else {
            try {
                BitmapFactory.decodeFile(path)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }
}

@Composable
fun EchoBackgroundLayer(
    backgroundImagePath: String?,
    modifier: Modifier = Modifier,
    scrimAlphaOverride: Float? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = LocalEchoTheme.current
    val bitmap = rememberBackgroundImageBitmap(backgroundImagePath)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val scrimAlpha = scrimAlphaOverride ?: if (theme.isDark) 0.50f else 0.58f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(theme.background.copy(alpha = scrimAlpha))
            )
        }
        content()
    }
}

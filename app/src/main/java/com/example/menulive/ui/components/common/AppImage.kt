package com.example.menulive.ui.components.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage

@Composable
fun AppImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val resolvedUrl = imageUrl?.trim().orEmpty()
    val isRemote = resolvedUrl.startsWith("http://") ||
        resolvedUrl.startsWith("https://") ||
        resolvedUrl.startsWith("gs://")
    val imageResId = if (!isRemote && resolvedUrl.isNotBlank()) {
        context.resources.getIdentifier(resolvedUrl, "drawable", context.packageName)
    } else {
        0
    }

    when {
        isRemote -> {
            AsyncImage(
                model = resolvedUrl,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        imageResId != 0 -> {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        fallback != null -> {
            fallback()
        }
        else -> {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                // Default empty fallback when no image is available.
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.Product
import com.example.domain.StoreCategory
import com.example.domain.StoreConstants
import java.io.File

private fun resolveImageModel(raw: String?): Any? {
    if (raw.isNullOrBlank()) return null
    return when {
        raw.startsWith("images/") -> "file:///android_asset/$raw"
        raw.startsWith("http://") || raw.startsWith("https://") -> raw
        raw.startsWith("content://") || raw.startsWith("file://") -> raw
        raw.startsWith("/") -> File(raw)
        else -> raw
    }
}

@Composable
fun ProductThumb(
    product: Product,
    modifier: Modifier = Modifier,
    emojiSize: TextUnit = 42.sp,
    contentScale: ContentScale = ContentScale.Crop,
    dimmed: Boolean = false
) {
    ProductThumbRaw(
        image = product.image ?: product.remoteImage,
        emoji = product.emoji,
        categorySlug = product.categorySlug,
        contentDescription = product.name,
        modifier = modifier,
        emojiSize = emojiSize,
        contentScale = contentScale,
        dimmed = dimmed
    )
}

@Composable
fun ProductThumbRaw(
    image: String?,
    emoji: String,
    categorySlug: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    emojiSize: TextUnit = 38.sp,
    contentScale: ContentScale = ContentScale.Crop,
    dimmed: Boolean = false
) {
    val cat = StoreConstants.catBySlug(categorySlug)
    val model = remember(image) { resolveImageModel(image) }
    var failed by remember(image) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(cat.tintStart, cat.tintEnd))
        ),
        contentAlignment = Alignment.Center
    ) {
        if (model != null && !failed) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(model)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                onError = { failed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
            if (dimmed) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.42f))
                )
            }
        } else {
            Text(
                text = emoji.ifBlank { cat.emoji },
                fontSize = emojiSize
            )
        }
    }
}

@Composable
fun CategoryImage(
    category: StoreCategory,
    modifier: Modifier = Modifier,
    emojiSize: TextUnit = 22.sp,
    padding: Dp = 0.dp
) {
    val model = remember(category.image) { resolveImageModel(category.image) }
    var failed by remember(category.image) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .background(Brush.linearGradient(listOf(category.tintStart, category.tintEnd)))
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        if (model != null && !failed) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(model)
                    .crossfade(true)
                    .build(),
                contentDescription = category.name,
                contentScale = ContentScale.Crop,
                onError = { failed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = category.emoji,
                fontSize = emojiSize
            )
        }
    }
}

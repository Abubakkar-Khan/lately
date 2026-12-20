package com.lately.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.lately.app.data.photo.PhotoStore
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion

/**
 * A private photo, decoded off the main thread and cached. It fades in over a flat
 * placeholder, so scrolling a grid never stalls.
 */
@Composable
fun PhotoImage(
    store: PhotoStore,
    file: String?,
    maxPx: Int,
    shape: Shape,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    val palette = Lately.palette
    val bitmap by produceState<ImageBitmap?>(null, file, maxPx) {
        value = if (file == null) null else store.load(file, maxPx)
    }
    val alpha by animateFloatAsState(if (bitmap != null) 1f else 0f, Motion.enter(Motion.Standard), label = "photoFade")
    Box(modifier.clip(shape).background(palette.surfaceHigh), contentAlignment = Alignment.Center) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize().alpha(alpha)
            )
        }
        if (file == null) GlyphIcon("memories", palette.inkSoft, size = 32.dp)
    }
}

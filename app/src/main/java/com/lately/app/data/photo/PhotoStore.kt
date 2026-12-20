package com.lately.app.data.photo

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.max

/**
 * Photos for memories. Picked images are copied into the app's private storage, scaled down,
 * so nothing depends on the gallery and nothing leaves the phone.
 */
class PhotoStore(private val dir: File) {

    private val cache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    }

    /** Copies [uri] into private storage. Returns the stored file name, or null if it can't be read. */
    suspend fun import(resolver: ContentResolver, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            dir.mkdirs()
            val bitmap = decodeUri(resolver, uri) ?: return@runCatching null
            val name = "${UUID.randomUUID()}.jpg"
            File(dir, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            bitmap.recycle()
            name
        }.getOrNull()
    }

    /** A decoded image at roughly [maxPx] on its longest side, cached. */
    suspend fun load(name: String, maxPx: Int): ImageBitmap? {
        val key = "$name@$maxPx"
        cache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            val file = File(dir, name)
            if (!file.exists()) return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxPx) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.path, opts)?.asImageBitmap()?.also { cache.put(key, it) }
        }
    }

    fun delete(name: String?) {
        if (name == null) return
        File(dir, name).delete()
        cache.evictAll()
    }

    fun deleteAll() {
        dir.listFiles()?.forEach { it.delete() }
        cache.evictAll()
    }

    private fun decodeUri(resolver: ContentResolver, uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder also applies the photo's rotation.
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = max(info.size.width, info.size.height)
                if (longest > MAX_PX) {
                    val k = MAX_PX.toFloat() / longest
                    decoder.setTargetSize((info.size.width * k).toInt(), (info.size.height * k).toInt())
                }
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_PX) sample *= 2
        return resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    }

    companion object {
        private const val MAX_PX = 1600
    }
}

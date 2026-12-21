package com.iregados.deckarr.core.util

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SampleSizePx = 24
private const val HueBuckets = 12
private const val BucketDegrees = 360f / HueBuckets

private val dominantColorCache = LruCache<String, Color>(48)

internal fun cachedDominantColor(imageUrl: String): Color? =
    dominantColorCache.get(imageUrl)?.takeIf { it != Color.Unspecified }

suspend fun extractDominantColor(
    context: PlatformContext,
    imageUrl: String,
): Color? {
    dominantColorCache.get(imageUrl)?.let { cached ->
        return cached.takeIf { it != Color.Unspecified }
    }

    return withContext(Dispatchers.Default) {
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .size(SampleSizePx, SampleSizePx)
            .allowHardware(false)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .build()

        val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult
            ?: return@withContext null
        if (result.image.width <= 0 || result.image.height <= 0) return@withContext null

        val extracted = result.image.toBitmap(SampleSizePx, SampleSizePx).dominantColor()
        dominantColorCache.put(imageUrl, extracted ?: Color.Unspecified)
        extracted
    }
}

private class HueBucket {
    var weight = 0f
    var r = 0f
    var g = 0f
    var b = 0f
}

private fun Bitmap.dominantColor(): Color? {
    val pixels = IntArray(width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)

    val hsv = FloatArray(3)
    val buckets = Array(HueBuckets) { HueBucket() }

    for (pixel in pixels) {
        if (AndroidColor.alpha(pixel) < 128) continue
        AndroidColor.colorToHSV(pixel, hsv)
        val saturation = hsv[1]
        val value = hsv[2]
        if (saturation < 0.16f || value < 0.14f) continue

        val weight = saturation * (1f - abs(value - 0.58f))
        val bucket = buckets[(hsv[0] / BucketDegrees).toInt().coerceIn(0, HueBuckets - 1)]
        bucket.weight += weight
        bucket.r += AndroidColor.red(pixel) * weight
        bucket.g += AndroidColor.green(pixel) * weight
        bucket.b += AndroidColor.blue(pixel) * weight
    }

    val best = buckets.maxBy { it.weight }
    if (best.weight <= 0f) return null

    AndroidColor.RGBToHSV(
        (best.r / best.weight).toInt().coerceIn(0, 255),
        (best.g / best.weight).toInt().coerceIn(0, 255),
        (best.b / best.weight).toInt().coerceIn(0, 255),
        hsv,
    )
    hsv[1] = hsv[1].coerceIn(0.30f, 0.78f)
    hsv[2] = hsv[2].coerceIn(0.45f, 0.85f)
    return Color(AndroidColor.HSVToColor(hsv))
}

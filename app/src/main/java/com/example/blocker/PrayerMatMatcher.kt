package com.example.blocker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.sqrt

data class MatMatchResult(
    val isMatch: Boolean,
    val confidencePercent: Int,
    val message: String
)

object PrayerMatMatcher {

    private const val REF_FILENAME = "reference_prayer_mat.jpg"
    private const val HUE_BINS = 18
    private const val SAT_BINS = 3
    private const val GRID_SIZE = 4
    private const val MATCH_THRESHOLD = 0.68f

    suspend fun saveReferenceFromUri(context: Context, uri: Uri): Result<Pair<String, String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: error("Unable to open selected image")
                val original = inputStream.use { BitmapFactory.decodeStream(it) }
                    ?: error("Could not decode image")
                val scaled = scaleBitmapMax(original, 512)
                val destFile = File(context.filesDir, REF_FILENAME)
                FileOutputStream(destFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                val sig = computeSignature(scaled)
                destFile.absolutePath to serializeSignature(sig)
            }
        }

    fun compareBitmapToSignature(captured: Bitmap, referenceSignature: String): MatMatchResult {
        val refSig = deserializeSignature(referenceSignature)
            ?: return MatMatchResult(false, 0, "No valid reference prayer mat uploaded.")
        val capSig = computeSignature(captured)

        val histDim = HUE_BINS * SAT_BINS + 8
        val histSim = cosineSimilarity(
            refSig.sliceArray(0 until histDim),
            capSig.sliceArray(0 until histDim)
        )
        val gridSim = cosineSimilarity(
            refSig.sliceArray(histDim until refSig.size),
            capSig.sliceArray(histDim until capSig.size)
        )
        val combined = (0.62f * histSim + 0.38f * gridSim).coerceIn(0f, 1f)
        val pct = (combined * 100).toInt()
        val matched = combined >= MATCH_THRESHOLD
        val msg = if (matched) {
            "Prayer mat verified ($pct% match). May Allah accept your Salah."
        } else {
            "Mat did not match ($pct% similarity). Center your prayer mat in good light and try again."
        }
        return MatMatchResult(matched, pct, msg)
    }

    private fun computeSignature(bitmap: Bitmap): FloatArray {
        val thumb = Bitmap.createScaledBitmap(bitmap, 48, 48, true)
        val histDim = HUE_BINS * SAT_BINS + 8
        val gridDim = GRID_SIZE * GRID_SIZE * 3
        val result = FloatArray(histDim + gridDim)
        val hsv = FloatArray(3)
        val totalPixels = (48 * 48).toFloat()

        for (y in 0 until 48) {
            for (x in 0 until 48) {
                val pixel = thumb.getPixel(x, y)
                Color.colorToHSV(pixel, hsv)
                val hueIdx = ((hsv[0] / 360f) * HUE_BINS).toInt().coerceIn(0, HUE_BINS - 1)
                val satIdx = (hsv[1] * SAT_BINS).toInt().coerceIn(0, SAT_BINS - 1)
                result[hueIdx * SAT_BINS + satIdx] += 1f / totalPixels

                val valIdx = (hsv[2] * 8f).toInt().coerceIn(0, 7)
                result[HUE_BINS * SAT_BINS + valIdx] += 1f / totalPixels

                val gx = (x * GRID_SIZE) / 48
                val gy = (y * GRID_SIZE) / 48
                val cellOffset = histDim + (gy * GRID_SIZE + gx) * 3
                val cellPixels = (48f / GRID_SIZE) * (48f / GRID_SIZE)
                result[cellOffset] += (Color.red(pixel) / 255f) / cellPixels
                result[cellOffset + 1] += (Color.green(pixel) / 255f) / cellPixels
                result[cellOffset + 2] += (Color.blue(pixel) / 255f) / cellPixels
            }
        }
        return result
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dot = 0f
        var magA = 0f
        var magB = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            magA += a[i] * a[i]
            magB += b[i] * b[i]
        }
        val denom = sqrt(magA) * sqrt(magB)
        return if (denom <= 1e-6f) 0f else (dot / denom).coerceIn(0f, 1f)
    }

    private fun serializeSignature(sig: FloatArray): String =
        sig.joinToString(",") { "%.5f".format(it) }

    private fun deserializeSignature(raw: String): FloatArray? {
        val parts = raw.split(",")
        val expected = HUE_BINS * SAT_BINS + 8 + GRID_SIZE * GRID_SIZE * 3
        if (parts.size != expected) return null
        return FloatArray(expected) { idx -> parts[idx].toFloatOrNull() ?: 0f }
    }

    private fun scaleBitmapMax(bitmap: Bitmap, maxDim: Int): Bitmap {
        val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
        if (ratio >= 1f) return bitmap
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }
}

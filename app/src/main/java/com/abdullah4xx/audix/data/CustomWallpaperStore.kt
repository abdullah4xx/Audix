package com.abdullah4xx.audix.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

/**
 * Safely persists a user-picked wallpaper image inside app-private storage.
 * Uses only the URI granted temporarily by the zero-permission Android Photo Picker
 * (or OpenDocument fallback), spooling the stream once to a temp cache file so
 * one-shot content providers, HEIC/HEIF/AVIF/WebP, 10-bit HDR, and EXIF rotation
 * all decode reliably across API 24+.
 */
object CustomWallpaperStore {
    private const val TAG = "CustomWallpaperStore"
    private const val FILE_PREFIX = "custom_wallpaper_"
    private const val MAX_EDGE_PX = 1920
    private const val JPEG_QUALITY = 88

    fun resolveModel(path: String): File? =
        if (path.isBlank()) null
        else File(path).takeIf { it.exists() && it.length() > 0L }

    /**
     * Computes a readability veil alpha calibrated for both Light and Dark themes:
     * - Light mode protects dark text over dark sky regions (64%..90% pearl veil).
     * - Dark mode tames bright highlights while keeping starry detail vivid (28%..86% obsidian veil).
     */
    fun effectiveVeilAlpha(
        dim: Float,
        darkProgress: Float,
    ): Float {
        val clampedDim = dim.coerceIn(0f, 0.78f)
        val norm = clampedDim / 0.78f
        val lightAlpha = 0.64f + norm * 0.26f
        val darkAlpha = 0.28f + norm * 0.58f
        val d = darkProgress.coerceIn(0f, 1f)
        return lightAlpha + (darkAlpha - lightAlpha) * d
    }

    suspend fun saveFromUri(
        context: Context,
        uri: Uri,
        previousPath: String = "",
    ): String? =
        withContext(Dispatchers.IO) {
            val tmpDir = File(context.cacheDir, "wallpaper_tmp").apply { mkdirs() }
            val tempFile = File(tmpDir, "pick_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.tmp")
            var decoded: Bitmap? = null
            var normalized: Bitmap? = null
            var scaled: Bitmap? = null
            var flattened: Bitmap? = null
            try {
                val spooled = spoolUriToFile(context.contentResolver, uri, tempFile)
                decoded =
                    if (spooled && tempFile.length() > 0L) {
                        decodeFromFile(tempFile)
                    } else {
                        null
                    }
                if (decoded == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    decoded = decodeDirectWithImageDecoder(context.contentResolver, uri)
                }
                val baseBitmap = decoded ?: run {
                    Log.w(TAG, "Failed to decode wallpaper from URI (spooled=$spooled, bytes=${tempFile.length()}, scheme=${uri.scheme})")
                    return@withContext null
                }

                normalized = ensureCompressibleBitmap(baseBitmap)
                scaled = scaleDownIfNeeded(normalized, MAX_EDGE_PX)
                flattened = flattenAlphaIfNeeded(scaled)

                val outDir = File(context.filesDir, "wallpapers").apply { mkdirs() }
                val uniqueName = "$FILE_PREFIX${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
                val outFile = File(outDir, uniqueName)
                val tmpOutFile = File(outDir, "$uniqueName.part")

                val compressed =
                    try {
                        FileOutputStream(tmpOutFile).use { fos ->
                            val ok = flattened.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
                            fos.flush()
                            ok
                        }
                    } catch (t: Throwable) {
                        Log.e(TAG, "Failed to write wallpaper JPEG", t)
                        runCatching { tmpOutFile.delete() }
                        return@withContext null
                    }

                if (!compressed || !tmpOutFile.exists() || tmpOutFile.length() <= 0L) {
                    runCatching { tmpOutFile.delete() }
                    Log.w(TAG, "Wallpaper JPEG compression produced empty output")
                    return@withContext null
                }

                val committed =
                    tmpOutFile.renameTo(outFile) ||
                        runCatching {
                            tmpOutFile.copyTo(outFile, overwrite = true)
                            tmpOutFile.delete()
                            true
                        }.getOrDefault(false)

                if (!committed || !outFile.exists() || outFile.length() <= 0L) {
                    runCatching { tmpOutFile.delete() }
                    runCatching { outFile.delete() }
                    Log.w(TAG, "Failed to commit wallpaper file")
                    return@withContext null
                }

                // Remove older wallpaper copies once the new image is safely written
                cleanupOldWallpapers(outDir, keepName = outFile.name)
                if (previousPath.isNotBlank() && previousPath != outFile.absolutePath) {
                    runCatching { File(previousPath).delete() }
                }
                outFile.absolutePath
            } catch (t: Throwable) {
                Log.e(TAG, "Unexpected error while saving wallpaper from URI", t)
                null
            } finally {
                if (flattened !== scaled) flattened?.recycle()
                if (scaled !== normalized) scaled?.recycle()
                if (normalized !== decoded) normalized?.recycle()
                decoded?.recycle()
                runCatching { tempFile.delete() }
            }
        }

    suspend fun clear(
        context: Context,
        previousPath: String = "",
    ) {
        withContext(Dispatchers.IO) {
            if (previousPath.isNotBlank()) {
                runCatching { File(previousPath).delete() }
            }
            val outDir = File(context.filesDir, "wallpapers")
            if (outDir.exists()) {
                cleanupOldWallpapers(outDir, keepName = null)
            }
        }
    }

    internal fun spoolUriToFile(
        resolver: ContentResolver,
        uri: Uri,
        dest: File,
    ): Boolean {
        if (uri.scheme == ContentResolver.SCHEME_FILE) {
            val filePath = uri.path ?: return false
            val src = File(filePath)
            if (src.exists() && src.canRead() && src.length() > 0L) {
                return runCatching {
                    src.inputStream().use { input -> copyToDest(input, dest) }
                }.getOrDefault(false)
            }
        }

        // Strategy 1: standard ContentResolver.openInputStream (single read)
        val fromStream =
            runCatching {
                resolver.openInputStream(uri)?.use { input -> copyToDest(input, dest) } ?: false
            }.onFailure {
                Log.w(TAG, "openInputStream failed for scheme=${uri.scheme}", it)
            }.getOrDefault(false)
        if (fromStream) return true

        // Strategy 2: ParcelFileDescriptor fallback
        val fromPfd =
            runCatching {
                resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    FileInputStream(pfd.fileDescriptor).use { input -> copyToDest(input, dest) }
                } ?: false
            }.onFailure {
                Log.w(TAG, "openFileDescriptor failed for scheme=${uri.scheme}", it)
            }.getOrDefault(false)
        if (fromPfd) return true

        // Strategy 3: typed AssetFileDescriptor for virtual/cloud document providers
        return runCatching {
            resolver.openTypedAssetFileDescriptor(uri, "image/*", null)?.use { afd ->
                afd.createInputStream().use { input -> copyToDest(input, dest) }
            } ?: false
        }.onFailure {
            Log.w(TAG, "openTypedAssetFileDescriptor failed for scheme=${uri.scheme}", it)
        }.getOrDefault(false)
    }

    private fun copyToDest(input: InputStream, dest: File): Boolean {
        var total = 0L
        FileOutputStream(dest).use { output ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                output.write(buf, 0, read)
                total += read
            }
            output.flush()
        }
        return total > 0L
    }

    internal fun decodeFromFile(file: File, maxEdge: Int = MAX_EDGE_PX): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val fromDecoder =
                runCatching {
                    val source = ImageDecoder.createSource(file)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        configureImageDecoder(decoder, info.size.width, info.size.height, maxEdge)
                    }
                }.onFailure {
                    Log.w(TAG, "ImageDecoder.decodeBitmap(file) failed, falling back to BitmapFactory", it)
                }.getOrNull()
            if (fromDecoder != null) return fromDecoder
        }
        return decodeFileWithBitmapFactory(file, maxEdge)
    }

    private fun decodeDirectWithImageDecoder(
        resolver: ContentResolver,
        uri: Uri,
        maxEdge: Int = MAX_EDGE_PX,
    ): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return runCatching {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                configureImageDecoder(decoder, info.size.width, info.size.height, maxEdge)
            }
        }.onFailure {
            Log.w(TAG, "Direct ImageDecoder(resolver, uri) failed", it)
        }.getOrNull()
    }

    private fun configureImageDecoder(
        decoder: ImageDecoder,
        srcW: Int,
        srcH: Int,
        maxEdge: Int,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            val longest = maxOf(srcW, srcH)
            if (longest > maxEdge && srcW > 0 && srcH > 0) {
                val ratio = maxEdge.toFloat() / longest.toFloat()
                val targetW = (srcW * ratio).toInt().coerceAtLeast(1)
                val targetH = (srcH * ratio).toInt().coerceAtLeast(1)
                decoder.setTargetSize(targetW, targetH)
            }
        }
    }

    private fun decodeFileWithBitmapFactory(file: File, maxEdge: Int): Bitmap? =
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return@runCatching null

            var sampleSize = 1
            while ((srcW / sampleSize) > maxEdge * 2 || (srcH / sampleSize) > maxEdge * 2) {
                sampleSize *= 2
            }

            val decodeOpts =
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
            val raw = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return@runCatching null
            applyExifOrientation(raw, file)
        }.onFailure {
            Log.w(TAG, "BitmapFactory.decodeFile failed", it)
        }.getOrNull()

    private fun applyExifOrientation(bitmap: Bitmap, file: File): Bitmap {
        val orientation =
            runCatching {
                ExifInterface(file.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return runCatching {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        }.getOrDefault(bitmap)
    }

    private fun ensureCompressibleBitmap(bitmap: Bitmap): Bitmap {
        val needsCopy =
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                (bitmap.config == Bitmap.Config.HARDWARE || bitmap.config == Bitmap.Config.RGBA_F16)) ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    bitmap.config == Bitmap.Config.RGBA_1010102)
        if (!needsCopy) return bitmap
        return bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: bitmap
    }

    private fun flattenAlphaIfNeeded(bitmap: Bitmap): Bitmap {
        if (!bitmap.hasAlpha()) return bitmap
        return runCatching {
            val flat = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(flat)
            canvas.drawColor(Color.rgb(14, 16, 21))
            canvas.drawBitmap(bitmap, 0f, 0f, null)
            flat
        }.getOrDefault(bitmap)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxEdge) return bitmap
        val ratio = maxEdge.toFloat() / longest.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun cleanupOldWallpapers(dir: File, keepName: String?) {
        dir.listFiles()?.forEach { file ->
            if (file.name.startsWith(FILE_PREFIX) && file.name != keepName) {
                runCatching { file.delete() }
            }
        }
    }
}

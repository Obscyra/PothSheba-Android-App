package com.example.pothsheba.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.util.UUID

object ImageUtils {

    private const val MAX_DIMENSION_PX = 960
    private const val JPEG_QUALITY = 72
    private const val MAX_PAYLOAD_BYTES = 380_000
    private const val STALE_CACHE_AGE_MS = 24 * 60 * 60 * 1000L

    fun createCameraImageUri(context: Context): Uri {
        val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
        pruneOldCameraFiles(cameraDir)
        val suffix = UUID.randomUUID().toString().take(6)
        val file = File(cameraDir, "pothsheba_${System.currentTimeMillis()}_$suffix.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun pruneOldCameraFiles(cameraDir: File) {
        runCatching {
            val cutoff = System.currentTimeMillis() - STALE_CACHE_AGE_MS
            cameraDir.listFiles()?.forEach { file ->
                if (file.isFile && file.lastModified() < cutoff) {
                    file.delete()
                }
            }
        }
    }

    /**
     * Reads, EXIF-orients, downscales (max width 1024px), and JPEG-compresses
     * an image URI on Dispatchers.IO, returning a Base64 data URI ready for POST /api/reports.
     */
    suspend fun compressUriToBase64DataUri(
        context: Context,
        uri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeAndNormalizeBitmap(context, uri)
            try {
                compressBitmapToBase64DataUri(bitmap)
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        }
    }

    private fun decodeAndNormalizeBitmap(context: Context, uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val decoded = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val rawWidth = info.size.width
                    val rawHeight = info.size.height
                    val maxDim = maxOf(rawWidth, rawHeight)
                    if (maxDim > MAX_DIMENSION_PX && rawWidth > 0 && rawHeight > 0) {
                        val scale = MAX_DIMENSION_PX.toFloat() / maxDim.toFloat()
                        val targetWidth = (rawWidth * scale).toInt().coerceAtLeast(1)
                        val targetHeight = (rawHeight * scale).toInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetWidth, targetHeight)
                    }
                }
            }.getOrNull()
            if (decoded != null) {
                return decoded
            }
        }

        return decodeWithBitmapFactory(context, uri)
    }

    private fun decodeWithBitmapFactory(context: Context, uri: Uri): Bitmap {
        val bytes = readUriBytes(context, uri)
            ?: error("Unable to open selected image.")

        if (bytes.isEmpty()) {
            error("Captured image file is empty. Please retake the photo.")
        }

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOptions)

        val rawWidth = boundsOptions.outWidth
        val rawHeight = boundsOptions.outHeight
        if (rawWidth <= 0 || rawHeight <= 0) {
            error("Selected file is not a valid image.")
        }

        var sampleSize = 1
        val maxRawDim = maxOf(rawWidth, rawHeight)
        while (maxRawDim / (sampleSize * 2) >= MAX_DIMENSION_PX) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val sampledBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
            ?: error("Failed to decode image.")

        val orientation = runCatching {
            bytes.inputStream().use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val orientedBitmap = transformBitmapByExif(sampledBitmap, orientation)
        if (orientedBitmap !== sampledBitmap) {
            sampledBitmap.recycle()
        }

        val orientedMaxDim = maxOf(orientedBitmap.width, orientedBitmap.height)
        return if (orientedMaxDim > MAX_DIMENSION_PX) {
            val scale = MAX_DIMENSION_PX.toFloat() / orientedMaxDim.toFloat()
            val targetWidth = (orientedBitmap.width * scale).toInt().coerceAtLeast(1)
            val targetHeight = (orientedBitmap.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(orientedBitmap, targetWidth, targetHeight, true)
            if (scaled !== orientedBitmap) {
                orientedBitmap.recycle()
            }
            scaled
        } else {
            orientedBitmap
        }
    }

    private fun readUriBytes(context: Context, uri: Uri): ByteArray? {
        val resolver = context.contentResolver
        val fromStream = runCatching {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
        if (fromStream != null) return fromStream

        return runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { it.readBytes() }
            }
        }.getOrNull()
    }

    private fun compressBitmapToBase64DataUri(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        var workingBitmap = bitmap
        var quality = JPEG_QUALITY
        workingBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        while (baos.size() > MAX_PAYLOAD_BYTES && quality > 48) {
            baos.reset()
            quality -= 8
            workingBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        }
        if (baos.size() > MAX_PAYLOAD_BYTES && maxOf(workingBitmap.width, workingBitmap.height) > 640) {
            val scaledW = (workingBitmap.width * 0.75f).toInt().coerceAtLeast(1)
            val scaledH = (workingBitmap.height * 0.75f).toInt().coerceAtLeast(1)
            val downscaled = Bitmap.createScaledBitmap(workingBitmap, scaledW, scaledH, true)
            baos.reset()
            downscaled.compress(Bitmap.CompressFormat.JPEG, 64, baos)
            if (downscaled !== bitmap) {
                downscaled.recycle()
            }
        }
        val bytes = baos.toByteArray()
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return "data:image/jpeg;base64,$b64"
    }

    private fun transformBitmapByExif(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}

package com.example.admin.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import com.example.admin.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

object ImgBbUploader {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean {
        val key = BuildConfig.IMGBB_API_KEY.trim()
        return key.isNotBlank() &&
            key != "IMGBB_API_KEY_DEFAULT_VALUE" &&
            key != "MY_IMGBB_API_KEY"
    }

    /**
     * Reads raw bytes from a Photo Picker or document URI immediately on the caller thread
     * while the temporary URI grant is guaranteed valid across ColorOS/MIUI/Android 13-15+.
     */
    fun readUriBytesSafely(context: Context, uri: Uri): ByteArray? {
        val resolver = context.contentResolver
        runCatching {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }

        runCatching {
            resolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                afd.createInputStream().use { it.readBytes() }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }

        runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { it.readBytes() }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }

        if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            runCatching { File(uri.path!!).readBytes() }
                .getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }
        }
        return null
    }

    suspend fun uploadImage(
        context: Context,
        imageUri: Uri,
        preReadBytes: ByteArray? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.IMGBB_API_KEY.trim()
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("ImgBB API key not configured. Add IMGBB_API_KEY in Secrets.")
            )
        }

        val compressedBytes = runCatching {
            compressToJpeg(context.applicationContext, imageUri, preReadBytes)
        }.getOrElse { err ->
            return@withContext Result.failure(
                IllegalStateException("Could not read selected image: ${err.message}", err)
            )
        }

        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "image",
                "aru_admin_${System.currentTimeMillis()}.jpg",
                compressedBytes.toRequestBody("image/jpeg".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("https://api.imgbb.com/1/upload?key=$apiKey")
            .post(multipartBody)
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(rawBody).optJSONObject("error")?.optString("message")
                    }.getOrNull().orEmpty()
                    throw IllegalStateException(
                        errMsg.ifBlank { "ImgBB upload failed (${response.code})" }
                    )
                }

                val json = JSONObject(rawBody)
                if (!json.optBoolean("success", false)) {
                    throw IllegalStateException("ImgBB rejected upload")
                }

                val data = json.getJSONObject("data")
                val rawUrl = data.optString("display_url")
                    .ifBlank { data.optString("url") }
                    .trim()
                if (rawUrl.isBlank()) {
                    throw IllegalStateException("ImgBB returned empty image URL")
                }
                if (rawUrl.startsWith("http://")) {
                    "https://" + rawUrl.removePrefix("http://")
                } else {
                    rawUrl
                }
            }
        }
    }

    private fun compressToJpeg(
        context: Context,
        uri: Uri,
        preReadBytes: ByteArray?,
        maxDim: Int = 1280
    ): ByteArray {
        val rawBytes = preReadBytes?.takeIf { it.isNotEmpty() } ?: readUriBytesSafely(context, uri)
        val decoded: Bitmap = if (rawBytes != null && rawBytes.isNotEmpty()) {
            decodeFromBytes(rawBytes, maxDim)
                ?: decodeWithImageDecoder(context, uri)
                ?: throw IllegalStateException("Unsupported image format")
        } else {
            decodeWithImageDecoder(context, uri)
                ?: throw IllegalStateException("Unable to open image from gallery (try Choose File)")
        }

        val largest = max(decoded.width, decoded.height)
        val scaled = if (largest > maxDim && largest > 0) {
            val scale = maxDim.toFloat() / largest.toFloat()
            val targetW = max(1, (decoded.width * scale).roundToInt())
            val targetH = max(1, (decoded.height * scale).roundToInt())
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        return ByteArrayOutputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
            scaled.recycle()
            out.toByteArray()
        }
    }

    private fun decodeFromBytes(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private fun decodeWithImageDecoder(context: Context, uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return runCatching {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxSide = max(info.size.width, info.size.height)
                if (maxSide > 1280) {
                    val scale = 1280f / maxSide.toFloat()
                    decoder.setTargetSize(
                        max(1, (info.size.width * scale).roundToInt()),
                        max(1, (info.size.height * scale).roundToInt())
                    )
                }
            }
        }.getOrNull()
    }
}

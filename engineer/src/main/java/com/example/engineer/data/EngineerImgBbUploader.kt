package com.example.engineer.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.engineer.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.max
import kotlin.math.roundToInt

object EngineerImgBbUploader {
    fun isConfigured(): Boolean {
        val key = BuildConfig.IMGBB_API_KEY.trim()
        return key.isNotBlank() &&
            key != "IMGBB_API_KEY_DEFAULT_VALUE" &&
            key != "MY_IMGBB_API_KEY"
    }

    suspend fun uploadImage(context: Context, imageUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            val apiKey = BuildConfig.IMGBB_API_KEY.trim()
            if (!isConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException("ImgBB API key missing. Add IMGBB_API_KEY in AI Studio Secrets.")
                )
            }
            val jpegBytes = runCatching {
                compressToJpeg(context.applicationContext, imageUri)
            }.getOrElse { err ->
                return@withContext Result.failure(
                    IllegalStateException("Could not read photo: ${err.message}", err)
                )
            }
            runCatching {
                val base64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                val postData = "image=" + URLEncoder.encode(base64, "UTF-8")
                val conn = (URL("https://api.imgbb.com/1/upload?key=$apiKey")
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 25_000
                    readTimeout = 45_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                }
                DataOutputStream(conn.outputStream).use { out ->
                    out.writeBytes(postData)
                    out.flush()
                }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                conn.disconnect()
                if (code !in 200..299) {
                    val err = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull().orEmpty()
                    throw IllegalStateException(err.ifBlank { "Upload failed ($code)" })
                }
                val json = JSONObject(body)
                if (!json.optBoolean("success", false)) {
                    throw IllegalStateException("ImgBB rejected upload")
                }
                val data = json.getJSONObject("data")
                val rawUrl = data.optString("display_url").ifBlank { data.optString("url") }.trim()
                if (rawUrl.isBlank()) throw IllegalStateException("Empty URL returned")
                if (rawUrl.startsWith("http://")) "https://${rawUrl.removePrefix("http://")}" else rawUrl
            }
        }

    private fun compressToJpeg(context: Context, uri: Uri, maxDim: Int = 1200): ByteArray {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        val decoded: Bitmap = if (rawBytes != null && rawBytes.isNotEmpty()) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            BitmapFactory.decodeByteArray(
                rawBytes, 0, rawBytes.size, BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: decodeViaImageDecoder(context, uri)
                ?: throw IllegalStateException("Unsupported image format")
        } else {
            decodeViaImageDecoder(context, uri) ?: throw IllegalStateException("Cannot open photo")
        }
        val largest = max(decoded.width, decoded.height)
        val scaled = if (largest > maxDim && largest > 0) {
            val scale = maxDim.toFloat() / largest.toFloat()
            Bitmap.createScaledBitmap(
                decoded,
                max(1, (decoded.width * scale).roundToInt()),
                max(1, (decoded.height * scale).roundToInt()),
                true
            ).also { if (it != decoded) decoded.recycle() }
        } else decoded
        return ByteArrayOutputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 84, out)
            scaled.recycle()
            out.toByteArray()
        }
    }

    private fun decodeViaImageDecoder(context: Context, uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return runCatching {
            val src = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxSide = max(info.size.width, info.size.height)
                if (maxSide > 1200) {
                    val scale = 1200f / maxSide.toFloat()
                    decoder.setTargetSize(
                        max(1, (info.size.width * scale).roundToInt()),
                        max(1, (info.size.height * scale).roundToInt())
                    )
                }
            }
        }.getOrNull()
    }
}

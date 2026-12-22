package com.example.admin.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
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

    suspend fun uploadImage(context: Context, imageUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.IMGBB_API_KEY.trim()
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("ImgBB API key not configured. Add IMGBB_API_KEY in Secrets.")
            )
        }

        val compressedBytes = runCatching { compressUriToJpeg(context, imageUri) }
            .getOrElse { err ->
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

    private fun compressUriToJpeg(context: Context, uri: Uri, maxDim: Int = 1280): ByteArray {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: throw IllegalStateException("Unable to open image stream")

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: throw IllegalStateException("Unable to decode image")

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
            scaled.compress(Bitmap.CompressFormat.JPEG, 84, out)
            scaled.recycle()
            out.toByteArray()
        }
    }
}

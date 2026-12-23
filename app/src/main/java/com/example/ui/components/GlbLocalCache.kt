package com.example.ui.components

import android.content.Context
import android.webkit.WebResourceResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Persistent disk cache for remote 3D assets (.glb models & model-viewer.min.js).
 * Eliminates repeated multi-MB downloads on every screen switch or app relaunch so
 * ARU's 3D studio loads nearly instantaneously after the first fetch.
 */
object GlbLocalCache {
    const val MODEL_VIEWER_JS_URL =
        "https://ajax.googleapis.com/ajax/libs/model-viewer/3.5.0/model-viewer.min.js"

    private const val CACHE_DIR_NAME = "aru_3d_cache"
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 18_000
    private const val MIN_VALID_BYTES = 1_024L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val inFlight = ConcurrentHashMap.newKeySet<String>()

    private fun cacheFileFor(context: Context, url: String): File {
        val dir = File(context.cacheDir, CACHE_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(24)
        val ext = when {
            url.endsWith(".js", ignoreCase = true) -> ".js"
            url.contains(".glb", ignoreCase = true) -> ".glb"
            else -> ".bin"
        }
        return File(dir, "$digest$ext")
    }

    fun isCached(context: Context, url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val f = cacheFileFor(context, url)
        return f.exists() && f.length() >= MIN_VALID_BYTES
    }

    /**
     * Warm up the 3D engine script and default hero .glb in the background immediately on app launch.
     */
    fun prefetchDefaults(context: Context, vararg extraGlbUrls: String) {
        val appCtx = context.applicationContext
        prefetchAsync(appCtx, MODEL_VIEWER_JS_URL)
        prefetchAsync(appCtx, FIXORA_GAMING_LAPTOP_GLB_URL)
        extraGlbUrls.forEach { if (it.startsWith("https://")) prefetchAsync(appCtx, it) }
    }

    fun prefetchAsync(context: Context, url: String) {
        if (!url.startsWith("https://")) return
        val appCtx = context.applicationContext
        if (isCached(appCtx, url) || !inFlight.add(url)) return
        scope.launch {
            try {
                downloadToCache(appCtx, url)
            } finally {
                inFlight.remove(url)
            }
        }
    }

    private fun downloadToCache(context: Context, url: String): File? {
        val target = cacheFileFor(context, url)
        if (target.exists() && target.length() >= MIN_VALID_BYTES) return target
        val tmp = File(target.parentFile, "${target.name}.tmp")
        return runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "*/*")
            }
            conn.connect()
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            conn.inputStream.use { input ->
                tmp.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }
            conn.disconnect()
            if (tmp.length() >= MIN_VALID_BYTES) {
                tmp.renameTo(target)
                target
            } else {
                tmp.delete()
                null
            }
        }.getOrElse {
            tmp.delete()
            null
        }
    }

    /**
     * Serves cached JS or .glb bytes straight from local disk to WebView with CORS headers.
     * On first request (cache miss), fetches once, persists atomically to disk, and streams it back.
     */
    fun interceptWebResource(context: Context, url: String): WebResourceResponse? {
        val isModelViewer = url == MODEL_VIEWER_JS_URL
        val isGlb = url.startsWith("https://") && url.substringBefore("?").endsWith(".glb", ignoreCase = true)
        if (!isModelViewer && !isGlb) return null

        val mime = if (isModelViewer) "application/javascript" else "model/gltf-binary"
        val headers = mapOf(
            "Access-Control-Allow-Origin" to "*",
            "Access-Control-Allow-Methods" to "GET, OPTIONS",
            "Access-Control-Allow-Headers" to "*",
            "Cache-Control" to "public, max-age=31536000, immutable"
        )

        val cached = cacheFileFor(context, url).takeIf { it.exists() && it.length() >= MIN_VALID_BYTES }
            ?: downloadToCache(context, url)

        if (cached != null) {
            return runCatching {
                WebResourceResponse(
                    mime,
                    if (isModelViewer) "UTF-8" else null,
                    200,
                    "OK",
                    headers,
                    FileInputStream(cached)
                )
            }.getOrNull()
        }
        return null
    }

    fun optionsPreflightResponse(): WebResourceResponse = WebResourceResponse(
        "text/plain",
        "UTF-8",
        204,
        "No Content",
        mapOf(
            "Access-Control-Allow-Origin" to "*",
            "Access-Control-Allow-Methods" to "GET, OPTIONS",
            "Access-Control-Allow-Headers" to "*"
        ),
        ByteArrayInputStream(ByteArray(0))
    )
}

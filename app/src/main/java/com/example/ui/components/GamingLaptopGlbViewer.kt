package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import kotlinx.coroutines.delay

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R

const val FIXORA_GAMING_LAPTOP_GLB_URL =
    "https://res.cloudinary.com/qv3ejner/image/upload/v1797754893/gaming_laptop_3d_model.glb"

/**
 * Fast disk-cached 3D GLB model viewer backed by <model-viewer> inside a hardware-accelerated
 * transparent WebView with:
 * - Instant local disk cache (`GlbLocalCache`) for BOTH `model-viewer.min.js` and `.glb` models
 * - Custom or default vibrant studio backdrop image/color behind the 3D model
 * - Fast 4.5s timeout fallback to native InteractiveLaptop3D so users are never stuck waiting
 * - Live JS camera/rotation sync without tearing down the WebGL context
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun GamingLaptopGlbViewer(
    modifier: Modifier = Modifier,
    height: Dp = 224.dp,
    glbUrl: String = FIXORA_GAMING_LAPTOP_GLB_URL,
    posterImageUrl: String = "",
    backdropImageUrl: String = "",
    backdropColor: Color? = null,
    @DrawableRes backdropDrawableRes: Int? = R.drawable.bg_welcome_studio,
    autoRotate: Boolean = true,
    interactive: Boolean = true,
    cameraOrbit: String = "-26deg 72deg auto",
    rotationSpeed: String = "22deg",
    resetSignal: Int = 0,
    showHintBadge: Boolean = true,
    accentColor: Color = ElectricBlue,
    onLoaded: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activeGlbUrl = remember(glbUrl) {
        glbUrl.trim().ifBlank { FIXORA_GAMING_LAPTOP_GLB_URL }
    }
    var isModelLoaded by remember(activeGlbUrl) { mutableStateOf(false) }
    var hasGlbError by remember(activeGlbUrl) { mutableStateOf(false) }
    var didNotifyReady by remember(activeGlbUrl) { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun notifyReadyOnce() {
        if (!didNotifyReady) {
            didNotifyReady = true
            onLoaded?.invoke()
        }
    }

    // Kick off prefetch immediately and ensure screen unlocks swiftly even on slow 4G
    LaunchedEffect(activeGlbUrl) {
        isModelLoaded = false
        hasGlbError = false
        didNotifyReady = false
        GlbLocalCache.prefetchAsync(context, GlbLocalCache.MODEL_VIEWER_JS_URL)
        GlbLocalCache.prefetchAsync(context, activeGlbUrl)
    }

    // Fast fallback guard: unlock UI promptly if remote GLB stalls over slow mobile networks
    // (the GLB keeps downloading into disk cache so it loads instantaneously next time).
    LaunchedEffect(activeGlbUrl, isModelLoaded) {
        if (!isModelLoaded) {
            delay(4_500L)
            if (!isModelLoaded) {
                hasGlbError = true
                notifyReadyOnce()
            }
        }
    }

    val htmlContent = remember(activeGlbUrl, interactive, rotationSpeed) {
        val controlsAttr = if (interactive) "camera-controls" else ""
        val pointerStyle = if (interactive) "auto" else "none"
        """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no" />
          <script type="module" src="${GlbLocalCache.MODEL_VIEWER_JS_URL}"></script>
          <style>
            * { margin: 0; padding: 0; box-sizing: border-box; }
            html, body {
              width: 100%; height: 100%;
              background: transparent;
              overflow: hidden;
              -webkit-tap-highlight-color: transparent;
            }
            model-viewer {
              width: 100%;
              height: 100%;
              background: transparent;
              pointer-events: $pointerStyle;
              --poster-color: transparent;
              --progress-bar-height: 0px;
            }
          </style>
        </head>
        <body>
          <model-viewer
            id="mv"
            src="$activeGlbUrl"
            alt="Interactive 3D Laptop"
            $controlsAttr
            auto-rotate
            auto-rotate-delay="400"
            bounds="tight"
            camera-target="auto auto auto"
            min-camera-orbit="auto 20deg auto"
            max-camera-orbit="auto 110deg auto"
            min-field-of-view="20deg"
            max-field-of-view="44deg"
            field-of-view="30deg"
            loading="eager"
            reveal="auto"
            rotation-per-second="$rotationSpeed"
            camera-orbit="$cameraOrbit"
            shadow-intensity="1.0"
            shadow-softness="0.85"
            exposure="1.15"
            tone-mapping="commerce"
            environment-image="neutral"
            interaction-prompt="none"
            touch-action="pan-y">
          </model-viewer>
          <script>
            const mv = document.getElementById('mv');
            mv.addEventListener('load', () => {
              if (window.FixoraBridge && window.FixoraBridge.onModelReady) {
                window.FixoraBridge.onModelReady();
              }
            });
            mv.addEventListener('error', () => {
              if (window.FixoraBridge && window.FixoraBridge.onModelError) {
                window.FixoraBridge.onModelError();
              }
            });
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    // Live camera orbit, autoRotate & reset updates without reloading GLB
    LaunchedEffect(cameraOrbit, autoRotate, resetSignal, isModelLoaded, webViewRef) {
        if (isModelLoaded && !hasGlbError) {
            val safeOrbit = cameraOrbit.replace("'", "")
            val js = """
                (function() {
                  var mv = document.getElementById('mv');
                  if (!mv) return;
                  mv.cameraOrbit = '$safeOrbit';
                  mv.cameraTarget = 'auto auto auto';
                  mv.autoRotate = $autoRotate;
                  if ($resetSignal > 0) { mv.resetTurntableRotation(); }
                })();
            """.trimIndent()
            webViewRef?.evaluateJavascript(js, null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        // Studio backdrop (Admin custom image/color OR default vibrant ARU 3D studio stage)
        when {
            backdropImageUrl.isNotBlank() -> {
                AsyncImage(
                    model = backdropImageUrl,
                    contentDescription = "3D studio backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0x55090D24)
                                )
                            )
                        )
                )
            }
            backdropColor != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    backdropColor,
                                    Color(0xFF090D24)
                                )
                            )
                        )
                )
            }
            backdropDrawableRes != null -> {
                Image(
                    painter = painterResource(backdropDrawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.16f),
                                    Color(0x55120A38),
                                    Color(0x880B0726)
                                )
                            )
                        )
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.18f),
                                    PurpleAccent.copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        // Instant Native 3D or ImgBB photo while disk-cached GLB inflates
        AnimatedVisibility(
            visible = !isModelLoaded || hasGlbError,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(220))
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (posterImageUrl.isNotBlank()) {
                    AsyncImage(
                        model = posterImageUrl,
                        contentDescription = "Laptop 3D studio preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                } else {
                    InteractiveLaptop3D(
                        height = height,
                        accentColor = accentColor,
                        interactive = interactive,
                        resetTrigger = resetSignal
                    )
                }

                if (!hasGlbError && !isModelLoaded) {
                    Surface(
                        color = Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(11.dp),
                                strokeWidth = 1.8.dp,
                                color = accentColor
                            )
                            Text(
                                text = "Preparing 3D Studio...",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = accentColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Hardware-accelerated disk-cached GLB WebView (mounts immediately with zero artificial delay)
        if (!hasGlbError) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val appCtx = ctx.applicationContext
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                            mediaPlaybackRequiresUserGesture = false
                            allowFileAccess = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        }
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val req = request ?: return null
                                val urlStr = req.url?.toString().orEmpty()
                                if (req.method.equals("OPTIONS", ignoreCase = true)) {
                                    if (urlStr.contains(".glb", ignoreCase = true) || urlStr == GlbLocalCache.MODEL_VIEWER_JS_URL) {
                                        return GlbLocalCache.optionsPreflightResponse()
                                    }
                                }
                                return GlbLocalCache.interceptWebResource(appCtx, urlStr)
                                    ?: super.shouldInterceptRequest(view, req)
                            }
                        }
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onModelReady() {
                                    post {
                                        isModelLoaded = true
                                        hasGlbError = false
                                        notifyReadyOnce()
                                    }
                                }

                                @JavascriptInterface
                                fun onModelError() {
                                    post {
                                        isModelLoaded = false
                                        hasGlbError = true
                                        notifyReadyOnce()
                                    }
                                }
                            },
                            "FixoraBridge"
                        )
                        if (interactive) {
                            setOnTouchListener { v, event ->
                                when (event.actionMasked) {
                                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                                        v.parent?.requestDisallowInterceptTouchEvent(true)
                                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                                        v.parent?.requestDisallowInterceptTouchEvent(false)
                                }
                                false
                            }
                        }
                        loadDataWithBaseURL(
                            "https://res.cloudinary.com/",
                            htmlContent,
                            "text/html",
                            "UTF-8",
                            null
                        )
                        webViewRef = this
                    }
                }
            )
        }

        if (showHintBadge && (isModelLoaded || hasGlbError) && interactive) {
            Surface(
                color = Color.White.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (hasGlbError) "Interactive 3D • Drag to Rotate" else "Live 360° 3D • Drag or Pinch",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("FixoraBridge")
                destroy()
            }
            webViewRef = null
        }
    }
}

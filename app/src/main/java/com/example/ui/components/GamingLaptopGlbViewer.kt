package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import kotlinx.coroutines.delay

const val FIXORA_GAMING_LAPTOP_GLB_URL =
    "https://res.cloudinary.com/qv3ejner/image/upload/v1797754893/gaming_laptop_3d_model.glb"

/**
 * Studio-framed 3D GLB model viewer backed by <model-viewer> inside a hardware-accelerated
 * transparent WebView with:
 * - Tight auto-centered framing (`bounds="tight"`, `camera-target="auto auto auto"`)
 * - Orbit & FOV clamping so the laptop never flips upside-down or clips off-screen
 * - Live JS camera/rotation sync without tearing down the WebGL context
 * - Instant interactive 3D Canvas / ImgBB photo fallback if GLB fails or times out
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun GamingLaptopGlbViewer(
    modifier: Modifier = Modifier,
    height: Dp = 224.dp,
    glbUrl: String = FIXORA_GAMING_LAPTOP_GLB_URL,
    posterImageUrl: String = "",
    autoRotate: Boolean = true,
    interactive: Boolean = true,
    cameraOrbit: String = "-26deg 72deg auto",
    rotationSpeed: String = "22deg",
    resetSignal: Int = 0,
    showHintBadge: Boolean = true,
    accentColor: Color = ElectricBlue,
    onLoaded: (() -> Unit)? = null
) {
    val activeGlbUrl = remember(glbUrl) {
        glbUrl.trim().ifBlank { FIXORA_GAMING_LAPTOP_GLB_URL }
    }
    var shouldMountWebView by remember { mutableStateOf(false) }
    var isModelLoaded by remember(activeGlbUrl) { mutableStateOf(false) }
    var hasGlbError by remember(activeGlbUrl) { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Defer WebView inflation slightly so screen transitions stay fluid
    LaunchedEffect(activeGlbUrl) {
        isModelLoaded = false
        hasGlbError = false
        delay(100L)
        shouldMountWebView = true
    }

    // Timeout guard: fallback cleanly to InteractiveLaptop3D if remote GLB stalls
    LaunchedEffect(activeGlbUrl, isModelLoaded) {
        if (!isModelLoaded) {
            delay(12_000L)
            if (!isModelLoaded) {
                hasGlbError = true
                onLoaded?.invoke()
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
          <link rel="preload" as="fetch" href="$activeGlbUrl" crossorigin />
          <script type="module" src="https://ajax.googleapis.com/ajax/libs/model-viewer/3.5.0/model-viewer.min.js"></script>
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
            auto-rotate-delay="600"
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
            shadow-intensity="1.2"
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
        // Studio radial lighting stage
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.16f),
                            PurpleAccent.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Fallback or Loading Stage (instant interactive 3D laptop OR Admin-uploaded ImgBB photo)
        AnimatedVisibility(
            visible = !isModelLoaded || hasGlbError,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(260))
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
                                text = "Loading 360° Studio...",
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

        // Hardware-accelerated cached GLB WebView
        if (shouldMountWebView && !hasGlbError) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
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
                        webViewClient = WebViewClient()
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onModelReady() {
                                    post {
                                        isModelLoaded = true
                                        hasGlbError = false
                                        onLoaded?.invoke()
                                    }
                                }

                                @JavascriptInterface
                                fun onModelError() {
                                    post {
                                        isModelLoaded = false
                                        hasGlbError = true
                                        onLoaded?.invoke()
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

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
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import kotlinx.coroutines.delay

const val FIXORA_GAMING_LAPTOP_GLB_URL =
    "https://res.cloudinary.com/qv3ejner/image/upload/v1797754893/gaming_laptop_3d_model.glb"

/**
 * High-speed interactive 3D GLB model viewer backed by Google <model-viewer> inside a hardware-accelerated
 * transparent WebView. Displays the crisp Nano Banana 3D laptop render instantaneously on frame 1
 * (zero blank delay!), defers WebView inflation slightly so screen transitions stay silky smooth,
 * caches the GLB aggressively via LOAD_CACHE_ELSE_NETWORK, and crossfades into live 360° orbit once ready.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun GamingLaptopGlbViewer(
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    glbUrl: String = FIXORA_GAMING_LAPTOP_GLB_URL,
    autoRotate: Boolean = true,
    interactive: Boolean = true,
    cameraOrbit: String = "-28deg 74deg 105%",
    rotationSpeed: String = "24deg",
    showHintBadge: Boolean = true,
    accentColor: Color = ElectricBlue,
    onLoaded: (() -> Unit)? = null
) {
    var shouldMountWebView by remember { mutableStateOf(false) }
    var isModelLoaded by remember(glbUrl) { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Mount WebView right after first frame renders so screen transition stays 100% jank-free
    LaunchedEffect(Unit) {
        delay(120L)
        shouldMountWebView = true
    }

    val htmlContent = remember(glbUrl, autoRotate, interactive, cameraOrbit, rotationSpeed) {
        val autoRotateAttr = if (autoRotate) "auto-rotate" else ""
        val controlsAttr = if (interactive) "camera-controls" else ""
        val pointerStyle = if (interactive) "auto" else "none"
        """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no" />
          <link rel="preload" as="fetch" href="$glbUrl" crossorigin />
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
            src="$glbUrl"
            alt="Interactive 3D Gaming Laptop"
            $controlsAttr
            $autoRotateAttr
            loading="eager"
            reveal="auto"
            rotation-per-second="$rotationSpeed"
            camera-orbit="$cameraOrbit"
            field-of-view="30deg"
            shadow-intensity="1.15"
            shadow-softness="0.75"
            exposure="1.18"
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

    // Smooth camera orbit updates without reloading the entire GLB
    DisposableEffect(cameraOrbit, webViewRef, isModelLoaded) {
        if (isModelLoaded) {
            webViewRef?.evaluateJavascript(
                "var mv = document.getElementById('mv'); if(mv){ mv.cameraOrbit = '$cameraOrbit'; }",
                null
            )
        }
        onDispose {}
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        // Subtle 3D radial platform lighting
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.14f),
                            PurpleAccent.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Instant zero-latency Nano Banana 3D poster rendered on frame 1 while GLB loads
        AnimatedVisibility(
            visible = !isModelLoaded,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(260))
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.img_aur_welcome_art_1797757378730),
                    contentDescription = "Instant 3D gaming laptop preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color.White.copy(alpha = 0.92f),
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
                            text = "Syncing Live 360° GLB...",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        // Hardware-accelerated cached GLB WebView mounted smoothly after first frame
        if (shouldMountWebView) {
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
                                        onLoaded?.invoke()
                                    }
                                }

                                @JavascriptInterface
                                fun onModelError() {
                                    post {
                                        isModelLoaded = false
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

        if (showHintBadge && isModelLoaded && interactive) {
            Surface(
                color = Color.White.copy(alpha = 0.90f),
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
                        text = "Live 3D • Drag to Rotate",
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

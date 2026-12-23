package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.MotionEvent
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.components.GlbLocalCache
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent

const val TROLL_DEMON_GLB_URL =
    "https://res.cloudinary.com/qv3ejner/image/upload/v1797237040/troll_demon_rigged_animated.glb"

/**
 * Skippable interactive 3D rigged & animated Troll Demon playground shown on launch
 * over the colorful studio backdrop before the ARU Welcome interface.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun DemonIntroScreen(
    onSkipToWelcome: () -> Unit
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isModelLoaded by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var isAutoRotate by remember { mutableStateOf(true) }
    var isCloseUp by remember { mutableStateOf(false) }

    val pulse = rememberInfiniteTransition(label = "skip_glow")
    val skipScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skip_scale"
    )

    val html = remember {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no" />
          <script type="module" src="${GlbLocalCache.MODEL_VIEWER_JS_URL}"></script>
          <style>
            html, body {
              margin: 0; padding: 0; width: 100%; height: 100%;
              overflow: hidden; background: transparent;
            }
            model-viewer {
              width: 100%; height: 100%;
              background: transparent;
              --poster-color: transparent;
              outline: none;
            }
          </style>
        </head>
        <body>
          <model-viewer
            id="demon"
            src="$TROLL_DEMON_GLB_URL"
            alt="Animated 3D Troll Demon"
            camera-controls
            touch-action="pan-y"
            autoplay
            auto-rotate
            auto-rotate-delay="0"
            rotation-per-second="22deg"
            shadow-intensity="1.2"
            shadow-softness="0.8"
            exposure="1.15"
            environment-image="neutral"
            camera-orbit="0deg 78deg 105%"
            interaction-prompt="none">
          </model-viewer>
          <script>
            const mv = document.getElementById('demon');
            mv.addEventListener('load', () => {
              if (mv.availableAnimations && mv.availableAnimations.length > 0) {
                mv.animationName = mv.availableAnimations[0];
                mv.play();
              }
              if (window.DemonBridge && window.DemonBridge.onLoaded) {
                window.DemonBridge.onLoaded();
              }
            });
            mv.addEventListener('error', () => {
              if (window.DemonBridge && window.DemonBridge.onLoaded) {
                window.DemonBridge.onLoaded();
              }
            });
            window.setDemonPlaying = (playing) => {
              if (playing) mv.play(); else mv.pause();
            };
            window.setDemonRotate = (rot) => {
              if (rot) mv.setAttribute('auto-rotate', '');
              else mv.removeAttribute('auto-rotate');
            };
            window.setDemonZoom = (close) => {
              mv.cameraOrbit = close ? '0deg 75deg 68%' : '0deg 78deg 105%';
            };
            window.resetDemon = () => {
              mv.cameraOrbit = '0deg 78deg 105%';
              mv.cameraTarget = 'auto auto auto';
              if (mv.availableAnimations && mv.availableAnimations.length > 0) {
                mv.animationName = mv.availableAnimations[0];
                mv.play();
              }
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Studio background eliminates any purple/blank flash immediately
        Image(
            painter = painterResource(R.drawable.bg_aru_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Soft glassy scrim so the animated 3D demon and controls pop crisply
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x330F172A),
                            Color(0x14FFFFFF),
                            Color(0x550F172A)
                        )
                    )
                )
        )

        // Full-screen interactive 3D model-viewer canvas
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 64.dp, bottom = 152.dp),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }
                    setOnTouchListener { v, event ->
                        if (event.action == MotionEvent.ACTION_DOWN) {
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        false
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            val req = request ?: return null
                            if (req.method.equals("OPTIONS", ignoreCase = true)) {
                                return GlbLocalCache.optionsPreflightResponse()
                            }
                            val url = req.url?.toString().orEmpty()
                            return GlbLocalCache.interceptWebResource(context, url)
                                ?: super.shouldInterceptRequest(view, request)
                        }
                    }
                    addJavascriptInterface(
                        object {
                            @android.webkit.JavascriptInterface
                            fun onLoaded() {
                                post { isModelLoaded = true }
                            }
                        },
                        "DemonBridge"
                    )
                    loadDataWithBaseURL("https://aru-studio.local/", html, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            }
        )

        if (!isModelLoaded) {
            Surface(
                color = Color.White.copy(alpha = 0.84f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 12.dp,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = PurpleAccent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "Loading 3D Fun Zone...",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color(0xFF1E1B4B),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Top floating glassy header + Skip chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.9f)),
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    Text(
                        text = "3D FUN PLAYGROUND",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PurpleAccent,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = "Drag, Spin & Zoom!",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFF1E1B4B),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Surface(
                color = Color.White.copy(alpha = 0.85f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("demon_top_skip_button")
                    .tactileClickable(scaleDown = 0.94f, onClick = onSkipToWelcome)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color(0xFF1E1B4B),
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Skip to Welcome",
                        tint = PurpleAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom 3D glassy controls dock + Skip to Welcome CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.72f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.9f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DemonControlChip(
                        icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        label = if (isPlaying) "Pause" else "Play",
                        active = isPlaying,
                        onClick = {
                            isPlaying = !isPlaying
                            webViewRef?.evaluateJavascript("window.setDemonPlaying && window.setDemonPlaying($isPlaying);", null)
                        }
                    )
                    DemonControlChip(
                        icon = Icons.Rounded.ViewInAr,
                        label = "Spin",
                        active = isAutoRotate,
                        onClick = {
                            isAutoRotate = !isAutoRotate
                            webViewRef?.evaluateJavascript("window.setDemonRotate && window.setDemonRotate($isAutoRotate);", null)
                        }
                    )
                    DemonControlChip(
                        icon = Icons.Rounded.ZoomIn,
                        label = if (isCloseUp) "Wide" else "Zoom",
                        active = isCloseUp,
                        onClick = {
                            isCloseUp = !isCloseUp
                            webViewRef?.evaluateJavascript("window.setDemonZoom && window.setDemonZoom($isCloseUp);", null)
                        }
                    )
                    DemonControlChip(
                        icon = Icons.Rounded.Refresh,
                        label = "Reset",
                        active = false,
                        onClick = {
                            isCloseUp = false
                            isPlaying = true
                            webViewRef?.evaluateJavascript("window.resetDemon && window.resetDemon();", null)
                        }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                shadowElevation = 14.dp,
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .graphicsLayer {
                        scaleX = skipScale
                        scaleY = skipScale
                    }
                    .testTag("demon_skip_to_welcome_button")
                    .tactileClickable(scaleDown = 0.95f, strongHaptic = true, onClick = onSkipToWelcome)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ElectricBlue, PurpleAccent, Color(0xFFEC4899))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Continue to ARU Welcome",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = PureWhiteInk,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhiteInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("DemonBridge")
                destroy()
            }
            webViewRef = null
        }
    }
}

@Composable
private fun DemonControlChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (active) PurpleAccent else Color.White.copy(alpha = 0.78f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (active) Color.White else PurpleAccent.copy(alpha = 0.24f)),
        shadowElevation = if (active) 6.dp else 2.dp,
        modifier = Modifier
            .height(48.dp)
            .tactileClickable(scaleDown = 0.94f, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) PureWhiteInk else Color(0xFF1E1B4B),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (active) PureWhiteInk else Color(0xFF1E1B4B),
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

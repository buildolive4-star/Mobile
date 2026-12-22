package com.example.ui.components

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONArray
import org.json.JSONObject

data class LeafletMarker(
    val id: String,
    val lat: Double,
    val lng: Double,
    val title: String,
    val subtitle: String = "",
    val colorHex: String = "#2563EB",
    val radiusMeters: Double = 0.0
)

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun LeafletMapView(
    markers: List<LeafletMarker>,
    modifier: Modifier = Modifier,
    routePoints: List<Pair<Double, Double>> = emptyList(),
    centerLat: Double = 26.9124,
    centerLng: Double = 75.7873,
    zoom: Int = 12,
    interactive: Boolean = true,
    onMarkerClick: ((String) -> Unit)? = null,
    onMapTap: ((Double, Double) -> Unit)? = null
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }

    val payloadJson = remember(markers, routePoints, centerLat, centerLng, zoom) {
        JSONObject().apply {
            put("centerLat", centerLat)
            put("centerLng", centerLng)
            put("zoom", zoom)
            put("markers", JSONArray().apply {
                markers.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("lat", m.lat)
                        put("lng", m.lng)
                        put("title", m.title)
                        put("subtitle", m.subtitle)
                        put("color", m.colorHex)
                        put("radius", m.radiusMeters)
                    })
                }
            })
            put("route", JSONArray().apply {
                routePoints.forEach { (lat, lng) ->
                    put(JSONArray().put(lat).put(lng))
                }
            })
        }.toString()
    }

    val html = remember {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>
            html, body, #map { margin: 0; padding: 0; width: 100%; height: 100%; background: #eef2ff; }
            .leaflet-popup-content-wrapper { border-radius: 12px; font-family: sans-serif; }
            .leaflet-popup-content { margin: 8px 10px; font-size: 12px; line-height: 1.35; }
            .aru-pin { width: 18px; height: 18px; border-radius: 50%; border: 3px solid #ffffff; box-shadow: 0 2px 8px rgba(15,23,42,0.35); }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <script>
            var map = L.map('map', { zoomControl: true, attributionControl: true }).setView([$centerLat, $centerLng], $zoom);
            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
              maxZoom: 19,
              attribution: '&copy; OpenStreetMap'
            }).addTo(map);
            var layerGroup = L.layerGroup().addTo(map);
            var didInitialFit = false;

            map.on('click', function(e) {
              if (window.LeafletBridge && window.LeafletBridge.onMapTap) {
                window.LeafletBridge.onMapTap(e.latlng.lat, e.latlng.lng);
              }
            });

            function escapeHtml(s) {
              return String(s || '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
            }

            window.updateMapData = function(data) {
              layerGroup.clearLayers();
              var bounds = [];
              if (data.route && data.route.length >= 2) {
                L.polyline(data.route, { color: '#2563EB', weight: 4, opacity: 0.85, dashArray: '8, 6' }).addTo(layerGroup);
                data.route.forEach(function(pt) { bounds.push(pt); });
              }
              if (data.markers) {
                data.markers.forEach(function(m) {
                  if (typeof m.lat !== 'number' || typeof m.lng !== 'number') return;
                  var ll = [m.lat, m.lng];
                  bounds.push(ll);
                  if (m.radius && m.radius > 0) {
                    L.circle(ll, {
                      radius: m.radius,
                      color: m.color || '#2563EB',
                      fillColor: m.color || '#2563EB',
                      fillOpacity: 0.14,
                      weight: 2
                    }).addTo(layerGroup);
                  }
                  var icon = L.divIcon({
                    className: '',
                    html: '<div class="aru-pin" style="background:' + escapeHtml(m.color || '#2563EB') + '"></div>',
                    iconSize: [18, 18],
                    iconAnchor: [9, 9]
                  });
                  var marker = L.marker(ll, { icon: icon }).addTo(layerGroup);
                  marker.bindPopup('<b>' + escapeHtml(m.title) + '</b>' + (m.subtitle ? '<br/><span>' + escapeHtml(m.subtitle) + '</span>' : ''));
                  marker.on('click', function() {
                    if (window.LeafletBridge && window.LeafletBridge.onMarkerClick) {
                      window.LeafletBridge.onMarkerClick(String(m.id || ''));
                    }
                  });
                });
              }
              if (bounds.length === 1 && !didInitialFit) {
                map.setView(bounds[0], data.zoom || 13);
                didInitialFit = true;
              } else if (bounds.length >= 2 && !didInitialFit) {
                map.fitBounds(bounds, { padding: [32, 32], maxZoom: 15 });
                didInitialFit = true;
              } else if (!didInitialFit) {
                map.setView([data.centerLat, data.centerLng], data.zoom || 12);
                didInitialFit = true;
              }
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    LaunchedEffect(pageReady, payloadJson, webViewRef) {
        if (pageReady) {
            val escaped = JSONObject.quote(payloadJson)
            webViewRef?.evaluateJavascript("window.updateMapData(JSON.parse($escaped));", null)
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        pageReady = true
                        val escaped = JSONObject.quote(payloadJson)
                        view?.evaluateJavascript("window.updateMapData(JSON.parse($escaped));", null)
                    }
                }
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onMarkerClick(id: String) {
                            post { onMarkerClick?.invoke(id) }
                        }

                        @JavascriptInterface
                        fun onMapTap(lat: Double, lng: Double) {
                            post { onMapTap?.invoke(lat, lng) }
                        }
                    },
                    "LeafletBridge"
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
                loadDataWithBaseURL("https://unpkg.com/", html, "text/html", "UTF-8", null)
                webViewRef = this
            }
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("LeafletBridge")
                destroy()
            }
            webViewRef = null
        }
    }
}

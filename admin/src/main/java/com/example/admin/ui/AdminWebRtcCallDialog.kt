package com.example.admin.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.admin.model.AdminCallSession
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.PureWhite
import com.example.admin.theme.SlateMuted
import org.json.JSONArray
import org.json.JSONObject

/**
 * Transparent, visible two-way WebRTC audio check-in call dialog for ARU Admin.
 * Uses Android WebView RTCPeerConnection with queued SDP/ICE injection and Google STUN.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdminWebRtcCallDialog(
    session: AdminCallSession,
    isCaller: Boolean,
    onSendOffer: (String) -> Unit,
    onSendAnswer: (String) -> Unit,
    onSendIce: (String) -> Unit,
    onAcceptCall: () -> Unit,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasMicPermission) {
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember(session.callId) { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var connectionLabel by remember {
        mutableStateOf(
            when {
                !isCaller && session.status == "RINGING" -> "Incoming WebRTC Call..."
                isCaller && session.status == "RINGING" -> "Ringing field expert..."
                else -> "Connecting WebRTC check-in..."
            }
        )
    }
    var seenRemoteIceCount by remember(session.callId) { mutableIntStateOf(0) }
    var appliedRemoteSdp by remember(session.callId) { mutableStateOf(false) }
    val remotePeerName = if (isCaller) session.expertName else session.callerName
    val canStartEngine = hasMicPermission && (isCaller || session.status == "ACCEPTED")

    val webrtcHtml = remember(isCaller, session.callId) {
        """
        <!DOCTYPE html>
        <html>
        <head><meta charset="utf-8" /></head>
        <body>
          <audio id="remoteAudio" autoplay playsinline></audio>
          <script>
            let pc = null;
            let localStream = null;
            let started = false;
            let pendingOffer = null;
            let pendingAnswer = null;
            let pendingIce = [];

            function logState(msg) {
              if (window.RtcBridge && window.RtcBridge.onState) window.RtcBridge.onState(msg);
            }

            async function drainPending() {
              if (!pc) return;
              if (pendingOffer) {
                const o = pendingOffer; pendingOffer = null;
                await window.applyRemoteOffer(o);
              }
              if (pendingAnswer) {
                const a = pendingAnswer; pendingAnswer = null;
                await window.applyRemoteAnswer(a);
              }
              if (pendingIce.length > 0 && pc.remoteDescription) {
                const list = pendingIce.slice(); pendingIce = [];
                for (const c of list) {
                  try { await pc.addIceCandidate(new RTCIceCandidate(JSON.parse(c))); } catch (e) {}
                }
              }
            }

            async function startRtc(isCaller) {
              if (started) return;
              started = true;
              try {
                localStream = await navigator.mediaDevices.getUserMedia({ audio: true, video: false });
                pc = new RTCPeerConnection({
                  iceServers: [
                    { urls: 'stun:stun.l.google.com:19302' },
                    { urls: 'stun:stun1.l.google.com:19302' },
                    { urls: 'stun:stun2.l.google.com:19302' }
                  ]
                });
                localStream.getTracks().forEach(t => pc.addTrack(t, localStream));
                pc.ontrack = (ev) => {
                  const audio = document.getElementById('remoteAudio');
                  if (audio && ev.streams[0]) { audio.srcObject = ev.streams[0]; audio.play && audio.play().catch(()=>{}); }
                  logState('Connected • Live HD Audio');
                };
                pc.onicecandidate = (ev) => {
                  if (ev.candidate && window.RtcBridge && window.RtcBridge.onIce) {
                    window.RtcBridge.onIce(JSON.stringify(ev.candidate));
                  }
                };
                pc.onconnectionstatechange = () => {
                  if (pc.connectionState === 'connected') logState('Connected • Live HD Audio');
                  else if (pc.connectionState === 'connecting') logState('Connecting audio...');
                  else if (pc.connectionState === 'failed') logState('Connection interrupted');
                };
                if (isCaller) {
                  const offer = await pc.createOffer();
                  await pc.setLocalDescription(offer);
                  if (window.RtcBridge && window.RtcBridge.onOffer) {
                    window.RtcBridge.onOffer(JSON.stringify(offer));
                  }
                  logState('Ringing field expert...');
                } else {
                  logState('Accepting call...');
                }
                await drainPending();
              } catch (err) {
                logState('Mic/WebRTC error: ' + err.message);
              }
            }

            window.applyRemoteOffer = async function(sdpJson) {
              if (!pc) { pendingOffer = sdpJson; return; }
              if (pc.signalingState !== 'stable') return;
              const desc = JSON.parse(sdpJson);
              await pc.setRemoteDescription(new RTCSessionDescription(desc));
              const answer = await pc.createAnswer();
              await pc.setLocalDescription(answer);
              if (window.RtcBridge && window.RtcBridge.onAnswer) {
                window.RtcBridge.onAnswer(JSON.stringify(answer));
              }
              await drainPending();
              logState('Connecting audio...');
            };

            window.applyRemoteAnswer = async function(sdpJson) {
              if (!pc) { pendingAnswer = sdpJson; return; }
              if (pc.currentRemoteDescription) return;
              const desc = JSON.parse(sdpJson);
              await pc.setRemoteDescription(new RTCSessionDescription(desc));
              await drainPending();
              logState('Connecting audio...');
            };

            window.addRemoteIce = async function(candJson) {
              if (!pc || !pc.remoteDescription) { pendingIce.push(candJson); return; }
              try {
                await pc.addIceCandidate(new RTCIceCandidate(JSON.parse(candJson)));
              } catch (e) {}
            };

            window.setMuted = function(muted) {
              if (!localStream) return;
              localStream.getAudioTracks().forEach(t => t.enabled = !muted);
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    LaunchedEffect(canStartEngine, pageLoaded, session.offerSdp, session.answerSdp, webViewRef, appliedRemoteSdp) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!canStartEngine || !pageLoaded) return@LaunchedEffect
        if (isCaller && !appliedRemoteSdp && session.answerSdp.isNotBlank()) {
            appliedRemoteSdp = true
            val q = JSONObject.quote(session.answerSdp)
            wv.evaluateJavascript("window.applyRemoteAnswer && window.applyRemoteAnswer($q);", null)
        } else if (!isCaller && !appliedRemoteSdp && session.offerSdp.isNotBlank()) {
            appliedRemoteSdp = true
            val q = JSONObject.quote(session.offerSdp)
            wv.evaluateJavascript("window.applyRemoteOffer && window.applyRemoteOffer($q);", null)
        }
    }

    val remoteIceList = if (isCaller) session.calleeIce else session.callerIce
    LaunchedEffect(canStartEngine, pageLoaded, remoteIceList.size, webViewRef) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!canStartEngine || !pageLoaded) return@LaunchedEffect
        if (remoteIceList.size > seenRemoteIceCount) {
            val newItems = remoteIceList.subList(seenRemoteIceCount, remoteIceList.size)
            seenRemoteIceCount = remoteIceList.size
            val arr = JSONArray(newItems)
            wv.evaluateJavascript(
                "(function(list){list.forEach(function(c){window.addRemoteIce && window.addRemoteIce(c);});})(${arr});",
                null
            )
        }
    }

    Dialog(
        onDismissRequest = onEndCall,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 24.dp,
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(ElectricBlue.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Active check-in call",
                        tint = ElectricBlue,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = remotePeerName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (!hasMicPermission) "Microphone permission required for WebRTC call" else connectionLabel,
                    style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = ElectricBlue.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Two-way safety check-in • Expert sees call",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (!hasMicPermission) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.testTag("admin_grant_mic_button")
                    ) {
                        Text("Allow Microphone", color = Color.White)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isCaller && session.status == "RINGING") {
                        Button(
                            onClick = onAcceptCall,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("admin_webrtc_accept_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Answer", tint = Color.White)
                        }
                    } else {
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                webViewRef?.evaluateJavascript("window.setMuted($isMuted);", null)
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .background(
                                    if (isMuted) InkDark else ElectricBlue.copy(alpha = 0.12f),
                                    CircleShape
                                )
                                .testTag("admin_webrtc_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = if (isMuted) Color.White else ElectricBlue
                            )
                        }
                    }
                    IconButton(
                        onClick = onEndCall,
                        modifier = Modifier
                            .size(56.dp)
                            .background(CoralAlert, CircleShape)
                            .testTag("admin_webrtc_hangup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White
                        )
                    }
                }
            }

            if (canStartEngine) {
                AndroidView(
                    modifier = Modifier.size(1.dp),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            visibility = View.GONE
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                cacheMode = WebSettings.LOAD_NO_CACHE
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onPermissionRequest(request: PermissionRequest?) {
                                    if (request != null && hasMicPermission) {
                                        val audioResources = request.resources.filter {
                                            it == PermissionRequest.RESOURCE_AUDIO_CAPTURE
                                        }.toTypedArray()
                                        if (audioResources.isNotEmpty()) {
                                            request.grant(audioResources)
                                            return
                                        }
                                    }
                                    request?.deny()
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    pageLoaded = true
                                    view?.evaluateJavascript("window.startRtc($isCaller);", null)
                                }
                            }
                            addJavascriptInterface(
                                object {
                                    @JavascriptInterface
                                    fun onOffer(sdp: String) { post { onSendOffer(sdp) } }

                                    @JavascriptInterface
                                    fun onAnswer(sdp: String) { post { onSendAnswer(sdp) } }

                                    @JavascriptInterface
                                    fun onIce(cand: String) { post { onSendIce(cand) } }

                                    @JavascriptInterface
                                    fun onState(msg: String) { post { connectionLabel = msg } }
                                },
                                "RtcBridge"
                            )
                            loadDataWithBaseURL("https://localhost/", webrtcHtml, "text/html", "UTF-8", null)
                            webViewRef = this
                        }
                    }
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("RtcBridge")
                destroy()
            }
            webViewRef = null
        }
    }
}

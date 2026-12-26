package com.example.engineer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.engineer.R
import com.example.engineer.auth.attemptEngineerAutoSignIn
import com.example.engineer.auth.signInEngineerWithGoogle
import com.example.engineer.ui.theme.CanvasBg
import com.example.engineer.ui.theme.EmeraldDark
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.TealAccent
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun EngineerGoogleAuthScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            isBusy = true
            attemptEngineerAutoSignIn(context)
            isBusy = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        EngineerCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            borderAccent = EmeraldPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_aur_logo),
                    contentDescription = "ARU Engineer Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, EmeraldPrimary.copy(alpha = 0.7f), CircleShape)
                )

                Text(
                    text = "ARU Engineer Panel",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "Sign in with Google to receive doorstep repair orders, broadcast live GPS to Admin, and answer WebRTC calls.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = EmeraldPrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Connected with ARU User & Admin",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB91C1C)),
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isBusy) return@Button
                        errorMessage = null
                        scope.launch {
                            isBusy = true
                            val res = signInEngineerWithGoogle(context)
                            isBusy = false
                            res.onFailure { err ->
                                errorMessage = err.message ?: "Google Sign-In failed."
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("engineer_google_sign_in_button")
                        .background(
                            Brush.horizontalGradient(listOf(EmeraldPrimary, TealAccent)),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Signing in...", color = PureWhite, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.Engineering, contentDescription = null, tint = PureWhite, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign in with Google", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

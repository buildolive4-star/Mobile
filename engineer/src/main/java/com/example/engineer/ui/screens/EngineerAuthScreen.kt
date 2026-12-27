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
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engineer.R
import com.example.engineer.auth.attemptEngineerAutoSignIn
import com.example.engineer.auth.signInEngineerWithGoogle
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.CanvasBg
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.SoftChipBg
import com.example.engineer.ui.theme.UcBlack
import com.example.engineer.ui.theme.UcGreen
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
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        EngineerCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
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
                    contentDescription = "ARU Partner Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, BorderSoft, CircleShape)
                )

                Surface(color = SoftChipBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = "ARU PARTNER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "ARU Engineer Hub",
                    style = MaterialTheme.typography.headlineSmall.copy(color = InkDark)
                )

                Text(
                    text = "Manage doorstep repairs, send arrival verification to customers, share live GPS, and take WebRTC calls.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = UcGreen.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, UcGreen.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = UcGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Real-time sync with User & Admin apps",
                            style = MaterialTheme.typography.labelMedium.copy(color = UcGreen, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(10.dp),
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
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UcBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("engineer_google_sign_in_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Signing in...", color = PureWhite, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.Engineering, contentDescription = null, tint = PureWhite, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Continue with Google", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun ExpertApplicationScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onSubmitExpertApp: (
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String
    ) -> Unit
) {
    BackHandler(onBack = onBack)
    val myApp = state.myExpertApp
    var expertPhone by remember(state.userPhone) { mutableStateOf(state.userPhone) }
    var expertSpecialty by remember { mutableStateOf("") }
    var expertYears by remember { mutableStateOf("2") }
    var expertBio by remember { mutableStateOf("") }
    var expertArea by remember(state.selectedLocation) { mutableStateOf(state.selectedLocation) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Become an ARU Expert",
            subtitle = "Get approved to receive in-app WebRTC support calls",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(PurpleAccent, ElectricBlue)))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Engineering, contentDescription = "Expert", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Join ARU Engineers",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    "Once approved by Admin, users can call you live via WebRTC",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.9f))
                                )
                            }
                        }
                    }
                }
            }

            if (myApp != null) {
                item {
                    val badgeColor = when (myApp.status.uppercase()) {
                        "APPROVED" -> EmeraldSuccess
                        "REJECTED" -> Color(0xFFDC2626)
                        "PAUSED" -> VibrantOrange
                        else -> ElectricBlue
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = badgeColor) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "Status: ${myApp.status}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = badgeColor, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = when (myApp.status.uppercase()) {
                                    "APPROVED" -> "You are APPROVED! Customers can now call you from Support -> Call Expert."
                                    "REJECTED" -> "Your previous application was rejected. Update your details and re-apply below."
                                    "PAUSED" -> "Your expert profile is temporarily paused by ARU Admin."
                                    else -> "Your application is currently pending ARU Admin review."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                    }
                }
            }

            if (myApp == null || myApp.status.equals("REJECTED", ignoreCase = true)) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = ElectricBlue) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = expertPhone,
                                onValueChange = { expertPhone = it },
                                modifier = Modifier.fillMaxWidth().testTag("expert_phone_input"),
                                label = { Text("Phone Number") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = expertSpecialty,
                                onValueChange = { expertSpecialty = it },
                                modifier = Modifier.fillMaxWidth().testTag("expert_specialty_input"),
                                label = { Text("Specialty (e.g., Motherboard, MacBook, Screen)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = expertYears,
                                    onValueChange = { expertYears = it.filter(Char::isDigit) },
                                    modifier = Modifier.weight(0.38f),
                                    label = { Text("Yrs Exp") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = expertArea,
                                    onValueChange = { expertArea = it },
                                    modifier = Modifier.weight(0.62f),
                                    label = { Text("Service Area") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                            OutlinedTextField(
                                value = expertBio,
                                onValueChange = { expertBio = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Short Bio / Skills") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }
            }
        }

        if (myApp == null || myApp.status.equals("REJECTED", ignoreCase = true)) {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            onSubmitExpertApp(
                                expertPhone,
                                expertSpecialty,
                                expertYears.toIntOrNull() ?: 1,
                                expertBio,
                                expertArea
                            )
                            onBack()
                        },
                        enabled = expertPhone.isNotBlank() && expertSpecialty.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("expert_apply_submit_button")
                    ) {
                        Text("Submit Expert Application", color = PureWhiteInk, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

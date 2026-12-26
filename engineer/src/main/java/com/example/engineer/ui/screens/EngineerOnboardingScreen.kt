package com.example.engineer.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.engineer.model.EngineerUiState
import com.example.engineer.ui.components.StatusPill
import com.example.engineer.ui.theme.CanvasBg
import com.example.engineer.ui.theme.CoralAlert
import com.example.engineer.ui.theme.ElectricBlue
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.TealAccent
import com.example.engineer.ui.theme.VibrantOrange

@Composable
fun EngineerOnboardingScreen(
    state: EngineerUiState,
    onSubmit: (name: String, phone: String, specialty: String, years: Int, bio: String, area: String) -> Unit,
    onSignOut: () -> Unit
) {
    val profile = state.profile
    val status = profile?.status?.uppercase().orEmpty()
    val canEditAndSubmit = profile == null || status == "REJECTED"

    var name by remember(profile?.displayName, state.displayName) {
        mutableStateOf(profile?.displayName?.ifBlank { state.displayName } ?: state.displayName)
    }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
    var specialty by remember(profile?.specialty) { mutableStateOf(profile?.specialty.orEmpty()) }
    var years by remember(profile?.experienceYears) {
        mutableStateOf((profile?.experienceYears ?: 2).toString())
    }
    var area by remember(profile?.areaName) {
        mutableStateOf(profile?.areaName?.ifBlank { state.storefront.serviceAreas.firstOrNull().orEmpty() }.orEmpty())
    }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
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
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(EmeraldPrimary, TealAccent)))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PureWhite.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Engineering, contentDescription = null, tint = PureWhite, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ARU Field Engineer",
                                style = MaterialTheme.typography.titleLarge.copy(color = PureWhite, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = state.email.ifBlank { "Google Account Verified" },
                                style = MaterialTheme.typography.bodySmall.copy(color = PureWhite.copy(alpha = 0.9f))
                            )
                        }
                    }
                }
            }

            if (profile != null) {
                item {
                    val (accent, icon, message) = when (status) {
                        "PENDING" -> Triple(
                            ElectricBlue,
                            Icons.Rounded.HourglassTop,
                            "Aapki engineer profile Admin ke review me hai. ARU Admin approve karte hi yeh app automatically live ho jayega!"
                        )
                        "PAUSED" -> Triple(
                            VibrantOrange,
                            Icons.Rounded.PauseCircle,
                            "Aapka engineer account abhi Admin ne temporarily pause kiya hua hai. Re-activate hone par yeh auto-unlock ho jayega."
                        )
                        "REJECTED" -> Triple(
                            CoralAlert,
                            Icons.Rounded.ReportProblem,
                            "Aapki pichli application reject ho gayi thi. Details update karke neeche se dubara apply kar sakte hain."
                        )
                        else -> Triple(EmeraldPrimary, Icons.Rounded.Engineering, "Status: $status")
                    }
                    EngineerCard(modifier = Modifier.fillMaxWidth(), borderAccent = accent) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                                }
                                StatusPill(label = "STATUS: $status", color = accent)
                            }
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall.copy(color = InkDark)
                            )
                            Text(
                                text = "${profile.displayName} • ${profile.specialty} • ${profile.areaName}",
                                style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                            )
                        }
                    }
                }
            }

            if (canEditAndSubmit) {
                item {
                    EngineerCard(modifier = Modifier.fillMaxWidth(), borderAccent = EmeraldPrimary) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Register as ARU Engineer",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("engineer_reg_name")
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Mobile / WhatsApp Number") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("engineer_reg_phone")
                            )
                            OutlinedTextField(
                                value = specialty,
                                onValueChange = { specialty = it },
                                label = { Text("Specialty (Screen, Motherboard, MacBook...)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("engineer_reg_specialty")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = years,
                                    onValueChange = { years = it.filter(Char::isDigit).take(2) },
                                    label = { Text("Yrs Exp") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(0.35f)
                                )
                                OutlinedTextField(
                                    value = area,
                                    onValueChange = { area = it },
                                    label = { Text("Service Area") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(0.65f)
                                )
                            }
                            OutlinedTextField(
                                value = bio,
                                onValueChange = { bio = it.take(400) },
                                label = { Text("Experience & Skills (optional)") },
                                minLines = 3,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("engineer_onboarding_signout")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = InkDark, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Switch Google Account", color = InkDark, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (canEditAndSubmit) {
            Surface(color = PureWhite, shadowElevation = 10.dp) {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Button(
                        onClick = {
                            onSubmit(name, phone, specialty, years.toIntOrNull() ?: 1, bio, area)
                        },
                        enabled = !state.isBusy && phone.isNotBlank() && specialty.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("engineer_submit_application")
                    ) {
                        if (state.isBusy) {
                            CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Submitting...", color = PureWhite, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Submit for Admin Approval", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@Composable
fun SupportScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onSendChat: (String) -> Unit,
    onSubmitComplaint: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var complaintInput by remember { mutableStateOf("") }
    var expandedFaqId by remember { mutableStateOf<String?>(state.faqs.firstOrNull()?.id) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Customer Support",
            subtitle = "Live chat, WhatsApp, FAQs & complaints",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Instant Support Actions
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 4.dp)
                                .shadow(10.dp, RoundedCornerShape(19.dp), ambientColor = EmeraldSuccess.copy(alpha = 0.40f))
                                .clip(RoundedCornerShape(19.dp))
                                .background(Color(0xFF047857))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(19.dp))
                                .background(Brush.linearGradient(listOf(EmeraldSuccess, Color(0xFF10B981))))
                                .border(1.1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(19.dp))
                                .testTag("support_whatsapp_button")
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/919820112233?text=Hi%20AUR%20Support"))
                                    runCatching { context.startActivity(intent) }
                                }
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp support", tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("WhatsApp", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                    Text("Instant reply", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 4.dp)
                                .shadow(10.dp, RoundedCornerShape(19.dp), ambientColor = ElectricBlue.copy(alpha = 0.40f))
                                .clip(RoundedCornerShape(19.dp))
                                .background(Color(0xFF1E3A8A))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(19.dp))
                                .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent)))
                                .border(1.1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(19.dp))
                                .testTag("support_call_button")
                                .clickable {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919820112233"))
                                    runCatching { context.startActivity(intent) }
                                }
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call support", tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Call Expert", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                    Text("24×7 Toll-free", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
                                }
                            }
                        }
                    }
                }
            }

            // Live Chat Panel
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), highlightAccent = ElectricBlue) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = ElectricBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("Live Support Chat", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        }
                        state.chatMessages.takeLast(4).forEach { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (msg.isFromUser) ElectricBlue else Color(0xFFF3F1FC),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        msg.text,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (msg.isFromUser) PureWhiteInk else PremiumWhite
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("support_chat_input"),
                                placeholder = { Text("Ask about warranty, screen, booking...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF7F6FC),
                                    unfocusedContainerColor = Color(0xFFF7F6FC),
                                    focusedBorderColor = ElectricBlue,
                                    unfocusedBorderColor = GlassBorder
                                )
                            )
                            Surface(
                                color = ElectricBlue,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("support_send_chat_button")
                            ) {
                                IconButton(
                                    onClick = {
                                        onSendChat(chatInput)
                                        chatInput = ""
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = PureWhiteInk)
                                }
                            }
                        }
                    }
                }
            }

            // Raise & Track Complaint
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = VibrantOrange) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = VibrantOrange)
                            Spacer(Modifier.width(8.dp))
                            Text("Raise & Track Complaint", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = complaintInput,
                                onValueChange = { complaintInput = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Describe issue for quick ticket...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF7F6FC),
                                    unfocusedContainerColor = Color(0xFFF7F6FC),
                                    focusedBorderColor = VibrantOrange,
                                    unfocusedBorderColor = GlassBorder
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(VibrantOrange)
                                    .testTag("support_submit_complaint_button")
                                    .clickable {
                                        onSubmitComplaint(complaintInput)
                                        complaintInput = ""
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Raise", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                            }
                        }
                        state.complaints.forEach { cmp ->
                            Surface(
                                color = Color(0xFFF7F6FC),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${cmp.id} • ${cmp.subject}", style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                        Text(cmp.updatedAgo, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                    }
                                    GlowingTagChip(
                                        label = cmp.status,
                                        accent = if (cmp.status.contains("Resolved")) EmeraldSuccess else VibrantOrange
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Warranty Assistance Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = EmeraldSuccess) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Zero-Hassle Warranty Assistance", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Text("Every part carries a scannable serial code. Claim free rework anytime in 1 tap.", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                        }
                    }
                }
            }

            // FAQs
            item {
                Text("Frequently Asked Questions", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
            }
            items(state.faqs, key = { it.id }) { faq ->
                val expanded = expandedFaqId == faq.id
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    onClick = { expandedFaqId = if (expanded) null else faq.id }
                ) {
                    Column(modifier = Modifier.padding(13.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(faq.question, style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                            Icon(
                                if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = ElectricBlue
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                faq.answer,
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText),
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

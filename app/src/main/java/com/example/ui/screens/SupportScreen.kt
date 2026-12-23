package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AiChatUiState
import com.example.model.ExpertProfile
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
    onSendAiMessage: (String) -> Unit = {},
    onRetryAiMessage: () -> Unit = {},
    onClearAiChat: () -> Unit = {},
    onStartExpertCall: (ExpertProfile) -> Unit = {},
    onSubmitComplaint: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var aiInput by remember { mutableStateOf("") }
    var chatTab by remember { mutableStateOf(if (state.aiConfig.enabled) "AI" else "ADMIN") }
    var complaintInput by remember { mutableStateOf("") }
    var expandedFaqId by remember { mutableStateOf<String?>(state.faqs.firstOrNull()?.id) }
    var showWhatsAppDialog by remember { mutableStateOf(false) }
    var showExpertsDialog by remember { mutableStateOf(false) }
    var showGstPreview by remember { mutableStateOf(false) }

    val whatsappEntries = remember(state.whatsappNumbers, state.whatsappNumber) {
        val list = state.whatsappNumbers.mapNotNull { raw ->
            val parts = raw.split("|", limit = 2)
            val label = if (parts.size == 2) parts[0].trim().ifBlank { "WhatsApp" } else "ARU Support"
            val num = (if (parts.size == 2) parts[1] else parts[0]).filter { it.isDigit() }
            if (num.isNotBlank()) label to num else null
        }
        if (list.isNotEmpty()) list
        else {
            val single = state.whatsappNumber.filter { it.isDigit() }
            if (single.isNotBlank()) listOf("ARU Support" to single) else emptyList()
        }
    }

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
            // Support Welcome Banner with ARU Sticker
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    highlightAccent = PurpleAccent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFF3ECFF), Color(0xFFEAF3FF), Color(0xFFFFF1F7))
                                )
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sticker_customer_support),
                            contentDescription = "ARU Customer Support",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(68.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Need Quick Help?",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = "Chat with our AI assistant, message on WhatsApp, or call an approved ARU expert live.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                            )
                        }
                    }
                }
            }

            // Instant Support Actions (Multi-WhatsApp + WebRTC Expert Call)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("support_whatsapp_button")
                            .clickable {
                                when {
                                    whatsappEntries.size > 1 -> showWhatsAppDialog = true
                                    whatsappEntries.size == 1 -> {
                                        val digits = whatsappEntries.first().second
                                        val msg = Uri.encode("Hi ${state.storeName.ifBlank { "ARU" }} Support")
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$msg")))
                                        }
                                    }
                                    else -> onShowMessage("WhatsApp numbers not added by Admin yet")
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (whatsappEntries.isNotEmpty()) EmeraldSuccess else SlateMuted
                    ) {
                        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "WhatsApp support", tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("WhatsApp", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold))
                                Text(
                                    if (whatsappEntries.isNotEmpty()) "${whatsappEntries.size} number(s)" else "Not set yet",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f))
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("support_call_button")
                            .clickable {
                                if (state.approvedExperts.isNotEmpty() || state.supportPhone.isNotBlank()) {
                                    showExpertsDialog = true
                                } else {
                                    onShowMessage("No approved experts online yet")
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (state.approvedExperts.isNotEmpty() || state.supportPhone.isNotBlank()) ElectricBlue else SlateMuted
                    ) {
                        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Call, contentDescription = "Call expert", tint = PureWhiteInk, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Call Expert", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.SemiBold))
                                Text(
                                    if (state.approvedExperts.isNotEmpty()) "${state.approvedExperts.size} WebRTC ready"
                                    else state.supportPhone.ifBlank { "Not set yet" },
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.88f))
                                )
                            }
                        }
                    }
                }
            }

            // Live Support Chat with AI Assistant + Admin Support Tabs
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), highlightAccent = if (chatTab == "AI") PurpleAccent else ElectricBlue) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = if (chatTab == "AI") PurpleAccent else Color(0xFFF3F1FC),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("support_tab_ai")
                                    .clickable { chatTab = "AI" }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI Assistant", tint = if (chatTab == "AI") PureWhiteInk else PurpleAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI Assistant", style = MaterialTheme.typography.labelMedium.copy(color = if (chatTab == "AI") PureWhiteInk else PremiumWhite, fontWeight = FontWeight.Bold))
                                }
                            }
                            Surface(
                                color = if (chatTab == "ADMIN") ElectricBlue else Color(0xFFF3F1FC),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("support_tab_admin")
                                    .clickable { chatTab = "ADMIN" }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.SupportAgent, contentDescription = "Admin Support", tint = if (chatTab == "ADMIN") PureWhiteInk else ElectricBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Admin Chat", style = MaterialTheme.typography.labelMedium.copy(color = if (chatTab == "ADMIN") PureWhiteInk else PremiumWhite, fontWeight = FontWeight.Bold))
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = chatTab,
                            transitionSpec = {
                                val dir = if (targetState == "ADMIN") 1 else -1
                                (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { (it * 0.25f * dir).toInt() } +
                                    scaleIn(tween(260, easing = FastOutSlowInEasing), initialScale = 0.95f) +
                                    fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -(it * 0.20f * dir).toInt() } +
                                        scaleOut(tween(220), targetScale = 0.95f) +
                                        fadeOut(tween(180)))
                            },
                            modifier = Modifier.animateContentSize(),
                            label = "support_chat_tab"
                        ) { activeTab ->
                            if (activeTab == "AI") {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(color = Color(0xFFF3F1FC), shape = RoundedCornerShape(14.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(R.drawable.sticker_ai_scanner),
                                                contentDescription = "ARU AI Assistant",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(44.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlowingTagChip(
                                                        label = if (state.aiConfig.enabled) "Gemini AI Live" else "Paused",
                                                        accent = if (state.aiConfig.enabled) EmeraldSuccess else SlateMuted
                                                    )
                                                }
                                                Text(
                                                    text = state.aiConfig.welcomeMessage.ifBlank { "Namaste! Ask me any laptop repair question." },
                                                    style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite)
                                                )
                                            }
                                            if (state.aiTurns.isNotEmpty()) {
                                                IconButton(onClick = onClearAiChat) {
                                                    Icon(
                                                        Icons.Rounded.DeleteSweep,
                                                        contentDescription = "Clear AI chat",
                                                        tint = PurpleAccent
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    val quickPrompts = remember {
                                        listOf(
                                            "Screen repair price?",
                                            "Laptop heating & slow fix",
                                            "Active offers / coupons?",
                                            "Battery backup issue",
                                            "Doorstep booking kaise kare?"
                                        )
                                    }
                                    val isAiBusy = state.aiChatState is AiChatUiState.Loading || state.aiChatState is AiChatUiState.Streaming
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(quickPrompts) { qp ->
                                            Surface(
                                                color = Color(0xFFF6F2FF),
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.28f)),
                                                modifier = Modifier.clickable(enabled = !isAiBusy) {
                                                    onSendAiMessage(qp)
                                                }
                                            ) {
                                                Text(
                                                    text = qp,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = PurpleAccent,
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }

                                    state.aiTurns.forEach { turn ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (turn.isFromUser) Arrangement.End else Arrangement.Start
                                        ) {
                                            Surface(
                                                color = if (turn.isFromUser) PurpleAccent else Color(0xFFF3F1FC),
                                                shape = RoundedCornerShape(14.dp),
                                                border = if (turn.isFromUser) null else BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.14f))
                                            ) {
                                                Text(
                                                    turn.text,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = if (turn.isFromUser) PureWhiteInk else PremiumWhite
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                )
                                            }
                                        }
                                    }
                                    when (val aiState = state.aiChatState) {
                                        AiChatUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PurpleAccent)
                                            Text("Gemini AI is thinking...", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                        }
                                        is AiChatUiState.Streaming -> Surface(
                                            color = Color(0xFFF3F1FC),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.18f))
                                        ) {
                                            Text(aiState.partialText, style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite), modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                                        }
                                        is AiChatUiState.Error -> Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(12.dp)) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    aiState.message,
                                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB91C1C)),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (state.aiTurns.lastOrNull()?.isFromUser == true) {
                                                    IconButton(onClick = onRetryAiMessage) {
                                                        Icon(Icons.Rounded.Refresh, contentDescription = "Retry AI message", tint = Color(0xFFB91C1C))
                                                    }
                                                }
                                            }
                                        }
                                        AiChatUiState.Idle -> Unit
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = aiInput,
                                            onValueChange = { aiInput = it },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("support_ai_input"),
                                            placeholder = { Text("Ask AI about repair, price, issue...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = Color(0xFFF7F6FC),
                                                unfocusedContainerColor = Color(0xFFF7F6FC),
                                                focusedBorderColor = PurpleAccent,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )
                                        Surface(
                                            color = PurpleAccent,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("support_send_ai_button")
                                        ) {
                                            IconButton(
                                                enabled = !isAiBusy && aiInput.isNotBlank(),
                                                onClick = {
                                                    onSendAiMessage(aiInput)
                                                    aiInput = ""
                                                }
                                            ) {
                                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send to AI", tint = PureWhiteInk)
                                            }
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    state.chatMessages.takeLast(6).forEach { msg ->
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
                                            placeholder = { Text("Message ARU Admin support...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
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
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${cmp.id} • ${cmp.subject}", style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                            Text(cmp.updatedAgo, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                        }
                                        GlowingTagChip(
                                            label = cmp.status,
                                            accent = if (cmp.status.contains("Resolved", ignoreCase = true) || cmp.approved) EmeraldSuccess else VibrantOrange
                                        )
                                    }
                                    if (cmp.approved) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Approved", tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                                            Text("Approved by Admin", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.SemiBold))
                                        }
                                    }
                                    if (cmp.adminLocation.isNotBlank()) {
                                        Text("Current Location: ${cmp.adminLocation}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                                    }
                                    if (cmp.adminNote.isNotBlank()) {
                                        Text("Admin Note: ${cmp.adminNote}", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Optional GST Certificate Image uploaded by Admin
            if (state.gstImageUrl.isNotBlank()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_gst_card"),
                        shape = RoundedCornerShape(18.dp),
                        highlightAccent = ElectricBlue,
                        onClick = { showGstPreview = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = state.gstImageUrl,
                                contentDescription = "GST Certificate",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Receipt, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                    Text("GST Certificate", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                }
                                Text("Tap to view full verification document", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                        }
                    }
                }
            }

            // Warranty Assistance Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = EmeraldSuccess) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.sticker_warranty_protected),
                            contentDescription = "Warranty Protected",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(54.dp)
                        )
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

    if (showWhatsAppDialog) {
        AlertDialog(
            onDismissRequest = { showWhatsAppDialog = false },
            title = { Text("Choose WhatsApp Support") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    whatsappEntries.forEach { (label, digits) ->
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showWhatsAppDialog = false
                                    val msg = Uri.encode("Hi ${state.storeName.ifBlank { "ARU" }} ($label)")
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$msg")))
                                    }
                                }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = label, tint = EmeraldSuccess)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(label, style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                    Text("+$digits", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWhatsAppDialog = false }) { Text("Close") }
            }
        )
    }

    if (showExpertsDialog) {
        AlertDialog(
            onDismissRequest = { showExpertsDialog = false },
            title = { Text("Call an Approved Expert") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.approvedExperts.isEmpty()) {
                        Text("No experts are online for WebRTC calling yet.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                    } else {
                        state.approvedExperts.forEach { exp ->
                            Surface(
                                color = ElectricBlue.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("support_expert_${exp.userId}")
                                    .clickable {
                                        showExpertsDialog = false
                                        onStartExpertCall(exp)
                                    }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (exp.photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = exp.photoUrl,
                                            contentDescription = exp.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(40.dp).clip(CircleShape)
                                        )
                                    } else {
                                        Icon(Icons.Rounded.SupportAgent, contentDescription = exp.displayName, tint = ElectricBlue)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(exp.displayName, style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                        Text(
                                            listOf(exp.specialty, "${exp.experienceYears}y exp", exp.areaName).filter { it.isNotBlank() }.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                        )
                                    }
                                    Icon(Icons.Rounded.Call, contentDescription = "Start WebRTC call", tint = ElectricBlue)
                                }
                            }
                        }
                    }
                    if (state.supportPhone.isNotBlank()) {
                        TextButton(
                            onClick = {
                                showExpertsDialog = false
                                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${state.supportPhone.trim()}"))) }
                            }
                        ) {
                            Text("Or dial support desk: ${state.supportPhone}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExpertsDialog = false }) { Text("Close") }
            }
        )
    }

    if (showGstPreview && state.gstImageUrl.isNotBlank()) {
        Dialog(onDismissRequest = { showGstPreview = false }) {
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GST Certificate", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    AsyncImage(
                        model = state.gstImageUrl,
                        contentDescription = "Full GST certificate",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    TextButton(onClick = { showGstPreview = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AiChatUiState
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
import com.example.viewmodel.FixoraUiState

@Composable
fun SupportChatScreen(
    state: FixoraUiState,
    initialTab: String = "AI",
    onBack: () -> Unit,
    onSendAiMessage: (String) -> Unit,
    onRetryAiMessage: () -> Unit,
    onClearAiChat: () -> Unit,
    onSendAdminChat: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember(initialTab) {
        mutableStateOf(if (initialTab.equals("ADMIN", ignoreCase = true)) "ADMIN" else "AI")
    }
    var aiInput by remember { mutableStateOf("") }
    var adminInput by remember { mutableStateOf("") }

    val aiListState = rememberLazyListState()
    val adminListState = rememberLazyListState()

    val isAiBusy = state.aiChatState is AiChatUiState.Loading || state.aiChatState is AiChatUiState.Streaming
    val streamingLen = (state.aiChatState as? AiChatUiState.Streaming)?.partialText?.length ?: 0

    LaunchedEffect(activeTab, state.aiTurns.size, state.aiChatState::class, streamingLen) {
        if (activeTab == "AI") {
            val total = aiListState.layoutInfo.totalItemsCount
            if (total > 0) {
                aiListState.animateScrollToItem(total - 1)
            }
        }
    }

    LaunchedEffect(activeTab, state.chatMessages.size) {
        if (activeTab == "ADMIN") {
            val total = adminListState.layoutInfo.totalItemsCount
            if (total > 0) {
                adminListState.animateScrollToItem(total - 1)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Glassy 3D Chat Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier.testTag("support_chat_back")
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PremiumWhite
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(
                                if (activeTab == "AI") R.drawable.sticker_ai_scanner
                                else R.drawable.sticker_customer_support
                            ),
                            contentDescription = "Chat assistant avatar",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(
                                text = if (activeTab == "AI") "ARU AI Assistant" else "ARU Admin Live Chat",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = PremiumWhite,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (activeTab == "AI") {
                                    if (state.aiConfig.enabled) "Gemini AI • Instant Answers" else "Currently paused by Admin"
                                } else {
                                    "Direct support desk • ${state.chatMessages.size} message(s)"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (activeTab == "AI" && state.aiConfig.enabled) EmeraldSuccess else MistText
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (activeTab == "AI" && state.aiTurns.isNotEmpty()) {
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
        }

        // Segmented AI / Admin Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val aiSelected = activeTab == "AI"
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (aiSelected) PurpleAccent else Color.White.copy(alpha = 0.88f),
                shadowElevation = if (aiSelected) 8.dp else 3.dp,
                border = BorderStroke(1.dp, if (aiSelected) Color.White.copy(alpha = 0.6f) else GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("full_chat_tab_ai")
                    .clickable { activeTab = "AI" }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Assistant",
                        tint = if (aiSelected) PureWhiteInk else PurpleAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "AI Assistant",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (aiSelected) PureWhiteInk else PremiumWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            val adminSelected = activeTab == "ADMIN"
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (adminSelected) ElectricBlue else Color.White.copy(alpha = 0.88f),
                shadowElevation = if (adminSelected) 8.dp else 3.dp,
                border = BorderStroke(1.dp, if (adminSelected) Color.White.copy(alpha = 0.6f) else GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("full_chat_tab_admin")
                    .clickable { activeTab = "ADMIN" }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.SupportAgent,
                        contentDescription = "Admin Chat",
                        tint = if (adminSelected) PureWhiteInk else ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "Admin Chat",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (adminSelected) PureWhiteInk else PremiumWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Full-Height Scrollable Message Feed
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                val dir = if (targetState == "ADMIN") 1 else -1
                (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { (it * 0.28f * dir).toInt() } +
                    fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { -(it * 0.22f * dir).toInt() } +
                        fadeOut(tween(160)))
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "full_support_chat_tab"
        ) { tab ->
            if (tab == "AI") {
                LazyColumn(
                    state = aiListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            highlightAccent = PurpleAccent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.sticker_ai_scanner),
                                    contentDescription = "ARU AI Assistant",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(54.dp)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    GlowingTagChip(
                                        label = if (state.aiConfig.enabled) "Gemini AI Live" else "Paused",
                                        accent = if (state.aiConfig.enabled) EmeraldSuccess else SlateMuted
                                    )
                                    Text(
                                        text = state.aiConfig.welcomeMessage.ifBlank {
                                            "Namaste! Main ARU AI Support hoon. Apni laptop problem pucho!"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = PremiumWhite,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickPrompts) { qp ->
                                Surface(
                                    color = Color.White.copy(alpha = 0.92f),
                                    shape = RoundedCornerShape(50),
                                    shadowElevation = 4.dp,
                                    border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable(enabled = !isAiBusy) {
                                            onSendAiMessage(qp)
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = qp,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = PurpleAccent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(state.aiTurns) { turn ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (turn.isFromUser) Arrangement.End else Arrangement.Start
                        ) {
                            if (turn.isFromUser) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 290.dp)
                                        .shadow(6.dp, RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                        .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(PurpleAccent, Color(0xFF5B21B6))
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = turn.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = PureWhiteInk)
                                    )
                                }
                            } else {
                                Surface(
                                    color = Color.White.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
                                    shadowElevation = 6.dp,
                                    border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.25f)),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = PurpleAccent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                "ARU AI",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = PurpleAccent,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                        }
                                        Text(
                                            text = turn.text,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = PremiumWhite,
                                                lineHeight = 20.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (val aiState = state.aiChatState) {
                        AiChatUiState.Loading -> item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.92f),
                                    shape = RoundedCornerShape(16.dp),
                                    shadowElevation = 4.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = PurpleAccent
                                        )
                                        Text(
                                            "Gemini AI is thinking...",
                                            style = MaterialTheme.typography.labelMedium.copy(color = MistText)
                                        )
                                    }
                                }
                            }
                        }

                        is AiChatUiState.Streaming -> item {
                            Surface(
                                color = Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
                                shadowElevation = 6.dp,
                                border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Text(
                                    text = aiState.partialText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = PremiumWhite,
                                        lineHeight = 20.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }

                        is AiChatUiState.Error -> item {
                            Surface(
                                color = Color(0xFFFEF2F2),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        aiState.message,
                                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFB91C1C)),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (state.aiTurns.lastOrNull()?.isFromUser == true) {
                                        IconButton(onClick = onRetryAiMessage) {
                                            Icon(
                                                Icons.Rounded.Refresh,
                                                contentDescription = "Retry AI message",
                                                tint = Color(0xFFB91C1C)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AiChatUiState.Idle -> Unit
                    }
                }
            } else {
                LazyColumn(
                    state = adminListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            highlightAccent = ElectricBlue
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.sticker_customer_support),
                                    contentDescription = "ARU Admin Support",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(54.dp)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    GlowingTagChip(
                                        label = "Live Human Support",
                                        accent = ElectricBlue
                                    )
                                    Text(
                                        text = "Message ARU Admin directly. Our team sees your profile & replies here live.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = PremiumWhite,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (state.chatMessages.isEmpty()) {
                        item {
                            Surface(
                                color = Color.White.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.SupportAgent,
                                        contentDescription = null,
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        "No messages yet",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = PremiumWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        "Type your question below to start a live chat with ARU Admin.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                                    )
                                }
                            }
                        }
                    }

                    items(state.chatMessages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                        ) {
                            if (msg.isFromUser) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 290.dp)
                                        .shadow(6.dp, RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                        .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(ElectricBlue, Color(0xFF1D4ED8))
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = PureWhiteInk)
                                        )
                                        if (msg.time.isNotBlank()) {
                                            Text(
                                                text = msg.time,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color.White.copy(alpha = 0.78f),
                                                    fontSize = 10.sp
                                                ),
                                                modifier = Modifier.align(Alignment.End)
                                            )
                                        }
                                    }
                                }
                            } else {
                                val cleanAdminText = msg.text.removePrefix("[Admin]").trim()
                                Surface(
                                    color = Color.White.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
                                    shadowElevation = 6.dp,
                                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.SupportAgent,
                                                contentDescription = null,
                                                tint = ElectricBlue,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                "ARU Admin",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = ElectricBlue,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                            if (msg.time.isNotBlank()) {
                                                Text(
                                                    "• ${msg.time}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = SlateMuted,
                                                        fontSize = 10.sp
                                                    )
                                                )
                                            }
                                        }
                                        Text(
                                            text = cleanAdminText,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = PremiumWhite,
                                                lineHeight = 20.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Glassy Bottom Composer
        Surface(
            color = Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            val activeAccent = if (activeTab == "AI") PurpleAccent else ElectricBlue
            val inputValue = if (activeTab == "AI") aiInput else adminInput
            val submitAction = {
                if (activeTab == "AI") {
                    if (!isAiBusy && aiInput.isNotBlank()) {
                        onSendAiMessage(aiInput)
                        aiInput = ""
                    }
                } else {
                    if (adminInput.isNotBlank()) {
                        onSendAdminChat(adminInput)
                        adminInput = ""
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = { next ->
                        if (activeTab == "AI") aiInput = next else adminInput = next
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(if (activeTab == "AI") "support_chat_ai_input" else "support_chat_admin_input"),
                    placeholder = {
                        Text(
                            if (activeTab == "AI") "Ask AI about repair, price, issue..."
                            else "Write a message to ARU Admin...",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                        )
                    },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitAction() }),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF6F5FC),
                        unfocusedContainerColor = Color(0xFFF6F5FC),
                        focusedBorderColor = activeAccent,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                Surface(
                    color = if ((activeTab == "AI" && (isAiBusy || aiInput.isBlank())) || (activeTab == "ADMIN" && adminInput.isBlank())) {
                        activeAccent.copy(alpha = 0.45f)
                    } else {
                        activeAccent
                    },
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.testTag("support_chat_send_button")
                ) {
                    IconButton(
                        enabled = if (activeTab == "AI") !isAiBusy && aiInput.isNotBlank() else adminInput.isNotBlank(),
                        onClick = submitAction
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = PureWhiteInk
                        )
                    }
                }
            }
        }
    }
}

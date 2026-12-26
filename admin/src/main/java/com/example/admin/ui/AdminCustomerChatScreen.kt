package com.example.admin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.admin.model.AdminUiState
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted

@Composable
fun AdminCustomerChatScreen(
    state: AdminUiState,
    userId: String,
    onBack: () -> Unit,
    onSendReply: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    val customer = remember(state.customers, userId) {
        state.customers.find { it.userId == userId }
    }
    val userBookings = remember(state.bookings, userId) {
        state.bookings.filter { it.userId == userId }
    }
    val displayName = remember(customer, userBookings, userId) {
        customer?.displayName?.takeIf { it.isNotBlank() }
            ?: userBookings.firstOrNull { it.customerName.isNotBlank() }?.customerName
            ?: "Customer ${userId.take(6)}"
    }
    val email = customer?.email.orEmpty()
    val phone = remember(customer, userBookings) {
        customer?.phone?.takeIf { it.isNotBlank() }
            ?: userBookings.firstOrNull { it.customerPhone.isNotBlank() }?.customerPhone
            ?: ""
    }
    val cityOrArea = remember(customer, userBookings) {
        customer?.cityName?.takeIf { it.isNotBlank() }
            ?: userBookings.firstOrNull { it.addressArea.isNotBlank() }?.addressArea
            ?: ""
    }
    val photoUrl = customer?.photoUrl.orEmpty()
    val savedAddress = customer?.savedAddress.orEmpty()

    val threadMessages = remember(state.chats, userId) {
        state.chats.filter { it.userId == userId }
    }

    var replyInput by remember(userId) { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(userId, threadMessages.size) {
        if (threadMessages.isNotEmpty()) {
            listState.animateScrollToItem(threadMessages.lastIndex + 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FC))
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Customer Profile Header Top Bar
        Surface(
            color = PureWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, Color(0xFFE6E9F4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_chat_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to customer list",
                            tint = InkDark
                        )
                    }

                    if (photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(2.dp, ElectricBlue.copy(alpha = 0.35f), CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(PurpleAccent, ElectricBlue))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayName.firstOrNull()?.uppercase() ?: "U",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = InkDark,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val metaLine = listOf(phone, email, cityOrArea)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { "ID: ${userId.take(12)}" }
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        color = PurpleAccent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "${threadMessages.size} msg",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PurpleAccent,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Compact Customer Context Strip
                if (email.isNotBlank() || phone.isNotBlank() || savedAddress.isNotBlank() || userBookings.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (phone.isNotBlank()) {
                            ProfileMetaBadge(icon = Icons.Rounded.Call, label = phone, accent = EmeraldSuccess)
                        }
                        if (cityOrArea.isNotBlank()) {
                            ProfileMetaBadge(icon = Icons.Rounded.LocationOn, label = cityOrArea, accent = ElectricBlue)
                        }
                        if (userBookings.isNotEmpty()) {
                            ProfileMetaBadge(
                                icon = Icons.Rounded.Person,
                                label = "${userBookings.size} order(s)",
                                accent = PurpleAccent
                            )
                        }
                    }
                    if (email.isNotBlank() || savedAddress.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (email.isNotBlank()) {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(13.dp))
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 11.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (savedAddress.isNotBlank()) {
                                Text(
                                    text = "• $savedAddress",
                                    style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 11.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scrollable Full Conversation History for Selected User
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    color = Color(0xFFEEF2FF),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = ElectricBlue)
                        Text(
                            text = if (threadMessages.isEmpty()) {
                                "No messages yet with $displayName. Send a welcome reply below."
                            } else {
                                "Live conversation with $displayName. Replies appear immediately in their ARU User app."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = InkDark)
                        )
                    }
                }
            }

            items(threadMessages, key = { it.id }) { msg ->
                val isCustomer = msg.isFromUser
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isCustomer) Arrangement.Start else Arrangement.End
                ) {
                    if (isCustomer) {
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.24f)),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ElectricBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (msg.time.isNotBlank()) {
                                        Text(
                                            text = "• ${msg.time}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SlateMuted,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = InkDark,
                                        lineHeight = 20.sp
                                    )
                                )
                            }
                        }
                    } else {
                        val cleanAdminText = msg.text.removePrefix("[Admin]").trim()
                        Box(
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .shadow(5.dp, RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                .background(
                                    Brush.linearGradient(listOf(PurpleAccent, ElectricBlue))
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = cleanAdminText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = PureWhite,
                                        lineHeight = 20.sp
                                    )
                                )
                                if (msg.time.isNotBlank()) {
                                    Text(
                                        text = "Admin • ${msg.time}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White.copy(alpha = 0.80f),
                                            fontSize = 10.sp
                                        ),
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Reply Composer
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, Color(0xFFE6E9F4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = replyInput,
                    onValueChange = { replyInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_chat_reply_input"),
                    placeholder = {
                        Text(
                            "Reply to $displayName...",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                        )
                    },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (replyInput.isNotBlank()) {
                                onSendReply(userId, replyInput)
                                replyInput = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleAccent,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC)
                    )
                )

                Surface(
                    color = if (replyInput.isNotBlank()) PurpleAccent else PurpleAccent.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.testTag("admin_chat_send_button")
                ) {
                    IconButton(
                        enabled = replyInput.isNotBlank(),
                        onClick = {
                            onSendReply(userId, replyInput)
                            replyInput = ""
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send reply to customer",
                            tint = PureWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetaBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color
) {
    Surface(
        color = accent.copy(alpha = 0.10f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

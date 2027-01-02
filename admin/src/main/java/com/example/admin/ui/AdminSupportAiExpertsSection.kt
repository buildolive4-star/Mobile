package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.admin.model.AdminAiConfig
import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminChatMsg
import com.example.admin.model.AdminComplaint
import com.example.admin.model.AdminCustomerProfile
import com.example.admin.model.AdminExpertApplication
import com.example.admin.model.AdminFaq
import com.example.admin.model.AdminStorefrontConfig
import com.example.admin.theme.AdminCard
import com.example.admin.theme.CoralAlert
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted
import com.example.admin.theme.VibrantOrange

private data class CustomerChatThreadSummary(
    val userId: String,
    val displayName: String,
    val subtitle: String,
    val photoUrl: String,
    val lastPreview: String,
    val lastTime: String,
    val messageCount: Int,
    val awaitingAdminReply: Boolean
)

@Composable
fun SupportAndAiCards(
    chats: List<AdminChatMsg>,
    customers: List<AdminCustomerProfile>,
    bookings: List<AdminBooking>,
    complaints: List<AdminComplaint>,
    faqs: List<AdminFaq>,
    aiConfig: AdminAiConfig,
    storefront: AdminStorefrontConfig,
    onOpenCustomerChat: (String) -> Unit,
    onUpdateComplaint: (String, String, String, String, Boolean) -> Unit,
    onSaveFaq: (AdminFaq) -> Unit,
    onDeleteFaq: (String) -> Unit,
    onSaveAiConfig: (AdminAiConfig) -> Unit,
    onSaveStorefront: (AdminStorefrontConfig) -> Unit
) {
    var editingComplaint by remember { mutableStateOf<AdminComplaint?>(null) }
    var editingFaq by remember { mutableStateOf<AdminFaq?>(null) }
    var showNewFaq by remember { mutableStateOf(false) }
    var showAllCustomers by remember { mutableStateOf(false) }

    val threads = remember(chats, customers, bookings, showAllCustomers) {
        val groupedChats = chats.filter { it.userId.isNotBlank() }.groupBy { it.userId }
        val activeUserIds = groupedChats.keys.toList()
        val extraCustomerIds = if (showAllCustomers) {
            customers.map { it.userId }.filter { it.isNotBlank() && it !in groupedChats }
        } else emptyList()

        val allIds = activeUserIds + extraCustomerIds
        allIds.map { uid ->
            val profile = customers.find { it.userId == uid }
            val userBooking = bookings.firstOrNull { it.userId == uid }
            val name = profile?.displayName?.takeIf { it.isNotBlank() }
                ?: userBooking?.customerName?.takeIf { it.isNotBlank() }
                ?: "Customer ${uid.take(6)}"
            val meta = listOf(
                profile?.phone?.takeIf { it.isNotBlank() } ?: userBooking?.customerPhone.orEmpty(),
                profile?.email.orEmpty(),
                profile?.cityName?.takeIf { it.isNotBlank() } ?: userBooking?.addressArea.orEmpty()
            ).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "ID: ${uid.take(10)}" }
            val msgs = groupedChats[uid].orEmpty()
            val lastMsg = msgs.lastOrNull()
            val preview = if (lastMsg == null) {
                "Tap to start a direct support chat"
            } else {
                val clean = lastMsg.text.removePrefix("[Admin]").trim()
                if (lastMsg.isFromUser) clean else "You: $clean"
            }
            CustomerChatThreadSummary(
                userId = uid,
                displayName = name,
                subtitle = meta,
                photoUrl = profile?.photoUrl.orEmpty(),
                lastPreview = preview,
                lastTime = lastMsg?.time.orEmpty(),
                messageCount = msgs.size,
                awaitingAdminReply = lastMsg?.isFromUser == true
            )
        }.sortedWith(
            compareByDescending<CustomerChatThreadSummary> { it.awaitingAdminReply }
                .thenByDescending { it.messageCount > 0 }
        )
    }

    editingComplaint?.let { comp ->
        ComplaintEditorDialog(
            item = comp,
            onDismiss = { editingComplaint = null },
            onSave = { st, loc, note, app ->
                onUpdateComplaint(comp.id, st, loc, note, app)
                editingComplaint = null
            }
        )
    }

    if (showNewFaq || editingFaq != null) {
        FaqEditorDialog(
            initial = editingFaq,
            onDismiss = { showNewFaq = false; editingFaq = null },
            onSave = { onSaveFaq(it); showNewFaq = false; editingFaq = null }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Customer Profiles Inbox -> Tap profile to open full-page chat & reply
        AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = PurpleAccent) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PurpleAccent)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Customer Support Chats", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Tap a customer profile to view full chat & reply",
                                style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 11.sp)
                            )
                        }
                    }
                    if (customers.isNotEmpty()) {
                        TextButton(onClick = { showAllCustomers = !showAllCustomers }) {
                            Text(
                                if (showAllCustomers) "Active Only" else "All (${customers.size})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                if (threads.isEmpty()) {
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (customers.isEmpty()) {
                                "No customer chat messages yet. When a user sends a chat, their profile appears here."
                            } else {
                                "No active chat messages yet. Tap 'All (${customers.size})' above to message a customer."
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    threads.forEach { thread ->
                        Surface(
                            color = if (thread.awaitingAdminReply) Color(0xFFF5F3FF) else Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (thread.awaitingAdminReply) PurpleAccent.copy(alpha = 0.45f) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_chat_profile_${thread.userId}")
                                .clickable { onOpenCustomerChat(thread.userId) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                if (thread.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = thread.photoUrl,
                                        contentDescription = thread.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, ElectricBlue.copy(alpha = 0.35f), CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(listOf(PurpleAccent, ElectricBlue))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = thread.displayName.firstOrNull()?.uppercase() ?: "U",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = PureWhite,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = thread.displayName,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = InkDark,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (thread.awaitingAdminReply) {
                                            Surface(
                                                color = PurpleAccent,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "New",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = PureWhite,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = thread.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MistText,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = thread.lastPreview,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (thread.awaitingAdminReply) PurpleAccent else SlateMuted,
                                            fontWeight = if (thread.awaitingAdminReply) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (thread.lastTime.isNotBlank()) {
                                        Text(
                                            text = thread.lastTime,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SlateMuted,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Open chat",
                                        tint = ElectricBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Gemini AI Training Prompts Card (Dynamic + Add Field)
        AiTrainingConfigCard(config = aiConfig, onSave = onSaveAiConfig)

        // 3. Complaints Tracking & Approval
        AdminCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Raised Complaints (${complaints.size})", style = MaterialTheme.typography.titleSmall)
                if (complaints.isEmpty()) {
                    Text("No complaints raised yet.", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                } else {
                    complaints.forEach { c ->
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (c.approved) EmeraldSuccess.copy(alpha = 0.4f) else Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${c.id} • ${c.subject}", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${c.status}${if (c.adminLocation.isNotBlank()) " • 📍 ${c.adminLocation}" else ""}", style = MaterialTheme.typography.labelSmall.copy(color = if (c.approved) EmeraldSuccess else VibrantOrange))
                                    if (c.adminNote.isNotBlank()) {
                                        Text(c.adminNote, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 2)
                                    }
                                }
                                IconButton(onClick = { editingComplaint = c }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Update complaint", tint = ElectricBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Dynamic FAQs
        AdminCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Support FAQs (${faqs.size})", style = MaterialTheme.typography.titleSmall)
                    Surface(color = ElectricBlue, shape = RoundedCornerShape(10.dp), modifier = Modifier.height(48.dp).testTag("add_faq_button"), onClick = { showNewFaq = true }) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("+ FAQ", style = MaterialTheme.typography.labelSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                if (faqs.isEmpty()) {
                    Text("No FAQs added yet.", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                } else {
                    faqs.forEach { f ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(f.question, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(f.answer, style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { editingFaq = f }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit FAQ", tint = ElectricBlue) }
                            IconButton(onClick = { onDeleteFaq(f.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete FAQ", tint = CoralAlert) }
                        }
                    }
                }
            }
        }

        // 5. Multi-WhatsApp, GST Image, Custom Problem Fee & Storefront
        ExtendedStorefrontCard(config = storefront, onSave = onSaveStorefront)
    }
}

@Composable
private fun AiTrainingConfigCard(config: AdminAiConfig, onSave: (AdminAiConfig) -> Unit) {
    var enabled by remember(config.enabled) { mutableStateOf(config.enabled) }
    var welcome by remember(config.welcomeMessage) { mutableStateOf(config.welcomeMessage) }
    val prompts = remember(config.systemPrompts) {
        mutableStateListOf<String>().apply {
            if (config.systemPrompts.isEmpty()) add("") else addAll(config.systemPrompts)
        }
    }

    AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = ElectricBlue) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("AI Support Chat (Gemini)", style = MaterialTheme.typography.titleSmall)
                        Text("Gemini AI Live • Trained with Admin Prompts", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldSuccess))
                    }
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }
            OutlinedTextField(
                value = welcome,
                onValueChange = { welcome = it },
                label = { Text("Welcome Message") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Admin Training Prompts (${prompts.count { it.isNotBlank() }})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            prompts.forEachIndexed { idx, value ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { prompts[idx] = it },
                        label = { Text("Prompt ${idx + 1}") },
                        minLines = 1,
                        maxLines = 3,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { if (prompts.size > 1) prompts.removeAt(idx) else prompts[0] = "" }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Remove prompt", tint = CoralAlert)
                    }
                }
            }
            OutlinedButton(
                onClick = { if (prompts.size < 25) prompts.add("") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_ai_prompt_field")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Training Prompt Field")
            }
            Button(
                onClick = { onSave(AdminAiConfig(enabled, welcome, prompts.toList())) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_ai_config_button")
            ) {
                Text("Save & Train AI Live", color = PureWhite, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExtendedStorefrontCard(config: AdminStorefrontConfig, onSave: (AdminStorefrontConfig) -> Unit) {
    var storeName by remember(config.storeName) { mutableStateOf(config.storeName) }
    var tagline by remember(config.tagline) { mutableStateOf(config.tagline) }
    var supportPhone by remember(config.supportPhone) { mutableStateOf(config.supportPhone) }
    var gstImageUrl by remember(config.gstImageUrl) { mutableStateOf(config.gstImageUrl) }
    var customFee by remember(config.customProblemFee) { mutableStateOf(config.customProblemFee.toString()) }
    var areasText by remember(config.serviceAreas) { mutableStateOf(config.serviceAreas.joinToString(", ")) }
    val waEntries = remember(config.whatsappNumbers, config.whatsappNumber) {
        mutableStateListOf<Pair<String, String>>().apply {
            if (config.whatsappNumbers.isNotEmpty()) {
                config.whatsappNumbers.forEach { raw ->
                    val label = raw.substringBefore("|", "Support")
                    val num = raw.substringAfter("|", raw)
                    add(label to num)
                }
            } else if (config.whatsappNumber.isNotBlank()) {
                add("Main Support" to config.whatsappNumber)
            } else {
                add("Main Support" to "")
            }
        }
    }

    AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = ElectricBlue) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ElectricBlue)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Storefront, WhatsApp List, GST & Fee", style = MaterialTheme.typography.titleSmall)
                    Text("Syncs live to ARU User Support, Home & Custom Problem", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                }
            }
            OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("Store Brand Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Main Support Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = customFee,
                onValueChange = { customFee = it.filter(Char::isDigit) },
                label = { Text("Custom Problem Inspection Fee (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("WhatsApp Numbers (Users pick whom to message)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            waEntries.forEachIndexed { idx, (lbl, num) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedTextField(
                        value = lbl,
                        onValueChange = { waEntries[idx] = it to num },
                        label = { Text("WhatsApp Label (e.g. Main Support)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = num,
                            onValueChange = { waEntries[idx] = lbl to it.filter(Char::isDigit) },
                            label = { Text("Number with 91...") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { if (waEntries.size > 1) waEntries.removeAt(idx) else waEntries[0] = "Support" to "" }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove WhatsApp", tint = CoralAlert)
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { if (waEntries.size < 12) waEntries.add("Branch ${waEntries.size + 1}" to "") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("+ Add WhatsApp Number")
            }
            ImgBbImagePickerField(imageUrl = gstImageUrl, onImageUploaded = { gstImageUrl = it }, label = "Optional GST Certificate Image (ImgBB)")
            if (gstImageUrl.isNotBlank()) {
                TextButton(onClick = { gstImageUrl = "" }) { Text("Remove GST Image", color = CoralAlert) }
            }
            OutlinedTextField(value = areasText, onValueChange = { areasText = it }, label = { Text("Service Areas (comma separated)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val waPacked = waEntries.mapNotNull { (l, n) ->
                        val digits = n.filter(Char::isDigit)
                        if (digits.isBlank()) null else "${l.trim().ifBlank { "Support" }}|$digits"
                    }
                    onSave(
                        AdminStorefrontConfig(
                            storeName = storeName,
                            tagline = tagline,
                            supportPhone = supportPhone,
                            whatsappNumber = waPacked.firstOrNull()?.substringAfter("|").orEmpty(),
                            whatsappNumbers = waPacked,
                            gstImageUrl = gstImageUrl,
                            customProblemFee = customFee.toIntOrNull() ?: 0,
                            commissionPercent = config.commissionPercent,
                            defaultVisitCharge = config.defaultVisitCharge,
                            serviceAreas = areasText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("storefront_save_button")
            ) {
                Text("Save All Settings Live", color = PureWhite, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ExpertsAndCustomersCards(
    experts: List<AdminExpertApplication>,
    customers: List<AdminCustomerProfile>,
    onSetExpertStatus: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Expert Applications (${experts.size})", style = MaterialTheme.typography.titleMedium)
        if (experts.isEmpty()) {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Text("No expert applications yet. Users can apply from Profile -> Apply as Expert.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted), modifier = Modifier.padding(14.dp))
            }
        } else {
            experts.forEach { ex ->
                val statusColor = when (ex.status) {
                    "APPROVED" -> EmeraldSuccess
                    "REJECTED" -> CoralAlert
                    else -> VibrantOrange
                }
                AdminCard(modifier = Modifier.fillMaxWidth(), borderAccent = if (ex.status == "PENDING") VibrantOrange else null) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (ex.photoUrl.isNotBlank()) {
                                AsyncImage(model = ex.photoUrl, contentDescription = ex.displayName, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(CircleShape))
                            } else {
                                Surface(color = ElectricBlue.copy(alpha = 0.14f), shape = CircleShape, modifier = Modifier.size(48.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricBlue) }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("${ex.specialty} • ${ex.experienceYears} yrs • ${ex.areaName}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                                Text("${ex.email} • ${ex.phone}", style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                            }
                            Surface(color = statusColor.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                Text(ex.status, style = MaterialTheme.typography.labelSmall.copy(color = statusColor, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        if (ex.bio.isNotBlank()) Text(ex.bio, style = MaterialTheme.typography.bodySmall.copy(color = InkDark))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSetExpertStatus(ex.userId, "APPROVED") },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve", color = PureWhite)
                            }
                            OutlinedButton(
                                onClick = { onSetExpertStatus(ex.userId, "PAUSED") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Pause") }
                            OutlinedButton(
                                onClick = { onSetExpertStatus(ex.userId, "REJECTED") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Reject", color = CoralAlert) }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text("Registered User Profiles (${customers.size})", style = MaterialTheme.typography.titleMedium)
        if (customers.isEmpty()) {
            AdminCard(modifier = Modifier.fillMaxWidth()) {
                Text("No customer profiles synced yet.", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted), modifier = Modifier.padding(14.dp))
            }
        } else {
            customers.forEach { u ->
                AdminCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (u.photoUrl.isNotBlank()) {
                            AsyncImage(model = u.photoUrl, contentDescription = u.displayName, contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(CircleShape))
                        } else {
                            Surface(color = Color(0xFFF1F1F3), shape = CircleShape, modifier = Modifier.size(42.dp)) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricBlue) }
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.displayName, style = MaterialTheme.typography.titleSmall)
                            if (u.email.isNotBlank()) Text(u.email, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                            if (u.phone.isNotBlank()) Text("📞 ${u.phone}", style = MaterialTheme.typography.labelSmall.copy(color = InkDark))
                            if (u.savedAddress.isNotBlank() || u.cityName.isNotBlank()) {
                                Text("📍 ${u.savedAddress}${if (u.cityName.isNotBlank()) " (${u.cityName})" else ""}", style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplaintEditorDialog(
    item: AdminComplaint,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean) -> Unit
) {
    var status by remember { mutableStateOf(item.status) }
    var location by remember { mutableStateOf(item.adminLocation) }
    var note by remember { mutableStateOf(item.adminNote) }
    var approved by remember { mutableStateOf(item.approved) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage ${item.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.subject, style = MaterialTheme.typography.labelMedium.copy(color = InkDark))
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Current Location / Stage") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Decision / Note") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Approved by Admin")
                    Switch(checked = approved, onCheckedChange = { approved = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(status, location, note, approved) }, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) {
                Text("Update Live")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun FaqEditorDialog(initial: AdminFaq?, onDismiss: () -> Unit, onSave: (AdminFaq) -> Unit) {
    var q by remember { mutableStateOf(initial?.question.orEmpty()) }
    var a by remember { mutableStateOf(initial?.answer.orEmpty()) }
    var order by remember { mutableStateOf((initial?.order ?: 0).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add FAQ" else "Edit FAQ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("Answer") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = order, onValueChange = { order = it.filter(Char::isDigit) }, label = { Text("Order") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(AdminFaq(initial?.id.orEmpty(), q, a, order.toIntOrNull() ?: 0, true)) },
                enabled = q.isNotBlank() && a.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Technician
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.RatingPill
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechnicianProfileScreen(
    initialTechId: String,
    technicians: List<Technician>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTechId by remember(initialTechId) { mutableStateOf(initialTechId) }
    val tech = technicians.find { it.id == activeTechId } ?: technicians.first()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        FixoraTopBar(
            title = "Specialist Profile",
            subtitle = "FIXORA Certified Level-4 Lab",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero 3D Avatar Card
            item {
                GlassCard(
                    highlightAccent = tech.badgeColor,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.dp, tech.badgeColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_light_tech_clean_1797748998961),
                                contentDescription = tech.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.White.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            // Availability pill
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xF0FFFFFF))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PulsingStatusDot(
                                    color = if (tech.isAvailableNow) EmeraldSuccess else AmberHighlight,
                                    modifier = Modifier.size(9.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (tech.isAvailableNow) "AVAILABLE NOW" else "NEXT SLOT 2:30 PM",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite)
                                )
                            }
                            RatingPill(
                                rating = tech.rating,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        tech.name,
                                        style = MaterialTheme.typography.headlineLarge.copy(color = PremiumWhite)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = NeonCyan, modifier = Modifier.size(22.dp))
                                }
                                Text(tech.role, style = MaterialTheme.typography.bodyMedium.copy(color = NeonCyan))
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Key Metrics Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TechMetricPill("${tech.experienceYears} yrs", "Experience", Modifier.weight(1f))
                            TechMetricPill("${tech.completedRepairs}", "Repairs", Modifier.weight(1f))
                            TechMetricPill("99.6%", "Precision", Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(tech.bio, style = MaterialTheme.typography.bodyMedium.copy(color = MistText))
                        Spacer(Modifier.height(14.dp))
                        Text("CERTIFIED SKILLS", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tech.skills.forEach { skill ->
                                GlowingTagChip(label = skill, accent = tech.badgeColor)
                            }
                        }
                    }
                }
            }

            // Switch other technicians
            item {
                Text(
                    "OTHER AVAILABLE SPECIALISTS",
                    style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(technicians, key = { it.id }) { item ->
                        val active = item.id == activeTechId
                        GlassCard(
                            onClick = { activeTechId = item.id },
                            highlightAccent = if (active) NeonCyan else null,
                            borderWidth = if (active) 1.5.dp else 1.dp,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.width(164.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                                Text("${item.experienceYears} yrs • ${item.rating}★", style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                            }
                        }
                    }
                }
            }
        }

        // Bottom CTA row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightBlack.copy(alpha = 0.94f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FixoraGlassButton(
                text = "Message",
                onClick = { onShowMessage("Message ping sent to ${tech.name}") },
                leadingIcon = Icons.Rounded.ChatBubbleOutline,
                modifier = Modifier.weight(0.8f),
                testTag = "tech_message_button"
            )
            FixoraPrimaryButton(
                text = "Call Technician",
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${tech.phoneNumber}"))
                    context.startActivity(intent)
                },
                leadingIcon = Icons.Rounded.Call,
                trailingIcon = null,
                testTag = "tech_call_button",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TechMetricPill(value: String, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEEF4FC))
            .border(1.dp, Color(0x3363A6FF), RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(color = NeonCyan, fontWeight = FontWeight.Bold))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
        }
    }
}

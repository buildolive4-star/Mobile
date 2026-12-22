package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.RatingPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.SlateMuted
import com.example.viewmodel.FixoraUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechnicianProfileScreen(
    state: FixoraUiState,
    selectedTechId: String? = null,
    onBack: () -> Unit,
    onBookWithTech: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Certified Engineers",
            subtitle = "Background-verified laptop specialists near you",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.technicians.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("No engineers added yet", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(4.dp))
                            Text("Verified technicians added by ARU Admin appear here immediately.", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                    }
                }
            }
            items(state.technicians, key = { it.id }) { tech ->
                val isHighlighted = tech.id == selectedTechId
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tech_card_${tech.id}"),
                    shape = RoundedCornerShape(22.dp),
                    borderColor = if (isHighlighted) tech.accentStart else com.example.ui.theme.GlassBorder,
                    borderWidth = if (isHighlighted) 1.8.dp else 1.dp,
                    highlightAccent = tech.accentStart
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(2.dp, Brush.linearGradient(listOf(tech.accentStart, tech.accentEnd)), RoundedCornerShape(18.dp))
                            ) {
                                if (tech.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = tech.imageUrl,
                                        contentDescription = tech.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.img_laptop_tech_1797751494247),
                                        contentDescription = tech.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(tech.name, style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                }
                                Text(tech.title, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RatingPill(rating = tech.rating)
                                    Text("${tech.completedRepairs}+ repairs", style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.SemiBold))
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tech.skills.forEach { skill ->
                                GlowingTagChip(label = skill, accent = tech.accentStart)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PulsingStatusDot(
                                        color = if (tech.isAvailable) EmeraldSuccess else SlateMuted,
                                        sizeDp = 8.dp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (tech.isAvailable) tech.distanceText else tech.distanceText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (tech.isAvailable) EmeraldSuccess else MistText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    text = "${tech.experienceYears} yrs exp • Visit ₹${tech.baseCharge}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (tech.phone.isNotBlank()) {
                                    Surface(
                                        color = tech.accentStart.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, tech.accentStart.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("tech_call_${tech.id}")
                                            .clickable {
                                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${tech.phone}"))
                                                runCatching { context.startActivity(intent) }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Call, contentDescription = "Call ${tech.name}", tint = tech.accentStart, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Call", style = MaterialTheme.typography.labelMedium.copy(color = tech.accentStart, fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.linearGradient(listOf(tech.accentStart, tech.accentEnd)))
                                        .clickable(onClick = onBookWithTech)
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Book", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

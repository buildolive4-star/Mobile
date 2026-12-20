package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PhoneModel
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.components.InteractivePhone3D
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent

@Composable
fun ModelDetailScreen(
    model: PhoneModel,
    onBack: () -> Unit,
    onDiagnose: () -> Unit,
    onBookRepair: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showBackView by remember { mutableStateOf(false) }
    var selectedColorIdx by remember { mutableIntStateOf(0) }
    var selectedStorageIdx by remember { mutableIntStateOf(0) }
    val activeColor = model.colors.getOrElse(selectedColorIdx) { model.colors.first() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        FixoraTopBar(
            title = model.name,
            subtitle = "${model.brandName} • ${model.releaseYear} Flagship",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Interactive 3D Rotatable Phone Stage
            item {
                GlassCard(
                    shape = RoundedCornerShape(32.dp),
                    highlightAccent = activeColor.edgeHighlight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowingTagChip(label = "DRAG TO ROTATE 3D", accent = NeonCyan)
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .testTag("model_flip_button")
                                    .clickable { showBackView = !showBackView }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FlipCameraAndroid,
                                        contentDescription = "Flip front and back view",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (showBackView) "Back View" else "Front View",
                                        style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        InteractivePhone3D(
                            chassisColor = activeColor.chassisHex,
                            edgeHighlight = activeColor.edgeHighlight,
                            showBack = showBackView,
                            allowDragRotation = true,
                            modelBadgeText = model.name.uppercase(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(390.dp)
                        )
                    }
                }
            }

            // Color Finish Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FINISH", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                        Text(activeColor.name, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        model.colors.forEachIndexed { idx, colorOpt ->
                            val selected = idx == selectedColorIdx
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) NeonCyan else GlassBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorIdx = idx }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(colorOpt.chassisHex)
                                        .border(1.dp, colorOpt.edgeHighlight, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // Storage Variants
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STORAGE VARIANT", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        model.storageVariants.forEachIndexed { idx, variant ->
                            val selected = idx == selectedStorageIdx
                            Surface(
                                color = if (selected) ElectricBlue.copy(alpha = 0.14f) else Color.White,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (selected) NeonCyan else GlassBorder),
                                modifier = Modifier.clickable { selectedStorageIdx = idx }
                            ) {
                                Text(
                                    text = variant,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) NeonCyan else PremiumWhite
                                    ),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Device Specs Grid
            item {
                GlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("HARDWARE ARCHITECTURE", style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan))
                        SpecRow(Icons.Rounded.Smartphone, "Display", model.displaySpec)
                        SpecRow(Icons.Rounded.Memory, "Processor", model.chipset)
                        SpecRow(Icons.Rounded.BatteryChargingFull, "Battery", model.batterySpec)
                        SpecRow(Icons.Rounded.CameraAlt, "Optics", model.cameraSpec)
                    }
                }
            }
        }

        // Bottom Sticky CTAs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightBlack.copy(alpha = 0.92f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FixoraGlassButton(
                text = "Diagnose",
                onClick = onDiagnose,
                leadingIcon = Icons.Rounded.Radar,
                accentColor = PurpleAccent,
                testTag = "model_diagnose_button",
                modifier = Modifier.weight(0.85f)
            )
            FixoraPrimaryButton(
                text = "Book • $${model.startingRepairPrice}+",
                onClick = onBookRepair,
                leadingIcon = Icons.Rounded.Build,
                trailingIcon = null,
                testTag = "model_book_button",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SpecRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = MistText), modifier = Modifier.width(86.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f)
        )
    }
}

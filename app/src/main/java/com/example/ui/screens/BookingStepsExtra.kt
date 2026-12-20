package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BookingDraft
import com.example.model.FixoraSeedData
import com.example.model.PhoneModel
import com.example.model.RepairFulfillment
import com.example.model.ServiceCategory
import com.example.ui.components.FixoraGlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingTagChip
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.SlateMuted

@Composable
internal fun StepFulfillment(
    selected: RepairFulfillment,
    onSelect: (RepairFulfillment) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "Choose whether our mobile cleanroom van comes to you or you visit our flagship lab.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
            )
        }
        RepairFulfillment.entries.forEach { mode ->
            item(key = mode.name) {
                val active = mode == selected
                GlassCard(
                    onClick = { onSelect(mode) },
                    highlightAccent = if (active) NeonCyan else null,
                    borderWidth = if (active) 1.5.dp else 1.dp,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fulfillment_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (mode == RepairFulfillment.DOORSTEP) Icons.Rounded.LocalShipping else Icons.Rounded.Storefront,
                            contentDescription = mode.title,
                            tint = if (active) NeonCyan else MistText,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.title, style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite))
                            Spacer(Modifier.height(4.dp))
                            Text(mode.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                            Spacer(Modifier.height(8.dp))
                            GlowingTagChip(label = "FREE VISIT", accent = EmeraldSuccess)
                        }
                        if (active) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = EmeraldSuccess)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StepDateTime(
    selectedDateIdx: Int,
    selectedSlot: String,
    onSelectDate: (Int) -> Unit,
    onSelectSlot: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                "SELECT DATE",
                style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(FixoraSeedData.bookingDates) { idx, (day, dateLabel) ->
                    val active = idx == selectedDateIdx
                    Surface(
                        color = if (active) ElectricBlue else Color.White,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (active) ElectricBlue else GlassBorder),
                        modifier = Modifier.clickable { onSelectDate(idx) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White.copy(alpha = 0.85f) else MistText
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = if (active) Color.White else PremiumWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                "SELECT TIME WINDOW",
                style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        item {
            FlowRow(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FixoraSeedData.bookingTimeSlots.forEach { slot ->
                    val active = slot == selectedSlot
                    Surface(
                        color = if (active) ElectricBlue.copy(alpha = 0.14f) else Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (active) NeonCyan else GlassBorder),
                        modifier = Modifier.clickable { onSelectSlot(slot) }
                    ) {
                        Text(
                            text = slot,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (active) NeonCyan else PremiumWhite
                            ),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun StepConfirmSummary(
    draft: BookingDraft,
    service: ServiceCategory,
    model: PhoneModel,
    estimate: Triple<Int, Int, Int>,
    onApplyCoupon: (String) -> Unit
) {
    var couponText by remember(draft.appliedCouponCode) { mutableStateOf(draft.appliedCouponCode ?: "") }
    val (subtotal, discount, total) = estimate
    val datePair = FixoraSeedData.bookingDates.getOrElse(draft.selectedDateIndex) { FixoraSeedData.bookingDates.first() }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(
                highlightAccent = NeonCyan,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlowingTagChip(label = "ORDER OVERVIEW", accent = NeonCyan)
                    SummaryLine("Service", service.name)
                    SummaryLine("Device", "${model.brandName} ${model.name}")
                    SummaryLine("Finish", "${draft.selectedColorName} • ${draft.selectedStorage}")
                    SummaryLine("Mode", draft.fulfillment.title)
                    SummaryLine("Schedule", "${datePair.first}, ${datePair.second} • ${draft.selectedTimeSlot}")
                    SummaryLine("Photos", if (draft.photoUris.isEmpty()) "None attached" else "${draft.photoUris.size} uploaded")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = couponText,
                    onValueChange = { couponText = it },
                    placeholder = { Text("Promo code (e.g. FIXORA30)", color = SlateMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xF5FFFFFF),
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = PremiumWhite,
                        unfocusedTextColor = PremiumWhite
                    ),
                    modifier = Modifier.weight(1f)
                )
                FixoraGlassButton(
                    text = "Apply",
                    onClick = { onApplyCoupon(couponText) },
                    modifier = Modifier.width(96.dp),
                    testTag = "booking_apply_coupon_button"
                )
            }
        }

        item {
            GlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryLine("Parts & Calibration", "$$subtotal")
                    SummaryLine("Doorstep Express Visit", "FREE", EmeraldSuccess)
                    if (discount > 0) {
                        SummaryLine("Coupon (${draft.appliedCouponCode})", "-$$discount", EmeraldSuccess)
                    }
                    HorizontalDivider(color = HairlineDivider)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estimated Total", style = MaterialTheme.typography.titleLarge.copy(color = PremiumWhite))
                        Text(
                            "$$total",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color = PremiumWhite) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = MistText))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(color = valueColor))
    }
}

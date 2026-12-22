package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSheenOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.viewmodel.FixoraUiState

@Composable
fun PaymentScreen(
    state: FixoraUiState,
    estimate: Triple<Int, Int, Int>,
    onBack: () -> Unit,
    onSelectPayment: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit = {},
    onCustomerPhoneChange: (String) -> Unit = {},
    onAddressChange: (String) -> Unit = {},
    onAutofetchLocation: () -> Unit = {},
    onConfirmPayment: () -> Unit,
    onTrackOrder: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val confirmedId = state.paymentConfirmedBookingId
    val (subtotal, discount, total) = estimate
    var couponText by remember { mutableStateOf(state.bookingDraft.appliedCouponCode ?: "") }
    val locLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onAutofetchLocation()
    }

    AnimatedContent(targetState = confirmedId != null, label = "payment_state") { isConfirmed ->
        if (isConfirmed) {
            val scale by animateFloatAsState(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 240f),
                label = "confirm_scale"
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .shadow(22.dp, RoundedCornerShape(32.dp), ambientColor = PurpleAccent.copy(alpha = 0.3f))
                        .clip(RoundedCornerShape(32.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_laptop_vault_1797751493860),
                        contentDescription = "3D laptop care vault confirmation",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    GlassSheenOverlay(durationMs = 3000, alpha = 0.30f)
                }
                Spacer(Modifier.height(22.dp))
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("BOOKING CONFIRMED", style = MaterialTheme.typography.labelMedium.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Request Sent!",
                    style = MaterialTheme.typography.displaySmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "ID: ${confirmedId.orEmpty()}\nSent live to ARU Admin. You will see engineer assignment & ETA shortly.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MistText),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                FixoraPrimaryButton(
                    text = "Track Live Repair",
                    onClick = onTrackOrder,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "payment_track_live_button"
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                FixoraTopBar(
                    title = "Secure Checkout",
                    subtitle = "Step 2 of 2 • Choose payment method",
                    onBack = onBack
                )
                // Full gradient progress bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(PurpleAccent, ElectricBlue)))
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Coupon Card
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = PurpleAccent) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = couponText,
                                    onValueChange = { couponText = it.uppercase() },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Enter promo code", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                                    leadingIcon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = PurpleAccent, modifier = Modifier.size(18.dp)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF7F6FC),
                                        unfocusedContainerColor = Color(0xFFF7F6FC),
                                        focusedBorderColor = PurpleAccent,
                                        unfocusedBorderColor = GlassBorder
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(PurpleAccent, ElectricBlue)))
                                        .testTag("payment_apply_coupon_button")
                                        .clickable { onApplyCoupon(couponText) }
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Apply", style = MaterialTheme.typography.labelMedium.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }

                    // Customer Details & Autofetch Location before payment
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), highlightAccent = ElectricBlue) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Contact & Location", style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                    Surface(
                                        color = ElectricBlue.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("payment_autofetch_location_button")
                                            .clickable {
                                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                                val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                                if (fine || coarse) onAutofetchLocation()
                                                else locLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                                )
                                            }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.MyLocation, contentDescription = "Autofetch location", tint = ElectricBlue, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                if (state.isFetchingLocation) "Fetching..." else "Autofetch",
                                                style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = state.bookingDraft.customerName,
                                    onValueChange = onCustomerNameChange,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_name_input"),
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp)) },
                                    placeholder = { Text("Full Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = state.bookingDraft.customerPhone,
                                    onValueChange = onCustomerPhoneChange,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_phone_input"),
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp)) },
                                    placeholder = { Text("Phone Number") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = state.bookingDraft.customAddress,
                                    onValueChange = onAddressChange,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_address_input"),
                                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp)) },
                                    placeholder = { Text("Full Doorstep Address") },
                                    minLines = 2,
                                    maxLines = 3,
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            "Payment Method (Razorpay Ready / On Service)",
                            style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                        )
                    }

                    items(state.paymentOptions, key = { it.id }) { opt ->
                        val isSel = state.bookingDraft.selectedPaymentId == opt.id
                        val icon = when {
                            opt.id.contains("card") -> Icons.Rounded.CreditCard
                            opt.id.contains("net") -> Icons.Rounded.AccountBalance
                            opt.id.contains("cash") -> Icons.Rounded.Payments
                            else -> Icons.Rounded.AccountBalanceWallet
                        }
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_option_${opt.id}"),
                            shape = RoundedCornerShape(18.dp),
                            borderColor = if (isSel) opt.accent else GlassBorder,
                            borderWidth = if (isSel) 1.8.dp else 1.dp,
                            highlightAccent = if (isSel) opt.accent else null,
                            onClick = { onSelectPayment(opt.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(opt.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = opt.accent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(opt.title, style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                        if (opt.badge != null) {
                                            Surface(color = opt.accent.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                                Text(
                                                    opt.badge,
                                                    style = MaterialTheme.typography.labelSmall.copy(color = opt.accent, fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(opt.subtitle, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                                }
                                Icon(
                                    imageVector = if (isSel) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (isSel) "Selected" else "Not selected",
                                    tint = if (isSel) opt.accent else SlateMuted
                                )
                            }
                        }
                    }

                    // Bill Summary
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Order Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                                    Text("₹$subtotal", style = MaterialTheme.typography.bodySmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold))
                                }
                                if (discount > 0) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Discount Applied", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldSuccess))
                                        Text("-₹$discount", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldSuccess, fontWeight = FontWeight.Bold))
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Payable Total", style = MaterialTheme.typography.titleMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold))
                                    Text("₹$total", style = MaterialTheme.typography.headlineSmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }

                Surface(color = Color.White, shadowElevation = 10.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        FixoraPrimaryButton(
                            text = if (state.isSubmittingBooking) "Uploading Photos & Sending..." else "Submit Booking • ₹$total (Pending Verification)",
                            onClick = { if (!state.isSubmittingBooking) onConfirmPayment() },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "payment_confirm_button"
                        )
                    }
                }
            }
        }
    }
}

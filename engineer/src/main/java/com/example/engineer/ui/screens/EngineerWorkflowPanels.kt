package com.example.engineer.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.engineer.model.DefaultEngineerPriceCards
import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EngineerPriceCard
import com.example.engineer.model.EstimateRejectionReasons
import com.example.engineer.model.WorkflowStage
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.UcBlack
import com.example.engineer.ui.theme.UcGreen
import com.example.engineer.ui.theme.VibrantOrange
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val RejectRed = Color(0xFFDC2626)
private val PauseAmber = Color(0xFFD97706)

data class EngineerWorkflowActions(
    val onAcceptJob: () -> Unit,
    val onVerifyLocation: (distanceMeters: Double, isReverify: Boolean, enforce600m: Boolean) -> Unit,
    val onRequestArrival: () -> Unit,
    val onVerifyOtp: (String) -> Unit,
    val onSaveDiagnosis: (String) -> Unit,
    val onGenerateEstimate: (
        diagnosisNote: String,
        priceCardId: String,
        issueTitle: String,
        parts: Int,
        labour: Int,
        visitChargeAdjusted: Int,
        tax: Int,
        commissionPercent: Int,
        note: String
    ) -> Unit,
    val onStartRepair: () -> Unit,
    val onPauseForMaterial: (reason: String, expectedDays: Int) -> Unit,
    val onMarkMaterialAvailable: () -> Unit,
    val onResumeJob: () -> Unit,
    val onMarkWorkCompleted: () -> Unit,
    val onUploadWorkProof: (uris: List<Uri>, existingUrls: List<String>, note: String) -> Unit,
    val onGenerateInvoice: (
        subtotal: Int,
        tax: Int,
        total: Int,
        visitChargeAdjusted: Int,
        commissionPercent: Int
    ) -> Unit,
    val onConfirmPayment: (method: String) -> Unit,
    val onCloseJob: (paymentMethod: String) -> Unit
)

@SuppressLint("MissingPermission")
fun computeDistanceMeters(
    context: Context,
    currentCoords: Pair<Double, Double>?,
    destLat: Double,
    destLng: Double
): Double? {
    if (destLat == 0.0 && destLng == 0.0) return 0.0
    var coords = currentCoords
    if (coords == null) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val loc = runCatching {
            lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        }.getOrNull()
        if (loc != null) coords = loc.latitude to loc.longitude
    }
    if (coords == null) return null
    val results = FloatArray(1)
    Location.distanceBetween(coords.first, coords.second, destLat, destLng, results)
    return results[0].toDouble()
}

private fun stepMeta(stage: WorkflowStage): Triple<Int, Int, String> = when (stage) {
    WorkflowStage.ASSIGNED -> Triple(1, 10, "Accept Assigned Job")
    WorkflowStage.ACCEPTED -> Triple(2, 10, "Reach Doorstep & Mark Arrived")
    WorkflowStage.LOCATION_VERIFIED -> Triple(3, 10, "Verify 4-Digit Customer OTP")
    WorkflowStage.OTP_VERIFIED,
    WorkflowStage.DIAGNOSIS -> Triple(4, 10, "Diagnosis, Price Card & Estimate")
    WorkflowStage.ESTIMATE_GENERATED -> Triple(5, 10, "Awaiting Customer Approval")
    WorkflowStage.ESTIMATE_APPROVED -> Triple(6, 10, "Start Approved Repair")
    WorkflowStage.JOB_IN_PROGRESS,
    WorkflowStage.JOB_PAUSED,
    WorkflowStage.MATERIAL_AVAILABLE,
    WorkflowStage.LOCATION_VERIFIED_AGAIN,
    WorkflowStage.JOB_RESUMED -> Triple(7, 10, "Repair & Parts Execution")
    WorkflowStage.WORK_COMPLETED -> Triple(8, 10, "Upload Work Proof Photos")
    WorkflowStage.PROOF_UPLOADED -> Triple(9, 10, "Generate Final Invoice")
    WorkflowStage.INVOICE_GENERATED,
    WorkflowStage.PAYMENT_RECEIVED -> Triple(10, 10, "Collect Payment & Close Job")
    WorkflowStage.JOB_CLOSED -> Triple(10, 10, "Completed & Closed")
    WorkflowStage.ESTIMATE_REJECTED,
    WorkflowStage.JOB_CLOSED_REJECTED -> Triple(6, 10, "Closed • Estimate Rejected")
}

@Composable
fun SlideToActionButton(
    text: String,
    disabledText: String,
    enabled: Boolean,
    isBusy: Boolean,
    onSlideComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val thumbSize = 48.dp
    val trackPadding = 4.dp

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) UcBlack else Color(0xFFE4E4E7),
        border = BorderStroke(1.dp, if (enabled) UcBlack else BorderSoft),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(trackPadding)
        ) {
            val maxDragPx = with(density) { (maxWidth - thumbSize).toPx().coerceAtLeast(1f) }
            val progress = (offsetX.value / maxDragPx).coerceIn(0f, 1f)

            // Emerald fill trail behind sliding thumb
            if (enabled && progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(
                            ((with(density) { thumbSize.toPx() } + offsetX.value) /
                                with(density) { maxWidth.toPx().coerceAtLeast(1f) }).coerceIn(0f, 1f)
                        )
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(UcGreen)
                )
            }

            Text(
                text = when {
                    isBusy -> "Sending Estimate..."
                    !enabled -> disabledText
                    progress >= 0.78f -> "Release to Send ✓"
                    else -> text
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (enabled) PureWhite else MistText,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 52.dp, end = 12.dp)
                    .alpha(if (enabled) (1f - progress * 0.35f) else 0.9f)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (enabled) PureWhite else Color(0xFFF4F4F5),
                shadowElevation = if (enabled) 2.dp else 0.dp,
                modifier = Modifier
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .size(thumbSize)
                    .pointerInput(enabled, isBusy, maxDragPx) {
                        if (!enabled || isBusy) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    if (offsetX.value >= maxDragPx * 0.78f) {
                                        offsetX.animateTo(maxDragPx, spring())
                                        onSlideComplete()
                                        offsetX.animateTo(0f, spring())
                                    } else {
                                        offsetX.animateTo(0f, spring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { offsetX.animateTo(0f, spring()) }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    val next = (offsetX.value + dragAmount).coerceIn(0f, maxDragPx)
                                    offsetX.snapTo(next)
                                }
                            }
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = UcBlack,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Slide left to right to send estimate",
                            tint = if (enabled) UcBlack else MistText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkflowDataSummaryCards(job: EngineerBooking) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (job.diagnosisNote.isNotBlank()) {
            EngineerCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Appliance Diagnosis", style = MaterialTheme.typography.titleSmall)
                    Text(job.diagnosisNote, style = MaterialTheme.typography.bodySmall.copy(color = InkDark))
                }
            }
        }
        if (job.estimateTotal > 0) {
            EngineerCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estimate / Price Card", style = MaterialTheme.typography.titleSmall)
                        Text(
                            job.estimateDecision.ifBlank { "PENDING" },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = when (job.estimateDecision) {
                                    "APPROVED" -> EmeraldPrimary
                                    "REJECTED" -> RejectRed
                                    else -> PauseAmber
                                },
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (job.estimateIssueTitle.isNotBlank()) {
                        Text(
                            text = "Issue: ${job.estimateIssueTitle}",
                            style = MaterialTheme.typography.labelMedium.copy(color = InkDark, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Text(
                        "Parts: ₹${job.estimatePartsCost}  •  Labour: ₹${job.estimateLabourCost}  •  Tax: ₹${job.estimateTax}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (job.visitChargeAdjusted > 0) {
                        Text(
                            "Visit Charge Adjusted: -₹${job.visitChargeAdjusted}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        "Total Estimate: ₹${job.estimateTotal}",
                        style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold)
                    )
                    if (job.commissionAmount > 0 || job.partnerNetEarning > 0) {
                        Text(
                            "Commission (${job.commissionPercent}%): ₹${job.commissionAmount}  •  Your Net: ₹${job.partnerNetEarning}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    if (job.estimateNote.isNotBlank()) {
                        Text(job.estimateNote, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                }
            }
        }
        if (job.proofImageUrls.isNotEmpty()) {
            EngineerCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Uploaded Work Proof (${job.proofImageUrls.size})", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(job.proofImageUrls) { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = "Repair completion proof",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE5E7EB))
                            )
                        }
                    }
                    if (job.proofNote.isNotBlank()) {
                        Text(job.proofNote, style = MaterialTheme.typography.labelSmall.copy(color = MistText))
                    }
                }
            }
        }
        if (job.invoiceNumber.isNotBlank()) {
            EngineerCard(modifier = Modifier.fillMaxWidth(), borderAccent = EmeraldPrimary) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Text("Invoice ${job.invoiceNumber}", style = MaterialTheme.typography.titleSmall)
                    }
                    Text("Subtotal: ₹${job.invoiceSubtotal}  •  Tax: ₹${job.invoiceTax}", style = MaterialTheme.typography.bodySmall)
                    if (job.visitChargeAdjusted > 0) {
                        Text(
                            "Visit Charge Adjusted: -₹${job.visitChargeAdjusted}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        )
                    }
                    Text("Final Payable: ₹${job.invoiceTotal}", style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold))
                    if (job.commissionAmount > 0 || job.partnerNetEarning > 0) {
                        Text(
                            "Platform Fee (${job.commissionPercent}%): ₹${job.commissionAmount}  •  Partner Net: ₹${job.partnerNetEarning}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    if (job.paymentMethodCollected.isNotBlank()) {
                        Text(
                            "Payment Received via ${job.paymentMethodCollected}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkflowActionPanel(
    job: EngineerBooking,
    isBusy: Boolean,
    currentCoords: Pair<Double, Double>?,
    hasLocationPermission: Boolean = true,
    onRequestGpsFix: () -> Unit = {},
    priceCards: List<EngineerPriceCard> = DefaultEngineerPriceCards.list,
    commissionPercent: Int = 20,
    defaultVisitCharge: Int = 199,
    actions: EngineerWorkflowActions
) {
    val context = LocalContext.current
    val stage = job.stageEnum
    val isRejected = stage == WorkflowStage.JOB_CLOSED_REJECTED || stage == WorkflowStage.ESTIMATE_REJECTED

    val matchedCard = remember(job.bookingId, priceCards) {
        priceCards.firstOrNull { it.id == job.estimatePriceCardId }
            ?: DefaultEngineerPriceCards.bestMatch(priceCards, job.serviceKind, job.selectedProblems, job.serviceName)
    }
    var selectedCardId by remember(job.bookingId, matchedCard?.id) {
        mutableStateOf(job.estimatePriceCardId.ifBlank { matchedCard?.id.orEmpty() })
    }
    val activeCard = remember(priceCards, selectedCardId) {
        priceCards.firstOrNull { it.id == selectedCardId } ?: priceCards.firstOrNull()
    }

    var otpInput by remember(job.bookingId) { mutableStateOf("") }
    var diagnosisInput by remember(job.bookingId, job.diagnosisNote) { mutableStateOf(job.diagnosisNote) }
    var partsInput by remember(job.bookingId) {
        val initial = when {
            job.estimatePartsCost > 0 -> job.estimatePartsCost.toString()
            matchedCard != null && matchedCard.partsPrice > 0 -> matchedCard.partsPrice.toString()
            else -> "0"
        }
        mutableStateOf(initial)
    }
    var labourInput by remember(job.bookingId) {
        val initial = when {
            job.estimateLabourCost > 0 -> job.estimateLabourCost.toString()
            matchedCard != null && matchedCard.labourPrice > 0 -> matchedCard.labourPrice.toString()
            job.price > 0 -> job.price.toString()
            else -> "499"
        }
        mutableStateOf(initial)
    }
    var taxInput by remember(job.bookingId) {
        mutableStateOf(if (job.estimateTax > 0) job.estimateTax.toString() else "0")
    }
    var adjustVisitCharge by remember(job.bookingId) { mutableStateOf(true) }
    var estimateNoteInput by remember(job.bookingId) { mutableStateOf(job.estimateNote) }
    var showPauseForm by remember(job.bookingId, stage) { mutableStateOf(false) }
    var pauseReason by remember(job.bookingId) { mutableStateOf(job.materialPausedReason) }
    var pauseDays by remember(job.bookingId) { mutableStateOf(if (job.materialExpectedDays > 0) job.materialExpectedDays.toString() else "2") }
    var pickedProofUris by remember(job.bookingId) { mutableStateOf<List<Uri>>(emptyList()) }
    var proofNoteInput by remember(job.bookingId) { mutableStateOf(job.proofNote) }
    val visitBase = remember(job.price, defaultVisitCharge) {
        if (job.price in 1..2000) job.price else defaultVisitCharge.coerceAtLeast(0)
    }
    var invoiceSubInput by remember(job.bookingId, job.estimateTotal) {
        val base = if (job.estimatePartsCost + job.estimateLabourCost > 0) {
            (job.estimatePartsCost + job.estimateLabourCost - job.visitChargeAdjusted).coerceAtLeast(0)
        } else {
            job.price
        }
        mutableStateOf(base.toString())
    }
    var invoiceTaxInput by remember(job.bookingId, job.estimateTax) {
        mutableStateOf(job.estimateTax.toString())
    }
    var selectedPayMethod by remember(job.bookingId) { mutableStateOf(job.paymentMethodCollected.ifBlank { "ONLINE" }) }
    var distanceHint by remember(job.bookingId, currentCoords, stage) { mutableStateOf<String?>(null) }

    val proofPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            pickedProofUris = (pickedProofUris + uris).distinct().take(5)
        }
    }

    val (stepNum, totalSteps, stepTitle) = stepMeta(stage)

    EngineerCard(
        modifier = Modifier.fillMaxWidth(),
        borderAccent = if (isRejected) RejectRed else InkDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Single Active Step Indicator (One-by-one only)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isRejected) RejectRed.copy(alpha = 0.12f) else UcBlack,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isRejected) "REJECTED" else "STEP $stepNum OF $totalSteps",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isRejected) RejectRed else PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.7.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = stage.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (isRejected) RejectRed else EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            if (!isRejected) {
                LinearProgressIndicator(
                    progress = { (stepNum.toFloat() / totalSteps.toFloat()).coerceIn(0.05f, 1f) },
                    color = EmeraldPrimary,
                    trackColor = BorderSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.titleMedium.copy(color = InkDark, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stage.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                )
            }

            HorizontalDivider(thickness = 1.dp, color = BorderSoft)

            when (stage) {
                WorkflowStage.ASSIGNED -> {
                    Button(
                        onClick = actions.onAcceptJob,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_accept_job_button")
                    ) {
                        if (isBusy) CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text("Accept & Start Job", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.ACCEPTED, WorkflowStage.MATERIAL_AVAILABLE -> {
                    val isReverify = stage == WorkflowStage.MATERIAL_AVAILABLE
                    val hasPin = job.hasRealCustomerGps
                    val distNow = if (hasPin) {
                        computeDistanceMeters(context, currentCoords, job.customerLat, job.customerLng)
                    } else {
                        0.0
                    }
                    val within600 = !hasPin || (distNow != null && distNow <= 600.0)
                    val displayDist = distanceHint ?: when {
                        !hasPin -> "Doorstep GPS ready — tap Mark Arrived once you reach the customer address."
                        !hasLocationPermission -> "GPS permission needed to mark arrival within 600m."
                        distNow == null -> "Acquiring GPS coordinates — tap Refresh GPS below."
                        else -> "Distance from customer: ${distNow.toInt()}m (Required: ≤ 600m)"
                    }
                    Surface(
                        color = if (within600) EmeraldPrimary.copy(alpha = 0.10f) else PauseAmber.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.GpsFixed,
                                contentDescription = null,
                                tint = if (within600) EmeraldPrimary else PauseAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(displayDist, style = MaterialTheme.typography.labelSmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (hasPin) {
                            OutlinedButton(
                                onClick = {
                                    distanceHint = null
                                    onRequestGpsFix()
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(52.dp).testTag("wf_refresh_gps_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh GPS", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (hasLocationPermission) "GPS" else "Allow GPS", color = InkDark)
                            }
                        }
                        Button(
                            onClick = {
                                if (!hasPin) {
                                    if (hasLocationPermission) onRequestGpsFix()
                                    actions.onVerifyLocation(0.0, isReverify, false)
                                } else if (!hasLocationPermission) {
                                    onRequestGpsFix()
                                    distanceHint = "Grant GPS permission, then tap Mark Arrived."
                                } else {
                                    val d = computeDistanceMeters(context, currentCoords, job.customerLat, job.customerLng)
                                    if (d == null) {
                                        onRequestGpsFix()
                                        distanceHint = "Fetching GPS fix — wait 2 seconds and tap Mark Arrived again."
                                    } else if (d > 600.0) {
                                        distanceHint = "Too far (${d.toInt()}m away). Reach within 600m radius first."
                                    } else {
                                        actions.onVerifyLocation(d, isReverify, true)
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("wf_verify_location_button")
                        ) {
                            Text(
                                when {
                                    isReverify -> "Mark Arrived (Re-Verify)"
                                    hasPin -> "Mark Arrived (600m GPS)"
                                    else -> "Mark Arrived"
                                },
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                WorkflowStage.LOCATION_VERIFIED -> {
                    Text(
                        text = "Arrival marked! Ask customer for the 4-digit OTP shown in their ARU app.",
                        style = MaterialTheme.typography.bodySmall.copy(color = InkDark)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { otpInput = it.filter(Char::isDigit).take(4) },
                            label = { Text("4-Digit Customer OTP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("engineer_otp_input")
                        )
                        Button(
                            onClick = { actions.onVerifyOtp(otpInput) },
                            enabled = !isBusy && otpInput.length == 4,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                            modifier = Modifier.height(54.dp).testTag("engineer_verify_otp_button")
                        ) {
                            Text("Verify OTP", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = actions.onRequestArrival,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Resend Arrival Approval Prompt", color = InkDark)
                    }
                }

                WorkflowStage.OTP_VERIFIED, WorkflowStage.DIAGNOSIS -> {
                    OutlinedTextField(
                        value = diagnosisInput,
                        onValueChange = { diagnosisInput = it },
                        label = { Text("Diagnosis & Issue Summary *") },
                        placeholder = { Text("e.g. Broken hinge / cracked FHD display panel") },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("wf_diagnosis_input")
                    )

                    Text("Select Issue Price Card", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(priceCards, key = { it.id }) { card ->
                            val isSelected = card.id == activeCard?.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCardId = card.id
                                    partsInput = card.partsPrice.toString()
                                    labourInput = card.labourPrice.toString()
                                },
                                label = {
                                    Text(
                                        card.issueTitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkDark,
                                    selectedLabelColor = PureWhite
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = BorderSoft,
                                    selectedBorderColor = InkDark
                                ),
                                modifier = Modifier.height(48.dp).testTag("price_card_chip_${card.id}")
                            )
                        }
                    }

                    if (activeCard != null) {
                        Surface(
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderSoft),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeCard.issueTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = EmeraldPrimary.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = activeCard.warrantyLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                            )
                                        }
                                    }
                                }
                                if (activeCard.details.isNotBlank()) {
                                    Text(
                                        text = activeCard.details,
                                        style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                                    )
                                }
                                Text(
                                    text = "Company Rate • Parts: ₹${activeCard.partsPrice}  +  Labour: ₹${activeCard.labourPrice}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = InkDark, fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }

                    val p = partsInput.toIntOrNull() ?: 0
                    val l = labourInput.toIntOrNull() ?: 0
                    val t = taxInput.toIntOrNull() ?: 0
                    val gross = p + l
                    val visitAdj = if (adjustVisitCharge && gross > 0) minOf(visitBase, gross) else 0
                    val subtotalAfterVisit = (gross - visitAdj).coerceAtLeast(0)
                    val total = subtotalAfterVisit + t
                    val commAmt = (total * commissionPercent) / 100
                    val partnerNet = (total - commAmt).coerceAtLeast(0)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = partsInput,
                            onValueChange = { partsInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Parts ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("wf_parts_input")
                        )
                        OutlinedTextField(
                            value = labourInput,
                            onValueChange = { labourInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Labour ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("wf_labour_input")
                        )
                        OutlinedTextField(
                            value = taxInput,
                            onValueChange = { taxInput = it.filter(Char::isDigit).take(5) },
                            label = { Text("Tax ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("wf_tax_input")
                        )
                    }

                    // Visit Charge Adjustment toggle & Commission breakdown card
                    Surface(
                        color = EmeraldPrimary.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Adjust Visit Charge (-₹$visitBase)",
                                        style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Deduct visit fee from final estimate when work proceeds",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                                    )
                                }
                                Switch(
                                    checked = adjustVisitCharge,
                                    onCheckedChange = { adjustVisitCharge = it },
                                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary, checkedThumbColor = PureWhite),
                                    modifier = Modifier.testTag("wf_visit_adjust_switch")
                                )
                            }
                            HorizontalDivider(thickness = 1.dp, color = BorderSoft)
                            PricingRow("Gross Work (Parts + Labour)", "₹$gross", InkDark)
                            if (visitAdj > 0) {
                                PricingRow("Visit Charge Adjusted", "-₹$visitAdj", EmeraldPrimary, bold = true)
                            }
                            if (t > 0) {
                                PricingRow("Taxes / GST", "+₹$t", InkDark)
                            }
                            PricingRow("Customer Payable Estimate", "₹$total", InkDark, bold = true)
                            HorizontalDivider(thickness = 1.dp, color = BorderSoft)
                            PricingRow("Platform Commission ($commissionPercent%)", "-₹$commAmt", MistText)
                            PricingRow("Your Partner Net Earning", "₹$partnerNet", EmeraldPrimary, bold = true)
                        }
                    }

                    OutlinedTextField(
                        value = estimateNoteInput,
                        onValueChange = { estimateNoteInput = it },
                        label = { Text("Quotation Note (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    SlideToActionButton(
                        text = "Slide to Send Estimate • ₹$total →",
                        disabledText = if (diagnosisInput.isBlank()) "Enter Diagnosis Summary First" else "Enter Valid Estimate Amount",
                        enabled = !isBusy && diagnosisInput.isNotBlank() && total > 0,
                        isBusy = isBusy,
                        onSlideComplete = {
                            actions.onGenerateEstimate(
                                diagnosisInput,
                                activeCard?.id.orEmpty(),
                                activeCard?.issueTitle.orEmpty(),
                                p,
                                l,
                                visitAdj,
                                t,
                                commissionPercent,
                                estimateNoteInput
                            )
                        },
                        modifier = Modifier.testTag("wf_slide_send_estimate")
                    )
                }

                WorkflowStage.ESTIMATE_GENERATED -> {
                    Surface(
                        color = PauseAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PauseAmber.copy(alpha = 0.30f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Estimate ₹${job.estimateTotal} sent (${job.estimateIssueTitle.ifBlank { job.serviceName }}). Waiting for customer to Approve or Reject in the ARU User app.",
                            style = MaterialTheme.typography.bodySmall.copy(color = PauseAmber, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                WorkflowStage.ESTIMATE_APPROVED -> {
                    Button(
                        onClick = actions.onStartRepair,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_start_repair_button")
                    ) {
                        Text("Customer Approved • Start Repair", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.JOB_IN_PROGRESS, WorkflowStage.JOB_RESUMED -> {
                    if (!showPauseForm) {
                        Text("Material Availability Check: Are spare parts available?", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showPauseForm = true },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PauseAmber),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("wf_material_unavailable_button")
                            ) {
                                Icon(Icons.Rounded.PauseCircle, contentDescription = null, tint = PauseAmber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("No • Pause Job", color = PauseAmber, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = actions.onMarkWorkCompleted,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("wf_work_completed_button")
                            ) {
                                Text("Yes • Complete", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = pauseReason,
                            onValueChange = { pauseReason = it },
                            label = { Text("Missing Part / Pause Reason") },
                            placeholder = { Text("e.g. Original 15.6 FHD panel out of stock") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("wf_pause_reason_input")
                        )
                        OutlinedTextField(
                            value = pauseDays,
                            onValueChange = { pauseDays = it.filter(Char::isDigit).take(2) },
                            label = { Text("Expected Days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showPauseForm = false },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Back", color = InkDark)
                            }
                            Button(
                                onClick = {
                                    actions.onPauseForMaterial(pauseReason, (pauseDays.toIntOrNull() ?: 2).coerceAtLeast(1))
                                    showPauseForm = false
                                },
                                enabled = !isBusy && pauseReason.isNotBlank(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PauseAmber),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("wf_confirm_pause_button")
                            ) {
                                Text("Pause Job", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                WorkflowStage.JOB_PAUSED -> {
                    Surface(
                        color = PauseAmber.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Paused: ${job.materialPausedReason} (Expected: ${job.materialExpectedDays} day${if (job.materialExpectedDays == 1) "" else "s"})",
                            style = MaterialTheme.typography.bodySmall.copy(color = PauseAmber, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Button(
                        onClick = actions.onMarkMaterialAvailable,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_material_available_button")
                    ) {
                        Text("Mark Material Available", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.LOCATION_VERIFIED_AGAIN -> {
                    Button(
                        onClick = actions.onResumeJob,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_resume_job_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = PureWhite)
                        Spacer(Modifier.width(6.dp))
                        Text("Resume Job", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.WORK_COMPLETED -> {
                    Text("Upload Part, Repair & Completion Proof Photos", style = MaterialTheme.typography.titleSmall)
                    if (pickedProofUris.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(pickedProofUris) { uri ->
                                Box {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Selected proof photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(70.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.7f))
                                            .clickable { pickedProofUris = pickedProofUris.filterNot { it == uri } },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = PureWhite, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = proofNoteInput,
                        onValueChange = { proofNoteInput = it },
                        label = { Text("Completion note (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = "Add proof photo", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Photos", color = InkDark)
                        }
                        Button(
                            onClick = {
                                actions.onUploadWorkProof(pickedProofUris, job.proofImageUrls, proofNoteInput)
                            },
                            enabled = !isBusy && (pickedProofUris.isNotEmpty() || job.proofImageUrls.isNotEmpty()),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("wf_upload_proof_button")
                        ) {
                            Text(if (isBusy) "Uploading..." else "Save Proof", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                WorkflowStage.PROOF_UPLOADED -> {
                    val sub = invoiceSubInput.toIntOrNull() ?: 0
                    val tax = invoiceTaxInput.toIntOrNull() ?: 0
                    val total = sub + tax
                    val appliedVisitAdj = if (job.visitChargeAdjusted > 0) job.visitChargeAdjusted else 0
                    val commAmt = (total * commissionPercent) / 100
                    val partnerNet = (total - commAmt).coerceAtLeast(0)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = invoiceSubInput,
                            onValueChange = { invoiceSubInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Net Subtotal ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = invoiceTaxInput,
                            onValueChange = { invoiceTaxInput = it.filter(Char::isDigit).take(5) },
                            label = { Text("Taxes ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, BorderSoft),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (appliedVisitAdj > 0) {
                                PricingRow("Visit Charge Adjusted", "-₹$appliedVisitAdj", EmeraldPrimary, bold = true)
                            }
                            PricingRow("Invoice Total", "₹$total", InkDark, bold = true)
                            PricingRow("Platform Commission ($commissionPercent%)", "-₹$commAmt", MistText)
                            PricingRow("Your Partner Net", "₹$partnerNet", EmeraldPrimary, bold = true)
                        }
                    }
                    Button(
                        onClick = { actions.onGenerateInvoice(sub, tax, total, appliedVisitAdj, commissionPercent) },
                        enabled = !isBusy && total > 0,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_generate_invoice_button")
                    ) {
                        Text("Generate & Share Invoice (₹$total)", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.INVOICE_GENERATED -> {
                    Text("Collect Payment (₹${if (job.invoiceTotal > 0) job.invoiceTotal else job.price})", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("ONLINE" to "Online Payment", "CASH" to "Cash Payment").forEach { (code, label) ->
                            val selected = selectedPayMethod == code
                            Surface(
                                color = if (selected) InkDark else Color(0xFFF3F4F6),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) InkDark else BorderSoft),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { selectedPayMethod = code }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(label, style = MaterialTheme.typography.labelMedium.copy(color = if (selected) PureWhite else InkDark, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { actions.onConfirmPayment(selectedPayMethod) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_confirm_payment_button")
                    ) {
                        Text("Payment Received ($selectedPayMethod)", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.PAYMENT_RECEIVED -> {
                    Button(
                        onClick = { actions.onCloseJob(job.paymentMethodCollected.ifBlank { "ONLINE" }) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_close_job_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite)
                        Spacer(Modifier.width(8.dp))
                        Text("Close Job (Completed)", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.JOB_CLOSED -> {
                    Surface(
                        color = EmeraldPrimary.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Job Closed • Successful Completion",
                                style = MaterialTheme.typography.labelLarge.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                WorkflowStage.ESTIMATE_REJECTED, WorkflowStage.JOB_CLOSED_REJECTED -> {
                    Surface(
                        color = RejectRed.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, RejectRed.copy(alpha = 0.30f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = RejectRed)
                                Text(
                                    "Closed — Estimate Rejected",
                                    style = MaterialTheme.typography.labelLarge.copy(color = RejectRed, fontWeight = FontWeight.Bold)
                                )
                            }
                            if (job.rejectionReason.isNotBlank()) {
                                Text(
                                    "Reason: ${EstimateRejectionReasons.labelFor(job.rejectionReason)}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkDark, fontWeight = FontWeight.SemiBold)
                                )
                            }
                            if (job.rejectionRemarks.isNotBlank()) {
                                Text(
                                    "Remarks: ${job.rejectionRemarks}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MistText)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PricingRow(label: String, value: String, valueColor: Color, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = MistText,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                color = valueColor,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
            )
        )
    }
}

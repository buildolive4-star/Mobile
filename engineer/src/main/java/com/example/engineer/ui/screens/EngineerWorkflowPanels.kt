package com.example.engineer.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.engineer.model.EngineerBooking
import com.example.engineer.model.EstimateRejectionReasons
import com.example.engineer.model.WorkflowStage
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.VibrantOrange

private val RejectRed = Color(0xFFDC2626)
private val PauseAmber = Color(0xFFD97706)

data class EngineerWorkflowActions(
    val onAcceptJob: () -> Unit,
    val onVerifyLocation: (distanceMeters: Double, isReverify: Boolean, enforce600m: Boolean) -> Unit,
    val onRequestArrival: () -> Unit,
    val onVerifyOtp: (String) -> Unit,
    val onSaveDiagnosis: (String) -> Unit,
    val onGenerateEstimate: (parts: Int, labour: Int, tax: Int, note: String) -> Unit,
    val onStartRepair: () -> Unit,
    val onPauseForMaterial: (reason: String, expectedDays: Int) -> Unit,
    val onMarkMaterialAvailable: () -> Unit,
    val onResumeJob: () -> Unit,
    val onMarkWorkCompleted: () -> Unit,
    val onUploadWorkProof: (uris: List<Uri>, existingUrls: List<String>, note: String) -> Unit,
    val onGenerateInvoice: (subtotal: Int, tax: Int, total: Int) -> Unit,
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

private fun stageRank(stage: WorkflowStage): Int = when (stage) {
    WorkflowStage.ASSIGNED -> 0
    WorkflowStage.ACCEPTED -> 1
    WorkflowStage.LOCATION_VERIFIED -> 2
    WorkflowStage.OTP_VERIFIED -> 3
    WorkflowStage.DIAGNOSIS -> 4
    WorkflowStage.ESTIMATE_GENERATED -> 5
    WorkflowStage.ESTIMATE_APPROVED -> 6
    WorkflowStage.ESTIMATE_REJECTED -> 6
    WorkflowStage.JOB_CLOSED_REJECTED -> 6
    WorkflowStage.JOB_IN_PROGRESS -> 7
    WorkflowStage.JOB_PAUSED -> 7
    WorkflowStage.MATERIAL_AVAILABLE -> 7
    WorkflowStage.LOCATION_VERIFIED_AGAIN -> 7
    WorkflowStage.JOB_RESUMED -> 7
    WorkflowStage.WORK_COMPLETED -> 8
    WorkflowStage.PROOF_UPLOADED -> 9
    WorkflowStage.INVOICE_GENERATED -> 10
    WorkflowStage.PAYMENT_RECEIVED -> 11
    WorkflowStage.JOB_CLOSED -> 12
}

@Composable
fun WorkflowStepperCard(job: EngineerBooking) {
    val current = job.stageEnum
    val isRejected = current == WorkflowStage.JOB_CLOSED_REJECTED || current == WorkflowStage.ESTIMATE_REJECTED
    val rank = stageRank(current)

    val steps = listOf(
        0 to "Assigned",
        1 to "Accepted",
        2 to "Location Verified (600m)",
        3 to "Customer OTP Verified",
        4 to "Appliance Diagnosis",
        5 to "Estimate Generated",
        6 to "Customer Approval",
        7 to "Job In Progress",
        8 to "Work Completed",
        9 to "Proof Uploaded",
        10 to "Invoice Generated",
        11 to "Payment Received",
        12 to "Job Closed"
    )

    EngineerCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Partner Job Workflow", style = MaterialTheme.typography.titleSmall)
                Surface(
                    color = when {
                        isRejected -> RejectRed.copy(alpha = 0.12f)
                        current == WorkflowStage.JOB_PAUSED -> PauseAmber.copy(alpha = 0.14f)
                        current == WorkflowStage.JOB_CLOSED -> EmeraldPrimary.copy(alpha = 0.12f)
                        else -> Color(0xFFF1F1F3)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = current.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = when {
                                isRejected -> RejectRed
                                current == WorkflowStage.JOB_PAUSED -> PauseAmber
                                current == WorkflowStage.JOB_CLOSED -> EmeraldPrimary
                                else -> InkDark
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (isRejected) {
                Surface(
                    color = RejectRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, RejectRed.copy(alpha = 0.30f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, tint = RejectRed, modifier = Modifier.size(18.dp))
                            Text(
                                "JOB CLOSED — ESTIMATE REJECTED",
                                style = MaterialTheme.typography.labelMedium.copy(color = RejectRed, fontWeight = FontWeight.Bold)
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
                                style = MaterialTheme.typography.bodySmall.copy(color = InkDark)
                            )
                        }
                        Text(
                            "Separate closure outcome — no repair authorized.",
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                        )
                    }
                }
            } else {
                steps.forEachIndexed { idx, (stepIdx, label) ->
                    val done = rank > stepIdx || (current == WorkflowStage.JOB_CLOSED && stepIdx == 12)
                    val active = rank == stepIdx && current != WorkflowStage.JOB_CLOSED
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            done -> EmeraldPrimary
                                            active && current == WorkflowStage.JOB_PAUSED -> PauseAmber
                                            active -> InkDark
                                            else -> BorderSoft
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(12.dp))
                                } else if (active) {
                                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(PureWhite))
                                }
                            }
                            if (idx < steps.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(14.dp)
                                        .background(if (done) EmeraldPrimary.copy(alpha = 0.55f) else BorderSoft)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = when {
                                        done -> EmeraldPrimary
                                        active -> InkDark
                                        else -> MistText
                                    },
                                    fontWeight = if (done || active) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            if (stepIdx == 2 && job.locationVerifiedDistanceM > 0.0) {
                                Text(
                                    "Verified at ${job.locationVerifiedDistanceM.toInt()}m radius",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontSize = 10.sp)
                                )
                            }
                            if (stepIdx == 7 && current in listOf(
                                    WorkflowStage.JOB_PAUSED,
                                    WorkflowStage.MATERIAL_AVAILABLE,
                                    WorkflowStage.LOCATION_VERIFIED_AGAIN,
                                    WorkflowStage.JOB_RESUMED
                                )
                            ) {
                                Surface(
                                    color = PauseAmber.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.padding(top = 3.dp)
                                ) {
                                    Text(
                                        text = when (current) {
                                            WorkflowStage.JOB_PAUSED -> "Paused: ${job.materialPausedReason} (~${job.materialExpectedDays}d)"
                                            WorkflowStage.MATERIAL_AVAILABLE -> "Material Available • Re-verify 600m GPS"
                                            WorkflowStage.LOCATION_VERIFIED_AGAIN -> "Location Re-Verified • Ready to Resume"
                                            else -> "Job Resumed • Continuing Repair"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = PauseAmber,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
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
                        Text("Estimate / Quotation", style = MaterialTheme.typography.titleSmall)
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
                    Text("Parts: ₹${job.estimatePartsCost}  •  Labour: ₹${job.estimateLabourCost}  •  Tax: ₹${job.estimateTax}", style = MaterialTheme.typography.bodySmall)
                    Text("Total Estimate: ₹${job.estimateTotal}", style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold))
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
                    Text("Final Payable: ₹${job.invoiceTotal}", style = MaterialTheme.typography.labelLarge.copy(color = InkDark, fontWeight = FontWeight.Bold))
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
    actions: EngineerWorkflowActions
) {
    val context = LocalContext.current
    val stage = job.stageEnum
    var otpInput by remember(job.bookingId) { mutableStateOf("") }
    var diagnosisInput by remember(job.bookingId, job.diagnosisNote) { mutableStateOf(job.diagnosisNote) }
    var partsInput by remember(job.bookingId) {
        mutableStateOf(if (job.estimatePartsCost > 0) job.estimatePartsCost.toString() else "")
    }
    var labourInput by remember(job.bookingId) {
        mutableStateOf(if (job.estimateLabourCost > 0) job.estimateLabourCost.toString() else (job.price.takeIf { it > 0 }?.toString() ?: "499"))
    }
    var taxInput by remember(job.bookingId) {
        mutableStateOf(if (job.estimateTax > 0) job.estimateTax.toString() else "0")
    }
    var estimateNoteInput by remember(job.bookingId) { mutableStateOf(job.estimateNote) }
    var showPauseForm by remember(job.bookingId, stage) { mutableStateOf(false) }
    var pauseReason by remember(job.bookingId) { mutableStateOf(job.materialPausedReason) }
    var pauseDays by remember(job.bookingId) { mutableStateOf(if (job.materialExpectedDays > 0) job.materialExpectedDays.toString() else "2") }
    var pickedProofUris by remember(job.bookingId) { mutableStateOf<List<Uri>>(emptyList()) }
    var proofNoteInput by remember(job.bookingId) { mutableStateOf(job.proofNote) }
    var invoiceSubInput by remember(job.bookingId, job.estimateTotal) {
        val base = if (job.estimatePartsCost + job.estimateLabourCost > 0) job.estimatePartsCost + job.estimateLabourCost else job.price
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

    EngineerCard(modifier = Modifier.fillMaxWidth(), borderAccent = InkDark) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "CURRENT STEP • ${stage.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MistText,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            )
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
                        !hasPin -> "Manual customer address (no GPS pin). Verify arrival at doorstep to request OTP."
                        !hasLocationPermission -> "GPS permission needed to check 600m radius."
                        distNow == null -> "Acquiring GPS coordinates — tap Refresh GPS below."
                        else -> "Current distance: ${distNow.toInt()}m (Required: ≤ 600m)"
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
                                    distanceHint = "Grant GPS permission, then tap Verify Location."
                                } else {
                                    val d = computeDistanceMeters(context, currentCoords, job.customerLat, job.customerLng)
                                    if (d == null) {
                                        onRequestGpsFix()
                                        distanceHint = "Fetching GPS fix — wait 2 seconds and tap Verify again."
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
                                    !hasPin && isReverify -> "Re-Verify Doorstep Arrival"
                                    !hasPin -> "Verify Doorstep Arrival"
                                    isReverify -> "Re-Verify Location (600m)"
                                    else -> "Verify Location (600m)"
                                },
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                WorkflowStage.LOCATION_VERIFIED -> {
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

                WorkflowStage.OTP_VERIFIED -> {
                    OutlinedTextField(
                        value = diagnosisInput,
                        onValueChange = { diagnosisInput = it },
                        label = { Text("Appliance / Laptop Diagnosis Report") },
                        placeholder = { Text("e.g. Display flex cable damaged; panel replacement required") },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("wf_diagnosis_input")
                    )
                    Button(
                        onClick = { actions.onSaveDiagnosis(diagnosisInput) },
                        enabled = !isBusy && diagnosisInput.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_save_diagnosis_button")
                    ) {
                        Text("Save Diagnosis", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.DIAGNOSIS -> {
                    val p = partsInput.toIntOrNull() ?: 0
                    val l = labourInput.toIntOrNull() ?: 0
                    val t = taxInput.toIntOrNull() ?: 0
                    val total = p + l + t
                    Text("Generate Quotation (Total: ₹$total)", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = partsInput,
                            onValueChange = { partsInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Parts ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = labourInput,
                            onValueChange = { labourInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Labour ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = taxInput,
                            onValueChange = { taxInput = it.filter(Char::isDigit).take(5) },
                            label = { Text("Tax ₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = estimateNoteInput,
                        onValueChange = { estimateNoteInput = it },
                        label = { Text("Quotation Note (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { actions.onGenerateEstimate(p, l, t, estimateNoteInput) },
                        enabled = !isBusy && total > 0,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wf_send_estimate_button")
                    ) {
                        Text("Send Estimate (₹$total) for Approval", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                WorkflowStage.ESTIMATE_GENERATED -> {
                    Surface(
                        color = PauseAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PauseAmber.copy(alpha = 0.30f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Estimate ₹${job.estimateTotal} sent. Waiting for customer to Approve or Reject in the ARU User app.",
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = invoiceSubInput,
                            onValueChange = { invoiceSubInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Subtotal ₹") },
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
                    Button(
                        onClick = { actions.onGenerateInvoice(sub, tax, total) },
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
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, tint = RejectRed)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Closed — Estimate Rejected",
                                style = MaterialTheme.typography.labelLarge.copy(color = RejectRed, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.engineer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engineer.model.EngineerUiState
import com.example.engineer.ui.components.SectionHeading
import com.example.engineer.ui.components.StatusPill
import com.example.engineer.ui.theme.CoralAlert
import com.example.engineer.ui.theme.ElectricBlue
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.EngineerCard
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.SlateMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EngineerCallsTab(
    state: EngineerUiState,
    onAcceptCall: (String) -> Unit,
    onDeclineOrEndCall: (String, String) -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeading(
                title = "WebRTC Calls",
                subtitle = "Direct audio calls from ARU Users & Admin"
            )
        }

        if (state.activeCalls.isNotEmpty()) {
            items(state.activeCalls, key = { "active_${it.callId}" }) { call ->
                val isCaller = call.callerUid == state.uid
                EngineerCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderAccent = EmeraldPrimary
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.CallReceived, contentDescription = null, tint = EmeraldPrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isCaller) call.expertName else call.callerName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text("Live WebRTC Audio Call", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusPill(label = call.status, color = EmeraldPrimary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isCaller && call.status == "RINGING") {
                                Button(
                                    onClick = { onAcceptCall(call.callId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("calls_accept_${call.callId}")
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Answer", color = PureWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onDeclineOrEndCall(
                                        call.callId,
                                        if (call.status == "RINGING") "DECLINED" else "ENDED"
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("calls_end_${call.callId}")
                            ) {
                                Icon(Icons.Rounded.CallEnd, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (call.status == "RINGING") "Decline" else "End", color = CoralAlert, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (state.recentCalls.isEmpty()) {
            item {
                EngineerCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(30.dp))
                        Text("No calls yet", style = MaterialTheme.typography.titleSmall)
                        Text("User ya Admin call karenge to yahan ring hoga.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            item {
                Text("Call History", style = MaterialTheme.typography.titleSmall)
            }
            items(state.recentCalls, key = { it.callId }) { call ->
                val isCaller = call.callerUid == state.uid
                val color = when (call.status) {
                    "ACCEPTED" -> EmeraldPrimary
                    "RINGING" -> ElectricBlue
                    else -> SlateMuted
                }
                EngineerCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCaller) call.expertName else call.callerName,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (call.updatedAtMillis > 0L) formatter.format(Date(call.updatedAtMillis)) else "Recent",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        StatusPill(label = call.status, color = color)
                    }
                }
            }
        }
    }
}

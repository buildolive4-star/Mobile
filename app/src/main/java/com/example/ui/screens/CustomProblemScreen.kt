package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange
import com.example.viewmodel.FixoraUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomProblemScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onSubmitCustomProblem: (
        selectedProblems: List<String>,
        description: String,
        photoUris: List<String>,
        laptopName: String
    ) -> Unit
) {
    BackHandler(onBack = onBack)
    var laptopName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedProblems = remember { mutableStateListOf<String>() }
    val photoUris = remember { mutableStateListOf<String>() }

    val problemChoices = remember(state.dynamicProblems, state.problems) {
        val base = if (state.dynamicProblems.isNotEmpty()) {
            state.dynamicProblems.map { it.title }
        } else {
            state.problems.map { it.kind.label }
        }
        (base + "Custom").distinct()
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        val merged = (photoUris + uris.map { it.toString() }).distinct().take(4)
        photoUris.clear()
        photoUris.addAll(merged)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "Custom Problem",
            subtitle = "Upload 1–4 photos & describe your laptop issue",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(ElectricBlue, PurpleAccent, SoftPink)))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Build, contentDescription = "Custom repair", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Custom Issue Assessment",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Our engineers review your photos & confirm quote",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.9f))
                                )
                            }
                        }
                        Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = "₹${state.customProblemFee}",
                                style = MaterialTheme.typography.titleMedium.copy(color = PurpleAccent, fontWeight = FontWeight.Black),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = PurpleAccent) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Select Laptop Problem(s)",
                            style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            problemChoices.forEach { label ->
                                val picked = label in selectedProblems
                                Surface(
                                    color = if (picked) PurpleAccent else Color(0xFFF3F5FA),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (picked) PurpleAccent else GlassBorder),
                                    shadowElevation = if (picked) 4.dp else 0.dp,
                                    modifier = Modifier
                                        .testTag("custom_problem_chip_$label")
                                        .clickable {
                                            if (picked) selectedProblems.remove(label)
                                            else selectedProblems.add(label)
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (picked) PureWhiteInk else PremiumWhite,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = ElectricBlue) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = laptopName,
                            onValueChange = { laptopName = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_problem_laptop_input"),
                            label = { Text("Laptop Model / Brand") },
                            placeholder = { Text("e.g., HP Pavilion 15, MacBook Air M2", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF7F8FC),
                                unfocusedContainerColor = Color(0xFFF7F8FC),
                                focusedBorderColor = ElectricBlue,
                                unfocusedBorderColor = GlassBorder
                            )
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_problem_desc_input"),
                            label = { Text("Describe Problem") },
                            placeholder = { Text("Tell us what happened, flickering, liquid spill, noise...", style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)) },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF7F8FC),
                                unfocusedContainerColor = Color(0xFFF7F8FC),
                                focusedBorderColor = ElectricBlue,
                                unfocusedBorderColor = GlassBorder
                            )
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), highlightAccent = VibrantOrange) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Attach Photos (1–4)",
                            style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = VibrantOrange.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, VibrantOrange.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("custom_problem_add_photos_button")
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add photos", tint = VibrantOrange, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Add (${photoUris.size}/4)",
                                        style = MaterialTheme.typography.labelLarge.copy(color = VibrantOrange, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(photoUris) { idx, uri ->
                                    Box(modifier = Modifier.size(56.dp)) {
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = "Issue photo ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.72f))
                                                .clickable { photoUris.remove(uri) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Razorpay online gateway integration is pending — request goes straight to ARU Admin for verification & confirmation.",
                    style = MaterialTheme.typography.labelSmall.copy(color = MistText)
                )
            }
        }

        Surface(color = Color.White, shadowElevation = 12.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        val chosen = if (selectedProblems.isEmpty()) listOf("Custom") else selectedProblems.toList()
                        onSubmitCustomProblem(chosen, description, photoUris.toList(), laptopName)
                        onBack()
                    },
                    enabled = !state.isSubmittingBooking && (description.isNotBlank() || selectedProblems.isNotEmpty() || photoUris.isNotEmpty()),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("custom_problem_submit_button")
                ) {
                    Text(
                        text = if (state.isSubmittingBooking) "Uploading & Sending..." else "Submit Request • ₹${state.customProblemFee} (Razorpay Ready)",
                        style = MaterialTheme.typography.titleSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

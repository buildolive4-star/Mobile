package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.QuickCategoryItem
import com.example.ui.components.AruStickerMapper
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.glossyShineSweep
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.viewmodel.FixoraUiState

/**
 * Full-screen grid displaying EVERY Quick Repair Category uploaded in ARU Admin
 * with tactile 3D raised cards and the "Can't find your issue?" 3D CTA right at the top.
 */
@Composable
fun AllCategoriesScreen(
    state: FixoraUiState,
    onBack: () -> Unit,
    onCategoryClick: (QuickCategoryItem) -> Unit,
    onOpenCustomProblem: () -> Unit
) {
    BackHandler(onBack = onBack)

    val displayItems = remember(state.quickCategories) {
        if (state.quickCategories.isNotEmpty()) state.quickCategories
        else AruStickerMapper.defaultQuickShowcase.mapIndexed { idx, (label, _) ->
            QuickCategoryItem(
                id = "showcase_$idx",
                name = label,
                subtitle = "Book expert service",
                iconUrl = "",
                targetKind = label.uppercase()
            )
        }
    }
    val rows = remember(displayItems) { displayItems.chunked(2) }

    Column(modifier = Modifier.fillMaxSize()) {
        FixoraTopBar(
            title = "All Repair Categories",
            subtitle = "${displayItems.size} categories available",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Moved to the top per user request — raised 3D button immediately reachable
            item {
                FixoraPrimaryButton(
                    text = "Can't find your issue? Custom Problem",
                    onClick = onOpenCustomProblem,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "all_categories_custom_cta"
                )
            }

            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { cat ->
                        BigCategoryCard(
                            item = cat,
                            onClick = { onCategoryClick(cat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Tactile 3D raised category card with solid bottom extrusion lip, glossy image bezel,
 * and physical press-down bounce. Image fills the upper ~68% portion.
 */
@Composable
fun BigCategoryCard(
    item: QuickCategoryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val cardHeight = if (compact) 138.dp else 178.dp
    val lipDp = if (compact) 4.dp else 5.dp
    val corner = RoundedCornerShape(if (compact) 18.dp else 22.dp)
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressY by animateFloatAsState(
        targetValue = if (pressed) with(density) { (lipDp * 0.78f).toPx() } else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 620f),
        label = "cat_3d_press"
    )

    Box(modifier = modifier.height(cardHeight + lipDp)) {
        // 3D Bottom Extrusion Lip
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .align(Alignment.BottomCenter),
            shape = corner,
            color = Color(0xFF7B67C2).copy(alpha = 0.36f),
            shadowElevation = if (pressed) 2.dp else 10.dp
        ) {}

        // Raised Frosted 3D Card Face
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .align(Alignment.TopCenter)
                .graphicsLayer { translationY = pressY }
                .testTag("big_cat_${item.id}")
                .clickable(
                    interactionSource = interaction,
                    indication = androidx.compose.material3.ripple(color = PurpleAccent.copy(alpha = 0.16f)),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                ),
            shape = corner,
            color = Color(0xE8FFFFFF),
            shadowElevation = 0.dp,
            border = BorderStroke(
                1.5.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White,
                        PurpleAccent.copy(alpha = 0.32f),
                        SoftPink.copy(alpha = 0.30f)
                    )
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.72f),
                                Color(0xFFF6F2FF).copy(alpha = 0.40f)
                            )
                        )
                    )
                    .glossyShineSweep(durationMs = 3400, maxAlpha = 0.36f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (compact) 0.72f else 0.68f)
                        .padding(if (compact) 5.dp else 7.dp)
                        .clip(RoundedCornerShape(if (compact) 13.dp else 16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFF3ECFF), Color(0xFFEAF3FF))
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.9f), ElectricBlue.copy(alpha = 0.22f))
                            ),
                            RoundedCornerShape(if (compact) 13.dp else 16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.iconUrl.isNotBlank()) {
                        AsyncImage(
                            model = item.iconUrl,
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(AruStickerMapper.forKeyword("${item.name} ${item.targetKind}")),
                            contentDescription = item.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (compact) 2.dp else 4.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (compact) 0.28f else 0.32f)
                        .padding(horizontal = if (compact) 5.dp else 8.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.name,
                        style = if (compact) {
                            MaterialTheme.typography.labelSmall.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            MaterialTheme.typography.labelLarge.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        },
                        maxLines = if (compact) 2 else 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (!compact && item.subtitle.isNotBlank()) {
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MistText
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.QuickCategoryItem
import com.example.ui.components.AruStickerMapper
import com.example.ui.components.FixoraTopBar
import com.example.ui.components.tactileClickable
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.viewmodel.FixoraUiState

/**
 * Full-screen grid displaying EVERY Quick Repair Category uploaded in ARU Admin
 * (plus ARU's 3D sticker showcase when Admin hasn't populated categories yet).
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.65f)),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("all_categories_custom_cta")
                        .tactileClickable(scaleDown = 0.96f, strongHaptic = true, onClick = onOpenCustomProblem)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(PurpleAccent, SoftPink, ElectricBlue)))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Can't find your issue? Submit Custom Problem →",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Large visual category card where the image fills the upper ~68% portion
 * and crisp category title text sits neatly in the lower ~32%.
 */
@Composable
fun BigCategoryCard(
    item: QuickCategoryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier
            .height(if (compact) 138.dp else 176.dp)
            .testTag("big_cat_${item.id}")
            .tactileClickable(scaleDown = 0.95f, strongHaptic = true, onClick = onClick),
        shape = RoundedCornerShape(if (compact) 18.dp else 22.dp),
        color = Color(0xFCFFFFFF),
        shadowElevation = if (compact) 6.dp else 8.dp,
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(
                    PurpleAccent.copy(alpha = 0.28f),
                    Color.White,
                    SoftPink.copy(alpha = 0.24f)
                )
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Upper ~70% (compact) / ~68% (full) dedicated to large crisp image / 3D sticker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (compact) 0.72f else 0.68f)
                    .padding(if (compact) 5.dp else 6.dp)
                    .clip(RoundedCornerShape(if (compact) 13.dp else 16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFF3ECFF), Color(0xFFEAF3FF))
                        )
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
            // Lower compact crisp title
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
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        MaterialTheme.typography.labelLarge.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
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

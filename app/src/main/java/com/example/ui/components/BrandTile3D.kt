package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PhoneBrand
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite

@Composable
fun BrandTile3D(
    brand: PhoneBrand,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
        label = "brand_press"
    )
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .width(106.dp)
            .height(114.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isSelected) 12.dp else 7.dp,
                shape = shape,
                ambientColor = Color(0xFFA0B8E0).copy(alpha = 0.4f),
                spotColor = brand.accentColor.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        if (isSelected) brand.accentColor.copy(alpha = 0.14f) else Color(0xFFF3F7FE)
                    )
                )
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) ElectricBlue else GlassBorder,
                shape = shape
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(brand.accentColor.copy(alpha = if (isSelected) 0.20f else 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.30f),
                        radius = size.width * 0.58f
                    ),
                    radius = size.width * 0.58f,
                    center = Offset(size.width * 0.5f, size.height * 0.30f)
                )
            }
            .testTag("brand_tile_${brand.id}")
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = brand.accentColor.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                brand.accentColor.copy(alpha = 0.20f),
                                Color(0xFFEDF3FC)
                            )
                        )
                    )
                    .border(1.dp, brand.accentColor.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = brand.monogram,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = brand.name,
                style = MaterialTheme.typography.titleSmall.copy(color = PremiumWhite),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${brand.modelCount} models",
                style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                maxLines = 1
            )
        }
    }
}

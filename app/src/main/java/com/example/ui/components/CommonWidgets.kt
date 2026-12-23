package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent

@Composable
fun FixoraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Rounded.ArrowForward,
    enabled: Boolean = true,
    testTag: String = "primary_cta_button"
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val lipPx = androidx.compose.ui.platform.LocalDensity.current.run { 5.dp.toPx() }
    val pressY by animateFloatAsState(
        targetValue = if (pressed && enabled) lipPx * 0.78f else 0f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 620f),
        label = "btn_3d_press_y"
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .height(57.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.48f }
    ) {
        // 3D Bottom Extrusion Lip
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.BottomCenter),
            shape = shape,
            color = Color(0xFF43168F),
            shadowElevation = if (enabled && !pressed) 12.dp else 3.dp
        ) {}

        // Raised 3D Candy-Gradient Top Face
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.TopCenter)
                .graphicsLayer { translationY = pressY }
                .testTag(testTag)
                .clickable(
                    enabled = enabled,
                    interactionSource = interaction,
                    indication = androidx.compose.material3.ripple(color = PureWhiteInk.copy(alpha = 0.25f)),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                    }
                ),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                1.4.dp,
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.25f))
                )
            ),
            shadowElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(ElectricBlue, PurpleAccent, Color(0xFFEC4899))
                        )
                    )
                    .then(if (enabled) Modifier.glossyShineSweep(durationMs = 2300, maxAlpha = 0.55f) else Modifier)
            ) {
                // Glossy specular top highlight bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.34f), Color.Transparent)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = PureWhiteInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = PureWhiteInk,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (trailingIcon != null) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            tint = PureWhiteInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FixoraGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    accentColor: Color = ElectricBlue,
    testTag: String = "glass_cta_button"
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val lipPx = androidx.compose.ui.platform.LocalDensity.current.run { 4.dp.toPx() }
    val pressY by animateFloatAsState(
        targetValue = if (pressed) lipPx * 0.78f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 620f),
        label = "gbtn_3d_y"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(modifier = modifier.height(54.dp)) {
        // 3D Bottom Lip
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .align(Alignment.BottomCenter),
            shape = shape,
            color = accentColor.copy(alpha = 0.34f),
            shadowElevation = if (pressed) 2.dp else 8.dp
        ) {}

        // Raised Glass Top Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .align(Alignment.TopCenter)
                .graphicsLayer { translationY = pressY }
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.96f), Color.White.copy(alpha = 0.80f))
                    )
                )
                .glossyShineSweep(durationMs = 2800, maxAlpha = 0.45f)
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White, accentColor.copy(alpha = 0.45f))
                    ),
                    shape = shape
                )
                .testTag(testTag)
                .clickable(
                    interactionSource = interaction,
                    indication = androidx.compose.material3.ripple(color = accentColor.copy(alpha = 0.16f)),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PremiumWhite,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FixoraTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 3D Raised Circular Back Button
        Box(modifier = Modifier.size(width = 48.dp, height = 52.dp)) {
            Surface(
                color = Color(0xFF8B7EC8).copy(alpha = 0.38f),
                shape = CircleShape,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.BottomCenter)
            ) {}
            Surface(
                color = Color(0xEEFFFFFF),
                shape = CircleShape,
                shadowElevation = 0.dp,
                border = BorderStroke(
                    1.5.dp,
                    Brush.verticalGradient(listOf(Color.White, Color(0xFFC4B5FD)))
                ),
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.TopCenter)
                    .clip(CircleShape)
                    .glossyShineSweep(durationMs = 3000, maxAlpha = 0.50f)
                    .testTag("top_bar_back_button")
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = PremiumWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        // 3D Raised Frosted Glass Title Pill
        Box(modifier = Modifier.weight(1f)) {
            Surface(
                color = Color(0xFF7C6BB8).copy(alpha = 0.25f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { translationY = 3.dp.toPx() }
            ) {}
            Surface(
                color = Color(0xC8FFFFFF),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.90f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(color = MistText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun FixoraSectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier = modifier.fillMaxWidth()) {
        // 3D Bottom Lip
        Surface(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = 4.dp.toPx() },
            shape = shape,
            color = Color(0xFF6D5AA8).copy(alpha = 0.30f),
            shadowElevation = 9.dp
        ) {}

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = Color(0xDCFFFFFF),
            shadowElevation = 0.dp,
            border = BorderStroke(
                1.5.dp,
                Brush.verticalGradient(
                    listOf(Color.White, ElectricBlue.copy(alpha = 0.28f), PurpleAccent.copy(alpha = 0.34f))
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.65f),
                                ElectricBlue.copy(alpha = 0.08f),
                                PurpleAccent.copy(alpha = 0.10f)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(36.dp)
                            .shadow(4.dp, RoundedCornerShape(50), ambientColor = PurpleAccent)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    listOf(ElectricBlue, PurpleAccent, Color(0xFFEC4899))
                                )
                            )
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .shadow(3.dp, RoundedCornerShape(50), ambientColor = PurpleAccent)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ElectricBlue, PurpleAccent)
                                    )
                                )
                                .border(0.8.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhiteInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 9.sp
                                ),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = PremiumWhite,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (actionLabel != null && onAction != null) {
                    // 3D Raised Action Pill Button
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .tactileClickable(scaleDown = 0.94f, strongHaptic = true, onClick = onAction),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF43168F),
                            modifier = Modifier
                                .height(36.dp)
                                .graphicsLayer { translationY = 3.dp.toPx() }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(actionLabel, style = MaterialTheme.typography.labelMedium.copy(color = Color.Transparent, fontWeight = FontWeight.Bold))
                                Spacer(Modifier.width(18.dp))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(ElectricBlue, PurpleAccent)))
                                    .glossyShineSweep(durationMs = 2400, maxAlpha = 0.52f)
                                    .padding(horizontal = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PureWhiteInk,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Spacer(Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = actionLabel,
                                    tint = PureWhiteInk,
                                    modifier = Modifier.size(15.dp)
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
fun RatingPill(rating: Double, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFFFFF4DE),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 4.dp,
        border = BorderStroke(1.2.dp, AmberHighlight.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Rating",
                tint = AmberHighlight,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = String.format("%.2f", rating),
                style = MaterialTheme.typography.labelMedium.copy(color = PremiumWhite, fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun GlowingTagChip(
    label: String,
    accent: Color = ElectricBlue,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        shadowElevation = 3.dp,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.38f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = accent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.15.sp
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FixoraLogoWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 36.dp else 44.dp)
                .shadow(8.dp, CircleShape, ambientColor = ElectricBlue.copy(alpha = 0.4f), spotColor = PurpleAccent.copy(alpha = 0.4f))
                .clip(CircleShape)
                .border(1.5.dp, Brush.linearGradient(listOf(Color(0xFFFDE047), ElectricBlue, PurpleAccent)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_aur_logo),
                contentDescription = "App logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = "ARU",
            style = (if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium).copy(
                color = PremiumWhite,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.0.sp
            )
        )
    }
}

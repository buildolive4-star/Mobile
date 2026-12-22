package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LaptopServiceKind
import com.example.model.QuickActionKind
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

@DrawableRes
fun drawableForLaptopService(kind: LaptopServiceKind): Int = when (kind) {
    LaptopServiceKind.SCREEN -> R.drawable.img_srv_screen_1797753898977
    LaptopServiceKind.KEYBOARD -> R.drawable.img_srv_keyboard_1797753897634
    LaptopServiceKind.BATTERY -> R.drawable.img_srv_battery_1797753897319
    LaptopServiceKind.MOTHERBOARD -> R.drawable.img_srv_motherboard_1797753898506
    LaptopServiceKind.CHARGING_PORT -> R.drawable.img_srv_port_1797753919653
    LaptopServiceKind.RAM_UPGRADE -> R.drawable.img_srv_ram_1797753922532
    LaptopServiceKind.SSD_UPGRADE -> R.drawable.img_srv_ssd_1797753921864
    LaptopServiceKind.WINDOWS_INSTALL -> R.drawable.img_laptop_splash_1797751493626
    LaptopServiceKind.CLEANING -> R.drawable.img_laptop_vault_1797751493860
    LaptopServiceKind.HINGE -> R.drawable.img_srv_screen_1797753898977
    LaptopServiceKind.FAN -> R.drawable.img_srv_fan_1797753923257
    LaptopServiceKind.OVERHEATING -> R.drawable.img_srv_fan_1797753923257
}

/**
 * Photorealistic 3D studio hardware image container for all laptop repair services.
 * Uses Admin-uploaded ImgBB URL when provided, falling back cleanly to bundled studio artwork.
 */
@Composable
fun LaptopServiceArtwork3D(
    kind: LaptopServiceKind,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    imageUrl: String = ""
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, shape, ambientColor = primaryColor.copy(alpha = 0.25f), spotColor = secondaryColor.copy(alpha = 0.25f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(primaryColor.copy(alpha = 0.14f), secondaryColor.copy(alpha = 0.20f))))
            .border(1.dp, Color.White.copy(alpha = 0.85f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            coil.compose.AsyncImage(
                model = imageUrl,
                contentDescription = kind.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(drawableForLaptopService(kind)),
                contentDescription = kind.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Glossy frosted translucent 3D badge for vibrant full-color Quick Action cards.
 */
@Composable
fun QuickActionIconBadge(
    kind: QuickActionKind,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (kind) {
        QuickActionKind.LAPTOP_REPAIR -> Icons.Rounded.LaptopMac
        QuickActionKind.COMPUTER_REPAIR -> Icons.Rounded.Computer
        QuickActionKind.SOFTWARE_INSTALL -> Icons.Rounded.Download
        QuickActionKind.DATA_RECOVERY -> Icons.Rounded.Storage
        QuickActionKind.VIRUS_REMOVAL -> Icons.Rounded.Security
        QuickActionKind.PERFORMANCE_BOOST -> Icons.Rounded.Speed
    }
    Box(
        modifier = modifier
            .size(40.dp)
            .shadow(6.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.18f))
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.14f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PureWhiteInk,
            modifier = Modifier.size(22.dp)
        )
    }
}

fun quickAccentForService(kind: LaptopServiceKind): Pair<Color, Color> = when (kind) {
    LaptopServiceKind.SCREEN -> ElectricBlue to NeonCyan
    LaptopServiceKind.KEYBOARD -> PurpleAccent to SoftPink
    LaptopServiceKind.BATTERY -> EmeraldSuccess to Color(0xFF10B981)
    LaptopServiceKind.MOTHERBOARD -> VibrantOrange to Color(0xFFF59E0B)
    LaptopServiceKind.CHARGING_PORT -> Color(0xFF1D4ED8) to ElectricBlue
    LaptopServiceKind.RAM_UPGRADE -> Color(0xFF059669) to NeonCyan
    LaptopServiceKind.SSD_UPGRADE -> NeonCyan to ElectricBlue
    LaptopServiceKind.WINDOWS_INSTALL -> ElectricBlue to PurpleAccent
    LaptopServiceKind.CLEANING -> EmeraldSuccess to Color(0xFF06B6D4)
    LaptopServiceKind.HINGE -> SoftPink to VibrantOrange
    LaptopServiceKind.FAN -> VibrantOrange to SoftPink
    LaptopServiceKind.OVERHEATING -> VibrantOrange to Color(0xFFEF4444)
}

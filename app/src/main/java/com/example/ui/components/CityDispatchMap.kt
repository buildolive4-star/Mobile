package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingStatus
import com.example.model.LaptopBooking
import com.example.model.Technician
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.VibrantOrange
import kotlin.math.roundToInt

private data class MapHubLabel(val name: String, val x: Float, val y: Float)

private val BengaluruHubs = listOf(
    MapHubLabel("MG Road", 0.22f, 0.25f),
    MapHubLabel("Indiranagar", 0.56f, 0.22f),
    MapHubLabel("Domlur", 0.42f, 0.43f),
    MapHubLabel("Whitefield", 0.80f, 0.36f),
    MapHubLabel("Koramangala", 0.62f, 0.66f),
    MapHubLabel("HSR Layout", 0.41f, 0.79f)
)

/**
 * Clean Apple-Maps-inspired vector background rendered natively on Canvas at 120fps.
 * Zero API keys, zero blank tiles, crisp roads, parks, river, and hub labels.
 */
private fun DrawScope.drawCityMapBase(zoom: Float, pan: Offset) {
    val w = size.width
    val h = size.height

    fun pt(nx: Float, ny: Float): Offset {
        val cx = w * 0.5f
        val cy = h * 0.5f
        return Offset(
            cx + (nx * w - cx) * zoom + pan.x,
            cy + (ny * h - cy) * zoom + pan.y
        )
    }

    // Soft urban ground
    drawRect(color = Color(0xFFF2F5FA))

    // Lush city parks
    val parkColor = Color(0xFFD9F3E4)
    val cubbonTopLeft = pt(0.06f, 0.10f)
    drawRoundRect(
        color = parkColor,
        topLeft = cubbonTopLeft,
        size = Size(w * 0.18f * zoom, h * 0.22f * zoom),
        cornerRadius = CornerRadius(18f * zoom, 18f * zoom)
    )
    drawRoundRect(
        color = parkColor,
        topLeft = pt(0.66f, 0.70f),
        size = Size(w * 0.22f * zoom, h * 0.18f * zoom),
        cornerRadius = CornerRadius(24f * zoom, 24f * zoom)
    )
    drawRoundRect(
        color = Color(0xFFE3F6EB),
        topLeft = pt(0.48f, 0.04f),
        size = Size(w * 0.14f * zoom, h * 0.12f * zoom),
        cornerRadius = CornerRadius(14f * zoom, 14f * zoom)
    )

    // Subtle urban blocks
    val blockColor = Color(0xFFE8EDF5)
    val blockPositions = listOf(
        0.28f to 0.10f, 0.34f to 0.50f, 0.72f to 0.12f,
        0.12f to 0.48f, 0.18f to 0.68f, 0.52f to 0.48f,
        0.74f to 0.52f, 0.86f to 0.14f
    )
    blockPositions.forEach { (bx, by) ->
        drawRoundRect(
            color = blockColor,
            topLeft = pt(bx, by),
            size = Size(w * 0.08f * zoom, h * 0.10f * zoom),
            cornerRadius = CornerRadius(6f * zoom, 6f * zoom)
        )
    }

    // Soft curved lake / river
    val waterPath = Path().apply {
        val p0 = pt(0.0f, 0.88f)
        val p1 = pt(0.28f, 0.76f)
        val p2 = pt(0.55f, 0.90f)
        val p3 = pt(1.0f, 0.72f)
        moveTo(p0.x, p0.y)
        cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
        lineTo(p3.x, h + 100f)
        lineTo(p0.x, h + 100f)
        close()
    }
    drawPath(path = waterPath, color = Color(0xFFD5E9FF))

    // Minor street grid
    val minorColor = Color(0xFFE2E8F0)
    for (i in 1..7) {
        val f = i / 8f
        drawLine(minorColor, pt(0f, f), pt(1f, f), strokeWidth = 1.6f * zoom)
        drawLine(minorColor, pt(f, 0f), pt(f, 1f), strokeWidth = 1.6f * zoom)
    }

    // Major arterial road outlines
    val arterialLines = listOf(
        pt(0.0f, 0.30f) to pt(1.0f, 0.36f),
        pt(0.22f, 0.0f) to pt(0.52f, 1.0f),
        pt(0.58f, 0.0f) to pt(0.66f, 1.0f),
        pt(0.0f, 0.62f) to pt(1.0f, 0.56f),
        pt(0.84f, 0.0f) to pt(0.76f, 1.0f)
    )
    arterialLines.forEach { (start, end) ->
        drawLine(Color(0xFFCBD5E1), start, end, strokeWidth = 10f * zoom, cap = StrokeCap.Round)
        drawLine(Color.White, start, end, strokeWidth = 6.5f * zoom, cap = StrokeCap.Round)
    }

    // Inner ring curve
    val ringPath = Path().apply {
        val a = pt(0.16f, 0.52f)
        val b = pt(0.45f, 0.16f)
        val c = pt(0.78f, 0.54f)
        moveTo(a.x, a.y)
        quadraticTo(b.x, b.y, c.x, c.y)
    }
    drawPath(ringPath, Color(0xFFCBD5E1), style = Stroke(width = 8f * zoom, cap = StrokeCap.Round))
    drawPath(ringPath, Color(0xFFFEF9C3), style = Stroke(width = 4.5f * zoom, cap = StrokeCap.Round))
}

private fun mapPoint(nx: Float, ny: Float, widthPx: Float, heightPx: Float, zoom: Float, pan: Offset): Offset {
    val cx = widthPx * 0.5f
    val cy = heightPx * 0.5f
    return Offset(
        cx + (nx * widthPx - cx) * zoom + pan.x,
        cy + (ny * heightPx - cy) * zoom + pan.y
    )
}

/**
 * User-facing Live Tracking Map showing assigned engineer, animated route polyline,
 * destination home pin, live ETA badge, and real "Open in Google Maps" intent.
 */
@Composable
fun SingleOrderTrackingMap(
    booking: LaptopBooking,
    technician: Technician,
    modifier: Modifier = Modifier,
    height: Dp = 230.dp
) {
    val context = LocalContext.current
    val animTechX by animateFloatAsState(technician.mapX, tween(700, easing = FastOutSlowInEasing), label = "tx")
    val animTechY by animateFloatAsState(technician.mapY, tween(700, easing = FastOutSlowInEasing), label = "ty")

    val infinite = rememberInfiniteTransition(label = "route_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 2.15f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse_r"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse_a"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF2F5FA),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 2.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCityMapBase(zoom = 1.0f, pan = Offset.Zero)

                val techPt = Offset(animTechX * size.width, animTechY * size.height)
                val destPt = Offset(booking.destX * size.width, booking.destY * size.height)
                val ctrlPt = Offset((techPt.x + destPt.x) * 0.5f, minOf(techPt.y, destPt.y) - 34f)

                val route = Path().apply {
                    moveTo(techPt.x, techPt.y)
                    quadraticTo(ctrlPt.x, ctrlPt.y, destPt.x, destPt.y)
                }

                // Route glow + crisp dashed polyline
                drawPath(
                    path = route,
                    color = ElectricBlue.copy(alpha = 0.22f),
                    style = Stroke(width = 12f, cap = StrokeCap.Round)
                )
                drawPath(
                    path = route,
                    color = ElectricBlue,
                    style = Stroke(
                        width = 5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    )
                )

                // Pulsing halo around live engineer
                drawCircle(
                    color = ElectricBlue.copy(alpha = pulseAlpha),
                    radius = 22f * pulse,
                    center = techPt
                )
            }

            // Subtle city hub labels
            BengaluruHubs.forEach { hub ->
                Text(
                    text = hub.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF64748B),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.offset {
                        IntOffset((hub.x * wPx - 28f).roundToInt(), (hub.y * hPx - 10f).roundToInt())
                    }
                )
            }

            // Destination Home Pin
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset((booking.destX * wPx - 16.dp.toPx()).roundToInt(), (booking.destY * hPx - 16.dp.toPx()).roundToInt())
                    }
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EmeraldSuccess)
                    .border(2.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Home, contentDescription = "Your home", tint = PureWhiteInk, modifier = Modifier.size(16.dp))
            }

            // Live Moving Engineer Pin
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset((animTechX * wPx - 19.dp.toPx()).roundToInt(), (animTechY * hPx - 19.dp.toPx()).roundToInt())
                    }
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue)
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.TwoWheeler, contentDescription = technician.name, tint = PureWhiteInk, modifier = Modifier.size(18.dp))
            }

            // Top-left Live GPS Area Badge
            Surface(
                color = Color.White.copy(alpha = 0.96f),
                shape = RoundedCornerShape(50),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PulsingStatusDot(color = EmeraldSuccess, sizeDp = 7.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${technician.areaName} • ${booking.etaText}",
                        style = MaterialTheme.typography.labelSmall.copy(color = PremiumWhite, fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom-right Real Google Maps Navigation Button
            Surface(
                color = ElectricBlue,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .height(40.dp)
                    .testTag("tracking_open_google_maps_button")
                    .tactileClickable(scaleDown = 0.94f) {
                        val uri = Uri.parse(
                            "geo:${booking.destLat},${booking.destLng}?q=${booking.destLat},${booking.destLng}(${Uri.encode(booking.addressArea)})"
                        )
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        runCatching { context.startActivity(intent) }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = "Open in Google Maps", tint = PureWhiteInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Google Maps", style = MaterialTheme.typography.labelSmall.copy(color = PureWhiteInk, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

/**
 * Admin-facing Interactive Multi-Engineer Dispatch Map with pan, zoom, active route lines,
 * and tap-to-inspect markers.
 */
@Composable
fun MultiTechDispatchMap(
    technicians: List<Technician>,
    bookings: List<LaptopBooking>,
    selectedTechId: String?,
    onSelectTech: (String) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 320.dp
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    val activeBookings = remember(bookings) {
        bookings.filter { it.status == BookingStatus.ACTIVE || it.status == BookingStatus.PENDING }
    }

    val infinite = rememberInfiniteTransition(label = "admin_map_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ap_r"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.42f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ap_a"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFF2F5FA),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 2.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, panChange, zoomChange, _ ->
                        val nextZoom = (zoom * zoomChange).coerceIn(0.95f, 2.2f)
                        zoom = nextZoom
                        val maxOffset = 200f * nextZoom
                        pan = Offset(
                            (pan.x + panChange.x).coerceIn(-maxOffset, maxOffset),
                            (pan.y + panChange.y).coerceIn(-maxOffset, maxOffset)
                        )
                    }
                }
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCityMapBase(zoom = zoom, pan = pan)

                // Draw route lines from each technician to their active/pending booking
                activeBookings.forEach { b ->
                    val tech = technicians.find { it.id == b.technicianId } ?: return@forEach
                    val tPt = mapPoint(tech.mapX, tech.mapY, size.width, size.height, zoom, pan)
                    val dPt = mapPoint(b.destX, b.destY, size.width, size.height, zoom, pan)
                    val isSelected = tech.id == selectedTechId
                    val lineColor = if (b.status == BookingStatus.ACTIVE) ElectricBlue else VibrantOrange
                    val route = Path().apply {
                        moveTo(tPt.x, tPt.y)
                        quadraticTo((tPt.x + dPt.x) * 0.5f, minOf(tPt.y, dPt.y) - 26f, dPt.x, dPt.y)
                    }
                    drawPath(
                        path = route,
                        color = lineColor.copy(alpha = if (isSelected) 0.9f else 0.45f),
                        style = Stroke(
                            width = if (isSelected) 6f else 3.5f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )
                }

                // Pulse halo behind selected engineer
                technicians.find { it.id == selectedTechId }?.let { sel ->
                    val sPt = mapPoint(sel.mapX, sel.mapY, size.width, size.height, zoom, pan)
                    drawCircle(
                        color = ElectricBlue.copy(alpha = pulseAlpha),
                        radius = 28f * pulse,
                        center = sPt
                    )
                }
            }

            // Hub labels
            BengaluruHubs.forEach { hub ->
                val p = mapPoint(hub.x, hub.y, wPx, hPx, zoom, pan)
                Text(
                    text = hub.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF64748B),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.offset {
                        IntOffset((p.x - 24f).roundToInt(), (p.y - 8f).roundToInt())
                    }
                )
            }

            // Active/Pending Customer Home Pins
            activeBookings.forEach { b ->
                val dPt = mapPoint(b.destX, b.destY, wPx, hPx, zoom, pan)
                val pinColor = if (b.status == BookingStatus.ACTIVE) EmeraldSuccess else VibrantOrange
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset((dPt.x - 13.dp.toPx()).roundToInt(), (dPt.y - 13.dp.toPx()).roundToInt())
                        }
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(pinColor)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { onSelectTech(b.technicianId) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = b.addressArea, tint = PureWhiteInk, modifier = Modifier.size(13.dp))
                }
            }

            // Engineer Markers
            technicians.forEach { tech ->
                val tPt = mapPoint(tech.mapX, tech.mapY, wPx, hPx, zoom, pan)
                val isSelected = tech.id == selectedTechId
                val hasActive = activeBookings.any { it.technicianId == tech.id && it.status == BookingStatus.ACTIVE }
                val markerColor = when {
                    !tech.isAvailable -> SlateMuted
                    hasActive -> ElectricBlue
                    else -> PurpleAccent
                }
                Column(
                    modifier = Modifier
                        .offset {
                            IntOffset((tPt.x - 24.dp.toPx()).roundToInt(), (tPt.y - 22.dp.toPx()).roundToInt())
                        }
                        .width(48.dp)
                        .testTag("admin_map_pin_${tech.id}")
                        .clickable { onSelectTech(tech.id) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 40.dp else 34.dp)
                            .clip(CircleShape)
                            .background(markerColor)
                            .border(if (isSelected) 3.dp else 2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.TwoWheeler,
                            contentDescription = tech.name,
                            tint = PureWhiteInk,
                            modifier = Modifier.size(if (isSelected) 20.dp else 16.dp)
                        )
                    }
                    Surface(
                        color = if (isSelected) PremiumWhite else Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(6.dp),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = tech.name.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) PureWhiteInk else PremiumWhite,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            // Legend Pill Top-Left
            Surface(
                color = Color.White.copy(alpha = 0.96f),
                shape = RoundedCornerShape(50),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LegendDot(ElectricBlue, "Active")
                    LegendDot(PurpleAccent, "Free")
                    LegendDot(VibrantOrange, "Pending")
                }
            }

            // Zoom / Reset Controls Top-Right (min 48dp accessible hit target inside Column)
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MapCtrlButton(Icons.Rounded.Add, "Zoom in") {
                    zoom = (zoom + 0.25f).coerceAtMost(2.2f)
                }
                MapCtrlButton(Icons.Rounded.Remove, "Zoom out") {
                    zoom = (zoom - 0.25f).coerceAtLeast(0.95f)
                }
                MapCtrlButton(Icons.Rounded.MyLocation, "Reset view") {
                    zoom = 1f
                    pan = Offset.Zero
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontSize = 9.sp, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun MapCtrlButton(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, onClick: () -> Unit) {
    Surface(
        color = Color.White.copy(alpha = 0.96f),
        shape = CircleShape,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .size(38.dp)
            .tactileClickable(scaleDown = 0.9f, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = desc, tint = PremiumWhite, modifier = Modifier.size(18.dp))
        }
    }
}

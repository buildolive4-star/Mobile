package com.example.admin.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admin.model.AdminBooking
import com.example.admin.model.AdminTechnician
import com.example.admin.theme.ElectricBlue
import com.example.admin.theme.EmeraldSuccess
import com.example.admin.theme.InkDark
import com.example.admin.theme.MistText
import com.example.admin.theme.PureWhite
import com.example.admin.theme.PurpleAccent
import com.example.admin.theme.SlateMuted
import com.example.admin.theme.VibrantOrange
import kotlin.math.roundToInt

private data class CityHub(val name: String, val x: Float, val y: Float)

private val Hubs = listOf(
    CityHub("MG Road", 0.22f, 0.25f),
    CityHub("Indiranagar", 0.56f, 0.22f),
    CityHub("Domlur", 0.42f, 0.43f),
    CityHub("Whitefield", 0.80f, 0.36f),
    CityHub("Koramangala", 0.62f, 0.66f),
    CityHub("HSR Layout", 0.41f, 0.79f)
)

private fun mapPt(nx: Float, ny: Float, w: Float, h: Float, zoom: Float, pan: Offset): Offset {
    val cx = w * 0.5f
    val cy = h * 0.5f
    return Offset(cx + (nx * w - cx) * zoom + pan.x, cy + (ny * h - cy) * zoom + pan.y)
}

private fun DrawScope.drawVectorCity(zoom: Float, pan: Offset) {
    val w = size.width
    val h = size.height
    fun pt(x: Float, y: Float) = mapPt(x, y, w, h, zoom, pan)

    drawRect(Color(0xFFF2F5FA))

    drawRoundRect(Color(0xFFD9F3E4), pt(0.06f, 0.10f), Size(w * 0.18f * zoom, h * 0.22f * zoom), CornerRadius(18f * zoom))
    drawRoundRect(Color(0xFFD9F3E4), pt(0.66f, 0.70f), Size(w * 0.22f * zoom, h * 0.18f * zoom), CornerRadius(24f * zoom))
    drawRoundRect(Color(0xFFE3F6EB), pt(0.48f, 0.04f), Size(w * 0.14f * zoom, h * 0.12f * zoom), CornerRadius(14f * zoom))

    val water = Path().apply {
        val p0 = pt(0f, 0.88f)
        val p1 = pt(0.28f, 0.76f)
        val p2 = pt(0.55f, 0.90f)
        val p3 = pt(1f, 0.72f)
        moveTo(p0.x, p0.y)
        cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
        lineTo(p3.x, h + 100f)
        lineTo(p0.x, h + 100f)
        close()
    }
    drawPath(water, Color(0xFFD5E9FF))

    for (i in 1..7) {
        val f = i / 8f
        drawLine(Color(0xFFE2E8F0), pt(0f, f), pt(1f, f), strokeWidth = 1.6f * zoom)
        drawLine(Color(0xFFE2E8F0), pt(f, 0f), pt(f, 1f), strokeWidth = 1.6f * zoom)
    }

    listOf(
        pt(0f, 0.30f) to pt(1f, 0.36f),
        pt(0.22f, 0f) to pt(0.52f, 1f),
        pt(0.58f, 0f) to pt(0.66f, 1f),
        pt(0f, 0.62f) to pt(1f, 0.56f),
        pt(0.84f, 0f) to pt(0.76f, 1f)
    ).forEach { (s, e) ->
        drawLine(Color(0xFFCBD5E1), s, e, strokeWidth = 10f * zoom, cap = StrokeCap.Round)
        drawLine(Color.White, s, e, strokeWidth = 6.5f * zoom, cap = StrokeCap.Round)
    }

    val ring = Path().apply {
        val a = pt(0.16f, 0.52f)
        val b = pt(0.45f, 0.16f)
        val c = pt(0.78f, 0.54f)
        moveTo(a.x, a.y)
        quadraticTo(b.x, b.y, c.x, c.y)
    }
    drawPath(ring, Color(0xFFCBD5E1), style = Stroke(8f * zoom, cap = StrokeCap.Round))
    drawPath(ring, Color(0xFFFEF9C3), style = Stroke(4.5f * zoom, cap = StrokeCap.Round))
}

@Composable
fun AdminDispatchMap(
    technicians: List<AdminTechnician>,
    bookings: List<AdminBooking>,
    selectedTechId: String?,
    onSelectTech: (String) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 320.dp
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val activeBookings = remember(bookings) { bookings.filter { it.status == "ACTIVE" || it.status == "PENDING" } }

    val infinite = rememberInfiniteTransition(label = "admin_pulse")
    val pulse by infinite.animateFloat(1f, 1.9f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart), label = "p")
    val pulseAlpha by infinite.animateFloat(0.42f, 0f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart), label = "pa")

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
                        val next = (zoom * zoomChange).coerceIn(0.95f, 2.2f)
                        zoom = next
                        val maxOff = 200f * next
                        pan = Offset((pan.x + panChange.x).coerceIn(-maxOff, maxOff), (pan.y + panChange.y).coerceIn(-maxOff, maxOff))
                    }
                }
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawVectorCity(zoom, pan)

                activeBookings.forEach { b ->
                    val t = technicians.find { it.id == b.technicianId } ?: return@forEach
                    val tPt = mapPt(t.mapX, t.mapY, size.width, size.height, zoom, pan)
                    val dPt = mapPt(b.destX, b.destY, size.width, size.height, zoom, pan)
                    val isSel = t.id == selectedTechId
                    val color = if (b.status == "ACTIVE") ElectricBlue else VibrantOrange
                    val route = Path().apply {
                        moveTo(tPt.x, tPt.y)
                        quadraticTo((tPt.x + dPt.x) * 0.5f, minOf(tPt.y, dPt.y) - 24f, dPt.x, dPt.y)
                    }
                    drawPath(
                        route,
                        color.copy(alpha = if (isSel) 0.9f else 0.45f),
                        style = Stroke(if (isSel) 6f else 3.5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
                    )
                }

                technicians.find { it.id == selectedTechId }?.let { sel ->
                    val sPt = mapPt(sel.mapX, sel.mapY, size.width, size.height, zoom, pan)
                    drawCircle(ElectricBlue.copy(alpha = pulseAlpha), 28f * pulse, sPt)
                }
            }

            Hubs.forEach { hub ->
                val p = mapPt(hub.x, hub.y, wPx, hPx, zoom, pan)
                Text(
                    hub.name,
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.offset { IntOffset((p.x - 24f).roundToInt(), (p.y - 8f).roundToInt()) }
                )
            }

            activeBookings.forEach { b ->
                val dPt = mapPt(b.destX, b.destY, wPx, hPx, zoom, pan)
                Box(
                    modifier = Modifier
                        .offset { IntOffset((dPt.x - 13.dp.toPx()).roundToInt(), (dPt.y - 13.dp.toPx()).roundToInt()) }
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (b.status == "ACTIVE") EmeraldSuccess else VibrantOrange)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { onSelectTech(b.technicianId) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = b.addressArea, tint = PureWhite, modifier = Modifier.size(13.dp))
                }
            }

            technicians.forEach { tech ->
                val tPt = mapPt(tech.mapX, tech.mapY, wPx, hPx, zoom, pan)
                val isSel = tech.id == selectedTechId
                val hasActive = activeBookings.any { it.technicianId == tech.id && it.status == "ACTIVE" }
                val bg = when {
                    !tech.isAvailable -> SlateMuted
                    hasActive -> ElectricBlue
                    else -> PurpleAccent
                }
                Column(
                    modifier = Modifier
                        .offset { IntOffset((tPt.x - 24.dp.toPx()).roundToInt(), (tPt.y - 22.dp.toPx()).roundToInt()) }
                        .width(48.dp)
                        .clickable { onSelectTech(tech.id) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSel) 40.dp else 34.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .border(if (isSel) 3.dp else 2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.TwoWheeler, contentDescription = tech.name, tint = PureWhite, modifier = Modifier.size(if (isSel) 20.dp else 16.dp))
                    }
                    Surface(color = if (isSel) InkDark else PureWhite.copy(alpha = 0.94f), shape = RoundedCornerShape(6.dp), shadowElevation = 2.dp) {
                        Text(
                            tech.name.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall.copy(color = if (isSel) PureWhite else InkDark, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Surface(
                color = PureWhite.copy(alpha = 0.96f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    MapDot(ElectricBlue, "Active")
                    MapDot(PurpleAccent, "Free")
                    MapDot(VibrantOrange, "Pending")
                }
            }

            Column(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MapBtn(Icons.Rounded.Add, "Zoom in") { zoom = (zoom + 0.25f).coerceAtMost(2.2f) }
                MapBtn(Icons.Rounded.Remove, "Zoom out") { zoom = (zoom - 0.25f).coerceAtLeast(0.95f) }
                MapBtn(Icons.Rounded.MyLocation, "Reset view") { zoom = 1f; pan = Offset.Zero }
            }
        }
    }
}

@Composable
private fun MapDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MistText, fontSize = 9.sp, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun MapBtn(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Surface(
        color = PureWhite.copy(alpha = 0.96f),
        shape = CircleShape,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.size(38.dp),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = desc, tint = InkDark, modifier = Modifier.size(18.dp))
        }
    }
}

package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RoomStatus
import com.example.data.TournamentStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun shareTextMessage(context: Context, chooserTitle: String, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

fun openUpiPayment(
    context: Context,
    upiOrNumber: String,
    payeeName: String,
    amountInr: Int,
    note: String
): Boolean {
    val trimmed = upiOrNumber.trim()
    if (trimmed.isEmpty()) return false
    if (!trimmed.contains("@")) {
        // Mobile number: copy to clipboard so organizer can pay via GPay/PhonePe/Paytm
        copyToClipboard(context, "Winner Payment Number", trimmed)
        return false
    }
    val uri = android.net.Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", trimmed)
        .appendQueryParameter("pn", payeeName.ifBlank { "Winner" })
        .appendQueryParameter("am", amountInr.toString())
        .appendQueryParameter("cu", "INR")
        .appendQueryParameter("tn", note)
        .build()
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(Intent.createChooser(intent, "Pay ₹$amountInr via UPI"))
        true
    } catch (_: Exception) {
        copyToClipboard(context, "UPI ID", trimmed)
        false
    }
}

fun formatTimestamp(epochMillis: Long): String {
    val fmt = SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault())
    return fmt.format(Date(epochMillis))
}

fun accentColorForMap(mapName: String, customHex: Long = 0xFFFF5722): Color =
    when (mapName.trim().lowercase()) {
        "bermuda" -> Color(0xFF10B981)
        "purgatory" -> Color(0xFF38BDF8)
        "kalahari" -> Color(0xFFF59E0B)
        "nexterra" -> Color(0xFFA855F7)
        "solara" -> Color(0xFFFF7A00)
        "random" -> Color(0xFF00E5FF)
        else -> Color(customHex)
    }

@Composable
fun MapArtwork(
    mapName: String,
    modifier: Modifier = Modifier,
    customHex: Long = 0xFFFF5722,
    contentDescription: String = "$mapName map artwork"
) {
    val lower = mapName.trim().lowercase()
    when (lower) {
        "bermuda" -> Image(
            painter = painterResource(id = R.drawable.img_map_bermuda),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "purgatory" -> Image(
            painter = painterResource(id = R.drawable.img_map_purgatory),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "kalahari" -> Image(
            painter = painterResource(id = R.drawable.img_map_kalahari),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "solara" -> Canvas(modifier = modifier.background(Color(0xFF1A1008))) {
            // Radiant coastal solar-city art for Solara
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B3B59), Color(0xFF1D6B87), Color(0xFFFF8F00), Color(0xFF3A1604))
                )
            )
            val sunCenter = Offset(size.width * 0.5f, size.height * 0.56f)
            val sunR = size.minDimension * 0.3f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFF9800), Color.Transparent),
                    center = sunCenter,
                    radius = sunR * 2.1f
                ),
                radius = sunR * 2.1f,
                center = sunCenter
            )
            drawCircle(
                color = Color(0xFFFFE082),
                radius = sunR,
                center = sunCenter
            )
            // Futuristic solar arc ring
            drawCircle(
                color = Color(0xFFFFB300).copy(alpha = 0.7f),
                radius = sunR * 1.45f,
                center = sunCenter,
                style = Stroke(width = 3f)
            )
            // Coastal horizon bands
            val waterY = size.height * 0.66f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF082F49).copy(alpha = 0.85f), Color(0xFF041826))
                ),
                topLeft = Offset(0f, waterY),
                size = androidx.compose.ui.geometry.Size(size.width, size.height - waterY)
            )
            for (i in 1..4) {
                val y = waterY + (size.height - waterY) * (i / 5f)
                val halfW = size.width * (0.34f - i * 0.05f)
                drawLine(
                    color = Color(0xFFFFCA28).copy(alpha = 0.55f),
                    start = Offset(size.width * 0.5f - halfW, y),
                    end = Offset(size.width * 0.5f + halfW, y),
                    strokeWidth = 2.5f
                )
            }
            // Twin solar ridge towers
            val tower = Path().apply {
                moveTo(size.width * 0.16f, waterY)
                lineTo(size.width * 0.21f, size.height * 0.30f)
                lineTo(size.width * 0.26f, waterY)
                close()
            }
            drawPath(tower, color = Color(0xFF10202C))
        }
        "random" -> Canvas(modifier = modifier.background(Color(0xFF07131E))) {
            // Holographic cyan dice/mystery radar for Room 6 Random Slot
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF003B4A), Color(0xFF091421), Color(0xFF050910))
                )
            )
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            for (r in listOf(0.22f, 0.36f, 0.5f)) {
                drawCircle(
                    color = Color(0xFF00E5FF).copy(alpha = 0.38f),
                    radius = size.minDimension * r,
                    center = c,
                    style = Stroke(width = 2.2f)
                )
            }
            val diamond = Path().apply {
                moveTo(c.x, c.y - size.minDimension * 0.28f)
                lineTo(c.x + size.minDimension * 0.28f, c.y)
                lineTo(c.x, c.y + size.minDimension * 0.28f)
                lineTo(c.x - size.minDimension * 0.28f, c.y)
                close()
            }
            drawPath(diamond, color = Color(0xFF00E5FF).copy(alpha = 0.16f))
            drawPath(diamond, color = Color(0xFFFFB300), style = Stroke(width = 3f))
            drawCircle(color = Color(0xFF00E5FF), radius = 7f, center = c)
        }
        "nexterra" -> Canvas(modifier = modifier.background(Color(0xFF120726))) {
            // Futuristic anti-gravity cyber grid art for NeXTerra
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E0B3D), Color(0xFF2D1154), Color(0xFF0A1B2E))
                )
            )
            // Glowing horizon sun-ring
            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val radius = size.minDimension * 0.28f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.7f), Color(0xFFA855F7).copy(alpha = 0.35f), Color.Transparent),
                    center = center,
                    radius = radius * 1.9f
                ),
                radius = radius * 1.9f,
                center = center
            )
            drawCircle(
                color = Color(0xFF00E5FF).copy(alpha = 0.85f),
                radius = radius,
                center = center,
                style = Stroke(width = 3.5f)
            )
            drawCircle(
                color = Color(0xFFC084FC).copy(alpha = 0.7f),
                radius = radius * 0.65f,
                center = center,
                style = Stroke(width = 2f)
            )
            // Perspective grid lines
            val horizonY = size.height * 0.62f
            for (i in 0..5) {
                val t = i / 5f
                val y = horizonY + (size.height - horizonY) * (t * t)
                drawLine(
                    color = Color(0xFFA855F7).copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f
                )
            }
            for (i in -4..4) {
                drawLine(
                    color = Color(0xFF00E5FF).copy(alpha = 0.35f),
                    start = Offset(size.width * 0.5f + i * size.width * 0.04f, horizonY),
                    end = Offset(size.width * 0.5f + i * size.width * 0.28f, size.height),
                    strokeWidth = 1.5f
                )
            }
            // Floating futuristic spires
            val spirePath = Path().apply {
                moveTo(size.width * 0.14f, horizonY)
                lineTo(size.width * 0.18f, size.height * 0.28f)
                lineTo(size.width * 0.24f, horizonY)
                close()
            }
            drawPath(spirePath, color = Color(0xFF0F172A))
            drawPath(spirePath, color = Color(0xFF00E5FF).copy(alpha = 0.5f), style = Stroke(width = 1.5f))
        }
        else -> {
            val accent = Color(customHex)
            Canvas(modifier = modifier.background(Color(0xFF111827))) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(accent.copy(alpha = 0.38f), Color(0xFF0F172A), Color(0xFF090D16))
                    )
                )
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                for (r in listOf(0.18f, 0.34f, 0.5f)) {
                    drawCircle(
                        color = accent.copy(alpha = 0.32f),
                        radius = size.minDimension * r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2f)
                    )
                }
                drawLine(
                    color = accent.copy(alpha = 0.45f),
                    start = Offset(cx - size.minDimension * 0.45f, cy),
                    end = Offset(cx + size.minDimension * 0.45f, cy),
                    strokeWidth = 1.5f
                )
                drawLine(
                    color = accent.copy(alpha = 0.45f),
                    start = Offset(cx, cy - size.minDimension * 0.45f),
                    end = Offset(cx, cy + size.minDimension * 0.45f),
                    strokeWidth = 1.5f
                )
                drawCircle(
                    color = accent,
                    radius = 6f,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
fun RoomStatusPill(status: RoomStatus, modifier: Modifier = Modifier) {
    val (bg, fg, showDot) = when (status) {
        RoomStatus.DRAFT -> Triple(CrimsonContainer, CrimsonAlert, false)
        RoomStatus.READY -> Triple(AmberGoldContainer, AmberGold, false)
        RoomStatus.BROADCASTED -> Triple(NeonCyanContainer, NeonCyan, true)
        RoomStatus.LIVE -> Triple(EmeraldContainer, EmeraldLive, true)
        RoomStatus.COMPLETED -> Triple(SurfaceCard, TextSecondary, false)
    }
    StatusPill(label = status.label.uppercase(), background = bg, foreground = fg, showDot = showDot, modifier = modifier)
}

@Composable
fun TournamentStatusPill(status: TournamentStatus, modifier: Modifier = Modifier) {
    val (bg, fg, showDot) = when (status) {
        TournamentStatus.LIVE -> Triple(EmeraldContainer, EmeraldLive, true)
        TournamentStatus.UPCOMING -> Triple(FireOrangeContainer, FireOrange, false)
        TournamentStatus.COMPLETED -> Triple(SurfaceCard, TextSecondary, false)
    }
    StatusPill(label = status.label.uppercase(), background = bg, foreground = fg, showDot = showDot, modifier = modifier)
}

@Composable
fun StatusPill(
    label: String,
    background: Color,
    foreground: Color,
    showDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = background,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, foreground.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(foreground)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = foreground,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MapChipBadge(mapName: String, isCustom: Boolean = false, modifier: Modifier = Modifier) {
    val accent = accentColorForMap(mapName)
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Map,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isCustom) "$mapName ★" else mapName,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatTile(
    value: String,
    label: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyArenaState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Surface(
        color = SurfaceCard.copy(alpha = 0.6f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(FireOrangeContainer)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = FireOrange,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            if (action != null) {
                Spacer(Modifier.height(16.dp))
                action()
            }
        }
    }
}

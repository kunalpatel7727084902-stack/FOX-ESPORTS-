package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FireOrange
import com.example.ui.theme.VoidObsidian
import java.io.File
import java.io.FileOutputStream

private const val PROFILE_FILE_NAME = "fox_esports_profile.jpg"

fun loadSavedProfileBitmap(context: Context): Bitmap? {
    val file = File(context.filesDir, PROFILE_FILE_NAME)
    if (!file.exists()) return null
    return try {
        BitmapFactory.decodeFile(file.absolutePath)
    } catch (_: Exception) {
        null
    }
}

fun saveProfilePhotoFromUri(context: Context, uri: Uri): Boolean {
    return try {
        val target = File(context.filesDir, PROFILE_FILE_NAME)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        } ?: return false
        true
    } catch (_: Exception) {
        false
    }
}

@Composable
fun FoxProfileAvatarPicker(
    size: Dp = 56.dp,
    onPhotoUpdated: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var refreshKey by remember { mutableIntStateOf(0) }
    val savedBitmap = remember(refreshKey) { loadSavedProfileBitmap(context) }

    // Zero-permission Android Photo Picker
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = saveProfilePhotoFromUri(context, uri)
            if (saved) refreshKey++
            onPhotoUpdated(saved)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clickable {
                pickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
            .testTag("fox_profile_photo_picker")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(2.dp, FireOrange, CircleShape)
                .background(VoidObsidian)
        ) {
            if (savedBitmap != null) {
                Image(
                    bitmap = savedBitmap.asImageBitmap(),
                    contentDescription = "FOX-ESPORTS profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_fox_profile),
                    contentDescription = "FOX-ESPORTS profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Camera badge overlay
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp)
                .clip(CircleShape)
                .background(AmberGold)
                .border(1.5.dp, VoidObsidian, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = "Select profile photo",
                tint = VoidObsidian,
                modifier = Modifier.padding(3.dp).fillMaxSize()
            )
        }
    }
}

@Composable
fun GeometricFoxEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF3E190C), Color(0xFF0A0E16)),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.maxDimension * 0.8f
            )
        )
        val w = size.width
        val h = size.height
        // Geometric sharp esports fox head silhouette
        val foxHead = Path().apply {
            moveTo(w * 0.50f, h * 0.82f) // chin
            lineTo(w * 0.22f, h * 0.52f) // left cheek
            lineTo(w * 0.24f, h * 0.22f) // left ear tip
            lineTo(w * 0.41f, h * 0.36f) // left forehead
            lineTo(w * 0.50f, h * 0.38f) // crown
            lineTo(w * 0.59f, h * 0.36f) // right forehead
            lineTo(w * 0.76f, h * 0.22f) // right ear tip
            lineTo(w * 0.78f, h * 0.52f) // right cheek
            close()
        }
        drawPath(
            path = foxHead,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFB300), Color(0xFFFF5722), Color(0xFFD84315))
            )
        )
        // White muzzle cheeks
        val leftMuzzle = Path().apply {
            moveTo(w * 0.50f, h * 0.82f)
            lineTo(w * 0.22f, h * 0.52f)
            lineTo(w * 0.38f, h * 0.62f)
            close()
        }
        val rightMuzzle = Path().apply {
            moveTo(w * 0.50f, h * 0.82f)
            lineTo(w * 0.78f, h * 0.52f)
            lineTo(w * 0.62f, h * 0.62f)
            close()
        }
        drawPath(leftMuzzle, color = Color(0xFFF3F6FA).copy(alpha = 0.92f))
        drawPath(rightMuzzle, color = Color(0xFFF3F6FA).copy(alpha = 0.92f))
        // Glowing sharp esports eyes
        val leftEye = Path().apply {
            moveTo(w * 0.33f, h * 0.49f)
            lineTo(w * 0.44f, h * 0.53f)
            lineTo(w * 0.36f, h * 0.55f)
            close()
        }
        val rightEye = Path().apply {
            moveTo(w * 0.67f, h * 0.49f)
            lineTo(w * 0.56f, h * 0.53f)
            lineTo(w * 0.64f, h * 0.55f)
            close()
        }
        drawPath(leftEye, color = Color(0xFF0A0E16))
        drawPath(rightEye, color = Color(0xFF0A0E16))
    }
}

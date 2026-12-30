package com.example.ui.shell

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import com.example.model.BuiltInApp
import com.example.ui.theme.AccentCalculator
import com.example.ui.theme.AccentEdgeEnd
import com.example.ui.theme.AccentEdgeStart
import com.example.ui.theme.AccentExplorer
import com.example.ui.theme.AccentMedia
import com.example.ui.theme.AccentNotepad
import com.example.ui.theme.AccentPaint
import com.example.ui.theme.AccentRecycle
import com.example.ui.theme.AccentSettings
import com.example.ui.theme.AccentTaskMgr
import com.example.ui.theme.AccentTerminal

@Composable
fun WindowsLogoIcon(size: Dp = 24.dp) {
    val gap = (size.value * 0.08f).dp
    val corner = (size.value * 0.08f).dp
    Column(
        modifier = Modifier.size(size),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = corner))
                    .background(Brush.linearGradient(listOf(Color(0xFF4CC2FF), Color(0xFF0078D4))))
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topEnd = corner))
                    .background(Brush.linearGradient(listOf(Color(0xFF56D2FF), Color(0xFF0084E8))))
            )
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomStart = corner))
                    .background(Brush.linearGradient(listOf(Color(0xFF0078D4), Color(0xFF005A9E))))
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomEnd = corner))
                    .background(Brush.linearGradient(listOf(Color(0xFF1A94E8), Color(0xFF0067C0))))
            )
        }
    }
}

@Composable
fun BuiltInAppIcon(app: BuiltInApp, size: Dp = 36.dp) {
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    val iconSize = (size.value * 0.6f).dp
    val bgBrush: Brush
    val iconTint: Color
    val iconVector = when (app) {
        BuiltInApp.FILE_EXPLORER -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFFFFD966), AccentExplorer, Color(0xFFE09F00)))
            iconTint = Color(0xFF5D3A00)
            Icons.Rounded.Folder
        }
        BuiltInApp.THIS_PC -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF4CC2FF), Color(0xFF0067C0)))
            iconTint = Color.White
            Icons.Rounded.Computer
        }
        BuiltInApp.EDGE_BROWSER -> {
            bgBrush = Brush.linearGradient(listOf(AccentEdgeEnd, AccentEdgeStart, Color(0xFF0054A6)))
            iconTint = Color.White
            Icons.Rounded.Language
        }
        BuiltInApp.NOTEPAD -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF4FC3F7), AccentNotepad))
            iconTint = Color.White
            Icons.Rounded.Description
        }
        BuiltInApp.CALCULATOR -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF4DB6AC), AccentCalculator))
            iconTint = Color.White
            Icons.Rounded.Calculate
        }
        BuiltInApp.TERMINAL -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF3A3F4B), AccentTerminal))
            iconTint = Color(0xFF6CCB5F)
            Icons.Rounded.Terminal
        }
        BuiltInApp.TASK_MANAGER -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF26A69A), AccentTaskMgr))
            iconTint = Color.White
            Icons.Rounded.MonitorHeart
        }
        BuiltInApp.PAINT -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFFCE93D8), AccentPaint, Color(0xFFEC407A)))
            iconTint = Color.White
            Icons.Rounded.Brush
        }
        BuiltInApp.MEDIA_PLAYER -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFFFFA726), AccentMedia))
            iconTint = Color.White
            Icons.Rounded.PlayArrow
        }
        BuiltInApp.RECYCLE_BIN -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF90CAF9), AccentRecycle, Color(0xFF1E88E5)))
            iconTint = Color.White
            Icons.Rounded.DeleteOutline
        }
        BuiltInApp.SETTINGS -> {
            bgBrush = Brush.linearGradient(listOf(Color(0xFF78909C), AccentSettings))
            iconTint = Color.White
            Icons.Rounded.Settings
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(bgBrush)
            .padding((size.value * 0.08f).dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconVector,
            contentDescription = app.titleAr,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun AndroidAppDrawableIcon(drawable: Drawable?, contentDescription: String, size: Dp = 36.dp) {
    val bitmap = remember(drawable) {
        drawable?.let { d ->
            runCatching {
                val w = 96
                val h = 96
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                d.setBounds(0, 0, w, h)
                d.draw(canvas)
                bmp
            }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(
            painter = BitmapPainter(bitmap.asImageBitmap()),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape((size.value * 0.22f).dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape((size.value * 0.22f).dp))
                .background(Color(0xFF455A64)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Computer,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size((size.value * 0.55f).dp)
            )
        }
    }
}

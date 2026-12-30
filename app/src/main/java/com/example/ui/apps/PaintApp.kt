package com.example.ui.apps

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.ui.theme.LocalFluentColors
import java.io.File
import java.io.FileOutputStream

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

@Composable
fun PaintApp(
    onSaveToExplorer: (name: String, path: String, sizeBytes: Long) -> Unit,
    onToast: (String) -> Unit
) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current
    val palette = listOf(
        Color(0xFF1A1A1A),
        Color(0xFF0067C0),
        Color(0xFFC42B1C),
        Color(0xFF0F7B0F),
        Color(0xFFFFB900),
        Color(0xFFAB47BC),
        Color(0xFFFF7043),
        Color(0xFF00ACC1)
    )

    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(palette[1]) }
    var isEraser by remember { mutableStateOf(false) }
    var brushWidth by remember { mutableFloatStateOf(10f) }
    var canvasSize by remember { mutableStateOf(IntSize(800, 600)) }

    fun exportBitmap(): File? {
        val w = canvasSize.width.coerceAtLeast(300)
        val h = canvasSize.height.coerceAtLeast(300)
        return runCatching {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            canvas.drawColor(android.graphics.Color.WHITE)
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                style = android.graphics.Paint.Style.STROKE
                strokeCap = android.graphics.Paint.Cap.ROUND
                strokeJoin = android.graphics.Paint.Join.ROUND
            }
            strokes.forEach { s ->
                if (s.points.size >= 2) {
                    paint.color = s.color.toArgb()
                    paint.strokeWidth = s.width
                    val path = android.graphics.Path()
                    s.points.forEachIndexed { idx, pt ->
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    canvas.drawPath(path, paint)
                }
            }
            val file = File(context.filesDir, "لوحة_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 95, out) }
            file
        }.getOrNull()
    }

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface)) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.card)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(onClick = { isEraser = false }) {
                Icon(Icons.Rounded.Brush, "فرشاة", tint = if (!isEraser) fluent.accent else fluent.textSecondary)
            }
            IconButton(onClick = { isEraser = true }) {
                Icon(Icons.Rounded.AutoFixHigh, "ممحاة", tint = if (isEraser) fluent.accent else fluent.textSecondary)
            }
            IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                Icon(Icons.Rounded.Undo, "تراجع", tint = fluent.textPrimary)
            }
            IconButton(onClick = { strokes.clear() }) {
                Icon(Icons.Rounded.DeleteSweep, "مسح الكل", tint = fluent.danger)
            }
            Spacer(Modifier.width(6.dp))
            palette.forEach { c ->
                val active = !isEraser && selectedColor == c
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (active) 2.5.dp else 1.dp, if (active) fluent.accent else Color.Gray.copy(0.4f), CircleShape)
                        .clickable {
                            selectedColor = c
                            isEraser = false
                        }
                )
                Spacer(Modifier.width(4.dp))
            }
            IconButton(
                onClick = {
                    val file = exportBitmap()
                    if (file != null) {
                        onSaveToExplorer(file.name, file.absolutePath, file.length())
                        onToast("تم حفظ اللوحة في مجلد الصور")
                    } else onToast("تعذّر حفظ اللوحة")
                },
                modifier = Modifier.testTag("paint_save_btn")
            ) {
                Icon(Icons.Rounded.Save, "حفظ اللوحة", tint = fluent.success)
            }
            IconButton(onClick = {
                val file = exportBitmap()
                if (file != null) {
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, "مشاركة اللوحة"))
                }
            }) {
                Icon(Icons.Rounded.Share, "مشاركة", tint = fluent.accent)
            }
        }

        // Brush size slider
        Row(
            modifier = Modifier.fillMaxWidth().background(fluent.card).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("السمك: ${brushWidth.toInt()}", color = fluent.textSecondary)
            Spacer(Modifier.width(10.dp))
            Slider(
                value = brushWidth,
                onValueChange = { brushWidth = it },
                valueRange = 2f..36f,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(color = fluent.border)

        // White Drawing Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White)
                .onSizeChanged { canvasSize = it }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isEraser, selectedColor, brushWidth) {
                        detectDragGestures(
                            onDragStart = { start -> currentPoints = listOf(start) },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(
                                        DrawStroke(
                                            points = currentPoints,
                                            color = if (isEraser) Color.White else selectedColor,
                                            width = if (isEraser) brushWidth * 2f else brushWidth
                                        )
                                    )
                                }
                                currentPoints = emptyList()
                            },
                            onDragCancel = { currentPoints = emptyList() }
                        ) { change, _ ->
                            change.consume()
                            currentPoints = currentPoints + change.position
                        }
                    }
                    .testTag("paint_canvas")
            ) {
                fun drawStroke(pts: List<Offset>, color: Color, width: Float) {
                    if (pts.size < 2) return
                    val path = Path()
                    pts.forEachIndexed { idx, p ->
                        if (idx == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                strokes.forEach { drawStroke(it.points, it.color, it.width) }
                if (currentPoints.isNotEmpty()) {
                    drawStroke(
                        currentPoints,
                        if (isEraser) Color.White else selectedColor,
                        if (isEraser) brushWidth * 2f else brushWidth
                    )
                }
            }
        }
    }
}

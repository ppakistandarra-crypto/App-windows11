package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.SystemSnapshot
import com.example.model.WindowInstance
import com.example.ui.shell.BuiltInAppIcon
import com.example.ui.theme.LocalFluentColors
import java.util.Locale

@Composable
fun TaskManagerApp(
    windows: List<WindowInstance>,
    snapshot: SystemSnapshot,
    ramHistory: List<Float>,
    onEndTask: (String) -> Unit,
    onFocusWindow: (String) -> Unit
) {
    val fluent = LocalFluentColors.current
    var tab by remember { mutableIntStateOf(0) }
    val ramRatio = (snapshot.ramUsedMb.toFloat() / snapshot.ramTotalMb.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val storageRatio = (snapshot.storageUsedGb / snapshot.storageTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface)) {
        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.card)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("العمليات (${windows.size})", "الأداء").forEachIndexed { idx, label ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (tab == idx) fluent.accent.copy(alpha = 0.2f) else androidx.compose.ui.graphics.Color.Transparent,
                    border = if (tab == idx) BorderStroke(0.5.dp, fluent.accent) else null,
                    onClick = { tab = idx }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (tab == idx) fluent.accent else fluent.textPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = fluent.border)

        if (tab == 0) {
            if (windows.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("لا توجد مهام نشطة", color = fluent.textSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(windows, key = { it.id }) { win ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = fluent.card,
                            border = BorderStroke(0.5.dp, fluent.border),
                            onClick = { onFocusWindow(win.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BuiltInAppIcon(win.app, size = 30.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(win.title, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
                                    Text(
                                        if (win.isMinimized) "في الخلفية (مصغّرة)" else "قيد التشغيل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fluent.textSecondary
                                    )
                                }
                                TextButton(onClick = { onEndTask(win.id) }) {
                                    Text("إنهاء المهمة", color = fluent.danger)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = fluent.card,
                    border = BorderStroke(0.5.dp, fluent.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("استخدام الذاكرة (RAM)", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                            Text("${(ramRatio * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = fluent.accent)
                        }
                        Spacer(Modifier.height(6.dp))
                        val accentColor = fluent.accent
                        val gridColor = fluent.border
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(fluent.windowSurface)
                        ) {
                            for (i in 1..3) {
                                val y = size.height * i / 4f
                                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                            }
                            if (ramHistory.size >= 2) {
                                val stepX = size.width / (ramHistory.size - 1).coerceAtLeast(1)
                                val linePath = Path()
                                ramHistory.forEachIndexed { i, v ->
                                    val x = i * stepX
                                    val y = size.height * (1f - v.coerceIn(0f, 1f))
                                    if (i == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                                }
                                drawPath(linePath, color = accentColor, style = Stroke(width = 3.5f))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${snapshot.ramUsedMb} ميجابايت مستخدم من ${snapshot.ramTotalMb} ميجابايت",
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = fluent.card,
                    border = BorderStroke(0.5.dp, fluent.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("التخزين والمعالج والبطارية", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                        LinearProgressIndicator(
                            progress = { storageRatio },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = fluent.success
                        )
                        Text(
                            String.format(Locale.ENGLISH, "التخزين: %.1f / %.1f GB", snapshot.storageUsedGb, snapshot.storageTotalGb),
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textSecondary
                        )
                        Text(
                            "الأنوية: ${snapshot.cpuCores} نواة  •  البطارية: ${snapshot.batteryPercent}%  •  ${snapshot.networkLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textSecondary
                        )
                    }
                }
            }
        }
    }
}

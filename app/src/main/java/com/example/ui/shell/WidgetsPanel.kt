package com.example.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BuiltInApp
import com.example.model.SystemSnapshot
import com.example.ui.theme.LocalFluentColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WidgetsPanel(
    snapshot: SystemSnapshot,
    quickNote: String,
    onQuickNoteChange: (String) -> Unit,
    onOpenApp: (BuiltInApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    val dateLabel = remember {
        SimpleDateFormat("EEEE، d MMMM", Locale.forLanguageTag("ar")).format(Date())
    }
    val timeLabel = remember {
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
    }
    val ramProgress = (snapshot.ramUsedMb.toFloat() / snapshot.ramTotalMb.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val storageProgress = (snapshot.storageUsedGb / snapshot.storageTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth(0.92f)
            .fillMaxHeight(0.92f)
            .shadow(22.dp, RoundedCornerShape(14.dp))
            .testTag("widgets_panel"),
        shape = RoundedCornerShape(14.dp),
        color = fluent.mica,
        border = BorderStroke(1.dp, fluent.border)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "لوحة الويدجت",
                    style = MaterialTheme.typography.titleLarge,
                    color = fluent.textPrimary
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary
                )
            }

            // Clock + Device greeting card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = fluent.card,
                border = BorderStroke(0.5.dp, fluent.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.displayMedium,
                            color = fluent.accent
                        )
                        Text(
                            text = snapshot.deviceModel.ifBlank { "جهاز أندرويد" },
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (snapshot.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                            contentDescription = "البطارية",
                            tint = fluent.accent
                        )
                        Text(
                            text = "${snapshot.batteryPercent}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = fluent.textPrimary
                        )
                    }
                }
            }

            // Real System Telemetry Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = fluent.card,
                border = BorderStroke(0.5.dp, fluent.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenApp(BuiltInApp.TASK_MANAGER) }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "أداء الجهاز الحي",
                        style = MaterialTheme.typography.titleMedium,
                        color = fluent.textPrimary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Memory, null, tint = fluent.accent)
                                Spacer(Modifier.width(6.dp))
                                Text("الذاكرة (RAM)", style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary)
                            }
                            Text(
                                "${snapshot.ramUsedMb} / ${snapshot.ramTotalMb} ميجابايت",
                                style = MaterialTheme.typography.bodySmall,
                                color = fluent.textSecondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ramProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = fluent.accent
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Storage, null, tint = fluent.accent)
                                Spacer(Modifier.width(6.dp))
                                Text("التخزين", style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary)
                            }
                            Text(
                                String.format(Locale.ENGLISH, "%.1f / %.1f GB", snapshot.storageUsedGb, snapshot.storageTotalGb),
                                style = MaterialTheme.typography.bodySmall,
                                color = fluent.textSecondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { storageProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = fluent.success
                        )
                    }
                }
            }

            // Quick Note Widget (persisted automatically)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = fluent.card,
                border = BorderStroke(0.5.dp, fluent.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ملاحظة سريعة",
                        style = MaterialTheme.typography.titleMedium,
                        color = fluent.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = quickNote,
                        onValueChange = onQuickNoteChange,
                        placeholder = { Text("اكتب تذكيراً سريعاً يُحفظ تلقائياً...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_quick_note_input")
                    )
                }
            }

            // Quick App Shortcuts
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = fluent.card,
                border = BorderStroke(0.5.dp, fluent.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "اختصارات سريعة",
                        style = MaterialTheme.typography.titleMedium,
                        color = fluent.textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(
                            BuiltInApp.CALCULATOR,
                            BuiltInApp.NOTEPAD,
                            BuiltInApp.EDGE_BROWSER,
                            BuiltInApp.PAINT
                        ).forEach { app ->
                            Column(
                                modifier = Modifier
                                    .clickable { onOpenApp(app) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BuiltInAppIcon(app, size = 36.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = app.titleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

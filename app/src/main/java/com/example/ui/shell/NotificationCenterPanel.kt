package com.example.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.OsNotification
import com.example.ui.theme.LocalFluentColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NotificationCenterPanel(
    notifications: List<OsNotification>,
    onDismiss: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current

    val todayDate = remember {
        SimpleDateFormat("EEEE، d MMMM yyyy", Locale.forLanguageTag("ar")).format(Date())
    }
    val monthHeader = remember {
        SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("ar")).format(Date())
    }
    val calendarData = remember {
        val cal = Calendar.getInstance()
        val today = cal.get(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0..6 (Sun..Sat)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        Triple(today, firstDayOfWeek, maxDay)
    }
    val (today, firstOffset, maxDay) = calendarData
    val dayNames = listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")

    Surface(
        modifier = modifier
            .widthIn(max = 350.dp)
            .fillMaxWidth(0.92f)
            .shadow(22.dp, RoundedCornerShape(14.dp))
            .testTag("notification_center_panel"),
        shape = RoundedCornerShape(14.dp),
        color = fluent.mica,
        border = BorderStroke(1.dp, fluent.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "الإشعارات",
                    style = MaterialTheme.typography.titleMedium,
                    color = fluent.textPrimary
                )
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("مسح الكل")
                    }
                }
            }

            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = fluent.textSecondary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "لا توجد إشعارات جديدة",
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.id }) { note ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = fluent.card,
                            border = BorderStroke(0.5.dp, fluent.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${note.appName} • ${note.timeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fluent.accent
                                    )
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = fluent.textPrimary
                                    )
                                    Text(
                                        text = note.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = fluent.textSecondary
                                    )
                                }
                                IconButton(onClick = { onDismiss(note.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إزالة الإشعار",
                                        tint = fluent.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = fluent.border, modifier = Modifier.padding(vertical = 12.dp))

            // Arabic Calendar card
            Text(
                text = todayDate,
                style = MaterialTheme.typography.labelLarge,
                color = fluent.accent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = monthHeader,
                style = MaterialTheme.typography.titleMedium,
                color = fluent.textPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                dayNames.forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = fluent.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            val totalCells = ((firstOffset + maxDay + 6) / 7) * 7
            val rows = totalCells / 7
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (c in 0..6) {
                        val dayNum = r * 7 + c - firstOffset + 1
                        val valid = dayNum in 1..maxDay
                        val isToday = dayNum == today
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (valid) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (isToday) fluent.accent else androidx.compose.ui.graphics.Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isToday) fluent.windowSurface else fluent.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveOverlay
import com.example.model.BuiltInApp
import com.example.model.SystemSnapshot
import com.example.model.WindowInstance
import com.example.ui.theme.LocalFluentColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PinnedTaskbarApps = listOf(
    BuiltInApp.FILE_EXPLORER,
    BuiltInApp.EDGE_BROWSER,
    BuiltInApp.NOTEPAD,
    BuiltInApp.TERMINAL,
    BuiltInApp.PAINT,
    BuiltInApp.SETTINGS
)

@Composable
fun Taskbar(
    windows: List<WindowInstance>,
    focusedWindowId: String?,
    activeOverlay: ActiveOverlay,
    taskbarCentered: Boolean,
    isCompactWidth: Boolean,
    snapshot: SystemSnapshot,
    notificationCount: Int,
    onToggleOverlay: (ActiveOverlay) -> Unit,
    onAppClick: (BuiltInApp) -> Unit,
    onShowDesktop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    val tf = remember { SimpleDateFormat("HH:mm", Locale.ENGLISH) }
    val df = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH) }
    var clockStr by remember { mutableStateOf(tf.format(Date())) }
    var dateStr by remember { mutableStateOf(df.format(Date())) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15000L)
            val now = Date()
            clockStr = tf.format(now)
            dateStr = df.format(now)
        }
    }

    // Running apps that aren't in default pinned list
    val extraRunning = remember(windows) {
        windows.map { it.app }.distinct().filterNot { it in PinnedTaskbarApps }
    }
    val barApps = PinnedTaskbarApps + extraRunning

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(54.dp),
        color = fluent.taskbar,
        border = BorderStroke(0.5.dp, fluent.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // RIGHT edge in RTL: Widgets button
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (activeOverlay == ActiveOverlay.WIDGETS) fluent.subtleHover else Color.Transparent
                    )
                    .clickable { onToggleOverlay(ActiveOverlay.WIDGETS) }
                    .padding(horizontal = 10.dp)
                    .testTag("taskbar_widgets_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = "الويدجت",
                    tint = fluent.accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (taskbarCentered && !isCompactWidth) {
                Spacer(Modifier.weight(1f))
            }

            // CENTER (or start-aligned in compact): Start, Search, Task View, Apps
            Row(
                modifier = Modifier
                    .then(if (isCompactWidth) Modifier.weight(1f) else Modifier)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Start Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (activeOverlay == ActiveOverlay.START_MENU) fluent.accent.copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .clickable { onToggleOverlay(ActiveOverlay.START_MENU) }
                        .testTag("taskbar_start_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    WindowsLogoIcon(size = 24.dp)
                }

                // Search button (opens Start menu focused on search)
                if (!isCompactWidth) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleOverlay(ActiveOverlay.START_MENU) }
                            .testTag("taskbar_search_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "بحث",
                            tint = fluent.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                // Task View button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (activeOverlay == ActiveOverlay.TASK_VIEW) fluent.subtleHover else Color.Transparent
                        )
                        .clickable { onToggleOverlay(ActiveOverlay.TASK_VIEW) }
                        .testTag("taskbar_task_view_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DynamicFeed,
                        contentDescription = "عرض المهام",
                        tint = fluent.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // App icons with running indicator pill
                barApps.forEach { app ->
                    val appWindows = windows.filter { it.app == app }
                    val isRunning = appWindows.isNotEmpty()
                    val isFocused = appWindows.any { it.id == focusedWindowId && !it.isMinimized } &&
                        activeOverlay == ActiveOverlay.NONE

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isFocused) fluent.subtleHover else Color.Transparent)
                            .clickable { onAppClick(app) }
                            .testTag("taskbar_app_${app.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        BuiltInAppIcon(app = app, size = 28.dp)
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isRunning,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (isFocused) 18.dp else 7.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isFocused) fluent.accent else fluent.textSecondary)
                            )
                        }
                    }
                }
            }

            if (!isCompactWidth) {
                Spacer(Modifier.weight(1f))
            }

            // LEFT edge in RTL: System Tray (Quick Settings + Clock/Notifications + Show Desktop)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Quick Settings cluster
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (activeOverlay == ActiveOverlay.QUICK_SETTINGS) fluent.subtleHover else Color.Transparent
                        )
                        .clickable { onToggleOverlay(ActiveOverlay.QUICK_SETTINGS) }
                        .padding(horizontal = 8.dp)
                        .testTag("taskbar_quick_settings_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (snapshot.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = snapshot.networkLabel,
                        tint = fluent.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    if (!isCompactWidth) {
                        Icon(
                            imageVector = if (snapshot.volumePercent == 0) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = "الصوت",
                            tint = fluent.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Icon(
                        imageVector = when {
                            snapshot.isCharging -> Icons.Rounded.BatteryChargingFull
                            snapshot.batteryPercent > 25 -> Icons.Rounded.BatteryFull
                            else -> Icons.Rounded.BatteryStd
                        },
                        contentDescription = "البطارية ${snapshot.batteryPercent}%",
                        tint = fluent.textPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Clock & Notification Center
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (activeOverlay == ActiveOverlay.NOTIFICATION_CENTER) fluent.subtleHover else Color.Transparent
                        )
                        .clickable { onToggleOverlay(ActiveOverlay.NOTIFICATION_CENTER) }
                        .padding(horizontal = 8.dp)
                        .testTag("taskbar_clock_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = clockStr.ifEmpty { "12:00" },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = fluent.textPrimary,
                            lineHeight = 13.sp
                        )
                        if (!isCompactWidth) {
                            Text(
                                text = dateStr,
                                fontSize = 10.sp,
                                color = fluent.textSecondary,
                                lineHeight = 12.sp
                            )
                        }
                    }
                    if (notificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(fluent.accent)
                        )
                    }
                }

                // Show desktop sliver
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .fillMaxHeight()
                        .clickable(onClick = onShowDesktop)
                        .testTag("taskbar_show_desktop_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(fluent.border)
                    )
                }
            }
        }
    }
}

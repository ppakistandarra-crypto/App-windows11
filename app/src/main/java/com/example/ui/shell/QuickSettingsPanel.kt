package com.example.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SystemSnapshot
import com.example.model.ThemeMode
import com.example.ui.theme.LocalFluentColors

@Composable
fun QuickSettingsPanel(
    snapshot: SystemSnapshot,
    themeMode: ThemeMode,
    taskbarCentered: Boolean,
    showDesktopIcons: Boolean,
    windowBrightness: Float,
    onCycleTheme: () -> Unit,
    onToggleTaskbarCentered: () -> Unit,
    onToggleDesktopIcons: () -> Unit,
    onLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    val effBrightness = if (windowBrightness < 0f) 0.85f else windowBrightness

    Surface(
        modifier = modifier
            .widthIn(max = 350.dp)
            .fillMaxWidth(0.92f)
            .shadow(22.dp, RoundedCornerShape(14.dp))
            .testTag("quick_settings_panel"),
        shape = RoundedCornerShape(14.dp),
        color = fluent.mica,
        border = BorderStroke(1.dp, fluent.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile(
                    icon = if (snapshot.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    label = snapshot.networkLabel,
                    active = snapshot.isWifiConnected,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSettings
                )
                QuickTile(
                    icon = if (fluent.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    label = when (themeMode) {
                        ThemeMode.SYSTEM -> "تلقائي"
                        ThemeMode.LIGHT -> "فاتح"
                        ThemeMode.DARK -> "داكن"
                    },
                    active = themeMode != ThemeMode.SYSTEM,
                    modifier = Modifier.weight(1f),
                    onClick = onCycleTheme
                )
                QuickTile(
                    icon = Icons.Rounded.Apps,
                    label = if (taskbarCentered) "شريط وسط" else "شريط يمين",
                    active = taskbarCentered,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleTaskbarCentered
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile(
                    icon = Icons.Rounded.DesktopWindows,
                    label = if (showDesktopIcons) "أيقونات ظاهرة" else "أيقونات مخفية",
                    active = showDesktopIcons,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleDesktopIcons
                )
                QuickTile(
                    icon = Icons.Rounded.Lock,
                    label = "قفل الشاشة",
                    active = false,
                    modifier = Modifier.weight(1f),
                    onClick = onLockScreen
                )
                QuickTile(
                    icon = Icons.Rounded.Settings,
                    label = "الإعدادات",
                    active = false,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSettings
                )
            }

            Spacer(Modifier.height(18.dp))

            // Brightness slider
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Brightness6,
                    contentDescription = "السطوع",
                    tint = fluent.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = effBrightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.2f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = fluent.accent,
                        activeTrackColor = fluent.accent
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(effBrightness * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }

            // Real device Volume slider
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = "الصوت",
                    tint = fluent.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = snapshot.volumePercent / 100f,
                    onValueChange = { onVolumeChange((it * 100).toInt()) },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = fluent.accent,
                        activeTrackColor = fluent.accent
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${snapshot.volumePercent}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }

            HorizontalDivider(
                color = fluent.border,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (snapshot.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                        contentDescription = "البطارية",
                        tint = fluent.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${snapshot.batteryPercent}%${if (snapshot.isCharging) " • جاري الشحن" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = fluent.textPrimary
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "فتح الإعدادات",
                        tint = fluent.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (active) fluent.accent else fluent.card)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) {
                    if (fluent.isDark) fluent.windowSurface else fluent.windowSurface
                } else fluent.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fluent.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

package com.example.ui.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.SystemSnapshot
import com.example.model.ThemeMode
import com.example.model.WallpaperOption
import com.example.ui.theme.LocalFluentColors
import java.util.Locale

@Composable
fun SettingsApp(
    themeMode: ThemeMode,
    wallpaperOption: WallpaperOption,
    taskbarCentered: Boolean,
    showDesktopIcons: Boolean,
    lockScreenEnabled: Boolean,
    snapshot: SystemSnapshot,
    installedAppsCount: Int,
    apkSizeMb: Float,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetWallpaper: (WallpaperOption) -> Unit,
    onPickCustomWallpaper: (String) -> Unit,
    onSetTaskbarCentered: (Boolean) -> Unit,
    onSetShowDesktopIcons: (Boolean) -> Unit,
    onSetLockScreenEnabled: (Boolean) -> Unit,
    onRefreshAndroidApps: () -> Unit
) {
    val fluent = LocalFluentColors.current
    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickCustomWallpaper(uri.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fluent.windowSurface)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("إعدادات نوافذ 11", style = MaterialTheme.typography.headlineMedium, color = fluent.textPrimary)

        // Personalization / Theme
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = fluent.card,
            border = BorderStroke(0.5.dp, fluent.border)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, null, tint = fluent.accent)
                    Spacer(Modifier.width(8.dp))
                    Text("المظهر (Theme)", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                }
                Spacer(Modifier.height(8.dp))
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetThemeMode(mode) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = themeMode == mode, onClick = { onSetThemeMode(mode) })
                        Text(mode.labelAr, style = MaterialTheme.typography.bodyMedium, color = fluent.textPrimary)
                    }
                }
            }
        }

        // Wallpaper
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = fluent.card,
            border = BorderStroke(0.5.dp, fluent.border)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Wallpaper, null, tint = fluent.accent)
                    Spacer(Modifier.width(8.dp))
                    Text("خلفية سطح المكتب", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                }
                Spacer(Modifier.height(8.dp))
                WallpaperOption.entries.filter { it != WallpaperOption.CUSTOM }.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetWallpaper(opt) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = wallpaperOption == opt, onClick = { onSetWallpaper(opt) })
                        Text(opt.labelAr, style = MaterialTheme.typography.bodyMedium, color = fluent.textPrimary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("settings_pick_wallpaper_btn")
                ) {
                    Text("اختيار صورة خلفية من الهاتف")
                }
            }
        }

        // Desktop & Taskbar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = fluent.card,
            border = BorderStroke(0.5.dp, fluent.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Apps, null, tint = fluent.accent)
                    Spacer(Modifier.width(8.dp))
                    Text("سطح المكتب وشريط المهام", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                }
                SettingSwitchRow("توسيط أيقونات شريط المهام", taskbarCentered, onSetTaskbarCentered)
                HorizontalDivider(color = fluent.border)
                SettingSwitchRow("إظهار أيقونات سطح المكتب", showDesktopIcons, onSetShowDesktopIcons)
                HorizontalDivider(color = fluent.border)
                SettingSwitchRow("تفعيل شاشة القفل عند التشغيل", lockScreenEnabled, onSetLockScreenEnabled)
                HorizontalDivider(color = fluent.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تطبيقات الهاتف المكتشفة: $installedAppsCount", style = MaterialTheme.typography.bodyMedium, color = fluent.textPrimary)
                    Button(onClick = onRefreshAndroidApps) {
                        Icon(Icons.Rounded.Refresh, null)
                        Spacer(Modifier.width(6.dp))
                        Text("تحديث")
                    }
                }
            }
        }

        // About System
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = fluent.card,
            border = BorderStroke(0.5.dp, fluent.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, null, tint = fluent.accent)
                    Spacer(Modifier.width(8.dp))
                    Text("حول النظام", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                }
                Text("النظام: نوافذ 11 برو — الإصدار 24H2 (عربي RTL)", style = MaterialTheme.typography.bodyMedium, color = fluent.textPrimary)
                Text("الجهاز: ${snapshot.deviceModel} (${snapshot.androidVersion})", style = MaterialTheme.typography.bodySmall, color = fluent.textSecondary)
                Text(
                    String.format(Locale.ENGLISH, "حجم التطبيق المثبت: %.1f MB (أقل بكثير من 150 MB)", apkSizeMb),
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.success
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = fluent.textPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

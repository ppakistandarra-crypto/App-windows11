package com.example.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.VirtualFileEntity
import com.example.model.BuiltInApp
import com.example.model.InstalledAndroidApp
import com.example.ui.theme.LocalFluentColors

@Composable
fun StartMenu(
    installedApps: List<InstalledAndroidApp>,
    recentFiles: List<VirtualFileEntity>,
    onLaunchBuiltIn: (BuiltInApp) -> Unit,
    onOpenRecentFile: (VirtualFileEntity) -> Unit,
    onLaunchAndroidApp: (InstalledAndroidApp) -> Unit,
    onPinAndroidApp: (InstalledAndroidApp) -> Unit,
    onLockScreen: () -> Unit,
    onRefreshApps: () -> Unit,
    onMinimizeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    var searchQuery by remember { mutableStateOf("") }
    var showAllApps by remember { mutableStateOf(false) }
    var showPowerMenu by remember { mutableStateOf(false) }

    val q = searchQuery.trim().lowercase()
    val filteredBuiltIn = remember(q) {
        if (q.isEmpty()) BuiltInApp.entries
        else BuiltInApp.entries.filter {
            it.titleAr.lowercase().contains(q) || it.subtitleAr.lowercase().contains(q) || it.id.contains(q)
        }
    }
    val filteredAndroid = remember(q, installedApps) {
        if (q.isEmpty()) installedApps
        else installedApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }
    val filteredFiles = remember(q, recentFiles) {
        val base = recentFiles.filter { !it.isDirectory }
        if (q.isEmpty()) base.take(4)
        else base.filter { it.name.lowercase().contains(q) }.take(6)
    }

    Surface(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(0.95f)
            .height(520.dp)
            .shadow(24.dp, RoundedCornerShape(14.dp))
            .testTag("start_menu_panel"),
        shape = RoundedCornerShape(14.dp),
        color = fluent.mica,
        border = BorderStroke(1.dp, fluent.border)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "ابحث عن تطبيق أو ملف أو تطبيقات هاتفك...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = fluent.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "بحث",
                        tint = fluent.accent
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = fluent.card,
                    unfocusedContainerColor = fluent.card,
                    focusedBorderColor = fluent.accent,
                    unfocusedBorderColor = fluent.border,
                    focusedTextColor = fluent.textPrimary,
                    unfocusedTextColor = fluent.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .testTag("start_search_input")
            )

            // Main body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (showAllApps || q.isNotEmpty()) "كافة التطبيقات" else "المثبتة",
                        style = MaterialTheme.typography.titleMedium,
                        color = fluent.textPrimary
                    )
                    TextButton(
                        onClick = { showAllApps = !showAllApps },
                        modifier = Modifier.testTag("start_toggle_all_apps_btn")
                    ) {
                        Text(if (showAllApps) "العودة للمثبتة" else "كافة التطبيقات (${installedApps.size + BuiltInApp.entries.size})")
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = if (showAllApps) Icons.Rounded.ArrowForward else Icons.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                if (!showAllApps && q.isEmpty()) {
                    // Pinned Built-in Grid
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 86.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(BuiltInApp.entries, key = { it.id }) { app ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onLaunchBuiltIn(app) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("start_app_${app.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BuiltInAppIcon(app = app, size = 38.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = app.titleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fluent.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "مقترح — الملفات الأخيرة",
                        style = MaterialTheme.typography.titleMedium,
                        color = fluent.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    if (filteredFiles.isEmpty()) {
                        Text(
                            text = "لا توجد ملفات حديثة بعد",
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filteredFiles, key = { it.id }) { file ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenRecentFile(file) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = fluent.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = file.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = fluent.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = file.parentFolder,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fluent.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // All Apps (Built-in + Real Android Apps + matching files)
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        if (filteredBuiltIn.isNotEmpty()) {
                            item {
                                Text(
                                    text = "تطبيقات نوافذ 11",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.accent,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                            items(filteredBuiltIn, key = { "b_${it.id}" }) { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onLaunchBuiltIn(app) }
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BuiltInAppIcon(app = app, size = 30.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = app.titleAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = fluent.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (filteredFiles.isNotEmpty() && q.isNotEmpty()) {
                            item {
                                Text(
                                    text = "ملفات مطابقة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.accent,
                                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                                )
                            }
                            items(filteredFiles, key = { "f_${it.id}" }) { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenRecentFile(file) }
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = fluent.accent
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = fluent.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "تطبيقات الهاتف المثبتة (${filteredAndroid.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.accent
                                )
                                IconButton(onClick = onRefreshApps) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "تحديث تطبيقات الهاتف",
                                        tint = fluent.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        items(filteredAndroid, key = { "a_${it.packageName}" }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onLaunchAndroidApp(app) }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AndroidAppDrawableIcon(
                                    drawable = app.icon,
                                    contentDescription = app.label,
                                    size = 32.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = fluent.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onPinAndroidApp(app) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "تثبيت على سطح المكتب",
                                        tint = fluent.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = fluent.border)

            // Bottom Footer (User + Power Menu)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .background(fluent.card.copy(alpha = 0.65f))
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onLaunchBuiltIn(BuiltInApp.SETTINGS) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(fluent.accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "المستخدم",
                            tint = fluent.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "المستخدم المحلي",
                        style = MaterialTheme.typography.labelLarge,
                        color = fluent.textPrimary
                    )
                }

                Box {
                    IconButton(
                        onClick = { showPowerMenu = true },
                        modifier = Modifier.testTag("start_power_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "الطاقة",
                            tint = fluent.textPrimary
                        )
                    }
                    DropdownMenu(
                        expanded = showPowerMenu,
                        onDismissRequest = { showPowerMenu = false },
                        containerColor = fluent.acrylic
                    ) {
                        DropdownMenuItem(
                            text = { Text("قفل الشاشة", color = fluent.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = fluent.accent) },
                            onClick = {
                                showPowerMenu = false
                                onLockScreen()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("تصغير كافة النوافذ", color = fluent.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Refresh, null, tint = fluent.textPrimary) },
                            onClick = {
                                showPowerMenu = false
                                onMinimizeAll()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("الإعدادات وحول النظام", color = fluent.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Settings, null, tint = fluent.textPrimary) },
                            onClick = {
                                showPowerMenu = false
                                onLaunchBuiltIn(BuiltInApp.SETTINGS)
                            }
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.shell

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.VirtualFileEntity
import com.example.model.ActiveOverlay
import com.example.model.BuiltInApp
import com.example.model.ThemeMode
import com.example.model.WallpaperOption
import com.example.ui.apps.CalculatorApp
import com.example.ui.apps.EdgeBrowserApp
import com.example.ui.apps.FileExplorerApp
import com.example.ui.apps.MediaPlayerApp
import com.example.ui.apps.NotepadApp
import com.example.ui.apps.PaintApp
import com.example.ui.apps.RecycleBinApp
import com.example.ui.apps.SettingsApp
import com.example.ui.apps.TaskManagerApp
import com.example.ui.apps.TerminalApp
import com.example.ui.theme.LocalFluentColors
import com.example.viewmodel.DesktopViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private sealed class DesktopIconEntry(val key: String, val label: String) {
    data class BuiltIn(val app: BuiltInApp) : DesktopIconEntry("b_${app.id}", app.titleAr)
    data class AndroidShortcut(
        val packageName: String,
        val appLabel: String
    ) : DesktopIconEntry("a_$packageName", appLabel)
}

@Composable
fun DesktopSurface(
    viewModel: DesktopViewModel,
    isDarkResolved: Boolean
) {
    val fluent = LocalFluentColors.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
    val activeOverlay by viewModel.activeOverlay.collectAsStateWithLifecycle()
    val windows by viewModel.windows.collectAsStateWithLifecycle()
    val focusedWindowId by viewModel.focusedWindowId.collectAsStateWithLifecycle()
    val contextMenu by viewModel.contextMenu.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val wallpaperOption by viewModel.wallpaperOption.collectAsStateWithLifecycle()
    val customWallpaperUri by viewModel.customWallpaperUri.collectAsStateWithLifecycle()
    val taskbarCentered by viewModel.taskbarCentered.collectAsStateWithLifecycle()
    val showDesktopIcons by viewModel.showDesktopIcons.collectAsStateWithLifecycle()
    val lockScreenEnabled by viewModel.lockScreenEnabled.collectAsStateWithLifecycle()
    val windowBrightness by viewModel.windowBrightness.collectAsStateWithLifecycle()
    val quickNote by viewModel.quickNote.collectAsStateWithLifecycle()
    val snapshot by viewModel.systemSnapshot.collectAsStateWithLifecycle()
    val ramHistory by viewModel.ramHistory.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val allActiveFiles by viewModel.allActiveFiles.collectAsStateWithLifecycle()
    val trashedFiles by viewModel.trashedFiles.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val pinnedItems by viewModel.pinnedItems.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showNewFolderPrompt by remember { mutableStateOf(false) }
    var showNewNotePrompt by remember { mutableStateOf(false) }
    var promptName by remember { mutableStateOf("") }

    // Smart Android Back button handling
    BackHandler(enabled = !isLocked && (activeOverlay != ActiveOverlay.NONE || contextMenu.visible || windows.any { !it.isMinimized })) {
        when {
            contextMenu.visible -> viewModel.dismissMenus()
            activeOverlay != ActiveOverlay.NONE -> viewModel.closeOverlay()
            else -> {
                val top = windows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
                if (top != null) viewModel.minimizeWindow(top.id)
            }
        }
    }

    // Resolve wallpaper model
    val wallpaperModel: Any = when (wallpaperOption) {
        WallpaperOption.AUTO_BLOOM -> if (isDarkResolved) R.drawable.img_wallpaper_bloom_dark else R.drawable.img_wallpaper_bloom_light
        WallpaperOption.BLOOM_LIGHT -> R.drawable.img_wallpaper_bloom_light
        WallpaperOption.BLOOM_DARK -> R.drawable.img_wallpaper_bloom_dark
        WallpaperOption.LOCK_MOUNTAINS -> R.drawable.img_lock_screen
        WallpaperOption.CUSTOM -> customWallpaperUri?.let { Uri.parse(it) }
            ?: if (isDarkResolved) R.drawable.img_wallpaper_bloom_dark else R.drawable.img_wallpaper_bloom_light
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(if (isDarkResolved) R.drawable.img_wallpaper_bloom_dark else R.drawable.img_wallpaper_bloom_light)
    } else null

    val desktopEntries = remember(pinnedItems) {
        val core = listOf(
            BuiltInApp.THIS_PC,
            BuiltInApp.FILE_EXPLORER,
            BuiltInApp.RECYCLE_BIN,
            BuiltInApp.EDGE_BROWSER,
            BuiltInApp.NOTEPAD,
            BuiltInApp.CALCULATOR,
            BuiltInApp.TERMINAL,
            BuiltInApp.PAINT,
            BuiltInApp.MEDIA_PLAYER,
            BuiltInApp.TASK_MANAGER,
            BuiltInApp.SETTINGS
        ).map { DesktopIconEntry.BuiltIn(it) }
        val androidPins = pinnedItems
            .filter { it.isAndroidApp && it.onDesktop }
            .map { DesktopIconEntry.AndroidShortcut(it.itemKey.removePrefix("android:"), it.label) }
        core + androidPins
    }

    val apkSizeMb by viewModel.apkSizeMb.collectAsStateWithLifecycle()

    androidx.compose.animation.Crossfade(targetState = isLocked, label = "lock_transition") { locked ->
        if (locked) {
            LockScreen(
                snapshot = snapshot,
                onUnlock = { viewModel.unlock() }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val rootIsCompact = maxWidth < 600.dp

        // Wallpaper Layer (full-bleed edge-to-edge)
        AsyncImage(
            model = wallpaperModel,
            contentDescription = "خلفية سطح المكتب",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Slight scrim for crisp icon text readability on any wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDarkResolved) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f))
        )

        // Main Desktop + Taskbar Column
        Column(modifier = Modifier.fillMaxSize()) {
            // Workspace area (respecting statusBars / display cutout at top)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { viewModel.dismissMenus() },
                            onLongPress = { offset -> viewModel.showContextMenu(offset.x, offset.y) }
                        )
                    }
            ) {
                val workspaceW = maxWidth
                val workspaceH = maxHeight
                val isCompactPortrait = maxWidth < 600.dp

                // Desktop Icons Grid
                if (showDesktopIcons) {
                    val iconCols = if (isCompactPortrait) 4 else 6
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(iconCols),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(desktopEntries, key = { it.key }) { entry ->
                            val textColor = if (isDarkResolved || wallpaperOption == WallpaperOption.LOCK_MOUNTAINS || wallpaperOption == WallpaperOption.BLOOM_DARK) {
                                Color.White
                            } else {
                                Color(0xFF102030)
                            }
                            val textShadow = if (textColor == Color.White) {
                                Shadow(color = Color.Black.copy(alpha = 0.75f), blurRadius = 6f)
                            } else {
                                Shadow(color = Color.White.copy(alpha = 0.85f), blurRadius = 6f)
                            }

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        when (entry) {
                                            is DesktopIconEntry.BuiltIn -> viewModel.openApp(entry.app)
                                            is DesktopIconEntry.AndroidShortcut -> viewModel.launchAndroidApp(entry.packageName, entry.appLabel)
                                        }
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("desktop_icon_${entry.key}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when (entry) {
                                    is DesktopIconEntry.BuiltIn -> BuiltInAppIcon(entry.app, size = 46.dp)
                                    is DesktopIconEntry.AndroidShortcut -> {
                                        val match = installedApps.firstOrNull { it.packageName == entry.packageName }
                                        AndroidAppDrawableIcon(match?.icon, entry.appLabel, size = 46.dp)
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = entry.label,
                                    style = TextStyle(
                                        fontSize = 11.5.sp,
                                        color = textColor,
                                        shadow = textShadow
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Active Windows Layer
                windows.filter { !it.isMinimized }.sortedBy { it.zIndex }.forEach { win ->
                    WindowFrame(
                        window = win,
                        isFocused = win.id == focusedWindowId,
                        isCompactPortrait = isCompactPortrait,
                        maxContainerWidth = workspaceW,
                        maxContainerHeight = workspaceH,
                        onFocus = { viewModel.focusWindow(win.id) },
                        onMinimize = { viewModel.minimizeWindow(win.id) },
                        onToggleMaximize = { viewModel.toggleMaximize(win.id) },
                        onClose = { viewModel.closeWindow(win.id) },
                        onSnap = { mode -> viewModel.setSnapMode(win.id, mode) },
                        onDragDelta = { dx, dy -> viewModel.moveWindow(win.id, dx, dy) },
                        onResizeDelta = { dw, dh -> viewModel.resizeWindow(win.id, dw, dh) }
                    ) {
                        when (win.app) {
                            BuiltInApp.FILE_EXPLORER -> FileExplorerApp(
                                allFiles = allActiveFiles,
                                snapshot = snapshot,
                                initialFolder = win.launchFolder ?: "/",
                                onOpenTextFile = { fileId -> viewModel.openApp(BuiltInApp.NOTEPAD, launchFileId = fileId) },
                                onOpenMediaUri = { uri -> viewModel.openApp(BuiltInApp.MEDIA_PLAYER, launchMediaUri = uri) },
                                onCreateFolder = { p, n -> viewModel.createNewFolder(p, n) },
                                onCreateTextFile = { p, n -> viewModel.createNewTextFile(p, n) },
                                onImportExternal = { p, n, u, m, s -> viewModel.importExternalFile(p, n, u, m, s) },
                                onDeleteToTrash = { id -> viewModel.moveFileToTrash(id) }
                            )
                            BuiltInApp.THIS_PC -> FileExplorerApp(
                                allFiles = allActiveFiles,
                                snapshot = snapshot,
                                initialFolder = "THIS_PC",
                                onOpenTextFile = { fileId -> viewModel.openApp(BuiltInApp.NOTEPAD, launchFileId = fileId) },
                                onOpenMediaUri = { uri -> viewModel.openApp(BuiltInApp.MEDIA_PLAYER, launchMediaUri = uri) },
                                onCreateFolder = { p, n -> viewModel.createNewFolder(p, n) },
                                onCreateTextFile = { p, n -> viewModel.createNewTextFile(p, n) },
                                onImportExternal = { p, n, u, m, s -> viewModel.importExternalFile(p, n, u, m, s) },
                                onDeleteToTrash = { id -> viewModel.moveFileToTrash(id) }
                            )
                            BuiltInApp.EDGE_BROWSER -> EdgeBrowserApp(
                                bookmarks = bookmarks,
                                history = history,
                                initialUrl = win.launchUrl,
                                onAddBookmark = { t, u -> scope.launch { viewModel.repository.addBookmark(t, u); viewModel.showToast("تمت الإضافة للمفضلة") } },
                                onRecordHistory = { t, u -> scope.launch { viewModel.repository.recordHistory(t, u) } },
                                onClearHistory = { scope.launch { viewModel.repository.clearHistory(); viewModel.showToast("تم مسح السجل") } }
                            )
                            BuiltInApp.NOTEPAD -> NotepadApp(
                                launchFileId = win.launchFileId,
                                loadFile = { id -> viewModel.repository.getFileById(id) },
                                onSaveFile = { id, name, content ->
                                    if (id != null) {
                                        val existing = viewModel.repository.getFileById(id)
                                        if (existing != null) {
                                            viewModel.repository.updateFile(
                                                existing.copy(
                                                    name = name,
                                                    textContent = content,
                                                    sizeBytes = content.toByteArray().size.toLong(),
                                                    updatedAt = System.currentTimeMillis()
                                                )
                                            )
                                            return@NotepadApp id
                                        }
                                    }
                                    viewModel.repository.createTextFile("/المستندات", name, content)
                                },
                                onSavedToast = { viewModel.showToast(it) }
                            )
                            BuiltInApp.CALCULATOR -> CalculatorApp(
                                onCopied = { viewModel.showToast(it) }
                            )
                            BuiltInApp.TERMINAL -> TerminalApp(
                                allFiles = allActiveFiles,
                                snapshot = snapshot,
                                onCreateFolder = { p, n -> viewModel.createNewFolder(p, n) },
                                onCreateFile = { p, n, c -> viewModel.createNewTextFile(p, n, c) },
                                onDeleteToTrash = { id -> viewModel.moveFileToTrash(id) },
                                onOpenApp = { app -> viewModel.openApp(app) },
                                onSetTheme = { mode -> viewModel.setThemeMode(mode) }
                            )
                            BuiltInApp.TASK_MANAGER -> TaskManagerApp(
                                windows = windows,
                                snapshot = snapshot,
                                ramHistory = ramHistory,
                                onEndTask = { id -> viewModel.closeWindow(id) },
                                onFocusWindow = { id -> viewModel.focusWindow(id) }
                            )
                            BuiltInApp.PAINT -> PaintApp(
                                onSaveToExplorer = { name, path, size ->
                                    viewModel.importExternalFile("/الصور", name, path, "image/png", size)
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                            BuiltInApp.MEDIA_PLAYER -> MediaPlayerApp(
                                initialMediaUri = win.launchMediaUri
                            )
                            BuiltInApp.RECYCLE_BIN -> RecycleBinApp(
                                trashedFiles = trashedFiles,
                                onRestore = { id -> viewModel.restoreFile(id) },
                                onDeletePermanently = { id -> viewModel.deletePermanently(id) },
                                onEmptyAll = { viewModel.emptyRecycleBin() }
                            )
                            BuiltInApp.SETTINGS -> SettingsApp(
                                themeMode = themeMode,
                                wallpaperOption = wallpaperOption,
                                taskbarCentered = taskbarCentered,
                                showDesktopIcons = showDesktopIcons,
                                lockScreenEnabled = lockScreenEnabled,
                                snapshot = snapshot,
                                installedAppsCount = installedApps.size,
                                apkSizeMb = apkSizeMb,
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onSetWallpaper = { viewModel.setWallpaper(it) },
                                onPickCustomWallpaper = { uri -> viewModel.setCustomWallpaperUri(uri) },
                                onSetTaskbarCentered = { viewModel.setTaskbarCentered(it) },
                                onSetShowDesktopIcons = { viewModel.setShowDesktopIcons(it) },
                                onSetLockScreenEnabled = { viewModel.setLockScreenEnabled(it) },
                                onRefreshAndroidApps = { viewModel.refreshInstalledApps(); viewModel.showToast("تم تحديث قائمة التطبيقات") }
                            )
                        }
                    }
                }

                // Desktop Long-Press Context Menu
                if (contextMenu.visible) {
                    val maxX = with(density) { (workspaceW - 220.dp).toPx() }.coerceAtLeast(0f)
                    val maxY = with(density) { (workspaceH - 250.dp).toPx() }.coerceAtLeast(0f)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = fluent.acrylic,
                        border = BorderStroke(1.dp, fluent.border),
                        modifier = Modifier
                            .zIndex(900f)
                            .offset {
                                IntOffset(
                                    x = contextMenu.xPx.coerceIn(0f, maxX).roundToInt(),
                                    y = contextMenu.yPx.coerceIn(0f, maxY).roundToInt()
                                )
                            }
                            .width(210.dp)
                            .shadow(16.dp, RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            DropdownMenuItem(
                                text = { Text("تحديث", color = fluent.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Refresh, null, tint = fluent.accent) },
                                onClick = { viewModel.refreshDesktop() }
                            )
                            DropdownMenuItem(
                                text = { Text("مجلد جديد", color = fluent.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, null, tint = fluent.accent) },
                                onClick = {
                                    viewModel.dismissMenus()
                                    promptName = ""
                                    showNewFolderPrompt = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("مستند نصي جديد", color = fluent.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.NoteAdd, null, tint = fluent.accent) },
                                onClick = {
                                    viewModel.dismissMenus()
                                    promptName = ""
                                    showNewNotePrompt = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تخصيص المظهر", color = fluent.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Palette, null, tint = fluent.accent) },
                                onClick = {
                                    viewModel.dismissMenus()
                                    viewModel.openApp(BuiltInApp.SETTINGS)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (showDesktopIcons) "إخفاء الأيقونات" else "إظهار الأيقونات", color = fluent.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.DisplaySettings, null, tint = fluent.textSecondary) },
                                onClick = {
                                    viewModel.setShowDesktopIcons(!showDesktopIcons)
                                    viewModel.dismissMenus()
                                }
                            )
                        }
                    }
                }

                // Scrim when panel overlay open
                if (activeOverlay != ActiveOverlay.NONE && activeOverlay != ActiveOverlay.TASK_VIEW) {
                    Box(
                        modifier = Modifier
                            .zIndex(940f)
                            .fillMaxSize()
                            .clickable(onClick = { viewModel.closeOverlay() })
                    )
                }

                // Start Menu Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeOverlay == ActiveOverlay.START_MENU,
                    enter = fadeIn() + slideInVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        initialOffsetY = { it / 5 }
                    ),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 }),
                    modifier = Modifier
                        .zIndex(950f)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                ) {
                    StartMenu(
                        installedApps = installedApps,
                        recentFiles = allActiveFiles,
                        onLaunchBuiltIn = { app -> viewModel.openApp(app) },
                        onOpenRecentFile = { f ->
                            when {
                                f.mimeType.startsWith("image/") || f.mimeType.startsWith("video/") -> {
                                    f.externalUri?.let { viewModel.openApp(BuiltInApp.MEDIA_PLAYER, launchMediaUri = it) }
                                }
                                else -> viewModel.openApp(BuiltInApp.NOTEPAD, launchFileId = f.id)
                            }
                        },
                        onLaunchAndroidApp = { app -> viewModel.launchAndroidApp(app.packageName, app.label) },
                        onPinAndroidApp = { app -> viewModel.pinAndroidApp(app, onDesktop = true) },
                        onLockScreen = { viewModel.lockScreen() },
                        onRefreshApps = { viewModel.refreshInstalledApps(); viewModel.showToast("تم تحديث تطبيقات الهاتف") },
                        onMinimizeAll = { viewModel.minimizeAll() }
                    )
                }

                // Quick Settings Overlay (above system tray on LEFT edge in RTL -> Alignment.BottomEnd)
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeOverlay == ActiveOverlay.QUICK_SETTINGS,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 5 }),
                    modifier = Modifier
                        .zIndex(950f)
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 10.dp)
                ) {
                    QuickSettingsPanel(
                        snapshot = snapshot,
                        themeMode = themeMode,
                        taskbarCentered = taskbarCentered,
                        showDesktopIcons = showDesktopIcons,
                        windowBrightness = windowBrightness,
                        onCycleTheme = {
                            val next = when (themeMode) {
                                ThemeMode.SYSTEM -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.SYSTEM
                            }
                            viewModel.setThemeMode(next)
                        },
                        onToggleTaskbarCentered = { viewModel.setTaskbarCentered(!taskbarCentered) },
                        onToggleDesktopIcons = { viewModel.setShowDesktopIcons(!showDesktopIcons) },
                        onLockScreen = { viewModel.lockScreen() },
                        onOpenSettings = { viewModel.openApp(BuiltInApp.SETTINGS) },
                        onBrightnessChange = { viewModel.setWindowBrightness(it) },
                        onVolumeChange = { viewModel.setVolumePercent(it) }
                    )
                }

                // Notification Center + Calendar Overlay (LEFT edge in RTL -> Alignment.BottomEnd)
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeOverlay == ActiveOverlay.NOTIFICATION_CENTER,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 5 }),
                    modifier = Modifier
                        .zIndex(950f)
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 10.dp)
                ) {
                    NotificationCenterPanel(
                        notifications = notifications,
                        onDismiss = { viewModel.dismissNotification(it) },
                        onClearAll = { viewModel.clearAllNotifications() }
                    )
                }

                // Widgets Panel (RIGHT edge in RTL -> Alignment.CenterStart)
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeOverlay == ActiveOverlay.WIDGETS,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 }),
                    modifier = Modifier
                        .zIndex(950f)
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp, top = 10.dp, bottom = 10.dp)
                ) {
                    WidgetsPanel(
                        snapshot = snapshot,
                        quickNote = quickNote,
                        onQuickNoteChange = { viewModel.setQuickNote(it) },
                        onOpenApp = { app -> viewModel.openApp(app) }
                    )
                }

                // Task View Switcher
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeOverlay == ActiveOverlay.TASK_VIEW,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.zIndex(960f)
                ) {
                    TaskViewOverlay(
                        windows = windows,
                        focusedWindowId = focusedWindowId,
                        onSelectWindow = { id -> viewModel.focusWindow(id) },
                        onCloseWindow = { id -> viewModel.closeWindow(id) },
                        onDismiss = { viewModel.closeOverlay() }
                    )
                }

                // Transient OS Toast
                androidx.compose.animation.AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                    modifier = Modifier
                        .zIndex(990f)
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = fluent.acrylic,
                        border = BorderStroke(0.5.dp, fluent.border),
                        modifier = Modifier.shadow(10.dp, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = toastMessage.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = fluent.textPrimary,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Bottom Taskbar
            Taskbar(
                windows = windows,
                focusedWindowId = focusedWindowId,
                activeOverlay = activeOverlay,
                taskbarCentered = taskbarCentered,
                isCompactWidth = rootIsCompact,
                snapshot = snapshot,
                notificationCount = notifications.size,
                onToggleOverlay = { overlay -> viewModel.toggleOverlay(overlay) },
                onAppClick = { app -> viewModel.onTaskbarAppClick(app) },
                onShowDesktop = { viewModel.minimizeAll() }
            )
        }
            }
        }
    }

    // Quick creation dialogs from desktop context menu
    if (showNewFolderPrompt) {
        AlertDialog(
            onDismissRequest = { showNewFolderPrompt = false },
            title = { Text("مجلد جديد على القرص المحلي") },
            text = {
                OutlinedTextField(
                    value = promptName,
                    onValueChange = { promptName = it },
                    placeholder = { Text("اسم المجلد") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createNewFolder("/", promptName.ifBlank { "مجلد جديد" })
                    showNewFolderPrompt = false
                }) { Text("إنشاء") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderPrompt = false }) { Text("إلغاء") }
            }
        )
    }

    if (showNewNotePrompt) {
        AlertDialog(
            onDismissRequest = { showNewNotePrompt = false },
            title = { Text("مستند نصي جديد") },
            text = {
                OutlinedTextField(
                    value = promptName,
                    onValueChange = { promptName = it },
                    placeholder = { Text("اسم الملف") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createNewTextFile("/المستندات", promptName.ifBlank { "مستند جديد" }, openInNotepad = true)
                    showNewNotePrompt = false
                }) { Text("إنشاء وفتح") }
            },
            dismissButton = {
                TextButton(onClick = { showNewNotePrompt = false }) { Text("إلغاء") }
            }
        )
    }
}

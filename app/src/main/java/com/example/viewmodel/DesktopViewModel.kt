package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BookmarkEntity
import com.example.data.DesktopRepository
import com.example.data.HistoryEntity
import com.example.data.PinnedItemEntity
import com.example.data.SettingsStore
import com.example.data.SystemInfoProvider
import com.example.data.VirtualFileEntity
import com.example.model.ActiveOverlay
import com.example.model.BuiltInApp
import com.example.model.ContextMenuState
import com.example.model.InstalledAndroidApp
import com.example.model.OsNotification
import com.example.model.SnapMode
import com.example.model.SystemSnapshot
import com.example.model.ThemeMode
import com.example.model.WallpaperOption
import com.example.model.WindowInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class DesktopViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val repository = DesktopRepository(db)
    private val settings = SettingsStore(application)
    val systemInfo = SystemInfoProvider(application)

    private val _isLocked = MutableStateFlow(settings.isLockScreenEnabled())
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _activeOverlay = MutableStateFlow(ActiveOverlay.NONE)
    val activeOverlay: StateFlow<ActiveOverlay> = _activeOverlay.asStateFlow()

    private val _windows = MutableStateFlow<List<WindowInstance>>(emptyList())
    val windows: StateFlow<List<WindowInstance>> = _windows.asStateFlow()

    private val _focusedWindowId = MutableStateFlow<String?>(null)
    val focusedWindowId: StateFlow<String?> = _focusedWindowId.asStateFlow()

    private val _contextMenu = MutableStateFlow(ContextMenuState())
    val contextMenu: StateFlow<ContextMenuState> = _contextMenu.asStateFlow()

    private val _themeMode = MutableStateFlow(settings.getThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _wallpaperOption = MutableStateFlow(settings.getWallpaper())
    val wallpaperOption: StateFlow<WallpaperOption> = _wallpaperOption.asStateFlow()

    private val _customWallpaperUri = MutableStateFlow(settings.getCustomWallpaperUri())
    val customWallpaperUri: StateFlow<String?> = _customWallpaperUri.asStateFlow()

    private val _taskbarCentered = MutableStateFlow(settings.isTaskbarCentered())
    val taskbarCentered: StateFlow<Boolean> = _taskbarCentered.asStateFlow()

    private val _showDesktopIcons = MutableStateFlow(settings.isShowDesktopIcons())
    val showDesktopIcons: StateFlow<Boolean> = _showDesktopIcons.asStateFlow()

    private val _lockScreenEnabled = MutableStateFlow(settings.isLockScreenEnabled())
    val lockScreenEnabled: StateFlow<Boolean> = _lockScreenEnabled.asStateFlow()

    private val _windowBrightness = MutableStateFlow(settings.getWindowBrightness())
    val windowBrightness: StateFlow<Float> = _windowBrightness.asStateFlow()

    private val _quickNote = MutableStateFlow(settings.getQuickNote())
    val quickNote: StateFlow<String> = _quickNote.asStateFlow()

    private val _systemSnapshot = MutableStateFlow(SystemSnapshot())
    val systemSnapshot: StateFlow<SystemSnapshot> = _systemSnapshot.asStateFlow()

    private val _apkSizeMb = MutableStateFlow(0f)
    val apkSizeMb: StateFlow<Float> = _apkSizeMb.asStateFlow()

    private val _ramHistory = MutableStateFlow<List<Float>>(emptyList())
    val ramHistory: StateFlow<List<Float>> = _ramHistory.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAndroidApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledAndroidApp>> = _installedApps.asStateFlow()

    private val _notifications = MutableStateFlow(
        listOf(
            OsNotification(
                id = "welcome",
                appName = "النظام",
                title = "مرحباً بك في نوافذ 11",
                body = "النظام جاهز للاستخدام — يمكنك فتح النوافذ أو تشغيل تطبيقات هاتفك.",
                timeLabel = currentTimeLabel()
            )
        )
    )
    val notifications: StateFlow<List<OsNotification>> = _notifications.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _desktopRefreshTick = MutableStateFlow(0)
    val desktopRefreshTick: StateFlow<Int> = _desktopRefreshTick.asStateFlow()

    private var nextZIndex = 1
    private var cascadeStep = 0

    val allActiveFiles: StateFlow<List<VirtualFileEntity>> = repository.allActiveFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedFiles: StateFlow<List<VirtualFileEntity>> = repository.trashedFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pinnedItems: StateFlow<List<PinnedItemEntity>> = repository.pinnedItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            delay(150L)
            withContext(Dispatchers.IO) {
                repository.seedDefaultsIfNeeded()
                _apkSizeMb.value = systemInfo.getAppPackageSizeMb()
            }
        }
        viewModelScope.launch {
            delay(500L)
            val apps = withContext(Dispatchers.IO) { systemInfo.getInstalledLauncherApps() }
            _installedApps.value = apps
        }
        startTelemetryLoop()
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            delay(250L)
            while (true) {
                val snap = withContext(Dispatchers.IO) { systemInfo.getSnapshot() }
                _systemSnapshot.value = snap
                val ratio = (snap.ramUsedMb.toFloat() / snap.ramTotalMb.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                _ramHistory.update { old -> (old + ratio).takeLast(30) }
                delay(3500L)
            }
        }
    }

    fun refreshSnapshotNow() {
        viewModelScope.launch {
            _systemSnapshot.value = withContext(Dispatchers.IO) { systemInfo.getSnapshot() }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { systemInfo.getInstalledLauncherApps() }
            _installedApps.value = apps
        }
    }

    fun refreshDesktop() {
        _desktopRefreshTick.update { it + 1 }
        dismissMenus()
        refreshInstalledApps()
        showToast("تم تحديث سطح المكتب")
    }

    fun unlock() {
        _isLocked.value = false
    }

    fun lockScreen() {
        _activeOverlay.value = ActiveOverlay.NONE
        _contextMenu.value = ContextMenuState(false)
        _isLocked.value = true
    }

    fun toggleOverlay(overlay: ActiveOverlay) {
        _contextMenu.value = ContextMenuState(false)
        _activeOverlay.update { current ->
            if (current == overlay) ActiveOverlay.NONE else overlay
        }
        if (overlay == ActiveOverlay.QUICK_SETTINGS || overlay == ActiveOverlay.WIDGETS) {
            refreshSnapshotNow()
        }
    }

    fun closeOverlay() {
        _activeOverlay.value = ActiveOverlay.NONE
    }

    fun showContextMenu(xPx: Float, yPx: Float) {
        _activeOverlay.value = ActiveOverlay.NONE
        _contextMenu.value = ContextMenuState(visible = true, xPx = xPx, yPx = yPx)
    }

    fun dismissMenus() {
        _contextMenu.value = ContextMenuState(false)
        if (_activeOverlay.value != ActiveOverlay.NONE) {
            _activeOverlay.value = ActiveOverlay.NONE
        }
    }

    fun openApp(
        app: BuiltInApp,
        launchFileId: Long? = null,
        launchUrl: String? = null,
        launchMediaUri: String? = null,
        launchFolder: String? = null,
        forceNewWindow: Boolean = false
    ) {
        _activeOverlay.value = ActiveOverlay.NONE
        _contextMenu.value = ContextMenuState(false)

        val current = _windows.value
        if (!forceNewWindow && launchFileId == null && launchUrl == null && launchMediaUri == null && launchFolder == null) {
            val existing = current.firstOrNull { it.app == app }
            if (existing != null) {
                focusWindow(existing.id)
                return
            }
        }

        val shift = (cascadeStep % 5) * 24f
        cascadeStep++
        val newWin = WindowInstance(
            id = UUID.randomUUID().toString(),
            app = app,
            title = if (app == BuiltInApp.THIS_PC) "هذا الكمبيوتر" else app.titleAr,
            isMinimized = false,
            snapMode = SnapMode.NONE,
            zIndex = ++nextZIndex,
            offsetXDp = shift - 20f,
            offsetYDp = shift - 12f,
            widthDp = app.defaultWidthDp,
            heightDp = app.defaultHeightDp,
            launchFileId = launchFileId,
            launchUrl = launchUrl,
            launchMediaUri = launchMediaUri,
            launchFolder = launchFolder
        )
        _windows.update { it + newWin }
        _focusedWindowId.value = newWin.id
    }

    fun focusWindow(id: String) {
        val z = ++nextZIndex
        _windows.update { list ->
            list.map { win ->
                if (win.id == id) win.copy(zIndex = z, isMinimized = false) else win
            }
        }
        _focusedWindowId.value = id
        _activeOverlay.value = ActiveOverlay.NONE
    }

    fun onTaskbarAppClick(app: BuiltInApp) {
        val existing = _windows.value.filter { it.app == app }
        if (existing.isEmpty()) {
            openApp(app)
            return
        }
        val top = existing.maxByOrNull { it.zIndex } ?: return
        if (!top.isMinimized && _focusedWindowId.value == top.id && _activeOverlay.value == ActiveOverlay.NONE) {
            minimizeWindow(top.id)
        } else {
            focusWindow(top.id)
        }
    }

    fun minimizeWindow(id: String) {
        _windows.update { list ->
            list.map { if (it.id == id) it.copy(isMinimized = true) else it }
        }
        val next = _windows.value.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
        _focusedWindowId.value = next?.id
    }

    fun minimizeAll() {
        _windows.update { list -> list.map { it.copy(isMinimized = true) } }
        _focusedWindowId.value = null
        _activeOverlay.value = ActiveOverlay.NONE
    }

    fun closeWindow(id: String) {
        _windows.update { list -> list.filterNot { it.id == id } }
        val next = _windows.value.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
        _focusedWindowId.value = next?.id
    }

    fun toggleMaximize(id: String) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == id) {
                    val newSnap = if (win.snapMode == SnapMode.MAXIMIZED) SnapMode.NONE else SnapMode.MAXIMIZED
                    win.copy(snapMode = newSnap, zIndex = ++nextZIndex)
                } else win
            }
        }
        _focusedWindowId.value = id
    }

    fun setSnapMode(id: String, mode: SnapMode) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == id) win.copy(snapMode = mode, isMinimized = false, zIndex = ++nextZIndex) else win
            }
        }
        _focusedWindowId.value = id
    }

    fun moveWindow(id: String, deltaXDp: Float, deltaYDp: Float) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == id && win.snapMode == SnapMode.NONE) {
                    win.copy(
                        offsetXDp = (win.offsetXDp + deltaXDp).coerceIn(-400f, 400f),
                        offsetYDp = (win.offsetYDp + deltaYDp).coerceIn(-220f, 260f)
                    )
                } else win
            }
        }
    }

    fun resizeWindow(id: String, deltaWDp: Float, deltaHDp: Float) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == id && win.snapMode == SnapMode.NONE) {
                    win.copy(
                        widthDp = (win.widthDp + deltaWDp).coerceIn(280f, 1100f),
                        heightDp = (win.heightDp + deltaHDp).coerceIn(240f, 800f)
                    )
                } else win
            }
        }
    }

    fun updateWindowTitle(id: String, newTitle: String) {
        _windows.update { list ->
            list.map { if (it.id == id) it.copy(title = newTitle) else it }
        }
    }

    fun launchAndroidApp(pkg: String, label: String) {
        _activeOverlay.value = ActiveOverlay.NONE
        val ok = systemInfo.launchAndroidApp(pkg)
        if (!ok) {
            showToast("تعذّر فتح $label")
        }
    }

    fun pinAndroidApp(app: InstalledAndroidApp, onDesktop: Boolean = true) {
        viewModelScope.launch {
            repository.pinItem(
                key = "android:${app.packageName}",
                isAndroidApp = true,
                label = app.label,
                onDesktop = onDesktop
            )
            showToast("تم تثبيت ${app.label}")
        }
    }

    fun unpinItem(key: String) {
        viewModelScope.launch {
            repository.unpinItem(key)
            showToast("تمت إزالة الاختصار")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        settings.setThemeMode(mode)
    }

    fun setWallpaper(option: WallpaperOption) {
        _wallpaperOption.value = option
        settings.setWallpaper(option)
    }

    fun setCustomWallpaperUri(uri: String) {
        try {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                android.net.Uri.parse(uri),
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }
        _customWallpaperUri.value = uri
        settings.setCustomWallpaperUri(uri)
        setWallpaper(WallpaperOption.CUSTOM)
        showToast("تم تعيين الخلفية الجديدة")
    }

    fun setTaskbarCentered(centered: Boolean) {
        _taskbarCentered.value = centered
        settings.setTaskbarCentered(centered)
    }

    fun setShowDesktopIcons(show: Boolean) {
        _showDesktopIcons.value = show
        settings.setShowDesktopIcons(show)
    }

    fun setLockScreenEnabled(enabled: Boolean) {
        _lockScreenEnabled.value = enabled
        settings.setLockScreenEnabled(enabled)
    }

    fun setWindowBrightness(value: Float) {
        val clamped = value.coerceIn(0.15f, 1.0f)
        _windowBrightness.value = clamped
        settings.setWindowBrightness(clamped)
    }

    fun setVolumePercent(percent: Int) {
        systemInfo.setVolumePercent(percent)
        _systemSnapshot.update { it.copy(volumePercent = percent.coerceIn(0, 100)) }
    }

    fun setQuickNote(text: String) {
        _quickNote.value = text
        settings.setQuickNote(text)
    }

    fun createNewFolder(parent: String, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createFolder(parent, name)
            showToast("تم إنشاء المجلد: $name")
        }
    }

    fun createNewTextFile(parent: String, name: String, content: String = "", openInNotepad: Boolean = false) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createTextFile(parent, name, content)
            showToast("تم إنشاء الملف")
            if (openInNotepad) openApp(BuiltInApp.NOTEPAD, launchFileId = id)
        }
    }

    fun importExternalFile(parent: String, name: String, uri: String, mimeType: String, sizeBytes: Long) {
        viewModelScope.launch {
            repository.saveFile(
                VirtualFileEntity(
                    parentFolder = parent,
                    name = name,
                    isDirectory = false,
                    mimeType = mimeType,
                    externalUri = uri,
                    sizeBytes = sizeBytes,
                    originalParent = parent
                )
            )
            addNotification("مستكشف الملفات", "تم استيراد ملف", "تمت إضافة $name إلى $parent")
            showToast("تم استيراد $name")
        }
    }

    fun moveFileToTrash(id: Long) {
        viewModelScope.launch {
            repository.moveToTrash(id)
            showToast("تم النقل إلى سلة المحذوفات")
        }
    }

    fun restoreFile(id: Long) {
        viewModelScope.launch {
            repository.restoreFromTrash(id)
            showToast("تمت استعادة العنصر")
        }
    }

    fun deletePermanently(id: Long) {
        viewModelScope.launch {
            val f = repository.getFileById(id)
            if (f?.externalUri != null && f.externalUri.startsWith(getApplication<Application>().filesDir.absolutePath)) {
                runCatching { File(f.externalUri).delete() }
            }
            repository.deletePermanently(id)
            showToast("تم الحذف نهائياً")
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            repository.emptyTrash()
            showToast("تم إفراغ سلة المحذوفات")
        }
    }

    fun addNotification(appName: String, title: String, body: String) {
        val note = OsNotification(
            id = UUID.randomUUID().toString(),
            appName = appName,
            title = title,
            body = body,
            timeLabel = currentTimeLabel()
        )
        _notifications.update { list -> (listOf(note) + list).take(20) }
    }

    fun dismissNotification(id: String) {
        _notifications.update { list -> list.filterNot { it.id == id } }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            delay(2400L)
            if (_toastMessage.value == message) _toastMessage.value = null
        }
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
    }
}

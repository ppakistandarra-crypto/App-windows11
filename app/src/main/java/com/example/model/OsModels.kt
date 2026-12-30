package com.example.model

import android.graphics.drawable.Drawable

enum class BuiltInApp(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val defaultWidthDp: Float,
    val defaultHeightDp: Float
) {
    FILE_EXPLORER("explorer", "مستكشف الملفات", "تصفح ملفات النظام والهاتف", 680f, 440f),
    EDGE_BROWSER("edge", "متصفح Edge", "تصفح الإنترنت الحقيقي", 720f, 480f),
    NOTEPAD("notepad", "المفكرة", "تحرير وحفظ النصوص", 520f, 380f),
    CALCULATOR("calculator", "الآلة الحاسبة", "حسابات قياسية وعلمية", 340f, 470f),
    TERMINAL("terminal", "الطرفية", "موجه أوامر نوافذ", 620f, 380f),
    TASK_MANAGER("taskmgr", "مدير المهام", "مراقبة الأداء والعمليات", 600f, 420f),
    PAINT("paint", "الرسام", "رسم لوحات وحفظها", 640f, 450f),
    MEDIA_PLAYER("media", "مشغل الوسائط", "تشغيل الصور والفيديو والصوت", 620f, 440f),
    RECYCLE_BIN("recycle", "سلة المحذوفات", "استعادة أو حذف الملفات", 560f, 380f),
    SETTINGS("settings", "الإعدادات", "تخصيص المظهر والنظام", 660f, 440f),
    THIS_PC("thispc", "هذا الكمبيوتر", "الأقراص ومعلومات الجهاز", 680f, 440f);

    companion object {
        fun fromId(id: String): BuiltInApp? = entries.firstOrNull { it.id == id }
    }
}

enum class SnapMode {
    NONE,
    MAXIMIZED,
    LEFT_HALF,
    RIGHT_HALF,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

enum class ThemeMode(val labelAr: String) {
    SYSTEM("تلقائي (حسب النظام)"),
    LIGHT("فاتح (Bloom Light)"),
    DARK("داكن (Bloom Dark)")
}

enum class WallpaperOption(val id: String, val labelAr: String) {
    AUTO_BLOOM("auto_bloom", "تلقائي (Bloom)"),
    BLOOM_LIGHT("bloom_light", "زهرة فاتحة"),
    BLOOM_DARK("bloom_dark", "زهرة داكنة"),
    LOCK_MOUNTAINS("lock_mountains", "قمم الجبال"),
    CUSTOM("custom", "صورة من الهاتف")
}

enum class ActiveOverlay {
    NONE,
    START_MENU,
    QUICK_SETTINGS,
    NOTIFICATION_CENTER,
    WIDGETS,
    TASK_VIEW
}

data class WindowInstance(
    val id: String,
    val app: BuiltInApp,
    val title: String = app.titleAr,
    val isMinimized: Boolean = false,
    val snapMode: SnapMode = SnapMode.NONE,
    val zIndex: Int = 0,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 0f,
    val widthDp: Float = app.defaultWidthDp,
    val heightDp: Float = app.defaultHeightDp,
    val launchFileId: Long? = null,
    val launchUrl: String? = null,
    val launchMediaUri: String? = null,
    val launchFolder: String? = null
)

data class InstalledAndroidApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

data class OsNotification(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeLabel: String
)

data class ContextMenuState(
    val visible: Boolean = false,
    val xPx: Float = 0f,
    val yPx: Float = 0f
)

data class SystemSnapshot(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 1L,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 1f,
    val isWifiConnected: Boolean = false,
    val networkLabel: String = "غير متصل",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val volumePercent: Int = 60,
    val cpuCores: Int = 4
)

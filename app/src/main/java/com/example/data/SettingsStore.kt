package com.example.data

import android.content.Context
import com.example.model.ThemeMode
import com.example.model.WallpaperOption

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("nawafiz11_prefs", Context.MODE_PRIVATE)

    fun getThemeMode(): ThemeMode {
        val raw = prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun getWallpaper(): WallpaperOption {
        val raw = prefs.getString("wallpaper", WallpaperOption.AUTO_BLOOM.name)
            ?: WallpaperOption.AUTO_BLOOM.name
        return runCatching { WallpaperOption.valueOf(raw) }.getOrDefault(WallpaperOption.AUTO_BLOOM)
    }

    fun setWallpaper(option: WallpaperOption) {
        prefs.edit().putString("wallpaper", option.name).apply()
    }

    fun getCustomWallpaperUri(): String? = prefs.getString("custom_wallpaper_uri", null)

    fun setCustomWallpaperUri(uri: String?) {
        prefs.edit().putString("custom_wallpaper_uri", uri).apply()
    }

    fun isTaskbarCentered(): Boolean = prefs.getBoolean("taskbar_centered", true)

    fun setTaskbarCentered(centered: Boolean) {
        prefs.edit().putBoolean("taskbar_centered", centered).apply()
    }

    fun isShowDesktopIcons(): Boolean = prefs.getBoolean("show_desktop_icons", true)

    fun setShowDesktopIcons(show: Boolean) {
        prefs.edit().putBoolean("show_desktop_icons", show).apply()
    }

    fun isLockScreenEnabled(): Boolean = prefs.getBoolean("lock_screen_enabled", true)

    fun setLockScreenEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("lock_screen_enabled", enabled).apply()
    }

    fun getWindowBrightness(): Float = prefs.getFloat("window_brightness", -1f)

    fun setWindowBrightness(value: Float) {
        prefs.edit().putFloat("window_brightness", value).apply()
    }

    fun getQuickNote(): String = prefs.getString("quick_note", "") ?: ""

    fun setQuickNote(text: String) {
        prefs.edit().putString("quick_note", text).apply()
    }
}

package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.InstalledAndroidApp
import com.example.model.SystemSnapshot
import java.io.File

class SystemInfoProvider(private val context: Context) {

    fun getSnapshot(): SystemSnapshot {
        // Battery
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val batteryPercent = if (scale > 0) (level * 100 / scale).coerceIn(0, 100) else 100

        // RAM
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val ramTotalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val ramAvailMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val ramUsedMb = (ramTotalMb - ramAvailMb).coerceAtLeast(0L)

        // Storage
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val availBytes = stat.availableBlocksLong * stat.blockSizeLong
        val totalGb = (totalBytes / (1024f * 1024f * 1024f)).coerceAtLeast(1f)
        val usedGb = ((totalBytes - availBytes) / (1024f * 1024f * 1024f)).coerceAtLeast(0f)

        // Network
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val netLabel = when {
            isWifi -> "واي فاي متصل"
            isCellular -> "بيانات الهاتف"
            else -> "غير متصل"
        }

        // Volume
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val maxVol = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 1
        val curVol = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val volPercent = (curVol * 100 / maxVol).coerceIn(0, 100)

        return SystemSnapshot(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            ramUsedMb = ramUsedMb,
            ramTotalMb = ramTotalMb,
            storageUsedGb = usedGb,
            storageTotalGb = totalGb,
            isWifiConnected = isWifi || isCellular,
            networkLabel = netLabel,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            volumePercent = volPercent,
            cpuCores = Runtime.getRuntime().availableProcessors()
        )
    }

    fun setVolumePercent(percent: Int) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val maxVol = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = (percent.coerceIn(0, 100) * maxVol) / 100
        runCatching {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun getInstalledLauncherApps(): List<InstalledAndroidApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPkg = context.packageName
        return runCatching {
            pm.queryIntentActivities(intent, 0)
                .filter { it.activityInfo.packageName != selfPkg }
                .distinctBy { it.activityInfo.packageName }
                .map { ri ->
                    InstalledAndroidApp(
                        packageName = ri.activityInfo.packageName,
                        label = ri.loadLabel(pm).toString(),
                        icon = runCatching { ri.loadIcon(pm) }.getOrNull()
                    )
                }
                .sortedBy { it.label.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun launchAndroidApp(packageName: String): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun getAppPackageSizeMb(): Float {
        return runCatching {
            val apkPath = context.applicationInfo.sourceDir
            val bytes = File(apkPath).length()
            bytes / (1024f * 1024f)
        }.getOrDefault(0f)
    }
}

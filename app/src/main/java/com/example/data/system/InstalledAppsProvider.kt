package com.example.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val isGame: Boolean,
    val icon: Drawable
)

class InstalledAppsProvider(context: Context) {

    private val appContext = context.applicationContext
    private val pm: PackageManager = appContext.packageManager

    /**
     * 读取本机桌面可启动的应用与游戏（优先识别系统标记为 CATEGORY_GAME 的游戏）。
     */
    suspend fun loadInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val ownPackage = appContext.packageName
        val seenPackages = HashSet<String>()

        resolveInfos.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName ?: return@mapNotNull null
            if (pkg == ownPackage || !seenPackages.add(pkg)) return@mapNotNull null

            val appInfo = activityInfo.applicationInfo
            val isGame = isDeclaredAsGame(appInfo)
            val label = info.loadLabel(pm).toString().ifBlank { pkg }
            val icon = runCatching { info.loadIcon(pm) }.getOrNull() ?: pm.defaultActivityIcon

            InstalledAppInfo(
                packageName = pkg,
                label = label,
                isGame = isGame,
                icon = icon
            )
        }.sortedWith(
            compareByDescending<InstalledAppInfo> { it.isGame }
                .thenBy { it.label.lowercase() }
        )
    }

    /**
     * 将已安装应用的原生 Drawable 图标渲染并保存为 PNG 文件，保证后续读取高效且不占内存。
     */
    suspend fun extractIconToLocalFile(packageName: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val drawable = pm.getApplicationIcon(packageName)
            val bitmap = drawable.toBitmap(width = 192, height = 192, config = Bitmap.Config.ARGB_8888)
            val dir = File(appContext.filesDir, "game_covers").apply {
                if (!exists()) mkdirs()
            }
            val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(dir, "app_$safeName.png")
            target.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            target.absolutePath
        }
    }

    fun launchGamePackage(packageName: String): Boolean = runCatching {
        val launchIntent = pm.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return@runCatching false
        appContext.startActivity(launchIntent)
        true
    }.getOrDefault(false)

    @Suppress("DEPRECATION")
    private fun isDeclaredAsGame(appInfo: ApplicationInfo?): Boolean {
        appInfo ?: return false
        val isCategoryGame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appInfo.category == ApplicationInfo.CATEGORY_GAME
        } else {
            false
        }
        val hasLegacyGameFlag = (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
        return isCategoryGame || hasLegacyGameFlag
    }
}

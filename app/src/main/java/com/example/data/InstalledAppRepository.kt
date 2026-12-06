package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class TvNavSection(val title: String) {
    APPS("Apps"),
    FAVORITES("Favorites"),
    AI_ASSISTANT("Gemini AI"),
    SEARCH("Search"),
    SETTINGS("Settings")
}

data class InstalledTvApp(
    val packageName: String,
    val label: String,
    val isLeanbackApp: Boolean,
    val iconBitmap: ImageBitmap?,
    val accentColor: Color
)

data class GlassBackdropTheme(
    val id: Int,
    val name: String,
    @DrawableRes val artworkRes: Int,
    val accentColor: Color
)

object GlassThemeCatalog {
    val themes: List<GlassBackdropTheme> = listOf(
        GlassBackdropTheme(
            id = 0,
            name = "Cyber Glass",
            artworkRes = R.drawable.img_hero_cyber_odyssey_1796573688249,
            accentColor = Color(0xFF00E5FF)
        ),
        GlassBackdropTheme(
            id = 1,
            name = "Solaris Amber",
            artworkRes = R.drawable.img_hero_solaris_prime_1796573689136,
            accentColor = Color(0xFFFFC400)
        ),
        GlassBackdropTheme(
            id = 2,
            name = "Neon Prism",
            artworkRes = R.drawable.img_hero_neon_horizon_1796573691642,
            accentColor = Color(0xFFFF4081)
        ),
        GlassBackdropTheme(
            id = 3,
            name = "Emerald Aurora",
            artworkRes = R.drawable.img_hero_emerald_wilds_1796573691543,
            accentColor = Color(0xFF00E676)
        )
    )
}

object InstalledAppRepository {

    private val accentPalette = listOf(
        Color(0xFF00E5FF),
        Color(0xFF7C4DFF),
        Color(0xFF00E676),
        Color(0xFFFFC400),
        Color(0xFFFF4081),
        Color(0xFF448AFF)
    )

    suspend fun loadInstalledApps(context: Context): List<InstalledTvApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val selfPkg = context.packageName

        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val leanbackResolved = queryActivitiesCompat(pm, leanbackIntent)
        val standardResolved = queryActivitiesCompat(pm, launcherIntent)

        val leanbackPackages = leanbackResolved
            .mapNotNull { it.activityInfo?.packageName }
            .toSet()

        val combinedMap = linkedMapOf<String, ResolveInfo>()
        for (info in leanbackResolved) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg != selfPkg) {
                combinedMap.putIfAbsent(pkg, info)
            }
        }
        for (info in standardResolved) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg != selfPkg) {
                combinedMap.putIfAbsent(pkg, info)
            }
        }

        combinedMap.entries.mapNotNull { (pkg, resolveInfo) ->
            try {
                val label = resolveInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifBlank { pkg.substringAfterLast('.') }
                val drawable = resolveInfo.loadIcon(pm)
                val bitmap = drawable?.let { renderDrawableToImageBitmap(it, 160) }
                val accent = accentPalette[Math.abs(pkg.hashCode()) % accentPalette.size]

                InstalledTvApp(
                    packageName = pkg,
                    label = label,
                    isLeanbackApp = leanbackPackages.contains(pkg),
                    iconBitmap = bitmap,
                    accentColor = accent
                )
            } catch (_: Exception) {
                null
            }
        }.sortedBy { it.label.lowercase() }
    }

    fun launchApp(context: Context, packageName: String): Result<Unit> {
        return try {
            val pm = context.packageManager
            val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)
                ?: return Result.failure(IllegalStateException("No launch activity found for $packageName"))

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openAppInfo(context: Context, packageName: String): Result<Unit> {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openSystemSettings(context: Context): Result<Unit> {
        return try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun queryActivitiesCompat(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
    }

    private fun renderDrawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap? {
        return try {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                val src = drawable.bitmap
                if (src.width <= sizePx * 2 && src.height <= sizePx * 2) {
                    return src.asImageBitmap()
                }
            }
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

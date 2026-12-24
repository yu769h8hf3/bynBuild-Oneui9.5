package com.oneui.iconpack.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import com.oneui.iconpack.data.InstalledAppInfo

object AppRepository {

    fun loadInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val selfPkg = context.packageName
        val seen = mutableSetOf<String>()
        val result = mutableListOf<InstalledAppInfo>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo.packageName
            if (pkg == selfPkg || !seen.add(pkg)) continue

            val label = try {
                info.loadLabel(pm).toString()
            } catch (_: Exception) {
                pkg
            }
            val drawable = try {
                info.loadIcon(pm)
            } catch (_: Exception) {
                null
            } ?: continue

            val bmp = drawableToBitmap(drawable, 160)
            val dominant = IconComposer.extractDominantColor(bmp)
            val autoGlyph = matchGlyphByPackageOrLabel(pkg, label)

            result.add(
                InstalledAppInfo(
                    packageName = pkg,
                    label = label,
                    originalBitmap = bmp,
                    dominantColor = dominant,
                    autoGlyphId = autoGlyph,
                    hasBuiltInOneUIShape = autoGlyph != null
                )
            )
        }

        return result.sortedBy { it.label.lowercase() }
    }

    private fun drawableToBitmap(drawable: Drawable, size: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        }
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    /**
     * Automatically matches common apps to a built-in One UI 9.5 glyph so even
     * apps without a custom shape immediately get a cohesive icon.
     */
    private fun matchGlyphByPackageOrLabel(pkg: String, label: String): String? {
        val key = "${pkg.lowercase()} ${label.lowercase()}"
        return when {
            key.contains("dialer") || key.contains("phone") || key.contains("هاتف") || key.contains("اتصال") -> "phone"
            key.contains("messag") || key.contains("sms") || key.contains("whatsapp") || key.contains("telegram") || key.contains("رسائل") -> "message"
            key.contains("camera") || key.contains("كاميرا") -> "camera"
            key.contains("gallery") || key.contains("photos") || key.contains("معرض") || key.contains("صور") -> "gallery"
            key.contains("settings") || key.contains("إعدادات") -> "settings"
            key.contains("browser") || key.contains("chrome") || key.contains("firefox") || key.contains("متصفح") -> "browser"
            key.contains("music") || key.contains("spotify") || key.contains("soundcloud") || key.contains("موسيقى") -> "music"
            key.contains("youtube") || key.contains("video") || key.contains("netflix") || key.contains("فيديو") -> "video"
            key.contains("maps") || key.contains("waze") || key.contains("خرائط") -> "maps"
            key.contains("clock") || key.contains("alarm") || key.contains("ساعة") -> "clock"
            key.contains("calendar") || key.contains("تقويم") -> "calendar"
            key.contains("calc") || key.contains("حاسبة") -> "calc"
            key.contains("files") || key.contains("folder") || key.contains("ملفات") -> "files"
            key.contains("contacts") || key.contains("جهات") -> "contacts"
            key.contains("notes") || key.contains("keep") || key.contains("ملاحظات") -> "notes"
            key.contains("gmail") || key.contains("mail") || key.contains("email") || key.contains("بريد") -> "mail"
            key.contains("vending") || key.contains("store") || key.contains("shop") || key.contains("متجر") -> "store"
            key.contains("weather") || key.contains("طقس") -> "weather"
            key.contains("game") || key.contains("pubg") || key.contains("minecraft") || key.contains("ألعاب") -> "game"
            key.contains("wallet") || key.contains("bank") || key.contains("pay") || key.contains("محفظة") -> "wallet"
            key.contains("security") || key.contains("shield") || key.contains("vpn") || key.contains("حماية") -> "security"
            key.contains("drive") || key.contains("cloud") || key.contains("dropbox") || key.contains("سحابة") -> "cloud"
            else -> null
        }
    }
}

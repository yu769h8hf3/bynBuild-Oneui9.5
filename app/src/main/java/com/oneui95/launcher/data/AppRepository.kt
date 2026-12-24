package com.oneui95.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppRepository {
    suspend fun loadApps(context: Context): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val seen = mutableSetOf<String>()
        resolveInfos.mapNotNull { info ->
            val pkg = info.activityInfo.packageName
            if (pkg == context.packageName || !seen.add(pkg)) return@mapNotNull null
            val label = try {
                info.loadLabel(pm).toString()
            } catch (_: Exception) {
                pkg
            }
            val drawable = try {
                info.loadIcon(pm)
            } catch (_: Exception) {
                null
            } ?: return@mapNotNull null
            val bmp = toBitmap(drawable, 144)
            AppEntry(
                label = label,
                packageName = pkg,
                className = info.activityInfo.name,
                iconBitmap = bmp,
                dominantColor = extractColor(bmp),
                oneUiGlyphId = matchSamsungGlyph(pkg, label)
            )
        }.sortedBy { it.label.lowercase() }
    }

    fun launchApp(context: Context, entry: AppEntry) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(entry.packageName, entry.className)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            context.packageManager.getLaunchIntentForPackage(entry.packageName)?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(it)
            }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun toBitmap(drawable: Drawable, size: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        }
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    private fun extractColor(bitmap: Bitmap): Int {
        val scaled = Bitmap.createScaledBitmap(bitmap, 20, 20, true)
        var rSum = 0L; var gSum = 0L; var bSum = 0L; var count = 0L
        for (x in 0 until scaled.width) {
            for (y in 0 until scaled.height) {
                val p = scaled.getPixel(x, y)
                if (Color.alpha(p) > 180) {
                    val r = Color.red(p); val g = Color.green(p); val b = Color.blue(p)
                    val lum = (r + g + b) / 3
                    if (lum in 25..235) {
                        rSum += r; gSum += g; bSum += b; count++
                    }
                }
            }
        }
        return if (count == 0L) Color.parseColor("#1A73E8")
        else Color.rgb((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
    }

    private fun matchSamsungGlyph(pkg: String, label: String): String? {
        val k = "${pkg.lowercase()} ${label.lowercase()}"
        return when {
            k.contains("dialer") || k.contains("phone") || k.contains("هاتف") || k.contains("اتصال") -> "phone"
            k.contains("messaging") || k.contains("mms") || k.contains("sms") || k.contains("رسائل") -> "message"
            k.contains("camera") || k.contains("كاميرا") -> "camera"
            k.contains("gallery") || k.contains("photos") || k.contains("معرض") || k.contains("صور") -> "gallery"
            k.contains("settings") || k.contains("إعدادات") -> "settings"
            k.contains("sbrowser") || k.contains("browser") || k.contains("متصفح") -> "browser"
            k.contains("clock") || k.contains("alarm") || k.contains("ساعة") -> "clock"
            k.contains("calendar") || k.contains("تقويم") -> "calendar"
            k.contains("calculator") || k.contains("popupcalculator") || k.contains("حاسبة") -> "calc"
            k.contains("music") || k.contains("موسيقى") -> "music"
            k.contains("video") || k.contains("فيديو") -> "video"
            k.contains("maps") || k.contains("خرائط") -> "maps"
            k.contains("myfiles") || k.contains("files") || k.contains("ملفات") -> "files"
            k.contains("contacts") || k.contains("جهات") -> "contacts"
            k.contains("notes") || k.contains("ملاحظات") -> "notes"
            k.contains("mail") || k.contains("email") || k.contains("بريد") -> "mail"
            k.contains("galaxy") && k.contains("store") || k.contains("vending") -> "store"
            k.contains("weather") || k.contains("طقس") -> "weather"
            else -> null
        }
    }
}

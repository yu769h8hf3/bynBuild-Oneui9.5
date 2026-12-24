package com.oneui.iconpack.engine

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.IconCompat
import com.oneui.iconpack.data.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sign

object IconComposer {

    /**
     * Generates a mathematically accurate One UI 9.5 superellipse (squircle) Path.
     * |x|^n + |y|^n = 1, where n ~ 4.6 matches One UI's signature soft squircle.
     */
    fun buildSquirclePath(size: Float, power: Float = 4.6f, inset: Float = 0f): Path {
        val path = Path()
        val half = (size - inset * 2f) / 2f
        val cx = size / 2f
        val cy = size / 2f
        val exp = 2.0 / power.coerceIn(2.0f, 8.0f).toDouble()
        val steps = 72

        for (i in 0..steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val cosA = cos(angle)
            val sinA = sin(angle)
            val x = cx + (sign(cosA) * abs(cosA).pow(exp) * half).toFloat()
            val y = cy + (sign(sinA) * abs(sinA).pow(exp) * half).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    /**
     * Extracts a vivid dominant color from a bitmap to paint harmonious One UI backgrounds
     * for apps that lack a dedicated icon shape.
     */
    fun extractDominantColor(bitmap: Bitmap): Int {
        val scaled = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        for (x in 0 until scaled.width) {
            for (y in 0 until scaled.height) {
                val p = scaled.getPixel(x, y)
                val alpha = Color.alpha(p)
                if (alpha > 180) {
                    val r = Color.red(p)
                    val g = Color.green(p)
                    val b = Color.blue(p)
                    // Skip near-white or near-black background pixels for better vibrancy
                    val brightness = (r + g + b) / 3
                    if (brightness in 25..235) {
                        rSum += r
                        gSum += g
                        bSum += b
                        count++
                    }
                }
            }
        }
        if (count == 0L) return Color.parseColor("#1A73E8")
        return Color.rgb((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
    }

    /**
     * Renders a finalized One UI 9.5 styled Bitmap for pinning as a home-screen shortcut
     * or exporting as PNG to the gallery.
     */
    fun renderStyledBitmap(
        app: InstalledAppInfo,
        global: GlobalStyleConfig,
        override: AppOverride?,
        outputSize: Int = 256
    ): Bitmap {
        val bmp = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val size = outputSize.toFloat()
        val path = buildSquirclePath(size, global.squirclePower, inset = size * 0.02f)

        val baseColor = override?.bgColorArgb?.toInt()
            ?: when (global.preset) {
                IconThemePreset.DARK_GLASS -> ColorUtils.blendARGB(app.dominantColor, Color.BLACK, 0.72f)
                IconThemePreset.MONOCHROME -> global.monoAccentArgb.toInt()
                IconThemePreset.SOFT_PASTEL -> ColorUtils.blendARGB(app.dominantColor, Color.WHITE, 0.45f)
                IconThemePreset.ONE_UI_95 -> app.dominantColor
            }

        val topColor = ColorUtils.blendARGB(baseColor, Color.WHITE, if (global.preset == IconThemePreset.DARK_GLASS) 0.14f else 0.24f)
        val bottomColor = ColorUtils.blendARGB(baseColor, Color.BLACK, if (global.preset == IconThemePreset.DARK_GLASS) 0.35f else 0.18f)

        canvas.save()
        canvas.clipPath(path)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, size, size, topColor, bottomColor, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, size, size, bgPaint)

        // Draw original icon scaled inside the One UI squircle frame
        val scale = (override?.iconScale ?: global.globalScale).coerceIn(0.45f, 1.0f)
        val targetSize = size * scale
        val offset = (size - targetSize) / 2f
        val dst = RectF(offset, offset, offset + targetSize, offset + targetSize)

        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (global.preset == IconThemePreset.MONOCHROME) {
            val matrix = ColorMatrix().apply { setSaturation(0.08f) }
            iconPaint.colorFilter = ColorMatrixColorFilter(matrix)
        }
        canvas.drawBitmap(app.originalBitmap, null, dst, iconPaint)

        // One UI 9.5 glossy top specular highlight
        if (global.showGlossHighlight) {
            val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, size * 0.55f,
                    Color.argb(if (global.preset == IconThemePreset.DARK_GLASS) 42 else 64, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, size, size * 0.55f, glossPaint)
        }

        canvas.restore()

        // Subtle inner rim stroke
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = size * 0.018f
            color = Color.argb(if (global.preset == IconThemePreset.DARK_GLASS) 70 else 48, 255, 255, 255)
        }
        canvas.drawPath(path, strokePaint)

        return bmp
    }

    /**
     * Pins a One UI 9.5 themed shortcut directly onto the user's home screen.
     */
    fun pinShortcutToHome(
        context: Context,
        app: InstalledAppInfo,
        styledBitmap: Bitmap
    ): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return false
        launchIntent.action = Intent.ACTION_MAIN
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false

        val shortcut = ShortcutInfoCompat.Builder(context, "oneui_${app.packageName}")
            .setShortLabel(app.label)
            .setLongLabel(app.label)
            .setIcon(IconCompat.createWithBitmap(styledBitmap))
            .setIntent(launchIntent)
            .build()

        return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }

    /**
     * Exports a styled One UI 9.5 icon as PNG into Pictures/OneUI95Icons.
     */
    fun saveIconToGallery(context: Context, appLabel: String, bitmap: Bitmap): Boolean {
        val safeName = "oneui_${appLabel.replace(Regex("[^a-zA-Z0-9\u0600-\u06FF]"), "_")}_${System.currentTimeMillis()}.png"
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/OneUI95Icons")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: return false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

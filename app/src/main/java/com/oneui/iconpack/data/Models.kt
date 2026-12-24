package com.oneui.iconpack.data

import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class IconThemePreset(val id: String, val label: String, val subtitle: String) {
    ONE_UI_95("oneui95", "One UI 9.5", "مشرق وزجاجي"),
    DARK_GLASS("dark_glass", "داكن زجاجي", "خلفية سوداء عميقة"),
    MONOCHROME("mono", "أحادي اللون", "تدرّج موحّد هادئ"),
    SOFT_PASTEL("pastel", "كلاسيك ناعم", "ألوان باستيل مريحة")
}

enum class IconMode(val id: String, val label: String) {
    AUTO("auto", "تلقائي (ذكي)"),
    GLYPH("glyph", "أيقونة One UI"),
    ORIGINAL_FRAMED("framed", "تغليف الأصلي")
}

data class GlyphOption(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val defaultColor: Long
)

val BuiltInGlyphs = listOf(
    GlyphOption("phone", "الهاتف", Icons.Rounded.Phone, 0xFF2ECC71),
    GlyphOption("message", "الرسائل", Icons.Rounded.ChatBubble, 0xFF2979FF),
    GlyphOption("camera", "الكاميرا", Icons.Rounded.PhotoCamera, 0xFFFF5252),
    GlyphOption("gallery", "المعرض", Icons.Rounded.PhotoLibrary, 0xFFFF4081),
    GlyphOption("settings", "الإعدادات", Icons.Rounded.Settings, 0xFF607D8B),
    GlyphOption("browser", "المتصفح", Icons.Rounded.Language, 0xFF7C4DFF),
    GlyphOption("music", "الموسيقى", Icons.Rounded.MusicNote, 0xFFEC407A),
    GlyphOption("video", "الفيديو", Icons.Rounded.PlayArrow, 0xFFFF3D00),
    GlyphOption("maps", "الخرائط", Icons.Rounded.Map, 0xFF00C853),
    GlyphOption("clock", "الساعة", Icons.Rounded.Schedule, 0xFF26A69A),
    GlyphOption("calendar", "التقويم", Icons.Rounded.CalendarToday, 0xFF448AFF),
    GlyphOption("calc", "الحاسبة", Icons.Rounded.Calculate, 0xFF00B8D4),
    GlyphOption("files", "الملفات", Icons.Rounded.Folder, 0xFFFFA726),
    GlyphOption("contacts", "جهات الاتصال", Icons.Rounded.Person, 0xFFFF7043),
    GlyphOption("notes", "الملاحظات", Icons.Rounded.EditNote, 0xFFFFB300),
    GlyphOption("mail", "البريد", Icons.Rounded.Email, 0xFF5C6BC0),
    GlyphOption("store", "المتجر", Icons.Rounded.ShoppingBag, 0xFF00ACC1),
    GlyphOption("weather", "الطقس", Icons.Rounded.WbSunny, 0xFFFFA000),
    GlyphOption("game", "ألعاب", Icons.Rounded.SportsEsports, 0xFF8E24AA),
    GlyphOption("wallet", "المحفظة", Icons.Rounded.AccountBalanceWallet, 0xFF43A047),
    GlyphOption("security", "الحماية", Icons.Rounded.Shield, 0xFF1E88E5),
    GlyphOption("cloud", "السحابة", Icons.Rounded.Cloud, 0xFF039BE5),
    GlyphOption("star", "مميز", Icons.Rounded.AutoAwesome, 0xFFAB47BC),
    GlyphOption("apps", "تطبيق", Icons.Rounded.Widgets, 0xFF3949AB)
)

val OneUIPalette = listOf(
    0xFF1A73E8L, // One UI Blue
    0xFF2ECC71L, // Emerald
    0xFFFF5252L, // Coral Red
    0xFFFF4081L, // Pink
    0xFF7C4DFFL, // Deep Violet
    0xFF00B8D4L, // Cyan
    0xFFFFA726L, // Amber
    0xFF26A69AL, // Teal
    0xFF607D8BL, // Slate
    0xFF212121L, // Obsidian
    0xFFEC407AL, // Rose
    0xFF43A047L  // Green
)

data class AppOverride(
    val packageName: String,
    val mode: IconMode = IconMode.AUTO,
    val glyphId: String? = null,
    val bgColorArgb: Long? = null,
    val iconScale: Float = 0.80f
)

data class GlobalStyleConfig(
    val preset: IconThemePreset = IconThemePreset.ONE_UI_95,
    val squirclePower: Float = 4.6f, // 2.2 = circle-ish, 4.6 = One UI 9.5 squircle, 7.0 = rounded square
    val globalScale: Float = 0.82f,
    val showGlossHighlight: Boolean = true,
    val darkMode: Boolean = false,
    val monoAccentArgb: Long = 0xFF3B82F6L
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val originalBitmap: Bitmap,
    val dominantColor: Int,
    val autoGlyphId: String?,
    val hasBuiltInOneUIShape: Boolean
)

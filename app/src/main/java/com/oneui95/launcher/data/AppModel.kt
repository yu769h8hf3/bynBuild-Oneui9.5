package com.oneui95.launcher.data

import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

data class AppEntry(
    val label: String,
    val packageName: String,
    val className: String,
    val iconBitmap: Bitmap,
    val dominantColor: Int,
    val oneUiGlyphId: String?
)

data class OneUiGlyph(
    val id: String,
    val icon: ImageVector,
    val colorTop: Long,
    val colorBottom: Long
)

val SamsungOneUiGlyphs = listOf(
    OneUiGlyph("phone", Icons.Rounded.Phone, 0xFF34D058, 0xFF1B9A3E),
    OneUiGlyph("message", Icons.Rounded.ChatBubble, 0xFF3391FF, 0xFF0E63E5),
    OneUiGlyph("camera", Icons.Rounded.PhotoCamera, 0xFFFF5E62, 0xFFD92638),
    OneUiGlyph("gallery", Icons.Rounded.PhotoLibrary, 0xFFFF4D8D, 0xFFC2185B),
    OneUiGlyph("settings", Icons.Rounded.Settings, 0xFF7B93A8, 0xFF455A64),
    OneUiGlyph("browser", Icons.Rounded.Language, 0xFF8C62FF, 0xFF4F2EC4),
    OneUiGlyph("clock", Icons.Rounded.Schedule, 0xFF38C9B5, 0xFF007D73),
    OneUiGlyph("calendar", Icons.Rounded.CalendarToday, 0xFF539BFF, 0xFF1D6FE2),
    OneUiGlyph("calc", Icons.Rounded.Calculate, 0xFF21C8DC, 0xFF00879E),
    OneUiGlyph("music", Icons.Rounded.MusicNote, 0xFFFF548F, 0xFFC2185B),
    OneUiGlyph("video", Icons.Rounded.PlayArrow, 0xFFFF5722, 0xFFC62828),
    OneUiGlyph("maps", Icons.Rounded.Map, 0xFF2ED573, 0xFF1A944C),
    OneUiGlyph("files", Icons.Rounded.Folder, 0xFFFFB74D, 0xFFEF6C00),
    OneUiGlyph("contacts", Icons.Rounded.Person, 0xFFFF8A65, 0xFFD84315),
    OneUiGlyph("notes", Icons.Rounded.EditNote, 0xFFFFCA28, 0xFFF57F17),
    OneUiGlyph("mail", Icons.Rounded.Email, 0xFF5C6BC0, 0xFF303F9F),
    OneUiGlyph("store", Icons.Rounded.ShoppingBag, 0xFF26C6DA, 0xFF00838F),
    OneUiGlyph("weather", Icons.Rounded.WbSunny, 0xFFFFB300, 0xFFE65100)
)

package com.oneui.iconpack.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oneui.iconpack.data.*
import com.oneui.iconpack.engine.IconComposer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconEditorSheet(
    app: InstalledAppInfo,
    global: GlobalStyleConfig,
    existingOverride: AppOverride?,
    onSave: (AppOverride) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(existingOverride?.mode ?: IconMode.AUTO) }
    var selectedGlyph by remember { mutableStateOf(existingOverride?.glyphId ?: app.autoGlyphId) }
    var selectedColor by remember { mutableStateOf(existingOverride?.bgColorArgb) }
    var iconScale by remember { mutableStateOf(existingOverride?.iconScale ?: global.globalScale) }

    val draftOverride = AppOverride(
        packageName = app.packageName,
        mode = mode,
        glyphId = selectedGlyph,
        bgColorArgb = selectedColor,
        iconScale = iconScale
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Live Preview
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OneUIIconBadge(
                    app = app,
                    global = global,
                    override = draftOverride,
                    size = 76.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (app.hasBuiltInOneUIShape) "لديه شكل One UI جاهز" else "تم تطبيق تغليف تلقائي — اختر شكلًا خاصًا",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    onReset()
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.Restore, contentDescription = "إعادة ضبط")
                }
            }

            // Mode Chips
            Text("نمط الأيقونة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconMode.values().forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.label) }
                    )
                }
            }

            // Built-in One UI Glyph Library (great for apps without an icon shape)
            if (mode != IconMode.ORIGINAL_FRAMED) {
                Text("اختر شكل One UI جاهز", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(BuiltInGlyphs) { glyph ->
                        val isSelected = selectedGlyph == glyph.id
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(SquircleShape(4.6f))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    selectedGlyph = glyph.id
                                    mode = IconMode.GLYPH
                                    if (selectedColor == null) selectedColor = glyph.defaultColor
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = glyph.icon,
                                contentDescription = glyph.label,
                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Color Palette
            Text("لون الخلفية", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(OneUIPalette) { colorVal ->
                    val isSelected = selectedColor == colorVal
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(colorVal))
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = colorVal }
                    )
                }
            }

            // Scale Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("حجم الرمز بالداخل", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text("${(iconScale * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            }
            Slider(
                value = iconScale,
                onValueChange = { iconScale = it },
                valueRange = 0.55f..1.0f
            )

            // Save button
            Button(
                onClick = {
                    onSave(draftOverride)
                    Toast.makeText(context, "تم حفظ شكل ${app.label}", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("حفظ الشكل", fontWeight = FontWeight.Bold)
            }

            // Action row: Pin Shortcut, Save PNG, Open App
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val bmp = IconComposer.renderStyledBitmap(app, global, draftOverride, 256)
                        val ok = IconComposer.pinShortcutToHome(context, app, bmp)
                        Toast.makeText(
                            context,
                            if (ok) "تم طلب إضافة الاختصار للشاشة الرئيسية" else "الواجهة الحالية لا تدعم التثبيت المباشر",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("للشاشة", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        val bmp = IconComposer.renderStyledBitmap(app, global, draftOverride, 512)
                        val ok = IconComposer.saveIconToGallery(context, app.label, bmp)
                        Toast.makeText(
                            context,
                            if (ok) "تم حفظ الصورة في المعرض" else "تعذّر حفظ الصورة",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("حفظ PNG", maxLines = 1)
                }

                IconButton(
                    onClick = {
                        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                        if (intent != null) context.startActivity(intent)
                    }
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "فتح التطبيق")
                }
            }
        }
    }
}

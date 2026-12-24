package com.oneui.iconpack.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.core.graphics.ColorUtils
import com.oneui.iconpack.data.*
import com.oneui.iconpack.engine.IconComposer

/**
 * Reusable Compose Shape representing the authentic Samsung One UI 9.5 Squircle.
 */
class SquircleShape(private val power: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val side = minOf(size.width, size.height)
        val path = IconComposer.buildSquirclePath(side, power).asComposePath()
        return Outline.Generic(path)
    }
}

@Composable
fun OneUIIconBadge(
    app: InstalledAppInfo,
    global: GlobalStyleConfig,
    override: AppOverride?,
    size: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    val shape = remember(global.squirclePower) { SquircleShape(global.squirclePower) }
    val mode = override?.mode ?: IconMode.AUTO
    val activeGlyphId = when (mode) {
        IconMode.GLYPH -> override?.glyphId ?: app.autoGlyphId ?: "apps"
        IconMode.AUTO -> override?.glyphId ?: app.autoGlyphId
        IconMode.ORIGINAL_FRAMED -> null
    }
    val glyphOption = remember(activeGlyphId) {
        activeGlyphId?.let { id -> BuiltInGlyphs.firstOrNull { it.id == id } }
    }

    val rawBgColor = override?.bgColorArgb?.toInt()
        ?: glyphOption?.defaultColor?.toInt()?.takeIf { mode == IconMode.GLYPH }
        ?: app.dominantColor

    val themedBase = when (global.preset) {
        IconThemePreset.DARK_GLASS -> ColorUtils.blendARGB(rawBgColor, android.graphics.Color.BLACK, 0.72f)
        IconThemePreset.MONOCHROME -> global.monoAccentArgb.toInt()
        IconThemePreset.SOFT_PASTEL -> ColorUtils.blendARGB(rawBgColor, android.graphics.Color.WHITE, 0.42f)
        IconThemePreset.ONE_UI_95 -> rawBgColor
    }
    val topColor = Color(ColorUtils.blendARGB(themedBase, android.graphics.Color.WHITE, if (global.preset == IconThemePreset.DARK_GLASS) 0.14f else 0.24f))
    val bottomColor = Color(ColorUtils.blendARGB(themedBase, android.graphics.Color.BLACK, if (global.preset == IconThemePreset.DARK_GLASS) 0.36f else 0.18f))

    val fgScale = (override?.iconScale ?: global.globalScale).coerceIn(0.45f, 1.0f)
    val imageBitmap = remember(app.originalBitmap) { app.originalBitmap.asImageBitmap() }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        // Gradient background + gloss + rim stroke
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(topColor, bottomColor),
                    start = Offset.Zero,
                    end = Offset(this.size.width, this.size.height)
                )
            )
            if (global.showGlossHighlight) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (global.preset == IconThemePreset.DARK_GLASS) 0.16f else 0.24f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = this.size.height * 0.56f
                    )
                )
            }
            val borderPath = IconComposer.buildSquirclePath(
                minOf(this.size.width, this.size.height),
                global.squirclePower,
                inset = 1.5f
            ).asComposePath()
            drawPath(
                path = borderPath,
                color = Color.White.copy(alpha = if (global.preset == IconThemePreset.DARK_GLASS) 0.26f else 0.20f),
                style = Stroke(width = 2f)
            )
        }

        if (glyphOption != null) {
            Icon(
                imageVector = glyphOption.icon,
                contentDescription = app.label,
                tint = if (global.preset == IconThemePreset.DARK_GLASS) {
                    Color(ColorUtils.blendARGB(rawBgColor, android.graphics.Color.WHITE, 0.35f))
                } else {
                    Color.White
                },
                modifier = Modifier.size(size * (fgScale * 0.68f))
            )
        } else {
            Image(
                bitmap = imageBitmap,
                contentDescription = app.label,
                colorFilter = if (global.preset == IconThemePreset.MONOCHROME) {
                    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.1f) })
                } else null,
                modifier = Modifier
                    .size(size * fgScale)
                    .clip(shape)
            )
        }
    }
}

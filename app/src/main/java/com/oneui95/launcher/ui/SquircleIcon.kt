package com.oneui95.launcher.ui

import android.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.graphics.ColorUtils
import com.oneui95.launcher.data.AppEntry
import com.oneui95.launcher.data.SamsungOneUiGlyphs
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

fun buildOneUiSquirclePath(size: Float, power: Float = 4.6f, inset: Float = 0f): Path {
    val path = Path()
    val half = (size - inset * 2f) / 2f
    val cx = size / 2f
    val cy = size / 2f
    val exp = 2.0 / power.toDouble()
    val steps = 64
    for (i in 0..steps) {
        val angle = (2.0 * Math.PI * i) / steps
        val c = cos(angle)
        val s = sin(angle)
        val x = cx + (sign(c) * abs(c).pow(exp) * half).toFloat()
        val y = cy + (sign(s) * abs(s).pow(exp) * half).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

class OneUiSquircleShape(private val power: Float = 4.6f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val side = minOf(size.width, size.height)
        return Outline.Generic(buildOneUiSquirclePath(side, power).asComposePath())
    }
}

@Composable
fun OneUiAppIcon(
    entry: AppEntry,
    size: Dp = 58.dp,
    modifier: Modifier = Modifier
) {
    val shape = remember { OneUiSquircleShape(4.6f) }
    val glyph = remember(entry.oneUiGlyphId) {
        entry.oneUiGlyphId?.let { id -> SamsungOneUiGlyphs.firstOrNull { it.id == id } }
    }
    val topColor = remember(entry, glyph) {
        if (glyph != null) Color(glyph.colorTop)
        else Color(ColorUtils.blendARGB(entry.dominantColor, android.graphics.Color.WHITE, 0.22f))
    }
    val bottomColor = remember(entry, glyph) {
        if (glyph != null) Color(glyph.colorBottom)
        else Color(ColorUtils.blendARGB(entry.dominantColor, android.graphics.Color.BLACK, 0.20f))
    }
    val bitmap = remember(entry.iconBitmap) { entry.iconBitmap.asImageBitmap() }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(topColor, bottomColor),
                    start = Offset.Zero,
                    end = Offset(this.size.width, this.size.height)
                )
            )
            // Soft One UI top glass sheen
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                    startY = 0f,
                    endY = this.size.height * 0.55f
                )
            )
            val rim = buildOneUiSquirclePath(minOf(this.size.width, this.size.height), 4.6f, 1.4f).asComposePath()
            drawPath(path = rim, color = Color.White.copy(alpha = 0.22f), style = Stroke(width = 2f))
        }

        if (glyph != null) {
            Icon(
                imageVector = glyph.icon,
                contentDescription = entry.label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.56f)
            )
        } else {
            Image(
                bitmap = bitmap,
                contentDescription = entry.label,
                modifier = Modifier
                    .size(size * 0.78f)
                    .clip(shape)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherIconTile(
    entry: AppEntry,
    showLabel: Boolean,
    iconSize: Dp = 58.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
    ) {
        OneUiAppIcon(entry = entry, size = iconSize)
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = entry.label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

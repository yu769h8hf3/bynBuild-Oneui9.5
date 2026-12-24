package com.oneui.iconpack.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val OneUILightScheme = lightColorScheme(
    primary = Color(0xFF0381FE),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF002E63),
    secondary = Color(0xFF5A6B7C),
    background = Color(0xFFF2F2F7),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9E9F0),
    onBackground = Color(0xFF111114),
    onSurface = Color(0xFF111114),
    onSurfaceVariant = Color(0xFF5A5D66)
)

private val OneUIDarkScheme = darkColorScheme(
    primary = Color(0xFF4CA6FF),
    onPrimary = Color(0xFF002A57),
    primaryContainer = Color(0xFF0A3A6E),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFFA8B5C4),
    background = Color(0xFF000000),
    surface = Color(0xFF17171A),
    surfaceVariant = Color(0xFF25252A),
    onBackground = Color(0xFFF5F5F7),
    onSurface = Color(0xFFF5F5F7),
    onSurfaceVariant = Color(0xFF9EA2AD)
)

@Composable
fun OneUIIconPackTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) OneUIDarkScheme else OneUILightScheme,
        content = content
    )
}

package com.oneui.iconpack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oneui.iconpack.data.*

@Composable
fun StyleTab(
    apps: List<InstalledAppInfo>,
    global: GlobalStyleConfig,
    overrides: Map<String, AppOverride>,
    onConfigChange: (GlobalStyleConfig) -> Unit,
    onResetAllOverrides: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Preview Card
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "معاينة حية لمظهر One UI 9.5",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    apps.take(4).forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(68.dp)
                        ) {
                            OneUIIconBadge(
                                app = app,
                                global = global,
                                override = overrides[app.packageName],
                                size = 56.dp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Theme Presets
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("النمط العام", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconThemePreset.values().forEach { preset ->
                    val selected = global.preset == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                            .clickable { onConfigChange(global.copy(preset = preset)) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(preset.label, fontWeight = FontWeight.SemiBold)
                            Text(
                                preset.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { onConfigChange(global.copy(preset = preset)) }
                        )
                    }
                }

                if (global.preset == IconThemePreset.MONOCHROME) {
                    Text("لون الوضع الأحادي", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(OneUIPalette) { c ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(c))
                                    .border(
                                        width = if (global.monoAccentArgb == c) 3.dp else 0.dp,
                                        color = if (global.monoAccentArgb == c) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onConfigChange(global.copy(monoAccentArgb = c)) }
                            )
                        }
                    }
                }
            }
        }

        // Geometry & Effects Card
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("الشكل والتفاصيل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("انحناء الزوايا (Squircle)")
                    Text(String.format("%.1f", global.squirclePower), color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = global.squirclePower,
                    onValueChange = { onConfigChange(global.copy(squirclePower = it)) },
                    valueRange = 2.2f..7.2f
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("حجم الأيقونات داخل الإطار")
                    Text("${(global.globalScale * 100).toInt()}%", color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = global.globalScale,
                    onValueChange = { onConfigChange(global.copy(globalScale = it)) },
                    valueRange = 0.60f..0.98f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("لمعة One UI الزجاجية")
                    Switch(
                        checked = global.showGlossHighlight,
                        onCheckedChange = { onConfigChange(global.copy(showGlossHighlight = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الوضع الداكن للتطبيق")
                    Switch(
                        checked = global.darkMode,
                        onCheckedChange = { onConfigChange(global.copy(darkMode = it)) }
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onResetAllOverrides,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("إعادة ضبط كل التخصيصات (${overrides.size})")
        }
        Spacer(Modifier.height(16.dp))
    }
}

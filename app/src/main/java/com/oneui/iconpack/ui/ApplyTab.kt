package com.oneui.iconpack.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class LauncherTarget(
    val title: String,
    val subtitle: String,
    val packageName: String,
    val icon: ImageVector
)

@Composable
fun ApplyTab(totalApps: Int, autoThemedCount: Int) {
    val context = LocalContext.current

    val targets = listOf(
        LauncherTarget(
            title = "Samsung Theme Park",
            subtitle = "الطريقة الرسمية على هواتف سامسونج (Good Lock)",
            packageName = "com.samsung.android.themedesigner",
            icon = Icons.Rounded.Palette
        ),
        LauncherTarget(
            title = "Nova Launcher",
            subtitle = "يدعم تطبيق حزمة الأيقونات بالكامل",
            packageName = "com.teslacoilsw.launcher",
            icon = Icons.Rounded.AutoAwesome
        ),
        LauncherTarget(
            title = "Lawnchair",
            subtitle = "لانشر مفتوح المصدر متوافق",
            packageName = "app.lawnchair",
            icon = Icons.Rounded.PhoneAndroid
        ),
        LauncherTarget(
            title = "Smart Launcher",
            subtitle = "يدعم حزم الأيقونات القياسية",
            packageName = "ginlemon.flowerfree",
            icon = Icons.Rounded.PhoneAndroid
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Stats summary card
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "جاهز للتطبيق",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "إجمالي التطبيقات المكتشفة: $totalApps تطبيقًا — منها $autoThemedCount تطبيقًا تم تغليفها تلقائيًا بشكل One UI 9.5.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
        }

        // How to apply on stock launcher without extra apps
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "التطبيق المباشر على شاشتك الرئيسية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "على أي هاتف أندرويد: افتح تبويب «التطبيقات»، اضغط على أي تطبيق، عدّل شكله أو اختر له رمزًا جاهزًا، ثم اضغط «للشاشة» لإضافة اختصاره بشكله الجديد فورًا.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            "التطبيق عبر لانشر أو Theme Park",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
        )

        targets.forEach { target ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.clickable { openLauncherOrNotify(context, target) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = target.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(target.title, fontWeight = FontWeight.SemiBold)
                        Text(
                            target.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

private fun openLauncherOrNotify(context: Context, target: LauncherTarget) {
    val intent = context.packageManager.getLaunchIntentForPackage(target.packageName)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } else {
        Toast.makeText(
            context,
            "${target.title} غير مثبت على جهازك",
            Toast.LENGTH_SHORT
        ).show()
    }
}

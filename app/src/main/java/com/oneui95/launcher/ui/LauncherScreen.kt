package com.oneui95.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oneui95.launcher.data.AppEntry
import com.oneui95.launcher.data.AppRepository
import com.oneui95.launcher.data.LauncherPrefs
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherScreen() {
    val context = LocalContext.current
    val prefs = remember { LauncherPrefs(context) }

    var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var homePkgs by remember { mutableStateOf(prefs.getHomePackages()) }
    var dockPkgs by remember { mutableStateOf(prefs.getDockPackages()) }
    var drawerOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedApp by remember { mutableStateOf<AppEntry?>(null) }

    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        allApps = AppRepository.loadApps(context)
        if (dockPkgs.isEmpty() && allApps.isNotEmpty()) {
            val defaultDock = allApps
                .filter { it.oneUiGlyphId in listOf("phone", "message", "browser", "camera") }
                .take(4)
                .map { it.packageName }
                .ifEmpty { allApps.take(4).map { it.packageName } }
            dockPkgs = defaultDock
            prefs.setDockPackages(defaultDock)
        }
        if (homePkgs.isEmpty() && allApps.isNotEmpty()) {
            val defaultHome = allApps
                .filterNot { it.packageName in dockPkgs }
                .take(12)
                .map { it.packageName }
            homePkgs = defaultHome
            prefs.setHomePackages(defaultHome)
        }
    }

    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
        val dateFmt = SimpleDateFormat("EEEE، d MMMM", Locale("ar"))
        while (true) {
            val now = Date()
            timeText = timeFmt.format(now)
            dateText = dateFmt.format(now)
            delay(15_000L)
        }
    }

    BackHandler(enabled = drawerOpen) {
        drawerOpen = false
        searchQuery = ""
    }

    val appMap = remember(allApps) { allApps.associateBy { it.packageName } }
    val homeApps = remember(homePkgs, appMap) { homePkgs.mapNotNull { appMap[it] } }
    val dockApps = remember(dockPkgs, appMap) { dockPkgs.mapNotNull { appMap[it] }.take(4) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.45f))
                )
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -22f && !drawerOpen) drawerOpen = true
                }
            }
    ) {
        // HOME SCREEN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // One UI Clock & Date Widget
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = dateText,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Home Grid (4 columns)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
            ) {
                items(homeApps, key = { it.packageName }) { app ->
                    LauncherIconTile(
                        entry = app,
                        showLabel = true,
                        iconSize = 58.dp,
                        onClick = { AppRepository.launchApp(context, app) },
                        onLongClick = { selectedApp = app }
                    )
                }
            }

            // Swipe-up handle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { drawerOpen = true }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "كل التطبيقات",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(28.dp)
                )
            }

            // One UI Bottom Dock
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        LauncherIconTile(
                            entry = app,
                            showLabel = false,
                            iconSize = 56.dp,
                            onClick = { AppRepository.launchApp(context, app) },
                            onLongClick = { selectedApp = app }
                        )
                    }
                }
            }
        }

        // APP DRAWER (Vertical scroll like One UI 7 / 8 / 9)
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically { it / 3 } + fadeIn(),
            exit = slideOutVertically { it / 3 } + fadeOut()
        ) {
            val filtered = remember(allApps, searchQuery) {
                if (searchQuery.isBlank()) allApps
                else allApps.filter {
                    it.label.contains(searchQuery, ignoreCase = true) ||
                        it.packageName.contains(searchQuery, ignoreCase = true)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE6101218))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث في التطبيقات...", color = Color.White.copy(0.6f)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = Color.White)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF3391FF),
                            unfocusedBorderColor = Color.White.copy(0.25f),
                            focusedContainerColor = Color.White.copy(0.10f),
                            unfocusedContainerColor = Color.White.copy(0.08f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        drawerOpen = false
                        searchQuery = ""
                    }) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        LauncherIconTile(
                            entry = app,
                            showLabel = true,
                            iconSize = 56.dp,
                            onClick = {
                                drawerOpen = false
                                AppRepository.launchApp(context, app)
                            },
                            onLongClick = { selectedApp = app }
                        )
                    }
                }
            }
        }

        // LONG-PRESS ACTION SHEET
        selectedApp?.let { app ->
            val onHome = app.packageName in homePkgs
            val onDock = app.packageName in dockPkgs
            ModalBottomSheet(
                onDismissRequest = { selectedApp = null },
                containerColor = Color(0xFF1B1E26),
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        OneUiAppIcon(entry = app, size = 50.dp)
                        Text(app.label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    SheetActionRow(
                        icon = if (onHome) Icons.Rounded.RemoveCircleOutline else Icons.Rounded.AddToHomeScreen,
                        title = if (onHome) "إزالة من الشاشة الرئيسية" else "إضافة للشاشة الرئيسية"
                    ) {
                        val updated = if (onHome) homePkgs - app.packageName else homePkgs + app.packageName
                        homePkgs = updated
                        prefs.setHomePackages(updated)
                        selectedApp = null
                    }

                    SheetActionRow(
                        icon = if (onDock) Icons.Rounded.RemoveCircleOutline else Icons.Rounded.Dock,
                        title = if (onDock) "إزالة من الشريط السفلي (Dock)" else "تثبيت في الشريط السفلي (Dock)"
                    ) {
                        val updated = if (onDock) dockPkgs - app.packageName else (dockPkgs + app.packageName).takeLast(4)
                        dockPkgs = updated
                        prefs.setDockPackages(updated)
                        selectedApp = null
                    }

                    SheetActionRow(
                        icon = Icons.Rounded.Info,
                        title = "معلومات التطبيق"
                    ) {
                        AppRepository.openAppInfo(context, app.packageName)
                        selectedApp = null
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF4CA6FF))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

package com.oneui.iconpack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oneui.iconpack.data.*
import com.oneui.iconpack.engine.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class AppFilter(val label: String) {
    ALL("الكل"),
    AUTO_THEMED("مُغلّفة تلقائيًا"),
    BUILT_IN("لها شكل جاهز"),
    CUSTOMIZED("مُعدّلة")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val store = remember { PrefsStore(context) }

    var globalConfig by remember { mutableStateOf(store.loadGlobalConfig()) }
    var overrides by remember { mutableStateOf(store.loadOverrides()) }
    var apps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var currentTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(AppFilter.ALL) }
    var editingApp by remember { mutableStateOf<InstalledAppInfo?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        loadError = null
        try {
            apps = withContext(Dispatchers.IO) {
                AppRepository.loadInstalledApps(context)
            }
        } catch (e: Exception) {
            loadError = "تعذّر قراءة قائمة التطبيقات المثبتة."
        } finally {
            isLoading = false
        }
    }

    OneUIIconPackTheme(darkTheme = globalConfig.darkMode) {
        Scaffold(
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text(
                                text = when (currentTab) {
                                    0 -> "أيقونات One UI 9.5"
                                    1 -> "المظهر والشكل"
                                    else -> "تطبيق الحزمة"
                                },
                                fontWeight = FontWeight.Bold
                            )
                            if (currentTab == 0 && apps.isNotEmpty()) {
                                Text(
                                    text = "${apps.size} تطبيقًا • اضغط أي أيقونة للتعديل أو التثبيت",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                        label = { Text("التطبيقات") }
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                        label = { Text("المظهر") }
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
                        label = { Text("تطبيق") }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
            ) {
                when {
                    isLoading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("جارٍ تحليل وتغليف أيقونات تطبيقاتك...")
                        }
                    }

                    loadError != null -> {
                        Text(
                            text = loadError ?: "",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    currentTab == 0 -> {
                        val filteredApps = remember(apps, searchQuery, selectedFilter, overrides) {
                            apps.filter { app ->
                                val matchesSearch = searchQuery.isBlank() ||
                                    app.label.contains(searchQuery, ignoreCase = true) ||
                                    app.packageName.contains(searchQuery, ignoreCase = true)
                                val matchesFilter = when (selectedFilter) {
                                    AppFilter.ALL -> true
                                    AppFilter.AUTO_THEMED -> !app.hasBuiltInOneUIShape
                                    AppFilter.BUILT_IN -> app.hasBuiltInOneUIShape
                                    AppFilter.CUSTOMIZED -> overrides.containsKey(app.packageName)
                                }
                                matchesSearch && matchesFilter
                            }
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Search Bar
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("ابحث عن أي تطبيق...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "مسح")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )

                            // Filter Chips
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(AppFilter.values()) { filter ->
                                    FilterChip(
                                        selected = selectedFilter == filter,
                                        onClick = { selectedFilter = filter },
                                        label = { Text(filter.label) }
                                    )
                                }
                            }

                            if (filteredApps.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "لا توجد تطبيقات مطابقة",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 86.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(filteredApps, key = { it.packageName }) { app ->
                                        val ov = overrides[app.packageName]
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable { editingApp = app }
                                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                        ) {
                                            OneUIIconBadge(
                                                app = app,
                                                global = globalConfig,
                                                override = ov,
                                                size = 60.dp
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = app.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    currentTab == 1 -> {
                        StyleTab(
                            apps = apps,
                            global = globalConfig,
                            overrides = overrides,
                            onConfigChange = {
                                globalConfig = it
                                store.saveGlobalConfig(it)
                            },
                            onResetAllOverrides = {
                                overrides = emptyMap()
                                store.saveOverrides(overrides)
                            }
                        )
                    }

                    currentTab == 2 -> {
                        ApplyTab(
                            totalApps = apps.size,
                            autoThemedCount = apps.count { !it.hasBuiltInOneUIShape }
                        )
                    }
                }
            }
        }

        editingApp?.let { targetApp ->
            IconEditorSheet(
                app = targetApp,
                global = globalConfig,
                existingOverride = overrides[targetApp.packageName],
                onSave = { newOv ->
                    val updated = overrides.toMutableMap()
                    updated[targetApp.packageName] = newOv
                    overrides = updated
                    store.saveOverrides(updated)
                },
                onReset = {
                    val updated = overrides.toMutableMap()
                    updated.remove(targetApp.packageName)
                    overrides = updated
                    store.saveOverrides(updated)
                },
                onDismiss = { editingApp = null }
            )
        }
    }
}

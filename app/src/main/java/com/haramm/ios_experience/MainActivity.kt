package com.haramm.ios_experience

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LaunchableApp(
    val label: String,
    val packageName: String,
    val resolveInfo: ResolveInfo
)

class MainActivity : ComponentActivity() {
    private var launchableApps by mutableStateOf<List<LaunchableApp>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

        setContent {
            MaterialTheme {
                IOSExperienceLauncher(
                    apps = launchableApps,
                    onLaunch = ::launchApp
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        launchableApps = loadLaunchableApps()
    }

    private fun loadLaunchableApps(): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
                if (packageName == packageNameOfThisApp()) return@mapNotNull null
                LaunchableApp(
                    label = info.loadLabel(packageManager).toString(),
                    packageName = packageName,
                    resolveInfo = info
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    private fun packageNameOfThisApp() = applicationContext.packageName

    private fun launchApp(app: LaunchableApp) {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launchIntent)
    }
}

@Composable
private fun IOSExperienceLauncher(
    apps: List<LaunchableApp>,
    onLaunch: (LaunchableApp) -> Unit
) {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("launcher_preferences", Context.MODE_PRIVATE)
    }
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var darkMode by remember { mutableStateOf(preferences.getBoolean("dark_mode", false)) }
    var compactIcons by remember { mutableStateOf(preferences.getBoolean("compact_icons", false)) }
    var wallpaperStyle by remember { mutableStateOf(preferences.getInt("wallpaper_style", 0)) }
    var query by remember { mutableStateOf("") }

    BackHandler(enabled = drawerOpen || settingsOpen) {
        if (settingsOpen) settingsOpen = false else drawerOpen = false
    }

    val wallpaperColors = when (wallpaperStyle) {
        1 -> listOf(Color(0xFF063B4A), Color(0xFF147C83), Color(0xFF86BDB2), Color(0xFFE0D9C7))
        2 -> listOf(Color(0xFF21143F), Color(0xFF563B83), Color(0xFF9A7DB7), Color(0xFFE5C8D4))
        else -> listOf(Color(0xFF17243D), Color(0xFF394D70), Color(0xFF9B9BB2), Color(0xFFE2C9C0))
    }
    val background = Brush.verticalGradient(
        colors = if (darkMode) {
            listOf(Color(0xFF080D18), Color(0xFF18243A), Color(0xFF293B56), Color(0xFF40516A))
        } else wallpaperColors
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .animateContentSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(18.dp))
            HeaderBlock(onSettings = { settingsOpen = true })
            Spacer(Modifier.height(20.dp))

            if (settingsOpen) {
                SettingsScreen(
                    darkMode = darkMode,
                    compactIcons = compactIcons,
                    wallpaperStyle = wallpaperStyle,
                    onWallpaperChange = {
                        wallpaperStyle = (wallpaperStyle + 1) % 3
                        preferences.edit().putInt("wallpaper_style", wallpaperStyle).apply()
                    },
                    onDarkModeChange = {
                        darkMode = it
                        preferences.edit().putBoolean("dark_mode", it).apply()
                    },
                    onCompactIconsChange = {
                        compactIcons = it
                        preferences.edit().putBoolean("compact_icons", it).apply()
                    },
                    onBack = { settingsOpen = false }
                )
            } else if (!drawerOpen) {
                WidgetRow()
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "Избранное",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                val favorites = apps.take(8)
                if (favorites.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Здесь появятся установленные приложения", color = Color.White.copy(alpha = 0.8f))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(favorites, key = { it.packageName }) { app ->
                            AppTile(app = app, compact = compactIcons, onClick = { onLaunch(app) })
                        }
                    }
                }
                Dock(
                    apps = apps.take(4),
                    onAppClick = onLaunch,
                    onDrawerClick = { drawerOpen = true }
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Библиотека приложений",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Готово",
                        color = Color.White,
                        modifier = Modifier.clickable { drawerOpen = false }
                    )
                }
                Spacer(Modifier.height(14.dp))
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Поиск приложений") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(22.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.88f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.78f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(Modifier.height(12.dp))
                val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }
                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Приложения не найдены", color = Color.White.copy(alpha = 0.8f))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            AppTile(app = app, compact = compactIcons, onClick = { onLaunch(app) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderBlock(onSettings: () -> Unit) {
    val date = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date())
            .replaceFirstChar { it.uppercase() }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = date,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Добрый день",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp
            )
        }
        Surface(
            modifier = Modifier.size(46.dp).clickable(onClick = onSettings),
            color = Color.White.copy(alpha = 0.20f),
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = Color.White)
            }
        }
    }
}


@Composable
private fun SettingsScreen(
    darkMode: Boolean,
    compactIcons: Boolean,
    wallpaperStyle: Int,
    onWallpaperChange: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onCompactIconsChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Настройки", color = Color.White, fontSize = 25.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Готово", color = Color.White, modifier = Modifier.clickable(onClick = onBack))
        }
        Spacer(Modifier.height(18.dp))
        SettingRow("Тёмный фон", "Более глубокая ночная палитра", darkMode) {
            onDarkModeChange(!darkMode)
        }
        Spacer(Modifier.height(10.dp))
        SettingRow("Компактный вид", "Уменьшить визуальный размер элементов", compactIcons) {
            onCompactIconsChange(!compactIcons)
        }
        Spacer(Modifier.height(10.dp))
        val wallpaperName = when (wallpaperStyle) {
            1 -> "Океан"
            2 -> "Сумерки"
            else -> "Рассвет"
        }
        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onWallpaperChange),
            color = Color.White.copy(alpha = 0.17f),
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Палитра обоев", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Выбрано: $wallpaperName", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                }
                Text("СМЕНИТЬ", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(18.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("О приложении", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text(
                    "iOS Experience 0.1.0 • независимый Android-лаунчер. Системные функции Android и One UI остаются под управлением системы.",
                    color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize().clickable(onClick = onClick),
        color = Color.White.copy(alpha = 0.17f),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
            }
            Surface(
                color = if (enabled) Color(0xFF8FD3B8) else Color.White.copy(alpha = 0.25f),
                shape = CircleShape
            ) {
                Text(
                    if (enabled) "ВКЛ" else "ВЫКЛ",
                    color = if (enabled) Color(0xFF10251D) else Color.White,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun WidgetRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(112.dp),
            color = Color.White.copy(alpha = 0.20f),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.White)
                Column {
                    Text("СЕГОДНЯ", color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
                    Text("Ваш день", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Surface(
            modifier = Modifier.weight(1f).height(112.dp),
            color = Color.White.copy(alpha = 0.20f),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White)
                Column {
                    Text("ПРОСТРАНСТВО", color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
                    Text("iOS Experience", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AppTile(app: LaunchableApp, compact: Boolean = false, onClick: () -> Unit) {
    val packageManager = LocalContext.current.packageManager
    val icon = remember(app.packageName) {
        runCatching { app.resolveInfo.loadIcon(packageManager).toBitmap(144, 144).asImageBitmap() }.getOrNull()
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.size(if (compact) 50.dp else 58.dp),
            shape = RoundedCornerShape(if (compact) 15.dp else 17.dp),
            color = Color.White.copy(alpha = 0.20f)
        ) {
            if (icon != null) {
                androidx.compose.foundation.Image(
                    bitmap = icon,
                    contentDescription = app.label,
                    modifier = Modifier.padding(5.dp)
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Text(app.label.take(1), color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = app.label,
            color = Color.White,
            fontSize = if (compact) 10.sp else 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Dock(
    apps: List<LaunchableApp>,
    onAppClick: (LaunchableApp) -> Unit,
    onDrawerClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize().padding(bottom = 18.dp),
        color = Color.White.copy(alpha = 0.24f),
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { app ->
                AppTile(app = app, onClick = { onAppClick(app) })
            }
            Surface(
                modifier = Modifier.size(58.dp).clickable(onClick = onDrawerClick),
                shape = RoundedCornerShape(17.dp),
                color = Color.White.copy(alpha = 0.24f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Apps, contentDescription = "Открыть библиотеку", tint = Color.White)
                }
            }
        }
    }
}

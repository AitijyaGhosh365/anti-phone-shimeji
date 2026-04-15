package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.data.AppUsage
import com.example.myapplication.data.HourSlot
import com.example.myapplication.data.preferences.UserSettings
import com.example.myapplication.ui.screens.CatsScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.SettingsScreen
import com.example.myapplication.ui.screens.StatsScreen

// ── Tab definitions ──────────────────────────────────────────────────────────

enum class ShimejiTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME("home", "Home", Icons.Rounded.Home),
    STATS("stats", "Stats", Icons.Rounded.BarChart),
    CATS("cats", "Cats", Icons.Rounded.Pets),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings),
}

// ── Main scaffold with bottom nav + NavHost ──────────────────────────────────

@Composable
fun ShimejiNavigation(
    // Home screen state
    hasOverlayPermission: Boolean,
    hasUsagePermission: Boolean,
    screenTimeMinutes: Long,
    hourlyLog: List<HourSlot>,
    topApps: List<AppUsage>,
    liveCatCount: Int,
    isOverlayRunning: Boolean,
    isPro: Boolean,
    onGrantOverlay: () -> Unit,
    onGrantUsage: () -> Unit,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onHissAll: () -> Unit,
    onUpgradeTap: () -> Unit,
    // Settings
    settings: UserSettings,
    onSpawnIntervalChange: (Long) -> Unit,
    onStartingCatsChange: (Int) -> Unit,
    onMaxCatsChange: (Int) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onSleepOnWakeChange: (Boolean) -> Unit,
    onTapToWakeChange: (Boolean) -> Unit,
    onHissOnTapChange: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                ShimejiTab.entries.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(tab.icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(
                                tab.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ShimejiTab.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ShimejiTab.HOME.route) {
                HomeScreen(
                    hasOverlayPermission = hasOverlayPermission,
                    hasUsagePermission = hasUsagePermission,
                    screenTimeMinutes = screenTimeMinutes,
                    topApps = topApps,
                    liveCatCount = liveCatCount,
                    isOverlayRunning = isOverlayRunning,
                    isPro = isPro,
                    dailyGoalMinutes = settings.dailyGoalMinutes,
                    onGrantOverlay = onGrantOverlay,
                    onGrantUsage = onGrantUsage,
                    onStartOverlay = onStartOverlay,
                    onStopOverlay = onStopOverlay,
                    onHissAll = onHissAll,
                    onUpgradeTap = onUpgradeTap,
                )
            }
            composable(ShimejiTab.STATS.route) {
                StatsScreen(
                    screenTimeMinutes = screenTimeMinutes,
                    hourlyLog = hourlyLog,
                    topApps = topApps,
                    liveCatCount = liveCatCount,
                    hasUsagePermission = hasUsagePermission,
                )
            }
            composable(ShimejiTab.CATS.route) {
                CatsScreen(
                    isPro = isPro,
                    onUpgradeTap = onUpgradeTap,
                )
            }
            composable(ShimejiTab.SETTINGS.route) {
                SettingsScreen(
                    settings = settings,
                    onSpawnIntervalChange = onSpawnIntervalChange,
                    onStartingCatsChange = onStartingCatsChange,
                    onMaxCatsChange = onMaxCatsChange,
                    onDailyGoalChange = onDailyGoalChange,
                    onSleepOnWakeChange = onSleepOnWakeChange,
                    onTapToWakeChange = onTapToWakeChange,
                    onHissOnTapChange = onHissOnTapChange,
                )
            }
        }
    }
}

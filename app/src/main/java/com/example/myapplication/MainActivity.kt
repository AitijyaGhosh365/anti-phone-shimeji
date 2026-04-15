package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.myapplication.data.HourSlot
import com.example.myapplication.data.ScreenTimeRepository
import com.example.myapplication.data.billing.ProManager
import com.example.myapplication.data.preferences.UserPreferences
import com.example.myapplication.data.preferences.UserSettings
import com.example.myapplication.service.OverlayService
import com.example.myapplication.ui.components.PaywallSheet
import com.example.myapplication.ui.navigation.ShimejiNavigation
import com.example.myapplication.ui.theme.ShimejiTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShimejiTheme {
                val scope = rememberCoroutineScope()
                val context = this

                // ── Persisted settings ───────────────────────────────────
                val settings by UserPreferences.settingsFlow(context)
                    .collectAsState(initial = UserSettings())

                // Apply settings to service on change
                LaunchedEffect(settings) {
                    OverlayService.tInterval = settings.spawnInterval
                }

                // ── Live state ───────────────────────────────────────────
                var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(this)) }
                var hasUsagePermission by remember { mutableStateOf(ScreenTimeRepository.hasUsageStatsPermission(this)) }
                var screenTimeMinutes by remember { mutableLongStateOf(0L) }
                var hourlyLog by remember { mutableStateOf<List<HourSlot>>(emptyList()) }
                var topApps by remember { mutableStateOf<List<com.example.myapplication.data.AppUsage>>(emptyList()) }
                var liveCatCount by remember { mutableIntStateOf(0) }
                var isOverlayRunning by remember { mutableStateOf(false) }
                var showPaywall by remember { mutableStateOf(false) }
                val isPro by ProManager.isPro.collectAsState()

                // Poll live data
                LaunchedEffect(Unit) {
                    while (true) {
                        hasOverlayPermission = Settings.canDrawOverlays(this@MainActivity)
                        hasUsagePermission = ScreenTimeRepository.hasUsageStatsPermission(this@MainActivity)
                        if (hasUsagePermission) {
                            screenTimeMinutes = ScreenTimeRepository.getTodayScreenTimeMinutes(this@MainActivity)
                            hourlyLog = ScreenTimeRepository.getHourlyTimeline(this@MainActivity)
                            topApps = ScreenTimeRepository.getTopApps(this@MainActivity)
                        }
                        liveCatCount = OverlayService.liveCatCount
                        isOverlayRunning = OverlayService.isRunning
                        delay(1000L)
                    }
                }

                // ── Navigation ───────────────────────────────────────────
                ShimejiNavigation(
                    hasOverlayPermission = hasOverlayPermission,
                    hasUsagePermission = hasUsagePermission,
                    screenTimeMinutes = screenTimeMinutes,
                    hourlyLog = hourlyLog,
                    topApps = topApps,
                    liveCatCount = liveCatCount,
                    isOverlayRunning = isOverlayRunning,
                    isPro = isPro,
                    onGrantOverlay = {
                        startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:$packageName")
                            )
                        )
                    },
                    onGrantUsage = {
                        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    },
                    onStartOverlay = {
                        startService(
                            Intent(this, OverlayService::class.java)
                                .putExtra("circle_count", settings.startingCats)
                        )
                    },
                    onStopOverlay = {
                        stopService(Intent(this, OverlayService::class.java))
                    },
                    onHissAll = {
                        OverlayService.activeOverlay?.triggerHissAll()
                    },
                    onUpgradeTap = { showPaywall = true },
                    settings = settings,
                    onSpawnIntervalChange = { value ->
                        scope.launch {
                            UserPreferences.updateSpawnInterval(context, value)
                            OverlayService.tInterval = value
                        }
                    },
                    onStartingCatsChange = { value ->
                        scope.launch { UserPreferences.updateStartingCats(context, value) }
                    },
                    onMaxCatsChange = { value ->
                        scope.launch { UserPreferences.updateMaxCats(context, value) }
                    },
                    onDailyGoalChange = { value ->
                        scope.launch { UserPreferences.updateDailyGoalMinutes(context, value) }
                    },
                    onSleepOnWakeChange = { value ->
                        scope.launch { UserPreferences.updateSleepOnWake(context, value) }
                    },
                    onTapToWakeChange = { value ->
                        scope.launch { UserPreferences.updateTapToWake(context, value) }
                    },
                    onHissOnTapChange = { value ->
                        scope.launch { UserPreferences.updateHissOnTap(context, value) }
                    },
                )

                // ── Paywall sheet ────────────────────────────────────────
                if (showPaywall) {
                    PaywallSheet(
                        onDismiss = { showPaywall = false },
                        onPurchase = {
                            ProManager.purchasePro()
                            showPaywall = false
                        },
                        onRestore = { ProManager.restorePurchases() }
                    )
                }
            }
        }
    }
}

package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.AppUsage
import com.example.myapplication.data.ScreenTimeRepository
import com.example.myapplication.ui.components.SpriteAnimation

@Composable
fun HomeScreen(
    hasOverlayPermission: Boolean,
    hasUsagePermission: Boolean,
    screenTimeMinutes: Long,
    topApps: List<AppUsage>,
    liveCatCount: Int,
    isOverlayRunning: Boolean,
    isPro: Boolean,
    dailyGoalMinutes: Int,
    onGrantOverlay: () -> Unit,
    onGrantUsage: () -> Unit,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onHissAll: () -> Unit,
    onUpgradeTap: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // ── Screen time ring with goal ───────────────────────────────
        item {
            ScreenTimeCard(
                screenTimeMinutes = screenTimeMinutes,
                dailyGoalMinutes = dailyGoalMinutes,
                hasPermission = hasUsagePermission,
            )
        }

        // ── Pro upsell ───────────────────────────────────────────────
        if (!isPro) {
            item { ProUpsellCard(onUpgradeTap = onUpgradeTap) }
        }

        // ── Permission cards ─────────────────────────────────────────
        if (!hasUsagePermission) {
            item {
                PermissionCard(
                    title = "Usage Access Required",
                    description = "Shimeji needs usage access to track your screen time.",
                    buttonText = "Grant Usage Access",
                    onClick = onGrantUsage
                )
            }
        }
        if (!hasOverlayPermission) {
            item {
                PermissionCard(
                    title = "Overlay Permission Required",
                    description = "Shimeji needs to draw over other apps to show cats.",
                    buttonText = "Grant Overlay Permission",
                    onClick = onGrantOverlay
                )
            }
        }

        // ── Top Apps ──────────────────────────────────────────────────
        if (hasUsagePermission && topApps.isNotEmpty()) {
            item { TopAppsCard(apps = topApps.take(5)) }
        }

        // ── Overlay control + cat count ──────────────────────────────
        item {
            OverlayCard(
                isRunning = isOverlayRunning,
                liveCatCount = liveCatCount,
                hasOverlayPermission = hasOverlayPermission,
                onStart = onStartOverlay,
                onStop = onStopOverlay,
                onHissAll = onHissAll,
            )
        }
    }
}

// ── Screen Time Card ─────────────────────────────────────────────────────────

@Composable
private fun ScreenTimeCard(
    screenTimeMinutes: Long,
    dailyGoalMinutes: Int,
    hasPermission: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!hasPermission) {
                SpriteAnimation(
                    assetPath = "sprites/sleep_front_right.png",
                    displaySize = 64.dp,
                    fps = 3
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "--",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Grant usage access to see stats",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val goalFraction = (screenTimeMinutes.toFloat() / dailyGoalMinutes).coerceIn(0f, 1f)
                val ringColor = when {
                    screenTimeMinutes > dailyGoalMinutes -> MaterialTheme.colorScheme.error
                    screenTimeMinutes > dailyGoalMinutes * 0.75 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.tertiary
                }
                val trackColor = MaterialTheme.colorScheme.surfaceVariant

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                    Canvas(modifier = Modifier.size(180.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f, sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        if (goalFraction > 0f) {
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * goalFraction,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            ScreenTimeRepository.formatScreenTime(screenTimeMinutes),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "of ${dailyGoalMinutes / 60}h goal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                val statusText = when {
                    screenTimeMinutes > dailyGoalMinutes -> "Over your goal!"
                    screenTimeMinutes > dailyGoalMinutes * 0.75 -> "Getting close to your limit"
                    screenTimeMinutes > dailyGoalMinutes * 0.5 -> "Halfway there"
                    else -> "Looking good, keep it up"
                }
                Text(
                    statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = ringColor
                )
            }
        }
    }
}

// ── Overlay Card ─────────────────────────────────────────────────────────────

@Composable
private fun OverlayCard(
    isRunning: Boolean,
    liveCatCount: Int,
    hasOverlayPermission: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onHissAll: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with animated cat
            Row(verticalAlignment = Alignment.CenterVertically) {
                SpriteAnimation(
                    assetPath = if (isRunning) "sprites/walk_right.png" else "sprites/sleep_front_left.png",
                    displaySize = 40.dp,
                    fps = if (isRunning) 8 else 3
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Overlay",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (isRunning) "$liveCatCount cats on screen" else "Not running",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRunning) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (!hasOverlayPermission) {
                Text(
                    "Grant overlay permission in Settings tab to start",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (isRunning) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onStop,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Stop")
                    }
                    OutlinedButton(
                        onClick = onHissAll,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) {
                        Text("Hiss!", color = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start Overlay", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ── Permission Card ──────────────────────────────────────────────────────────

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(6.dp))
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(buttonText)
            }
        }
    }
}

// ── Top Apps Card ────────────────────────────────────────────────────────────

@Composable
private fun TopAppsCard(apps: List<AppUsage>) {
    val maxMinutes = apps.firstOrNull()?.minutes?.coerceAtLeast(1L) ?: 1L

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Top Apps Today",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(14.dp))
            apps.forEach { app ->
                AppRow(app = app, maxMinutes = maxMinutes)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun AppRow(app: AppUsage, maxMinutes: Long) {
    val fraction = (app.minutes.toFloat() / maxMinutes).coerceIn(0f, 1f)
    val barColor = when {
        fraction > 0.75f -> MaterialTheme.colorScheme.error
        fraction > 0.4f -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.tertiary
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                app.appName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                ScreenTimeRepository.formatScreenTime(app.minutes),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(4.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(barColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

// ── Pro Upsell Card ──────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProUpsellCard(onUpgradeTap: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp),
        onClick = onUpgradeTap
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpriteAnimation(
                assetPath = "sprites/meow_stand_front.png",
                displaySize = 40.dp,
                fps = 4
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Shimeji Pro",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "12+ breeds, full stats & more",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Button(
                onClick = onUpgradeTap,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Upgrade", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.preferences.UserSettings
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSpawnIntervalChange: (Long) -> Unit,
    onStartingCatsChange: (Int) -> Unit,
    onMaxCatsChange: (Int) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onSleepOnWakeChange: (Boolean) -> Unit,
    onTapToWakeChange: (Boolean) -> Unit,
    onHissOnTapChange: (Boolean) -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Overlay section ──────────────────────────────────────────
            item {
                SectionTitle("Overlay")
            }
            item {
                SettingsCard {
                    SliderSetting(
                        label = "Starting creatures",
                        value = settings.startingCats.toFloat(),
                        valueText = "${settings.startingCats}",
                        range = 1f..20f,
                        steps = 18,
                        onValueChange = { onStartingCatsChange(it.roundToInt()) }
                    )
                    Spacer(Modifier.height(8.dp))
                    SliderSetting(
                        label = "Spawn interval",
                        value = settings.spawnInterval.toFloat(),
                        valueText = "${settings.spawnInterval}s",
                        range = 1f..30f,
                        steps = 28,
                        onValueChange = { onSpawnIntervalChange(it.roundToInt().toLong()) }
                    )
                    Spacer(Modifier.height(8.dp))
                    SliderSetting(
                        label = "Max creatures",
                        value = settings.maxCats.toFloat(),
                        valueText = "${settings.maxCats}",
                        range = 5f..50f,
                        steps = 8,
                        onValueChange = { onMaxCatsChange(it.roundToInt()) }
                    )
                }
            }

            // ── Goal section ─────────────────────────────────────────────
            item {
                SectionTitle("Daily Goal")
            }
            item {
                SettingsCard {
                    val hours = settings.dailyGoalMinutes / 60
                    val mins = settings.dailyGoalMinutes % 60
                    val goalText = if (mins > 0) "${hours}h ${mins}m" else "${hours}h"
                    SliderSetting(
                        label = "Screen time goal",
                        value = settings.dailyGoalMinutes.toFloat(),
                        valueText = goalText,
                        range = 30f..480f,
                        steps = 14,
                        onValueChange = { onDailyGoalChange(it.roundToInt()) }
                    )
                }
            }

            // ── Behavior section ─────────────────────────────────────────
            item {
                SectionTitle("Cat Behavior")
            }
            item {
                SettingsCard {
                    ToggleSetting(
                        label = "Sleep on screen wake",
                        description = "Cats sleep when you unlock your phone",
                        checked = settings.sleepOnWake,
                        onCheckedChange = onSleepOnWakeChange
                    )
                    Spacer(Modifier.height(12.dp))
                    ToggleSetting(
                        label = "Tap to wake",
                        description = "Tap the screen to wake sleeping cats",
                        checked = settings.tapToWake,
                        onCheckedChange = onTapToWakeChange
                    )
                    Spacer(Modifier.height(12.dp))
                    ToggleSetting(
                        label = "Hiss on tap",
                        description = "All cats hiss when you press the button",
                        checked = settings.hissOnTap,
                        onCheckedChange = onHissOnTapChange
                    )
                }
            }

            // ── About section ────────────────────────────────────────────
            item {
                SectionTitle("About")
            }
            item {
                SettingsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Version",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "1.0.0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ── Reusable components ──────────────────────────────────────────────────────

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            content()
        }
    }
}

@Composable
private fun SliderSetting(
    label: String,
    value: Float,
    valueText: String,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            valueText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = range,
        steps = steps,
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    )
}

@Composable
private fun ToggleSetting(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
            )
        )
    }
}

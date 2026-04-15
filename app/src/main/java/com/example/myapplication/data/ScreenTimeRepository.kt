package com.example.myapplication.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import java.util.Calendar

object ScreenTimeRepository {

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getTodayScreenTimeMinutes(context: Context): Long {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val stats = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            cal.timeInMillis,
            System.currentTimeMillis()
        )
        val totalMs = stats?.sumOf { it.totalTimeInForeground } ?: 0L
        return totalMs / 60_000
    }

    fun formatScreenTime(totalMinutes: Long): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }

    fun getHourlyTimeline(context: Context): List<HourSlot> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val midnight = cal.timeInMillis
        val events = usm.queryEvents(midnight, now)
        val event = UsageEvents.Event()
        val foregroundStart = mutableMapOf<String, Long>()
        val buckets = LongArray(24) { 0L }

        fun addTime(start: Long, end: Long) {
            val s = start.coerceAtLeast(midnight)
            val e = end.coerceAtMost(now)
            if (e <= s) return
            var cursor = s
            while (cursor < e) {
                val idx = ((cursor - midnight) / 3_600_000).toInt().coerceIn(0, 23)
                val hourEnd = midnight + (idx + 1) * 3_600_000L
                val sliceEnd = minOf(e, hourEnd)
                buckets[idx] += (sliceEnd - cursor) / 60_000
                cursor = sliceEnd
            }
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND ->
                    foregroundStart[event.packageName] = event.timeStamp
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    val start = foregroundStart.remove(event.packageName)
                    if (start != null) addTime(start, event.timeStamp)
                }
            }
        }
        foregroundStart.forEach { (_, start) -> addTime(start, now) }

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val maxMinutes = buckets.max().coerceAtLeast(1L)
        val fmt = java.text.SimpleDateFormat("ha", java.util.Locale.getDefault())

        return (0..currentHour).map { h ->
            cal.set(Calendar.HOUR_OF_DAY, h)
            val label = fmt.format(cal.time).lowercase()
            val nc = cal.clone() as Calendar
            nc.set(Calendar.HOUR_OF_DAY, h + 1)
            HourSlot("$label-${fmt.format(nc.time).lowercase()}", buckets[h], maxMinutes)
        }.reversed()
    }

    /** Returns today's per-app usage sorted by most used, excluding system/launcher. */
    fun getTopApps(context: Context): List<AppUsage> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val midnight = cal.timeInMillis
        val events = usm.queryEvents(midnight, now)
        val event = UsageEvents.Event()
        val foregroundStart = mutableMapOf<String, Long>()
        val appMs = mutableMapOf<String, Long>()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND ->
                    foregroundStart[event.packageName] = event.timeStamp
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    val start = foregroundStart.remove(event.packageName)
                    if (start != null) {
                        val duration = (event.timeStamp - start).coerceAtLeast(0)
                        appMs[event.packageName] = (appMs[event.packageName] ?: 0L) + duration
                    }
                }
            }
        }
        // Account for apps still in foreground
        foregroundStart.forEach { (pkg, start) ->
            val duration = (now - start).coerceAtLeast(0)
            appMs[pkg] = (appMs[pkg] ?: 0L) + duration
        }

        val pm = context.packageManager
        val ownPackage = context.packageName

        return appMs
            .filter { it.value >= 60_000 } // at least 1 minute
            .filter { it.key != ownPackage }
            .map { (pkg, ms) ->
                val minutes = ms / 60_000
                val appName = try {
                    val ai = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(ai).toString()
                } catch (_: PackageManager.NameNotFoundException) {
                    pkg.substringAfterLast('.')
                }
                AppUsage(packageName = pkg, appName = appName, minutes = minutes)
            }
            .sortedByDescending { it.minutes }
    }
}

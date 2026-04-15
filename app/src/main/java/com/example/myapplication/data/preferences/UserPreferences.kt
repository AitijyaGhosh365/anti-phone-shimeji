package com.example.myapplication.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shimeji_settings")

data class UserSettings(
    val spawnInterval: Long = 5L,
    val startingCats: Int = 3,
    val maxCats: Int = 30,
    val catDisplaySize: Int = 128,
    val sleepOnWake: Boolean = true,
    val tapToWake: Boolean = true,
    val hissOnTap: Boolean = true,
    val dailyGoalMinutes: Int = 180,
)

object UserPreferences {

    private val SPAWN_INTERVAL = longPreferencesKey("spawn_interval")
    private val STARTING_CATS = intPreferencesKey("starting_cats")
    private val MAX_CATS = intPreferencesKey("max_cats")
    private val CAT_DISPLAY_SIZE = intPreferencesKey("cat_display_size")
    private val SLEEP_ON_WAKE = booleanPreferencesKey("sleep_on_wake")
    private val TAP_TO_WAKE = booleanPreferencesKey("tap_to_wake")
    private val HISS_ON_TAP = booleanPreferencesKey("hiss_on_tap")
    private val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")

    fun settingsFlow(context: Context): Flow<UserSettings> =
        context.dataStore.data.map { prefs ->
            UserSettings(
                spawnInterval = prefs[SPAWN_INTERVAL] ?: 5L,
                startingCats = prefs[STARTING_CATS] ?: 3,
                maxCats = prefs[MAX_CATS] ?: 30,
                catDisplaySize = prefs[CAT_DISPLAY_SIZE] ?: 128,
                sleepOnWake = prefs[SLEEP_ON_WAKE] ?: true,
                tapToWake = prefs[TAP_TO_WAKE] ?: true,
                hissOnTap = prefs[HISS_ON_TAP] ?: true,
                dailyGoalMinutes = prefs[DAILY_GOAL_MINUTES] ?: 180,
            )
        }

    suspend fun updateSpawnInterval(context: Context, value: Long) {
        context.dataStore.edit { it[SPAWN_INTERVAL] = value }
    }

    suspend fun updateStartingCats(context: Context, value: Int) {
        context.dataStore.edit { it[STARTING_CATS] = value }
    }

    suspend fun updateMaxCats(context: Context, value: Int) {
        context.dataStore.edit { it[MAX_CATS] = value }
    }

    suspend fun updateCatDisplaySize(context: Context, value: Int) {
        context.dataStore.edit { it[CAT_DISPLAY_SIZE] = value }
    }

    suspend fun updateSleepOnWake(context: Context, value: Boolean) {
        context.dataStore.edit { it[SLEEP_ON_WAKE] = value }
    }

    suspend fun updateTapToWake(context: Context, value: Boolean) {
        context.dataStore.edit { it[TAP_TO_WAKE] = value }
    }

    suspend fun updateHissOnTap(context: Context, value: Boolean) {
        context.dataStore.edit { it[HISS_ON_TAP] = value }
    }

    suspend fun updateDailyGoalMinutes(context: Context, value: Int) {
        context.dataStore.edit { it[DAILY_GOAL_MINUTES] = value }
    }
}

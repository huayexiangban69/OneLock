package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.lockDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "quick_lock_prefs"
)

data class LockPreferences(
  val delaySeconds: Int = 0,
  val hapticEnabled: Boolean = true,
  val autoLockOnLaunch: Boolean = false,
  val totalLocks: Int = 0,
  val todayLocks: Int = 0,
)

class LockPreferencesRepository(private val context: Context) {

  private object Keys {
    val DELAY_SECONDS = intPreferencesKey("delay_seconds")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val AUTO_LOCK_ON_LAUNCH = booleanPreferencesKey("auto_lock_on_launch")
    val TOTAL_LOCKS = intPreferencesKey("total_locks")
    val TODAY_LOCKS = intPreferencesKey("today_locks")
    val LAST_LOCK_DATE = stringPreferencesKey("last_lock_date")
  }

  private fun currentDateString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  val preferencesFlow: Flow<LockPreferences> =
    context.lockDataStore.data.map { prefs ->
      val today = currentDateString()
      val savedDate = prefs[Keys.LAST_LOCK_DATE] ?: ""
      val todayCount = if (savedDate == today) prefs[Keys.TODAY_LOCKS] ?: 0 else 0
      LockPreferences(
        delaySeconds = prefs[Keys.DELAY_SECONDS] ?: 0,
        hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
        autoLockOnLaunch = prefs[Keys.AUTO_LOCK_ON_LAUNCH] ?: false,
        totalLocks = prefs[Keys.TOTAL_LOCKS] ?: 0,
        todayLocks = todayCount,
      )
    }

  suspend fun setDelaySeconds(seconds: Int) {
    context.lockDataStore.edit { prefs -> prefs[Keys.DELAY_SECONDS] = seconds }
  }

  suspend fun setHapticEnabled(enabled: Boolean) {
    context.lockDataStore.edit { prefs -> prefs[Keys.HAPTIC_ENABLED] = enabled }
  }

  suspend fun setAutoLockOnLaunch(enabled: Boolean) {
    context.lockDataStore.edit { prefs -> prefs[Keys.AUTO_LOCK_ON_LAUNCH] = enabled }
  }

  suspend fun recordLockEvent() {
    val today = currentDateString()
    context.lockDataStore.edit { prefs ->
      val prevTotal = prefs[Keys.TOTAL_LOCKS] ?: 0
      val prevDate = prefs[Keys.LAST_LOCK_DATE] ?: ""
      val prevToday = if (prevDate == today) prefs[Keys.TODAY_LOCKS] ?: 0 else 0
      prefs[Keys.TOTAL_LOCKS] = prevTotal + 1
      prefs[Keys.TODAY_LOCKS] = prevToday + 1
      prefs[Keys.LAST_LOCK_DATE] = today
    }
  }
}

package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "aramkar_prefs")

data class UserSettings(
    val dayMode: DayMode = DayMode.NORMAL,
    val dailyTotalAvailableMinutes: Int = 600, // ۱۰ ساعت ظرفیت بیدار و قابل برنامه‌ریزی روزانه
    val fixedWorkMinutes: Int = 0,
    val walkingMinutes: Int = 60,
    val financialMinutes: Int = 90,
    val protectedRestFamilyMinutes: Int = 120,
    val weeklyProjectMinutes: List<Int> = listOf(180, 120, 180, 0, 120, 120, 0) // شنبه..جمعه = ۱۲ ساعت
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val DAY_MODE = stringPreferencesKey("day_mode")
        val DAILY_TOTAL_MINUTES = intPreferencesKey("daily_total_minutes")
        val FIXED_WORK_MINUTES = intPreferencesKey("fixed_work_minutes")
        val WALKING_MINUTES = intPreferencesKey("walking_minutes")
        val FINANCIAL_MINUTES = intPreferencesKey("financial_minutes")
        val PROTECTED_FAMILY_MINUTES = intPreferencesKey("protected_family_minutes")
        val WEEKLY_PLAN_CSV = stringPreferencesKey("weekly_plan_csv")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val dayModeStr = prefs[Keys.DAY_MODE] ?: DayMode.NORMAL.name
        val dayMode = runCatching { DayMode.valueOf(dayModeStr) }.getOrDefault(DayMode.NORMAL)
        val csv = prefs[Keys.WEEKLY_PLAN_CSV] ?: "180,120,180,0,120,120,0"
        val weeklyList = csv.split(",").mapNotNull { it.toIntOrNull() }
            .let { if (it.size == 7) it else listOf(180, 120, 180, 0, 120, 120, 0) }
        UserSettings(
            dayMode = dayMode,
            dailyTotalAvailableMinutes = prefs[Keys.DAILY_TOTAL_MINUTES] ?: 600,
            fixedWorkMinutes = prefs[Keys.FIXED_WORK_MINUTES] ?: 0,
            walkingMinutes = prefs[Keys.WALKING_MINUTES] ?: 60,
            financialMinutes = prefs[Keys.FINANCIAL_MINUTES] ?: 90,
            protectedRestFamilyMinutes = prefs[Keys.PROTECTED_FAMILY_MINUTES] ?: 120,
            weeklyProjectMinutes = weeklyList
        )
    }

    suspend fun setDayMode(mode: DayMode) {
        context.dataStore.edit { it[Keys.DAY_MODE] = mode.name }
    }

    suspend fun updateSettings(updated: UserSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAY_MODE] = updated.dayMode.name
            prefs[Keys.DAILY_TOTAL_MINUTES] = updated.dailyTotalAvailableMinutes.coerceIn(180, 1200)
            prefs[Keys.FIXED_WORK_MINUTES] = updated.fixedWorkMinutes.coerceIn(0, 720)
            prefs[Keys.WALKING_MINUTES] = updated.walkingMinutes.coerceIn(0, 240)
            prefs[Keys.FINANCIAL_MINUTES] = updated.financialMinutes.coerceIn(0, 360)
            prefs[Keys.PROTECTED_FAMILY_MINUTES] = updated.protectedRestFamilyMinutes.coerceIn(0, 480)
            prefs[Keys.WEEKLY_PLAN_CSV] = updated.weeklyProjectMinutes.joinToString(",")
        }
    }
}

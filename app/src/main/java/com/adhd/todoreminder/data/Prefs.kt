package com.adhd.todoreminder.data

import android.content.Context

object Prefs {
    private const val FILE = "todo_prefs"
    private const val KEY_THEME_MODE = "theme_mode" // 0=system, 1=light, 2=dark
    private const val KEY_SUMMARY_ENABLED = "summary_enabled"
    private const val KEY_SUMMARY_HOUR = "summary_hour"
    private const val KEY_SUMMARY_MINUTE = "summary_minute"

    const val THEME_SYSTEM = 0
    const val THEME_LIGHT = 1
    const val THEME_DARK = 2

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun getThemeMode(context: Context): Int =
        prefs(context).getInt(KEY_THEME_MODE, THEME_SYSTEM)

    fun setThemeMode(context: Context, mode: Int) {
        prefs(context).edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    fun isSummaryEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SUMMARY_ENABLED, false)

    fun getSummaryHour(context: Context): Int =
        prefs(context).getInt(KEY_SUMMARY_HOUR, 8)

    fun getSummaryMinute(context: Context): Int =
        prefs(context).getInt(KEY_SUMMARY_MINUTE, 0)

    fun setSummary(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        prefs(context).edit()
            .putBoolean(KEY_SUMMARY_ENABLED, enabled)
            .putInt(KEY_SUMMARY_HOUR, hour)
            .putInt(KEY_SUMMARY_MINUTE, minute)
            .apply()
    }
}
